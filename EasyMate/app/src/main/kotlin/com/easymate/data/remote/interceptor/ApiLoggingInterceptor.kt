package com.easymate.data.remote.interceptor

import android.util.Log
import com.easymate.BuildConfig
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okio.Buffer
import java.io.IOException

class ApiLoggingInterceptor : Interceptor {
    private val TAG = "API_LOG"
    private val gson = GsonBuilder().setPrettyPrinting().create()

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        
        if (!BuildConfig.DEBUG) {
            return chain.proceed(request)
        }

        // 1. Request Logging
        logRequest(request)

        val startTime = System.nanoTime()
        val response = try {
            chain.proceed(request)
        } catch (e: Exception) {
            Log.e(TAG, "HTTP FAILED: $e")
            throw e
        }
        val endTime = System.nanoTime()
        val durationMs = (endTime - startTime) / 1e6

        // 2. Response Logging
        logResponse(response, durationMs)

        return response
    }

    private fun logRequest(request: Request) {
        Log.d(TAG, "--> START REQUEST")
        Log.d(TAG, "URL: ${request.url}")
        Log.d(TAG, "Method: ${request.method}")
        
        // Headers (Masking sensitive info)
        request.headers.forEach { (name, value) ->
            val logValue = if (name.equals("Authorization", ignoreCase = true)) "██████████" else value
            Log.d(TAG, "Header: $name: $logValue")
        }

        // Body
        request.body?.let { body ->
            val buffer = Buffer()
            body.writeTo(buffer)
            val bodyString = buffer.readUtf8()
            Log.d(TAG, "Body: ${formatJson(bodyString)}")
        }
        Log.d(TAG, "--> END REQUEST")
    }

    private fun logResponse(response: Response, durationMs: Double) {
        Log.d(TAG, "<-- START RESPONSE (${durationMs}ms)")
        Log.d(TAG, "URL: ${response.request.url}")
        Log.d(TAG, "Code: ${response.code} ${response.message}")

        // Headers
        response.headers.forEach { (name, value) ->
            Log.d(TAG, "Header: $name: $value")
        }

        // Body
        val responseBody = response.body
        if (responseBody != null) {
            val source = responseBody.source()
            source.request(Long.MAX_VALUE) // Buffer the entire body
            val buffer = source.buffer
            val bodyString = buffer.clone().readUtf8()
            Log.d(TAG, "Body: ${formatJson(bodyString)}")
        }
        Log.d(TAG, "<-- END RESPONSE")
    }

    private fun formatJson(json: String): String {
        return try {
            val je = JsonParser.parseString(json)
            gson.toJson(je)
        } catch (e: Exception) {
            json // Not a JSON or error in parsing
        }
    }
}
