package com.easymate.ui.component

import android.annotation.SuppressLint
import android.net.http.SslError
import android.util.Log
import android.view.ViewGroup
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.easymate.ui.theme.AccentBlue
import com.easymate.ui.theme.TextSecondary

private const val TAG = "TeslaLoginWebView"
private const val CALLBACK_URL = "https://auth.tesla.com/void/callback"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun TeslaLoginWebView(
    url: String,
    onRedirect: (String) -> Unit,
    onError: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Guard to prevent duplicate redirect callbacks
    var redirectHandled by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val webViewRef = remember { mutableListOf<WebView?>() }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef.firstOrNull()?.apply {
                stopLoading()
                destroy()
            }
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    webViewRef.clear()
                    webViewRef.add(this)

                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.userAgentString =
                        "Mozilla/5.0 (Linux; Android 14; Pixel 8) " +
                        "AppleWebKit/537.36 (KHTML, like Gecko) " +
                        "Chrome/123.0.0.0 Mobile Safari/537.36"

                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val newUrl = request?.url?.toString() ?: return false
                            if (newUrl.startsWith(CALLBACK_URL) && !redirectHandled) {
                                redirectHandled = true
                                onRedirect(newUrl)
                                return true
                            }
                            return false
                        }

                        override fun onPageStarted(
                            view: WebView?,
                            pageUrl: String?,
                            favicon: android.graphics.Bitmap?
                        ) {
                            super.onPageStarted(view, pageUrl, favicon)
                            isLoading = true
                            pageUrl?.let {
                                if (it.startsWith(CALLBACK_URL) && !redirectHandled) {
                                    redirectHandled = true
                                    view?.stopLoading()
                                    onRedirect(it)
                                }
                            }
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            isLoading = false
                        }

                        override fun onReceivedSslError(
                            view: WebView?,
                            handler: SslErrorHandler?,
                            error: SslError?
                        ) {
                            Log.e(TAG, "SSL Error: ${error?.primaryError}, URL: ${error?.url}")
                            handler?.cancel()
                            isLoading = false
                            val msg = "SSL 인증서 오류가 발생했습니다.\n실기기에서 다시 시도해주세요."
                            errorMessage = msg
                            onError?.invoke(msg)
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            super.onReceivedError(view, request, error)
                            if (request?.isForMainFrame == true) {
                                Log.e(TAG, "WebView Error: ${error?.description}")
                                isLoading = false
                                val msg = "페이지 로드 실패: ${error?.description}"
                                errorMessage = msg
                                onError?.invoke(msg)
                            }
                        }
                    }
                    loadUrl(url)
                }
            },
            update = { /* no-op — URL is loaded once in factory */ }
        )

        // Loading indicator overlay
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = AccentBlue)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Tesla 로그인 페이지 로딩 중...", color = TextSecondary)
                }
            }
        }

        // Error message overlay
        errorMessage?.let { msg ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Text(
                        text = "⚠️",
                        style = androidx.compose.material3.MaterialTheme.typography.displayMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = msg,
                        color = TextSecondary,
                        style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}
