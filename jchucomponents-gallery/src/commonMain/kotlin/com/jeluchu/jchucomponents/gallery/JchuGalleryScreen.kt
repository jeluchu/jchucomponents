package com.jeluchu.jchucomponents.gallery

import androidx.compose.material3.LocalTextStyle
import com.jeluchu.jchucomponents.ui.composables.systembars.JchuSystemBarsStyle
import androidx.compose.ui.graphics.luminance
import com.jeluchu.jchucomponents.ui.composables.features.JchuFeature
import com.jeluchu.jchucomponents.ui.composables.features.JchuFeatureState
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.foundation.background
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.graphics.Shape
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.jeluchu.jchucomponents.gallery.resources.Res
import com.jeluchu.jchucomponents.gallery.resources.jchu_gallery_back
import com.jeluchu.jchucomponents.gallery.resources.jchu_gallery_empty
import com.jeluchu.jchucomponents.gallery.resources.jchu_gallery_title
import org.jetbrains.compose.resources.stringResource

/**
 * Grid of images and videos that opens each one in [JchuMediaViewerScreen].
 *
 * Colors and typography come from the app's `MaterialTheme`.
 *
 * @param items What to show; the screen does not load or paginate them.
 * @param onBack Called from the grid's back button.
 * @param onItemClick Called with the items the viewer can page through and the one pressed. When set, the screen does
 * not open the viewer itself: push a `JchuMediaViewerRoute` (see [jchuMediaViewerEntry] and `@NavigateToMediaViewer`) so it is a destination of the
 * app's `NavDisplay`. Without it the viewer opens inside this screen, outside the navigation.
 * @param title Top bar title, "Gallery" by default.
 * @param minCellSize The grid fits as many square cells of at least this size as it can.
 * @param icons Icons of the grid and the viewer.
 * @param viewerOptions Buttons, premium lock, share text and colors of the viewer.
 * @param topBarActions Extra buttons at the end of the grid's top bar.
 * @param cellShape Shape of the cells.
 * @param cellSpacing Space between and around the cells.
 * @param emptyContent Shown when there are no items.
 * @param cellOverlay Drawn over each cell, such as a "new" badge.
 * @param itemState Premium items are [JchuFeatureState.Locked]: the cell carries a padlock, pressing it calls
 * [onLockedItemClick] and the viewer skips it. Hidden items are not listed.
 * @param colors Colors of the grid; the viewer takes its own from [viewerOptions].
 * @param typography Fonts of the grid; the viewer takes its own from [viewerOptions].
 * @param viewerActions Extra buttons of the viewer for the item on screen, built with [JchuViewerActionButton].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JchuGalleryScreen(
    items: List<JchuGalleryItem>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onItemClick: ((items: List<JchuGalleryItem>, index: Int) -> Unit)? = null,
    title: String? = null,
    minCellSize: Dp = 110.dp,
    icons: JchuGalleryIcons = JchuGalleryDefaults.icons(),
    viewerOptions: JchuViewerOptions = JchuViewerOptions(),
    topBarActions: @Composable RowScope.() -> Unit = {},
    cellShape: Shape = RoundedCornerShape(16.dp),
    cellSpacing: Dp = 8.dp,
    emptyContent: (@Composable () -> Unit)? = null,
    cellOverlay: @Composable BoxScope.(JchuGalleryItem) -> Unit = {},
    itemState: (JchuGalleryItem) -> JchuFeatureState = { JchuFeatureState.Enabled },
    onLockedItemClick: (JchuGalleryItem) -> Unit = {},
    colors: JchuGalleryColors = JchuGalleryColors(),
    typography: JchuGalleryTypography = JchuGalleryTypography(),
    viewerActions: @Composable (JchuGalleryItem) -> Unit = {},
) {
    val direction = LocalLayoutDirection.current
    var selected by rememberSaveable { mutableIntStateOf(NO_SELECTION) }
    // Outside the branch below so the grid keeps its scroll after closing the viewer.
    val gridState = rememberLazyGridState()

    val listed = items.filter { itemState(it) != JchuFeatureState.Hidden }
    // The viewer only pages through what can be opened.
    val openable = listed.filter { itemState(it) == JchuFeatureState.Enabled }

    if (onItemClick == null && selected in openable.indices) {
        GalleryBackHandler { selected = NO_SELECTION }
        JchuMediaViewerScreen(
            items = openable,
            initialIndex = selected,
            onBack = { selected = NO_SELECTION },
            modifier = modifier,
            icons = icons,
            options = viewerOptions,
            actions = viewerActions,
        )
        return
    }

    JchuSystemBarsStyle(darkBackground = colors.topBarContainer.takeOrElse { colors.container }.takeOrElse { MaterialTheme.colorScheme.background }.luminance() < 0.5f)

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = colors.container.takeOrElse { MaterialTheme.colorScheme.background },
        contentColor = colors.content.takeOrElse { MaterialTheme.colorScheme.onBackground },
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                actions = topBarActions,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.topBarContainer.takeOrElse { colors.container },
                    navigationIconContentColor = colors.content,
                    titleContentColor = colors.content,
                    actionIconContentColor = colors.content,
                ),
                title = {
                    Text(
                        text = title ?: stringResource(Res.string.jchu_gallery_title),
                        style = LocalTextStyle.current.merge(typography.title),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = icons.back,
                            contentDescription = stringResource(Res.string.jchu_gallery_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        if (listed.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                emptyContent?.invoke() ?: Text(
                    text = stringResource(Res.string.jchu_gallery_empty),
                    style = LocalTextStyle.current.merge(typography.empty),
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minCellSize),
                state = gridState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = padding.calculateStartPadding(direction) + cellSpacing,
                    end = padding.calculateEndPadding(direction) + cellSpacing,
                    top = padding.calculateTopPadding() + cellSpacing,
                    bottom = padding.calculateBottomPadding() + cellSpacing,
                ),
                horizontalArrangement = Arrangement.spacedBy(cellSpacing),
                verticalArrangement = Arrangement.spacedBy(cellSpacing),
            ) {
                items(listed) { item ->
                    JchuFeature(
                        state = itemState(item),
                        lockIcon = icons.lock,
                        label = item.title.orEmpty(),
                        onLockedClick = { onLockedItemClick(item) },
                        lockContainerColor = colors.lockContainer,
                        lockContentColor = colors.lockContent,
                    ) {
                        GalleryCell(
                            item = item,
                            playIcon = icons.play,
                            shape = cellShape,
                            colors = colors,
                            onClick = {
                                val index = openable.indexOf(item)
                                if (onItemClick != null) onItemClick(openable, index) else selected = index
                            },
                        ) {
                            cellOverlay(item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GalleryCell(
    item: JchuGalleryItem,
    playIcon: ImageVector,
    shape: Shape,
    colors: JchuGalleryColors,
    onClick: () -> Unit,
    overlay: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(colors.cellContainer.takeOrElse { MaterialTheme.colorScheme.surfaceVariant })
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        val preview = item.thumbnailUrl ?: item.url.takeIf { item.type == JchuGalleryItemType.Image }
        if (preview != null) {
            AsyncImage(
                model = preview,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (item.type == JchuGalleryItemType.Video) {
            Box(
                modifier = Modifier.size(44.dp).background(
                    colors.playContainer.takeOrElse { Color.Black.copy(alpha = 0.45f) },
                    RoundedCornerShape(16.dp),
                ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(imageVector = playIcon, contentDescription = item.title, tint = colors.playContent.takeOrElse { Color.White })
            }
        }
        overlay()
    }
}

private const val NO_SELECTION = -1
