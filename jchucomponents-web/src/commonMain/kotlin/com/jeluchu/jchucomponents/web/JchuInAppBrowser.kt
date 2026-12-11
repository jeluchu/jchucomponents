package com.jeluchu.jchucomponents.web

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler

/** Hosts whose links are meant for their own app, so a web view would only get in the way. */
private val appHosts =
    setOf(
        "wa.me",
        "api.whatsapp.com",
        "chat.whatsapp.com",
        "t.me",
        "telegram.me",
        "discord.gg",
        "discord.com",
        "x.com",
        "twitter.com",
        "instagram.com",
        "facebook.com",
        "m.facebook.com",
        "play.google.com",
        "apps.apple.com",
    )

/** Default of [JchuInAppBrowser]: stores, messaging and social apps. */
fun jchuOpensInItsApp(url: String): Boolean = hostOf(url) in appHosts

/**
 * Opens the web links of [content] in [JchuWebScreen], over it, instead of leaving for the browser. It replaces
 * `LocalUriHandler`, so any `uri.openUri(...)` inside works as before; other schemes, such as `mailto:`, and the
 * links of [openExternally] still go to the system. Put it at the root of the app, inside its theme.
 *
 * @param openExternally Web links that should leave the app anyway.
 * @param browser The screen of an open page; call its second argument to close it.
 */
@Composable
fun JchuInAppBrowser(
    modifier: Modifier = Modifier,
    openExternally: (url: String) -> Boolean = ::jchuOpensInItsApp,
    browser: @Composable (url: String, onClose: () -> Unit) -> Unit = { url, close ->
        JchuWebScreen(url = url, onBack = close)
    },
    content: @Composable () -> Unit,
) {
    val system = LocalUriHandler.current
    val external by rememberUpdatedState(openExternally)
    var page by rememberSaveable { mutableStateOf<String?>(null) }
    val handler =
        remember(system) {
            object : UriHandler {
                override fun openUri(uri: String) {
                    if (isWebUrl(uri) && !external(uri)) page = uri else system.openUri(uri)
                }
            }
        }

    Box(modifier = modifier, propagateMinConstraints = true) {
        // The content stays composed underneath, so it is as it was when the page closes.
        CompositionLocalProvider(LocalUriHandler provides handler, content = content)
        page?.let { url -> key(url) { browser(url) { page = null } } }
    }
}
