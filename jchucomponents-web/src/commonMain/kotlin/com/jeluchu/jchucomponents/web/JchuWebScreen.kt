@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.jeluchu.jchucomponents.web

import androidx.compose.foundation.background
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jeluchu.jchucomponents.web.resources.Res
import com.jeluchu.jchucomponents.web.resources.jchu_web_back
import com.jeluchu.jchucomponents.web.resources.jchu_web_error
import com.jeluchu.jchucomponents.web.resources.jchu_web_open_browser
import com.jeluchu.jchucomponents.web.resources.jchu_web_reload
import com.jeluchu.jchucomponents.web.resources.jchu_web_retry
import com.jeluchu.jchucomponents.web.resources.jchu_web_share
import org.jetbrains.compose.resources.stringResource

/**
 * Full screen web page with a top bar: back, title and host, reload, share and open in browser, plus a
 * progress bar while loading. Back goes through the history of the page before calling [onBack].
 *
 * @param title Fixed title; the title of the page when `null`.
 * @param actions Extra buttons at the end of the top bar.
 * @param showTopBar Turn it off to draw only the page, with your own navigation.
 * @param showHost Shows the host under the title.
 * @param errorContent Replaces the error screen; call its argument to retry.
 * @param overlay Drawn over the page, such as a floating button or a banner.
 */
@Composable
fun JchuWebScreen(
    url: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    showReload: Boolean = true,
    showShare: Boolean = true,
    showOpenInBrowser: Boolean = true,
    state: JchuWebViewState = rememberJchuWebViewState(),
    icons: JchuWebIcons = JchuWebDefaults.icons(),
    showTopBar: Boolean = true,
    showHost: Boolean = true,
    errorContent: (@Composable (retry: () -> Unit) -> Unit)? = null,
    overlay: @Composable BoxScope.() -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
) {
    val links = rememberWebLinks()
    val current = state.url.ifBlank { url }
    val back = { if (state.canGoBack) state.goBack() else onBack() }
    WebBackHandler(enabled = true, onBack = back)

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            if (showTopBar) TopAppBar(
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                navigationIcon = {
                    IconButton(onClick = back) {
                        Icon(icons.back, contentDescription = stringResource(Res.string.jchu_web_back))
                    }
                },
                title = {
                    Column {
                        Text(
                            text = title ?: state.title ?: hostOf(current),
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (showHost) Text(
                            text = hostOf(current),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    if (showReload) {
                        IconButton(onClick = state::reload) {
                            Icon(
                                icons.reload,
                                contentDescription = stringResource(Res.string.jchu_web_reload),
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    if (showShare) {
                        IconButton(onClick = { links.share(current) }) {
                            Icon(
                                icons.share,
                                contentDescription = stringResource(Res.string.jchu_web_share),
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    if (showOpenInBrowser) {
                        IconButton(onClick = { links.openInBrowser(current) }) {
                            Icon(
                                icons.openInBrowser,
                                contentDescription = stringResource(Res.string.jchu_web_open_browser),
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    actions()
                },
            )
        },
    ) { padding ->
        // No bottom padding: the page runs under the navigation bar or home indicator, with nothing painted there.
        val direction = LocalLayoutDirection.current
        Box(
            modifier = Modifier.fillMaxSize().padding(
                start = padding.calculateStartPadding(direction),
                top = padding.calculateTopPadding(),
                end = padding.calculateEndPadding(direction),
            ),
        ) {
            JchuWebView(url = url, state = state, modifier = Modifier.fillMaxSize())
            if (state.isLoading) {
                LinearWavyProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth(),
                )
            }
            overlay()
            if (state.hasError && errorContent != null) {
                errorContent(state::reload)
            } else if (state.hasError) {
                Column(
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(icons.error, contentDescription = null, modifier = Modifier.size(56.dp))
                    Text(text = stringResource(Res.string.jchu_web_error), textAlign = TextAlign.Center)
                    Button(onClick = state::reload) { Text(stringResource(Res.string.jchu_web_retry)) }
                }
            }
        }
    }
}
