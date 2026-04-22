package com.easymate.data.local

import android.content.Context
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

class TokenManager(context: Context) {
    private val TAG = "TokenManager"

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPrefs = EncryptedSharedPreferences.create(
        context,
        "secure_easy_mate_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveTokens(accessToken: String, refreshToken: String) {
        sharedPrefs.edit().apply {
            putString("access_token", accessToken)
            putString("refresh_token", refreshToken)
            apply()
        }
    }

    fun getAccessToken(): String? {
        return sharedPrefs.getString("access_token", null)
    }

    fun getRefreshToken(): String? {
        return sharedPrefs.getString("refresh_token", null)
    }

    fun clearTokens() {
        sharedPrefs.edit().clear().apply()
    }

    /**
     * Refresh the access token using the stored refresh token.
     * Mirrors TeslaMate's TeslaApi.Auth token refresh behavior.
     * Returns the new access token on success, or null on failure.
     */
    @Synchronized
    fun refreshAccessToken(): String? {
        val refreshToken = getRefreshToken() ?: return null

        try {
            val client = OkHttpClient()
            val body = FormBody.Builder()
                .add("grant_type", "refresh_token")
                .add("client_id", "ownerapi")
                .add("refresh_token", refreshToken)
                .add("scope", "openid email offline_access")
                .build()

            val request = Request.Builder()
                .url("https://auth.tesla.com/oauth2/v3/token")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val json = JSONObject(response.body?.string() ?: return null)
                    val newAccessToken = json.getString("access_token")
                    val newRefreshToken = json.optString("refresh_token", refreshToken)
                    saveTokens(newAccessToken, newRefreshToken)
                    Log.i(TAG, "Token refreshed successfully")
                    return newAccessToken
                } else {
                    Log.e(TAG, "Token refresh failed: ${response.code} - ${response.message}")
                    return null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Token refresh error: ${e.message}")
            return null
        }
    }
}

