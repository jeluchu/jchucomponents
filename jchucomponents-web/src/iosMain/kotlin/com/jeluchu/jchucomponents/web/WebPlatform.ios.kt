package com.jeluchu.jchucomponents.web

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.coroutines.delay
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSError
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequest
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.UIKit.popoverPresentationController
import platform.WebKit.WKFrameInfo
import platform.WebKit.WKNavigation
import platform.WebKit.WKNavigationAction
import platform.WebKit.WKNavigationActionPolicy
import platform.WebKit.WKNavigationDelegateProtocol
import platform.WebKit.WKNavigationTypeLinkActivated
import platform.WebKit.WKUIDelegateProtocol
import platform.WebKit.WKWebView
import platform.WebKit.WKWebViewConfiguration
import platform.WebKit.WKWindowFeatures
import platform.darwin.NSObject

@Composable
actual fun JchuWebView(url: String, modifier: Modifier, state: JchuWebViewState) {
    // WKWebView keeps its delegates weakly.
    val delegate = remember(state) { JchuWebDelegate(state) }
    val webView = remember(state) {
        WKWebView(frame = CGRectMake(0.0, 0.0, 0.0, 0.0), configuration = WKWebViewConfiguration()).apply {
            navigationDelegate = delegate
            UIDelegate = delegate
            allowsBackForwardNavigationGestures = true
        }
    }

    LaunchedEffect(webView, url) {
        if (isWebUrl(url)) {
            NSURL.URLWithString(url)?.let { webView.loadRequest(NSURLRequest.requestWithURL(it)) }
        }
    }

    // Progress, title and history are only observable through KVO, so they are read periodically.
    LaunchedEffect(webView) {
        state.controller = object : WebController {
            override fun goBack() {
                webView.goBack()
            }

            override fun reload() {
                // A page that never loaded has nothing to reload.
                if (webView.URL == null) {
                    NSURL.URLWithString(url)?.let { webView.loadRequest(NSURLRequest.requestWithURL(it)) }
                } else {
                    webView.reload()
                }
            }
        }
        while (true) {
            state.progress = webView.estimatedProgress.toFloat()
            state.isLoading = webView.loading
            state.canGoBack = webView.canGoBack
            state.title = webView.title?.takeIf(String::isNotBlank)
            webView.URL?.absoluteString?.let { state.url = it }
            delay(POLL_MILLIS)
        }
    }

    UIKitView(modifier = modifier, factory = { webView })
}

private class JchuWebDelegate(private val state: JchuWebViewState) :
    NSObject(),
    WKNavigationDelegateProtocol,
    WKUIDelegateProtocol {
    override fun webView(
        webView: WKWebView,
        decidePolicyForNavigationAction: WKNavigationAction,
        decisionHandler: (WKNavigationActionPolicy) -> Unit,
    ) {
        val target = decidePolicyForNavigationAction.request.URL
        val address = target?.absoluteString.orEmpty()
        if (isWebUrl(address) || schemeOf(address) == "about") {
            decisionHandler(WKNavigationActionPolicy.WKNavigationActionPolicyAllow)
        } else {
            decisionHandler(WKNavigationActionPolicy.WKNavigationActionPolicyCancel)
            // Only links the user taps may leave the app.
            if (target != null && isExternalUrl(address) &&
                decidePolicyForNavigationAction.navigationType == WKNavigationTypeLinkActivated
            ) {
                openUrl(target)
            }
        }
    }

    // Links that ask for a new window load in the same view.
    override fun webView(
        webView: WKWebView,
        createWebViewWithConfiguration: WKWebViewConfiguration,
        forNavigationAction: WKNavigationAction,
        windowFeatures: WKWindowFeatures,
    ): WKWebView? {
        val frame: WKFrameInfo? = forNavigationAction.targetFrame
        if (frame == null) webView.loadRequest(forNavigationAction.request)
        return null
    }

    @ObjCSignatureOverride
    override fun webView(webView: WKWebView, didStartProvisionalNavigation: WKNavigation?) {
        state.hasError = false
    }

    @ObjCSignatureOverride
    override fun webView(webView: WKWebView, didFailProvisionalNavigation: WKNavigation?, withError: NSError) {
        fail(withError)
    }

    @ObjCSignatureOverride
    override fun webView(webView: WKWebView, didFailNavigation: WKNavigation?, withError: NSError) {
        fail(withError)
    }

    private fun fail(error: NSError) {
        // A cancelled load, or one stopped by the policy above, is not a failure of the page.
        if (error.code != CANCELLED && error.code != INTERRUPTED_BY_POLICY) state.hasError = true
    }
}

private fun openUrl(url: NSURL) {
    UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any>(), completionHandler = null)
}

@Composable
internal actual fun rememberWebLinks(): WebLinks = remember { IosWebLinks() }

private class IosWebLinks : WebLinks {
    override fun share(url: String) {
        val address = NSURL.URLWithString(url) ?: return
        var presenter = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return
        while (true) presenter = presenter.presentedViewController ?: break
        val controller = UIActivityViewController(activityItems = listOf(address), applicationActivities = null)
        val popover = (controller as UIViewController).popoverPresentationController
        popover?.sourceView = presenter.view
        popover?.sourceRect = CGRectMake(0.0, 0.0, 1.0, 1.0)
        presenter.presentViewController(controller, animated = true, completion = null)
    }

    override fun openInBrowser(url: String) {
        if (isWebUrl(url)) NSURL.URLWithString(url)?.let(::openUrl)
    }
}

@Composable
internal actual fun WebBackHandler(hasHistory: Boolean, onBack: () -> Unit) =
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = hasHistory,
        onBackCompleted = onBack,
    )

private const val POLL_MILLIS = 150L
private const val CANCELLED = -999L
private const val INTERRUPTED_BY_POLICY = 102L
