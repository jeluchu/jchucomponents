@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.jeluchu.jchucomponents.web

import androidx.compose.material3.LocalTextStyle
import com.jeluchu.jchucomponents.ui.composables.systembars.JchuSystemBarsStyle
import androidx.compose.ui.graphics.luminance
import com.jeluchu.jchucomponents.ui.composables.features.JchuFeature
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.material3.TopAppBarDefaults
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
 * @param features Which buttons show, and which are premium.
 * @param onLockedClick A premium function was pressed; navigate to the app's subscription screen from here.
 * @param colors Colors of the screen and its top bar.
 * @param typography Fonts of the texts.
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
    features: JchuWebFeatures = JchuWebFeatures(),
    onLockedClick: (JchuWebFeature) -> Unit = {},
    colors: JchuWebColors = JchuWebColors(),
    typography: JchuWebTypography = JchuWebTypography(),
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
    WebBackHandler(hasHistory = state.canGoBack, onBack = back)

    JchuSystemBarsStyle(darkBackground = colors.topBarContainer.takeOrElse { colors.container }.takeOrElse { MaterialTheme.colorScheme.background }.luminance() < 0.5f)

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = colors.container.takeOrElse { MaterialTheme.colorScheme.background },
        contentColor = colors.content.takeOrElse { MaterialTheme.colorScheme.onBackground },
        topBar = {
            if (showTopBar) TopAppBar(
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.topBarContainer.takeOrElse { colors.container },
                    navigationIconContentColor = colors.content,
                    titleContentColor = colors.content,
                    actionIconContentColor = colors.content,
                ),
                navigationIcon = {
                    IconButton(onClick = back) {
                        Icon(icons.back, contentDescription = stringResource(Res.string.jchu_web_back))
                    }
                },
                title = {
                    Column {
                        val host = hostOf(current)
                        val heading = (title ?: state.title)?.takeIf { it.isNotBlank() } ?: host
                        Text(
                            text = heading,
                            style = MaterialTheme.typography.titleMedium.merge(typography.title),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        // While the page has no title the host is already the heading.
                        if (showHost && heading != host) Text(
                            text = host,
                            style = MaterialTheme.typography.labelMedium.merge(typography.host),
                            color = colors.secondaryContent.takeOrElse { MaterialTheme.colorScheme.onSurfaceVariant },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    val reloadLabel = stringResource(Res.string.jchu_web_reload)
                    JchuFeature(
                        state = features.reload,
                        lockIcon = icons.lock,
                        label = reloadLabel,
                        onLockedClick = { onLockedClick(JchuWebFeature.Reload) },
                        lockContainerColor = colors.lockContainer,
                        lockContentColor = colors.lockContent,
                    ) {
                        IconButton(onClick = state::reload) {
                            Icon(icons.reload, contentDescription = reloadLabel, modifier = Modifier.size(22.dp))
                        }
                    }
                    val shareLabel = stringResource(Res.string.jchu_web_share)
                    JchuFeature(
                        state = features.share,
                        lockIcon = icons.lock,
                        label = shareLabel,
                        onLockedClick = { onLockedClick(JchuWebFeature.Share) },
                        lockContainerColor = colors.lockContainer,
                        lockContentColor = colors.lockContent,
                    ) {
                        IconButton(onClick = { links.share(current) }) {
                            Icon(icons.share, contentDescription = shareLabel, modifier = Modifier.size(22.dp))
                        }
                    }
                    val openInBrowserLabel = stringResource(Res.string.jchu_web_open_browser)
                    JchuFeature(
                        state = features.openInBrowser,
                        lockIcon = icons.lock,
                        label = openInBrowserLabel,
                        onLockedClick = { onLockedClick(JchuWebFeature.OpenInBrowser) },
                        lockContainerColor = colors.lockContainer,
                        lockContentColor = colors.lockContent,
                    ) {
                        IconButton(onClick = { links.openInBrowser(current) }) {
                            Icon(icons.openInBrowser, contentDescription = openInBrowserLabel, modifier = Modifier.size(22.dp))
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
                val progressColor = colors.progress.takeOrElse { MaterialTheme.colorScheme.primary }
                LinearWavyProgressIndicator(
                    progress = { state.progress },
                    color = progressColor,
                    trackColor = progressColor.copy(alpha = 0.2f),
                    stopSize = 0.dp,
                    modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth(),
                )
            }
            overlay()
            if (state.hasError && errorContent != null) {
                errorContent(state::reload)
            } else if (state.hasError) {
                Column(
                    modifier = Modifier.fillMaxSize().background(colors.container.takeOrElse { MaterialTheme.colorScheme.background }).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(icons.error, contentDescription = null, modifier = Modifier.size(56.dp))
                    Text(
                        text = stringResource(Res.string.jchu_web_error),
                        style = LocalTextStyle.current.merge(typography.errorMessage),
                        textAlign = TextAlign.Center,
                    )
                    Button(onClick = state::reload) {
                        Text(stringResource(Res.string.jchu_web_retry), style = LocalTextStyle.current.merge(typography.retry))
                    }
                }
            }
        }
    }
}
