@file:Suppress("DEPRECATION")

package com.github.bumblebee202111.doubean.ui.component

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import android.webkit.WebView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import com.google.accompanist.web.AccompanistWebViewClient
import com.google.accompanist.web.WebView
import com.google.accompanist.web.WebViewNavigator
import com.google.accompanist.web.WebViewState
import com.google.accompanist.web.rememberWebViewNavigator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.annotations.MustBeInvokedByOverriders

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun DoubeanWebView(
    state: WebViewState,
    modifier: Modifier = Modifier,
    captureBackPresses: Boolean = true,
    navigator: WebViewNavigator = rememberWebViewNavigator(),
    client: DoubeanWebViewClient = remember { DoubeanWebViewClient() },
    onCreated: (WebView) -> Unit = {},
) {
    val context = LocalContext.current
    LaunchedEffect(client) {
        client.preloadCss(context.applicationContext)
    }

    WebView(
        state = state,
        modifier = modifier,
        captureBackPresses = captureBackPresses,
        navigator = navigator,
        client = client,
        onCreated = { webView ->
            webView.apply {
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
                setPadding(0, 0, 0, 0)
                settings.apply {
                    javaScriptEnabled = true
                    builtInZoomControls = true
                    displayZoomControls = false
                    useWideViewPort = true
                    setNeedInitialFocus(false)
                    if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
                        WebSettingsCompat.setAlgorithmicDarkeningAllowed(settings, true)
                    }
                }

                
                onCreated(this)
            }
        }
    )
}

open class DoubeanWebViewClient @JvmOverloads constructor(private val cssFileNames: List<String> = emptyList()) :
    AccompanistWebViewClient() {

    @Volatile
    private var cachedCssJs: String? = null

    internal suspend fun preloadCss(context: Context) {
        if (cssFileNames.isEmpty() || cachedCssJs != null) return
        cachedCssJs = withContext(Dispatchers.IO) {
            buildCssInjectionJs(context)
        }
    }

    @MustBeInvokedByOverriders
    override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
        injectCSS(view)
        super.onPageStarted(view, url, favicon)
    }

    @MustBeInvokedByOverriders
    override fun onPageFinished(view: WebView, url: String?) {
        injectCSS(view)
        super.onPageFinished(view, url)
    }

    private fun injectCSS(view: WebView) {
        cachedCssJs?.let { js ->
            view.evaluateJavascript(js, null)
        }
    }

    
    private fun buildCssInjectionJs(context: Context): String {
        return buildString {
            append("javascript:(function() {")
            cssFileNames.forEachIndexed { index, cssFileName ->
                try {
                    val bytes = context.assets.open(cssFileName).use { it.readBytes() }
                    if (bytes.isNotEmpty()) {
                        val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
                        append("var style$index = document.createElement('style');")
                        append("style$index.type = 'text/css';")
                        append("style$index.innerHTML = window.atob('$encoded');")
                        append("document.head.appendChild(style$index);")
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            append("})()")
        }
    }
}