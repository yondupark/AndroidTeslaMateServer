package com.easymate.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.easymate.data.remote.api.TeslaApiClient
import com.easymate.data.remote.api.TeslaTokenRequest
import com.easymate.domain.PkceUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.net.URLEncoder

sealed class LoginUiState {
    object Initial : LoginUiState()
    data class WebView(val url: String) : LoginUiState()
    object ManualEntry : LoginUiState()
    object ExchangingToken : LoginUiState()
    data class Success(val accessToken: String, val refreshToken: String) : LoginUiState()
    data class Error(val message: String) : LoginUiState()
}

class LoginViewModel : ViewModel() {
    private val authApi = TeslaApiClient.getAuthService()

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Initial)
    val uiState: StateFlow<LoginUiState> = _uiState

    private var codeVerifier: String = ""
    private var state: String = ""

    fun startLogin() {
        codeVerifier = PkceUtils.generateCodeVerifier()
        val codeChallenge = PkceUtils.generateCodeChallenge(codeVerifier)
        state = PkceUtils.generateRandomState()

        val authUrl = "https://auth.tesla.com/oauth2/v3/authorize?" +
                "client_id=ownerapi" +
                "&code_challenge=$codeChallenge" +
                "&code_challenge_method=S256" +
                "&redirect_uri=${URLEncoder.encode("https://auth.tesla.com/void/callback", "UTF-8")}" +
                "&response_type=code" +
                "&scope=${URLEncoder.encode("openid offline_access vehicle_device_data", "UTF-8")}" +
                "&state=$state"

        _uiState.value = LoginUiState.WebView(authUrl)
    }

    fun showManualEntry() {
        _uiState.value = LoginUiState.ManualEntry
    }

    fun submitManualTokens(accessToken: String, refreshToken: String) {
        if (accessToken.isNotBlank() && refreshToken.isNotBlank()) {
            _uiState.value = LoginUiState.Success(accessToken.trim(), refreshToken.trim())
        } else {
            _uiState.value = LoginUiState.Error("토큰을 모두 입력해주세요")
        }
    }

    fun handleRedirect(url: String) {
        // Guard: prevent duplicate processing if already exchanging
        if (_uiState.value is LoginUiState.ExchangingToken || _uiState.value is LoginUiState.Success) return

        if (url.startsWith("https://auth.tesla.com/void/callback")) {
            val uri = android.net.Uri.parse(url)
            val code = uri.getQueryParameter("code")
            val returnedState = uri.getQueryParameter("state")

            if (code != null && returnedState == state) {
                exchangeToken(code)
            } else {
                _uiState.value = LoginUiState.Error("Invalid response from Tesla")
            }
        }
    }

    private fun exchangeToken(code: String) {
        _uiState.value = LoginUiState.ExchangingToken
        viewModelScope.launch {
            try {
                val response = authApi.exchangeToken(
                    TeslaTokenRequest(
                        code = code,
                        codeVerifier = codeVerifier
                    )
                )
                _uiState.value = LoginUiState.Success(response.accessToken, response.refreshToken)
            } catch (e: Exception) {
                _uiState.value = LoginUiState.Error(e.message ?: "Token exchange failed")
            }
        }
    }

    fun reset() {
        _uiState.value = LoginUiState.Initial
    }
}
