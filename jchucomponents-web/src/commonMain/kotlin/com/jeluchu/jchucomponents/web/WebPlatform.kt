package com.jeluchu.jchucomponents.web

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * A web page. Only `http` and `https` addresses are loaded; `tel`, `mailto`, `sms`, `geo` and `market`
 * links open in the system and other schemes are ignored.
 *
 * @param url Page to load. Changing it loads the new one.
 * @param state Follows the page and gives access to back and reload.
 */
@Composable
expect fun JchuWebView(
    url: String,
    modifier: Modifier = Modifier,
    state: JchuWebViewState = rememberJchuWebViewState(),
)

internal interface WebLinks {
    fun share(url: String)

    fun openInBrowser(url: String)
}

@Composable
internal expect fun rememberWebLinks(): WebLinks

/**
 * System back on the web screen. On iOS it only takes the gesture while the page [hasHistory]; otherwise the host keeps
 * it, with its own animation to leave the screen.
 */
@Composable
internal expect fun WebBackHandler(hasHistory: Boolean, onBack: () -> Unit)
