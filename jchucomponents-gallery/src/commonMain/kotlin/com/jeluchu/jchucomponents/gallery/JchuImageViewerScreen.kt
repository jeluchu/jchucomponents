package com.jeluchu.jchucomponents.gallery

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

/**
 * Full screen viewer of a single image: pinch or double tap to zoom, tap to hide the bars, save and share.
 * It is [JchuMediaViewerScreen] with one item.
 *
 * @param url An http(s) URL or a local file path.
 * @param actions Extra buttons next to save and share, built with [JchuViewerActionButton].
 */
@Composable
fun JchuImageViewerScreen(
    url: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    options: JchuViewerOptions = JchuViewerOptions(),
    icons: JchuGalleryIcons = JchuGalleryDefaults.icons(),
    topBarActions: @Composable RowScope.() -> Unit = {},
    loading: @Composable () -> Unit = { JchuViewerLoading(options.colors.content) },
    actions: @Composable () -> Unit = {},
) {
    val items = remember(url, title) { listOf(JchuGalleryItem(url = url, title = title)) }
    JchuMediaViewerScreen(
        items = items,
        onBack = onBack,
        modifier = modifier,
        options = options,
        icons = icons,
        topBarActions = { topBarActions() },
        loading = loading,
        actions = { actions() },
    )
}
