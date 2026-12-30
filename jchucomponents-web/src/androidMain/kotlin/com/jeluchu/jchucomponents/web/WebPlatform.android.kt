package com.jeluchu.jchucomponents.web

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri

@SuppressLint("SetJavaScriptEnabled")
@Composable
actual fun JchuWebView(url: String, modifier: Modifier, state: JchuWebViewState) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.useWideViewPort = true
                settings.loadWithOverviewMode = true
                settings.builtInZoomControls = true
                settings.displayZoomControls = false
                // Web content has no business reading the app's files.
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                webViewClient = JchuWebViewClient(state)
                webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(view: WebView, newProgress: Int) {
                        state.progress = newProgress / 100f
                        if (newProgress >= 100) state.isLoading = false
                    }

                    override fun onReceivedTitle(view: WebView, title: String?) {
                        state.title = title?.takeIf(String::isNotBlank)
                    }
                }
                state.controller = object : WebController {
                    override fun goBack() = this@apply.goBack()

                    override fun reload() = this@apply.reload()
                }
            }
        },
        update = { webView ->
            // The tag keeps the requested address, so redirects do not trigger a second load.
            if (webView.tag != url && isWebUrl(url)) {
                webView.tag = url
                webView.loadUrl(url)
            }
        },
        onRelease = { webView ->
            state.controller = null
            webView.destroy()
        },
    )
}

private class JchuWebViewClient(private val state: JchuWebViewState) : WebViewClient() {
    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
        val target = request.url.toString()
        if (isWebUrl(target)) return false
        // Only links the user taps may leave the app.
        if (isExternalUrl(target) && request.hasGesture()) {
            view.context.startSafely(Intent(Intent.ACTION_VIEW, request.url))
        }
        return true
    }

    override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
        state.isLoading = true
        state.hasError = false
        state.title = null
        url?.let { state.url = it }
    }

    override fun onPageFinished(view: WebView, url: String?) {
        state.isLoading = false
    }

    override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
        url?.let { state.url = it }
        state.canGoBack = view.canGoBack()
    }

    override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
        if (request.isForMainFrame) {
            state.isLoading = false
            state.hasError = true
        }
    }
}

private fun Context.startSafely(intent: Intent) {
    if (this !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // No app can open it.
    }
}

@Composable
internal actual fun rememberWebLinks(): WebLinks {
    val context = LocalContext.current
    return remember(context) {
        object : WebLinks {
            override fun share(url: String) {
                val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, url)
                context.startSafely(Intent.createChooser(send, null))
            }

            override fun openInBrowser(url: String) {
                if (isWebUrl(url)) context.startSafely(Intent(Intent.ACTION_VIEW, url.toUri()))
            }
        }
    }
}

@Composable
internal actual fun WebBackHandler(hasHistory: Boolean, onBack: () -> Unit) = BackHandler(onBack = onBack)
