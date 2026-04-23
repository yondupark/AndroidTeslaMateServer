package com.easymate.data.remote.api

import android.content.Context
import android.util.Log
import com.easymate.data.local.TokenManager
import okhttp3.Authenticator
import okhttp3.OkHttpClient
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.easymate.data.remote.interceptor.ApiLoggingInterceptor
import java.util.concurrent.TimeUnit

object TeslaApiClient {
    private const val TAG = "TeslaApiClient"
    private const val BASE_URL = "https://owner-api.teslamotors.com/"

    private var retrofit: Retrofit? = null
    private var authRetrofit: Retrofit? = null

    fun getApiService(context: Context): TeslaApi {
        if (retrofit == null) {
            val tokenManager = TokenManager(context)

            // Add Authorization header to every request
            val authInterceptor = Interceptor { chain ->
                val requestBuilder = chain.request().newBuilder()
                tokenManager.getAccessToken()?.let { token ->
                    requestBuilder.addHeader("Authorization", "Bearer $token")
                }
                chain.proceed(requestBuilder.build())
            }

            // Auto-refresh token on 401 Unauthorized (mirrors TeslaMate's auth refresh)
            val tokenAuthenticator = object : Authenticator {
                override fun authenticate(route: Route?, response: Response): Request? {
                    // Avoid infinite refresh loops
                    if (responseCount(response) >= 2) {
                        Log.e(TAG, "Token refresh failed after multiple attempts")
                        return null
                    }

                    Log.i(TAG, "Received 401, attempting token refresh...")
                    val newToken = tokenManager.refreshAccessToken()
                    return if (newToken != null) {
                        response.request.newBuilder()
                            .header("Authorization", "Bearer $newToken")
                            .build()
                    } else {
                        Log.e(TAG, "Token refresh returned null")
                        null
                    }
                }
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(ApiLoggingInterceptor())
                .authenticator(tokenAuthenticator)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()

            retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return retrofit!!.create(TeslaApi::class.java)
    }

    fun getAuthService(): TeslaAuthApi {
        if (authRetrofit == null) {
            val client = OkHttpClient.Builder()
                .addInterceptor(ApiLoggingInterceptor())
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()

            authRetrofit = Retrofit.Builder()
                .baseUrl("https://auth.tesla.com/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return authRetrofit!!.create(TeslaAuthApi::class.java)
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}

