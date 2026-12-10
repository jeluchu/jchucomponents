@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.jeluchu.jchucomponents.gallery

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.RowScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.jeluchu.jchucomponents.gallery.resources.Res
import com.jeluchu.jchucomponents.gallery.resources.jchu_gallery_back
import com.jeluchu.jchucomponents.gallery.resources.jchu_gallery_downloading
import com.jeluchu.jchucomponents.gallery.resources.jchu_gallery_load_error
import com.jeluchu.jchucomponents.gallery.resources.jchu_gallery_save
import com.jeluchu.jchucomponents.gallery.resources.jchu_gallery_save_error
import com.jeluchu.jchucomponents.gallery.resources.jchu_gallery_saved
import com.jeluchu.jchucomponents.gallery.resources.jchu_gallery_share
import com.jeluchu.jchucomponents.gallery.resources.jchu_gallery_share_error
import com.jeluchu.jchucomponents.media.JchuVideoPlayer
import com.jeluchu.jchucomponents.media.rememberJchuMediaPlayer
import com.jeluchu.jchucomponents.ui.composables.images.jchuZoomable
import com.jeluchu.jchucomponents.ui.composables.images.rememberJchuZoomState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Full screen viewer: swipe between [items], pinch or double tap to zoom images and play videos.
 * The title sits over a gradient and the actions float at the bottom; a tap on an image hides both.
 *
 * Saving needs `NSPhotoLibraryAddUsageDescription` in the app's Info.plist on iOS and Android 10 or
 * later; the button is hidden otherwise.
 *
 * @param initialIndex Item shown first.
 * @param options Which buttons show, premium lock, share text, zoom and colors.
 * @param icons Icons of the viewer.
 * @param topBarActions Extra buttons at the end of the top bar.
 * @param loading Shown while an image loads.
 * @param actions Extra buttons for the item on screen, built with [JchuViewerActionButton] and placed
 * after save and share.
 */
@Composable
fun JchuMediaViewerScreen(
    items: List<JchuGalleryItem>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialIndex: Int = 0,
    options: JchuViewerOptions = JchuViewerOptions(),
    icons: JchuGalleryIcons = JchuGalleryDefaults.icons(),
    topBarActions: @Composable RowScope.(JchuGalleryItem) -> Unit = {},
    loading: @Composable () -> Unit = { JchuViewerLoading(options.colors.content) },
    actions: @Composable (JchuGalleryItem) -> Unit = {},
) {
    val pagerState = rememberPagerState(initialPage = initialIndex.coerceIn(0, maxOf(items.lastIndex, 0))) { items.size }
    var showBars by rememberSaveable { mutableStateOf(true) }
    var isBusy by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<StringResource?>(null) }
    val exporter = rememberGalleryExporter()
    val scope = rememberCoroutineScope()
    val colors = options.colors
    val current = items.getOrNull(pagerState.currentPage)

    LaunchedEffect(notice) {
        if (notice != null) {
            delay(NOTICE_MILLIS)
            notice = null
        }
    }

    fun export(failure: StringResource, success: StringResource? = null, action: suspend () -> Unit) {
        if (isBusy) return
        isBusy = true
        notice = null
        scope.launch {
            notice = try {
                action()
                success
            } catch (cause: CancellationException) {
                throw cause
            } catch (cause: Exception) {
                failure
            } finally {
                isBusy = false
            }
        }
    }

    Box(modifier = modifier.fillMaxSize().background(colors.background)) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            val item = items[page]
            if (item.type == JchuGalleryItemType.Video) {
                VideoPage(item = item, isActive = page == pagerState.settledPage)
            } else {
                ImagePage(
                    item = item,
                    errorIcon = icons.error,
                    maxScale = options.maxScale,
                    contentColor = colors.content,
                    loading = loading,
                    isActive = page == pagerState.settledPage,
                    onTap = { showBars = !showBars },
                )
            }
        }

        // Videos keep the bars: their taps belong to the native controls.
        val barsVisible = showBars || current?.type == JchuGalleryItemType.Video

        AnimatedVisibility(
            visible = barsVisible,
            modifier = Modifier.align(Alignment.TopStart),
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent)))
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = icons.back,
                        contentDescription = stringResource(Res.string.jchu_gallery_back),
                        tint = colors.content,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    current?.title?.takeIf { options.showTitle }?.let {
                        Text(
                            text = it,
                            color = colors.content,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    if (items.size > 1 && options.showCounter) {
                        Text(
                            text = "${pagerState.currentPage + 1} / ${items.size}",
                            color = colors.content.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
                current?.let { topBarActions(it) }
            }
        }

        if (current != null) {
            AnimatedVisibility(
                visible = barsVisible,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        // Keeps the buttons readable over a bright image.
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))))
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                ) {
                    if (options.showSave && exporter.canSave) {
                        ViewerButton(
                            icon = icons.save,
                            label = stringResource(Res.string.jchu_gallery_save),
                            enabled = !isBusy,
                            options = options,
                            lockIcon = icons.lock,
                            onLocked = { options.onLockedClick(current) },
                            onClick = {
                                export(
                                    failure = Res.string.jchu_gallery_save_error,
                                    success = Res.string.jchu_gallery_saved,
                                ) { exporter.save(current) }
                            },
                        )
                    }
                    if (options.showShare) {
                        ViewerButton(
                            icon = icons.share,
                            label = stringResource(Res.string.jchu_gallery_share),
                            enabled = !isBusy,
                            options = options,
                            lockIcon = icons.lock,
                            onLocked = { options.onLockedClick(current) },
                            onClick = {
                                export(Res.string.jchu_gallery_share_error) {
                                    exporter.share(current, options.shareText(current))
                                }
                            },
                        )
                    }
                    CompositionLocalProvider(LocalViewerColors provides colors) { actions(current) }
                }
            }
        }

        NoticePill(
            isBusy = isBusy,
            notice = if (isBusy) Res.string.jchu_gallery_downloading else notice,
            colors = colors,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                .padding(top = 64.dp),
        )
    }
}

/** Loader of the viewer: the Material 3 Expressive morphing shapes. */
@Composable
fun JchuViewerLoading(color: Color = Color.White, modifier: Modifier = Modifier) {
    LoadingIndicator(modifier = modifier.size(64.dp), color = color)
}

/** A built in button, with a padlock while the function is locked. */
@Composable
private fun ViewerButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    options: JchuViewerOptions,
    lockIcon: ImageVector,
    onLocked: () -> Unit,
    onClick: () -> Unit,
) {
    val colors = options.colors
    CompositionLocalProvider(LocalViewerColors provides colors) {
        Box {
            JchuViewerActionButton(
                icon = icon,
                label = label,
                enabled = enabled,
                onClick = if (options.locked) onLocked else onClick,
            )
            if (options.locked) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp)
                        .size(20.dp)
                        .background(colors.lockContainer.takeOrElse { MaterialTheme.colorScheme.primaryContainer }, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = lockIcon,
                        contentDescription = null,
                        tint = colors.lockContent.takeOrElse { MaterialTheme.colorScheme.onPrimaryContainer },
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }
    }
}

private val LocalViewerColors = staticCompositionLocalOf { JchuViewerColors() }

/** Square translucent button of the bar at the bottom of [JchuMediaViewerScreen]. */
@Composable
fun JchuViewerActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = LocalViewerColors.current
    Box(
        modifier = modifier
            .size(52.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.actionContainer)
            .clickable(enabled = enabled, role = Role.Button, onClickLabel = label, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = colors.content.copy(alpha = if (enabled) 1f else 0.4f))
    }
}

@Composable
private fun NoticePill(isBusy: Boolean, notice: StringResource?, colors: JchuViewerColors, modifier: Modifier) {
    // Keeps the last message while the pill animates out.
    var last by remember { mutableStateOf<StringResource?>(null) }
    if (notice != null) last = notice

    AnimatedVisibility(
        visible = notice != null,
        modifier = modifier,
        enter = fadeIn() + slideInVertically { -it / 2 },
        exit = fadeOut() + slideOutVertically { -it / 2 },
    ) {
        val container = colors.noticeContainer.takeOrElse { MaterialTheme.colorScheme.primaryContainer }
        val content = colors.noticeContent.takeOrElse { MaterialTheme.colorScheme.onPrimaryContainer }
        Surface(shape = CircleShape, color = container, contentColor = content, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isBusy) LoadingIndicator(modifier = Modifier.size(20.dp), color = content)
                last?.let {
                    Text(
                        text = stringResource(it),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ImagePage(
    item: JchuGalleryItem,
    errorIcon: ImageVector,
    maxScale: Float,
    contentColor: Color,
    loading: @Composable () -> Unit,
    isActive: Boolean,
    onTap: () -> Unit,
) {
    val zoomState = rememberJchuZoomState(maxScale = maxScale)
    var isLoading by remember(item.url) { mutableStateOf(true) }
    var failed by remember(item.url) { mutableStateOf(false) }

    // A page left behind starts unzoomed the next time.
    LaunchedEffect(isActive) { if (!isActive) zoomState.reset() }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AsyncImage(
            model = item.url,
            contentDescription = item.title,
            contentScale = ContentScale.Fit,
            onSuccess = {
                isLoading = false
                zoomState.setContentSize(Size(it.result.image.width.toFloat(), it.result.image.height.toFloat()))
            },
            onError = {
                isLoading = false
                failed = true
            },
            modifier = Modifier.fillMaxSize().jchuZoomable(zoomState, enableOneFingerZoom = false, onTap = { onTap() }),
        )
        if (isLoading) loading()
        if (failed) {
            Icon(
                imageVector = errorIcon,
                contentDescription = stringResource(Res.string.jchu_gallery_load_error),
                tint = contentColor.copy(alpha = 0.78f),
                modifier = Modifier.size(56.dp),
            )
        }
    }
}

@Composable
private fun VideoPage(item: JchuGalleryItem, isActive: Boolean) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        // Only the page on screen owns a player, so neighbours neither sound nor buffer.
        if (isActive) {
            val player = rememberJchuMediaPlayer(url = item.url, autoPlay = true, loop = true)
            // Leaves the action bar below the native controls.
            JchuVideoPlayer(
                player = player,
                modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(bottom = 92.dp),
            )
        } else {
            item.thumbnailUrl?.let {
                AsyncImage(model = it, contentDescription = item.title, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
            }
        }
    }
}

private const val NOTICE_MILLIS = 2500L
