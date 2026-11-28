package com.simpwave.app.ui.screens

import android.annotation.SuppressLint
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.simpwave.app.data.remote.GoogleAuthManager

private const val GOOGLE_YT_LOGIN_URL =
    "https://accounts.google.com/ServiceLogin?service=youtube&continue=https://music.youtube.com"

/**
 * SimpMusic-style Google Login WebView screen:
 * Opens Google ServiceLogin continuing to music.youtube.com, captures session cookies
 * (SAPISID, HSID, SSID, APISID, SID) and visitorData via CookieManager, and persists them
 * in DataStore without requiring any API Key.
 */
@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun GoogleLoginScreen(
    onCaptureSession: (cookie: String, visitorData: String) -> Unit,
    onBack: () -> Unit
) {
    var progress by remember { mutableIntStateOf(0) }
    var sessionCaptured by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    fun tryExtractCookies(webView: WebView?) {
        if (sessionCaptured || webView == null) return
        val cm = CookieManager.getInstance()
        cm.flush()
        val ytmCookies = cm.getCookie("https://music.youtube.com")
        val ytCookies = cm.getCookie("https://www.youtube.com")
        val googleCookies = cm.getCookie("https://accounts.google.com")
        val merged = GoogleAuthManager.mergeCookies(ytmCookies, ytCookies, googleCookies)

        if (GoogleAuthManager.hasRequiredAuthCookies(merged)) {
            webView.evaluateJavascript(
                "(function(){try{return (window.ytcfg&&window.ytcfg.get)?(window.ytcfg.get('VISITOR_DATA')||''):'';}catch(e){return '';}})();"
            ) { rawVisitor ->
                val visitor = rawVisitor.orEmpty().trim('"').takeUnless { it == "null" } ?: ""
                if (!sessionCaptured) {
                    sessionCaptured = true
                    onCaptureSession(merged, visitor)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Conectar conta Google") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    Button(
                        onClick = { tryExtractCookies(webViewRef) },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Confirmar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (progress in 1..99) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Faça login na sua conta Google. Assim que abrir o YouTube Music, os cookies de áudio serão capturados automaticamente.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    WebView(context).apply {
                        webViewRef = this
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.databaseEnabled = true
                        settings.userAgentString =
                            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.0.0 Mobile Safari/537.36"

                        val cookieManager = CookieManager.getInstance()
                        cookieManager.setAcceptCookie(true)
                        cookieManager.setAcceptThirdPartyCookies(this, true)

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                progress = newProgress
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                return false
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                if (url != null && url.contains("music.youtube.com")) {
                                    tryExtractCookies(view)
                                }
                            }
                        }
                        loadUrl(GOOGLE_YT_LOGIN_URL)
                    }
                }
            )
        }
    }
}
