package com.example.poe2trade

import android.annotation.SuppressLint
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PoE2TradeWebView(
    url: String = "https://pathofexile2.com/ru/trade/search/poe2/",
    onSessionCaptured: (poeSessId: String, userAgent: String) -> Unit
) {
    AndroidView(factory = { context ->
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            val userAgent = settings.userAgentString

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, loadedUrl: String?) {
                    super.onPageFinished(view, loadedUrl)
                    val cookies = CookieManager.getInstance().getCookie("https://pathofexile2.com")
                    if (cookies != null && cookies.contains("POESESSID=")) {
                        val sessId = cookies.split(";")
                            .map { it.trim() }
                            .firstOrNull { it.startsWith("POESESSID=") }
                            ?.substringAfter("POESESSID=")

                        if (!sessId.isNullOrEmpty()) {
                            onSessionCaptured(sessId, userAgent)
                        }
                    }
                }
            }
            loadUrl(url)
        }
    })
}
