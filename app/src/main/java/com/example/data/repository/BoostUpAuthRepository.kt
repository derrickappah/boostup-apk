package com.example.data.repository

import android.net.Uri
import com.example.data.local.SessionStore
import com.example.data.local.StoredSession
import com.example.data.model.PhoneLoginResponse
import com.example.data.model.PublicConfigResponse
import com.example.data.model.SupabaseSessionDto
import com.example.data.model.UserProfile
import com.example.data.network.ApiException
import com.example.data.network.BoostUpNetworkClient
import com.example.data.network.SecurityValidators
import org.json.JSONObject

class BoostUpAuthRepository(
    val sessionStore: SessionStore,
    val client: BoostUpNetworkClient
) {

    /**
     * Fetches public Supabase URL & anon key dynamically from GET {baseUrl}/api/config.
     * Avoids hardcoding any backend configuration in the APK.
     */
    suspend fun ensureConfig(forceRefresh: Boolean = false): Result<StoredSession> = runCatching {
        val current = sessionStore.current()
        if (!forceRefresh && current.hasSupabaseConfig) {
            return@runCatching current
        }
        val baseUrl = current.baseUrl.trimEnd('/')
        val res = client.get("$baseUrl/api/config")
        if (!res.isSuccessful) {
            throw ApiException(
                res.code,
                client.extractErrorMessage(res, "Unable to reach $baseUrl/api/config")
            )
        }
        val parsed = client.parseObject<PublicConfigResponse>(res.body)
        val supaUrl = parsed?.supabase?.url?.trim().orEmpty()
        val supaAnon = parsed?.supabase?.anonKey?.trim().orEmpty()
        if (supaUrl.isBlank() || supaAnon.isBlank()) {
            throw ApiException(500, "Server /api/config did not return Supabase credentials.")
        }
        sessionStore.saveSupabaseConfig(supaUrl, supaAnon)
        sessionStore.current()
    }

    suspend fun updateBaseUrl(rawUrl: String): Result<StoredSession> = runCatching {
        val valid = SecurityValidators.validateServerBaseUrl(rawUrl)
            ?: throw IllegalArgumentException("Enter a valid HTTPS server URL (e.g. https://boostupgh.com).")
        sessionStore.saveBaseUrl(valid)
        ensureConfig(forceRefresh = true).getOrThrow()
    }

    /**
     * Ensures the stored JWT is still valid, refreshing via Supabase GoTrue if expiring within 90s.
     */
    suspend fun getValidSession(): StoredSession {
        val session = ensureConfig().getOrThrow()
        if (!session.isSignedIn) {
            throw ApiException(401, "Please sign in to continue.")
        }
        val nowSec = System.currentTimeMillis() / 1000L
        if (session.expiresAtEpochSec > 0L && nowSec >= (session.expiresAtEpochSec - 90L) && session.refreshToken.isNotBlank()) {
            val refreshed = refreshAccessToken(session)
            if (refreshed != null) return refreshed
        }
        return session
    }

    private suspend fun refreshAccessToken(session: StoredSession): StoredSession? {
        val url = "${session.supabaseUrl}/auth/v1/token?grant_type=refresh_token"
        val body = JSONObject().put("refresh_token", session.refreshToken)
        val res = client.postJson(
            url = url,
            jsonBody = body,
            headers = mapOf("apikey" to session.supabaseAnonKey)
        )
        if (!res.isSuccessful) {
            if (res.code == 400 || res.code == 401) {
                sessionStore.clearAuthTokens()
            }
            return null
        }
        val dto = client.parseObject<SupabaseSessionDto>(res.body) ?: return null
        val token = dto.accessToken ?: return null
        val refresh = dto.refreshToken ?: session.refreshToken
        val uid = dto.user?.id?.takeIf { it.isNotBlank() } ?: session.userId
        val exp = dto.expiresAt ?: ((System.currentTimeMillis() / 1000L) + (dto.expiresIn ?: 3600L))
        sessionStore.saveAuthTokens(token, refresh, exp, uid)
        return sessionStore.current()
    }

    suspend fun loginWithPhone(rawPhone: String, password: String): Result<UserProfile> = runCatching {
        val session = ensureConfig().getOrThrow()
        val normalized = SecurityValidators.normalizeGhanaPhone(rawPhone)
        if (normalized.length != 10) {
            throw IllegalArgumentException("Enter a valid 10-digit Ghana phone number (e.g. 0501234567).")
        }
        if (password.isBlank()) {
            throw IllegalArgumentException("Enter your password.")
        }

        val url = "${session.baseUrl}/api/auth/login-phone"
        val body = JSONObject()
            .put("phone_number", normalized)
            .put("password", password)

        val res = client.postJson(url, body)
        if (!res.isSuccessful) {
            throw ApiException(res.code, client.extractErrorMessage(res, "Phone sign-in failed"))
        }

        val parsed = client.parseObject<PhoneLoginResponse>(res.body)
        val token = parsed?.session?.accessToken
            ?: throw ApiException(500, parsed?.error ?: "Invalid session response from server.")
        val refresh = parsed.session.refreshToken.orEmpty()
        val uid = parsed.user?.id?.takeIf { it.isNotBlank() }
            ?: parsed.session.user?.id
            ?: throw ApiException(500, "Missing user ID in login response.")
        val exp = parsed.session.expiresAt
            ?: ((System.currentTimeMillis() / 1000L) + (parsed.session.expiresIn ?: 3600L))

        sessionStore.saveAuthTokens(token, refresh, exp, uid)
        fetchProfile().getOrThrow()
    }

    suspend fun loginWithEmail(email: String, password: String): Result<UserProfile> = runCatching {
        val session = ensureConfig().getOrThrow()
        val trimmedEmail = email.trim()
        if (!trimmedEmail.contains("@") || !trimmedEmail.contains(".")) {
            throw IllegalArgumentException("Enter a valid email address.")
        }
        if (password.isBlank()) {
            throw IllegalArgumentException("Enter your password.")
        }

        val url = "${session.supabaseUrl}/auth/v1/token?grant_type=password"
        val body = JSONObject()
            .put("email", trimmedEmail)
            .put("password", password)

        val res = client.postJson(
            url = url,
            jsonBody = body,
            headers = mapOf("apikey" to session.supabaseAnonKey)
        )
        if (!res.isSuccessful) {
            throw ApiException(res.code, client.extractErrorMessage(res, "Email sign-in failed"))
        }

        val dto = client.parseObject<SupabaseSessionDto>(res.body)
        val token = dto?.accessToken
            ?: throw ApiException(500, "Invalid authentication response.")
        val uid = dto.user?.id?.takeIf { it.isNotBlank() }
            ?: throw ApiException(500, "Missing user ID in session.")
        val exp = dto.expiresAt
            ?: ((System.currentTimeMillis() / 1000L) + (dto.expiresIn ?: 3600L))

        sessionStore.saveAuthTokens(token, dto.refreshToken.orEmpty(), exp, uid)
        fetchProfile().getOrThrow()
    }

    suspend fun registerAccount(
        fullName: String,
        email: String,
        rawPhone: String,
        password: String
    ): Result<String> = runCatching {
        val session = ensureConfig().getOrThrow()
        val name = fullName.trim()
        val trimmedEmail = email.trim()
        val normalizedPhone = SecurityValidators.normalizeGhanaPhone(rawPhone)

        if (name.length < 2) throw IllegalArgumentException("Enter your full name.")
        if (!trimmedEmail.contains("@")) throw IllegalArgumentException("Enter a valid email address.")
        if (normalizedPhone.length != 10) {
            throw IllegalArgumentException("Enter a valid 10-digit Ghana phone number.")
        }
        if (password.length < 6) {
            throw IllegalArgumentException("Password must be at least 6 characters.")
        }

        val metadata = JSONObject()
            .put("name", name)
            .put("phone_number", normalizedPhone)

        val body = JSONObject()
            .put("email", trimmedEmail)
            .put("password", password)
            .put("data", metadata)

        val res = client.postJson(
            url = "${session.supabaseUrl}/auth/v1/signup",
            jsonBody = body,
            headers = mapOf("apikey" to session.supabaseAnonKey)
        )
        if (!res.isSuccessful) {
            throw ApiException(res.code, client.extractErrorMessage(res, "Account registration failed"))
        }

        val dto = client.parseObject<SupabaseSessionDto>(res.body)
        if (!dto?.accessToken.isNullOrBlank() && !dto?.user?.id.isNullOrBlank()) {
            val exp = dto!!.expiresAt
                ?: ((System.currentTimeMillis() / 1000L) + (dto.expiresIn ?: 3600L))
            sessionStore.saveAuthTokens(
                accessToken = dto.accessToken!!,
                refreshToken = dto.refreshToken.orEmpty(),
                expiresAtEpochSec = exp,
                userId = dto.user!!.id
            )
            "Account created and signed in!"
        } else {
            "Account created! Check your email to verify, then sign in."
        }
    }

    suspend fun fetchProfile(): Result<UserProfile> = runCatching {
        val session = getValidSession()
        val encodedUid = Uri.encode(session.userId)
        val url = "${session.supabaseUrl}/rest/v1/profiles" +
            "?id=eq.$encodedUid&select=id,email,name,balance,role,phone_number,created_at&limit=1"
        val res = client.get(url, supabaseHeaders(session))
        if (res.code == 401) {
            sessionStore.clearAuthTokens()
            throw ApiException(401, "Session expired. Please sign in again.")
        }
        if (!res.isSuccessful) {
            throw ApiException(res.code, client.extractErrorMessage(res, "Failed to load profile"))
        }
        val list = client.parseList<UserProfile>(res.body)
        list.firstOrNull() ?: UserProfile(id = session.userId)
    }

    suspend fun logout() {
        runCatching {
            val session = sessionStore.current()
            if (session.hasSupabaseConfig && session.accessToken.isNotBlank()) {
                client.postJson(
                    url = "${session.supabaseUrl}/auth/v1/logout",
                    jsonBody = JSONObject(),
                    headers = supabaseHeaders(session)
                )
            }
        }
        sessionStore.clearAuthTokens()
    }

    fun vercelHeaders(session: StoredSession): Map<String, String> = mapOf(
        "Authorization" to "Bearer ${session.accessToken}",
        "Origin" to session.baseUrl
    )

    fun supabaseHeaders(session: StoredSession, prefer: String? = null): Map<String, String> = buildMap {
        put("apikey", session.supabaseAnonKey)
        if (session.accessToken.isNotBlank()) {
            put("Authorization", "Bearer ${session.accessToken}")
        }
        if (!prefer.isNullOrBlank()) {
            put("Prefer", prefer)
        }
    }
}
