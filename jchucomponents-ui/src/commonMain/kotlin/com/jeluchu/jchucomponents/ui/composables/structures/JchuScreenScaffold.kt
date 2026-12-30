package com.jeluchu.jchucomponents.ui.composables.structures

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jeluchu.jchucomponents.ui.extensions.withHorizontalPadding

/**
 * How a [JchuScreenScaffold] uses the space. With the defaults it lays out exactly as a Material [Scaffold].
 *
 * @param contentWindowInsets Insets the content keeps clear of; null uses the ones of Material.
 * @param contentHorizontalPadding Added to the sides of the padding that the content receives.
 * @param keepSidesClear Keeps the whole screen, bars included, clear of the notch and the bars at its sides.
 * @param maxWidth Widest the whole screen gets before it is centered. It needs [keepSidesClear].
 * @param avoidKeyboard Shrinks the screen above the keyboard, so the focused field stays reachable.
 * @param hideBottomBarWithKeyboard Hides the bottom bar while typing, when it would cover the focused field.
 */
@Immutable
data class JchuScaffoldLayout(
    val contentWindowInsets: WindowInsets? = null,
    val contentHorizontalPadding: Dp = 0.dp,
    val keepSidesClear: Boolean = false,
    val maxWidth: Dp = Dp.Unspecified,
    val avoidKeyboard: Boolean = false,
    val hideBottomBarWithKeyboard: Boolean = false
)

/**
 * The frame of a screen for apps to build their own on: it has no bar, color or text of its own, and [layout] covers
 * what changes from one app to another.
 *
 * ```
 * @Composable
 * fun AppScaffold(title: String, onBack: () -> Unit, content: @Composable (PaddingValues) -> Unit) =
 *     JchuScreenScaffold(
 *         topBar = { AppBar(title, onBack) },
 *         containerColor = AppTheme.colors.background,
 *         layout = JchuScaffoldLayout(avoidKeyboard = true),
 *         content = content
 *     )
 * ```
 *
 * @param content Receives the space taken by the bars and the insets, for the `contentPadding` of a list.
 */
@Composable
fun JchuScreenScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    containerColor: Color = MaterialTheme.colorScheme.background,
    contentColor: Color = contentColorFor(containerColor),
    layout: JchuScaffoldLayout = JchuScaffoldLayout(),
    content: @Composable (PaddingValues) -> Unit
) {
    val direction = LocalLayoutDirection.current
    val scaffold = @Composable {
        Scaffold(
            modifier = if (layout.avoidKeyboard) modifier.imePadding() else modifier,
            topBar = topBar,
            bottomBar = { if (!layout.hideBottomBarWithKeyboard || !isKeyboardVisible()) bottomBar() },
            snackbarHost = snackbarHost,
            floatingActionButton = floatingActionButton,
            floatingActionButtonPosition = floatingActionButtonPosition,
            containerColor = containerColor,
            contentColor = contentColor,
            contentWindowInsets = layout.contentWindowInsets ?: ScaffoldDefaults.contentWindowInsets
        ) { padding -> content(padding.withHorizontalPadding(layout.contentHorizontalPadding, direction)) }
    }
    if (layout.keepSidesClear) SidesClear(containerColor, layout.maxWidth, scaffold) else scaffold()
}

@Composable
private fun isKeyboardVisible(): Boolean = WindowInsets.ime.getBottom(LocalDensity.current) > 0

@Composable
private fun SidesClear(color: Color, maxWidth: Dp, content: @Composable () -> Unit) =
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(color)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(Modifier.widthIn(max = maxWidth).fillMaxSize()) { content() }
    }

/**
 * A [JchuScreenScaffold] for a screen that loads one thing, which draws [onLoading], [onFailure] or [content].
 * The three receive the padding of the scaffold, to lay themselves out under the bars.
 *
 * @param errorFirst Shows [error] even when there is [data], such as an old copy that could not be refreshed.
 * @param overlay Drawn over the content in every state, such as floating buttons over a cover.
 */
@Composable
fun <T> JchuDetailsScaffold(
    data: T?,
    isLoading: Boolean,
    error: String?,
    onLoading: @Composable (PaddingValues) -> Unit,
    onFailure: @Composable (message: String?, PaddingValues) -> Unit,
    modifier: Modifier = Modifier,
    errorFirst: Boolean = false,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    containerColor: Color = MaterialTheme.colorScheme.background,
    contentColor: Color = contentColorFor(containerColor),
    layout: JchuScaffoldLayout = JchuScaffoldLayout(),
    overlay: @Composable BoxScope.(PaddingValues) -> Unit = {},
    content: @Composable (T, PaddingValues) -> Unit
) = JchuScreenScaffold(
    modifier = modifier,
    topBar = topBar,
    bottomBar = bottomBar,
    snackbarHost = snackbarHost,
    floatingActionButton = floatingActionButton,
    floatingActionButtonPosition = floatingActionButtonPosition,
    containerColor = containerColor,
    contentColor = contentColor,
    layout = layout
) { padding ->
    Box(Modifier.fillMaxSize()) {
        JchuRemoteScreenContent(
            data = data.takeUnless { errorFirst && error != null },
            isLoading = isLoading,
            error = error,
            onLoading = { onLoading(padding) },
            onSuccess = { content(it, padding) },
            onFailure = { onFailure(it, padding) }
        )
        overlay(padding)
    }
}
