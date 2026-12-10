package com.jeluchu.jchucomponents.gallery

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
import androidx.compose.foundation.lazy.grid.itemsIndexed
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
 * @param title Top bar title, "Gallery" by default.
 * @param minCellSize The grid fits as many square cells of at least this size as it can.
 * @param icons Icons of the grid and the viewer.
 * @param viewerOptions Buttons, premium lock, share text and colors of the viewer.
 * @param topBarActions Extra buttons at the end of the grid's top bar.
 * @param cellShape Shape of the cells.
 * @param cellSpacing Space between and around the cells.
 * @param emptyContent Shown when there are no items.
 * @param cellOverlay Drawn over each cell, such as a premium or "new" badge.
 * @param viewerActions Extra buttons of the viewer for the item on screen, built with [JchuViewerActionButton].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JchuGalleryScreen(
    items: List<JchuGalleryItem>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    minCellSize: Dp = 110.dp,
    icons: JchuGalleryIcons = JchuGalleryDefaults.icons(),
    viewerOptions: JchuViewerOptions = JchuViewerOptions(),
    topBarActions: @Composable RowScope.() -> Unit = {},
    cellShape: Shape = RoundedCornerShape(16.dp),
    cellSpacing: Dp = 8.dp,
    emptyContent: @Composable () -> Unit = { Text(stringResource(Res.string.jchu_gallery_empty)) },
    cellOverlay: @Composable BoxScope.(JchuGalleryItem) -> Unit = {},
    viewerActions: @Composable (JchuGalleryItem) -> Unit = {},
) {
    val direction = LocalLayoutDirection.current
    var selected by rememberSaveable { mutableIntStateOf(NO_SELECTION) }
    // Outside the branch below so the grid keeps its scroll after closing the viewer.
    val gridState = rememberLazyGridState()

    if (selected in items.indices) {
        GalleryBackHandler { selected = NO_SELECTION }
        JchuMediaViewerScreen(
            items = items,
            initialIndex = selected,
            onBack = { selected = NO_SELECTION },
            modifier = modifier,
            icons = icons,
            options = viewerOptions,
            actions = viewerActions,
        )
        return
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                actions = topBarActions,
                title = { Text(title ?: stringResource(Res.string.jchu_gallery_title)) },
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
        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                emptyContent()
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
                itemsIndexed(items) { index, item ->
                    GalleryCell(item = item, playIcon = icons.play, shape = cellShape, onClick = { selected = index }) {
                        cellOverlay(item)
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
    onClick: () -> Unit,
    overlay: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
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
                modifier = Modifier.size(44.dp).background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(imageVector = playIcon, contentDescription = item.title, tint = Color.White)
            }
        }
        overlay()
    }
}

private const val NO_SELECTION = -1
