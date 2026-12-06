package com.example.data.network

import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

data class HttpCallResult(
    val code: Int,
    val body: String,
    val isSuccessful: Boolean
)

class ApiException(
    val statusCode: Int,
    override val message: String
) : IOException(message)

/**
 * Shared OkHttp + Moshi transport for BoostUp GH Vercel endpoints and Supabase REST/Auth APIs.
 * Redacts Authorization and apikey headers from all logs.
 */
class BoostUpNetworkClient {

    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .writeTimeout(35, TimeUnit.SECONDS)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
                redactHeader("Authorization")
                redactHeader("apikey")
                redactHeader("Cookie")
            }
        )
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun get(
        url: String,
        headers: Map<String, String> = emptyMap()
    ): HttpCallResult = execute("GET", url, null, headers)

    suspend fun postJson(
        url: String,
        jsonBody: JSONObject,
        headers: Map<String, String> = emptyMap()
    ): HttpCallResult = execute("POST", url, jsonBody.toString(), headers)

    suspend fun patchJson(
        url: String,
        jsonBody: JSONObject,
        headers: Map<String, String> = emptyMap()
    ): HttpCallResult = execute("PATCH", url, jsonBody.toString(), headers)

    private suspend fun execute(
        method: String,
        url: String,
        rawJson: String?,
        headers: Map<String, String>
    ): HttpCallResult = withContext(Dispatchers.IO) {
        val builder = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("X-Client-Platform", "boostupgh-android")

        headers.forEach { (k, v) ->
            if (v.isNotBlank()) builder.header(k, v)
        }

        when (method) {
            "GET" -> builder.get()
            "POST" -> builder.post((rawJson ?: "{}").toRequestBody(jsonMediaType))
            "PATCH" -> builder.patch((rawJson ?: "{}").toRequestBody(jsonMediaType))
            else -> builder.method(method, rawJson?.toRequestBody(jsonMediaType))
        }

        okHttpClient.newCall(builder.build()).execute().use { response ->
            val responseBody = response.body?.string().orEmpty()
            HttpCallResult(
                code = response.code,
                body = responseBody,
                isSuccessful = response.isSuccessful
            )
        }
    }

    inline fun <reified T> parseObject(json: String): T? {
        if (json.isBlank()) return null
        return runCatching {
            moshi.adapter(T::class.java).fromJson(json)
        }.getOrNull()
    }

    inline fun <reified T> parseList(json: String): List<T> {
        if (json.isBlank()) return emptyList()
        val type = Types.newParameterizedType(List::class.java, T::class.java)
        return runCatching {
            moshi.adapter<List<T>>(type).fromJson(json).orEmpty()
        }.getOrElse { emptyList() }
    }

    fun extractErrorMessage(result: HttpCallResult, fallback: String): String {
        if (result.body.isBlank()) return "$fallback (HTTP ${result.code})"
        return runCatching {
            val trimmed = result.body.trim()
            if (trimmed.startsWith("{")) {
                val obj = JSONObject(trimmed)
                val candidates = listOf(
                    obj.optString("error_description"),
                    obj.optString("message"),
                    obj.optString("error"),
                    obj.optString("msg"),
                    obj.optString("details")
                )
                candidates.firstOrNull { it.isNotBlank() && it != "null" }
                    ?: "$fallback (HTTP ${result.code})"
            } else if (trimmed.startsWith("[")) {
                val arr = JSONArray(trimmed)
                if (arr.length() > 0) arr.optString(0) else "$fallback (HTTP ${result.code})"
            } else {
                "$fallback (HTTP ${result.code})"
            }
        }.getOrElse { "$fallback (HTTP ${result.code})" }
    }
}
