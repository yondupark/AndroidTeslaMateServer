package com.easymate.data.remote.api

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.POST

interface TeslaAuthApi {
    @POST("oauth2/v3/token")
    suspend fun exchangeToken(
        @Body request: TeslaTokenRequest
    ): TeslaTokenResponse
}

data class TeslaTokenRequest(
    @SerializedName("grant_type") val grantType: String = "authorization_code",
    @SerializedName("client_id") val clientId: String = "ownerapi",
    @SerializedName("code") val code: String,
    @SerializedName("code_verifier") val codeVerifier: String,
    @SerializedName("redirect_uri") val redirectUri: String = "https://auth.tesla.com/void/callback"
)

data class TeslaTokenResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    @SerializedName("id_token") val idToken: String?,
    @SerializedName("expires_in") val expiresIn: Long,
    @SerializedName("state") val state: String?,
    @SerializedName("token_type") val tokenType: String
)
