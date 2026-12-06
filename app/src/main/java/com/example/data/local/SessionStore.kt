package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.boostUpDataStore by preferencesDataStore(name = "boostup_gh_session_v1")

data class StoredSession(
    val baseUrl: String = DEFAULT_BASE_URL,
    val supabaseUrl: String = "",
    val supabaseAnonKey: String = "",
    val accessToken: String = "",
    val refreshToken: String = "",
    val expiresAtEpochSec: Long = 0L,
    val userId: String = "",
    val themeMode: ThemeMode = ThemeMode.LIGHT
) {
    val isSignedIn: Boolean
        get() = accessToken.isNotBlank() && userId.isNotBlank()

    val hasSupabaseConfig: Boolean
        get() = supabaseUrl.isNotBlank() && supabaseAnonKey.isNotBlank()

    companion object {
        const val DEFAULT_BASE_URL = "https://boostupgh.com"
    }
}

class SessionStore(private val context: Context) {

    private object Keys {
        val BASE_URL = stringPreferencesKey("base_url")
        val SUPABASE_URL = stringPreferencesKey("supabase_url")
        val SUPABASE_ANON_KEY = stringPreferencesKey("supabase_anon_key")
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val EXPIRES_AT = longPreferencesKey("expires_at")
        val USER_ID = stringPreferencesKey("user_id")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val sessionFlow: Flow<StoredSession> = context.boostUpDataStore.data.map { prefs ->
        prefs.toStoredSession()
    }

    suspend fun current(): StoredSession = sessionFlow.first()

    suspend fun saveBaseUrl(url: String) {
        context.boostUpDataStore.edit { prefs ->
            prefs[Keys.BASE_URL] = url.trim().trimEnd('/')
            // Clear cached Supabase discovery so new server config is fetched cleanly
            prefs.remove(Keys.SUPABASE_URL)
            prefs.remove(Keys.SUPABASE_ANON_KEY)
        }
    }

    suspend fun saveSupabaseConfig(url: String, anonKey: String) {
        context.boostUpDataStore.edit { prefs ->
            prefs[Keys.SUPABASE_URL] = url.trim().trimEnd('/')
            prefs[Keys.SUPABASE_ANON_KEY] = anonKey.trim()
        }
    }

    suspend fun saveAuthTokens(
        accessToken: String,
        refreshToken: String,
        expiresAtEpochSec: Long,
        userId: String
    ) {
        context.boostUpDataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = accessToken
            prefs[Keys.REFRESH_TOKEN] = refreshToken
            prefs[Keys.EXPIRES_AT] = expiresAtEpochSec
            prefs[Keys.USER_ID] = userId
        }
    }

    suspend fun clearAuthTokens() {
        context.boostUpDataStore.edit { prefs ->
            prefs.remove(Keys.ACCESS_TOKEN)
            prefs.remove(Keys.REFRESH_TOKEN)
            prefs.remove(Keys.EXPIRES_AT)
            prefs.remove(Keys.USER_ID)
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.boostUpDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    private fun Preferences.toStoredSession(): StoredSession {
        val rawTheme = this[Keys.THEME_MODE]
        val theme = ThemeMode.entries.firstOrNull { it.name == rawTheme } ?: ThemeMode.LIGHT
        return StoredSession(
            baseUrl = this[Keys.BASE_URL]?.takeIf { it.isNotBlank() } ?: StoredSession.DEFAULT_BASE_URL,
            supabaseUrl = this[Keys.SUPABASE_URL].orEmpty(),
            supabaseAnonKey = this[Keys.SUPABASE_ANON_KEY].orEmpty(),
            accessToken = this[Keys.ACCESS_TOKEN].orEmpty(),
            refreshToken = this[Keys.REFRESH_TOKEN].orEmpty(),
            expiresAtEpochSec = this[Keys.EXPIRES_AT] ?: 0L,
            userId = this[Keys.USER_ID].orEmpty(),
            themeMode = theme
        )
    }
}
