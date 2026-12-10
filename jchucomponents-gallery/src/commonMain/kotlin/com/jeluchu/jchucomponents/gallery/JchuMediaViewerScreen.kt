package com.jeluchu.jchucomponents.gallery

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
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
 * @param showShare Shows the share button, which sends the file itself.
 * @param showSave Shows the button that saves the file to the device's photo library.
 * @param icons Icons of the viewer.
 * @param actions Extra buttons for the item on screen, built with [JchuViewerActionButton] and placed
 * after save and share. An app that gates saving or sharing can hide the default buttons and add its own.
 */
@Composable
fun JchuMediaViewerScreen(
    items: List<JchuGalleryItem>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialIndex: Int = 0,
    showShare: Boolean = true,
    showSave: Boolean = true,
    icons: JchuGalleryIcons = JchuGalleryDefaults.icons(),
    actions: @Composable (JchuGalleryItem) -> Unit = {},
) {
    val pagerState = rememberPagerState(initialPage = initialIndex.coerceIn(0, maxOf(items.lastIndex, 0))) { items.size }
    var showBars by rememberSaveable { mutableStateOf(true) }
    var isBusy by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<StringResource?>(null) }
    val exporter = rememberGalleryExporter()
    val scope = rememberCoroutineScope()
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

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            val item = items[page]
            if (item.type == JchuGalleryItemType.Video) {
                VideoPage(item = item, isActive = page == pagerState.settledPage)
            } else {
                ImagePage(
                    item = item,
                    errorIcon = icons.error,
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
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = icons.back,
                        contentDescription = stringResource(Res.string.jchu_gallery_back),
                        tint = Color.White,
                    )
                }
                Column {
                    current?.title?.let {
                        Text(
                            text = it,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    if (items.size > 1) {
                        Text(
                            text = "${pagerState.currentPage + 1} / ${items.size}",
                            color = Color.White.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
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
                    modifier = Modifier.navigationBarsPadding().padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (showSave && exporter.canSave) {
                        JchuViewerActionButton(
                            icon = icons.save,
                            label = stringResource(Res.string.jchu_gallery_save),
                            enabled = !isBusy,
                            onClick = {
                                export(
                                    failure = Res.string.jchu_gallery_save_error,
                                    success = Res.string.jchu_gallery_saved,
                                ) { exporter.save(current) }
                            },
                        )
                    }
                    if (showShare) {
                        JchuViewerActionButton(
                            icon = icons.share,
                            label = stringResource(Res.string.jchu_gallery_share),
                            enabled = !isBusy,
                            onClick = { export(Res.string.jchu_gallery_share_error) { exporter.share(current) } },
                        )
                    }
                    actions(current)
                }
            }
        }

        NoticePill(
            isBusy = isBusy,
            notice = if (isBusy) Res.string.jchu_gallery_downloading else notice,
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 64.dp),
        )
    }
}

/** Square translucent button of the bar at the bottom of [JchuMediaViewerScreen]. */
@Composable
fun JchuViewerActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .size(52.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.18f))
            .clickable(enabled = enabled, role = Role.Button, onClickLabel = label, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = Color.White.copy(alpha = if (enabled) 1f else 0.4f))
    }
}

@Composable
private fun NoticePill(isBusy: Boolean, notice: StringResource?, modifier: Modifier) {
    // Keeps the last message while the pill animates out.
    var last by remember { mutableStateOf<StringResource?>(null) }
    if (notice != null) last = notice

    AnimatedVisibility(
        visible = notice != null,
        modifier = modifier,
        enter = fadeIn() + slideInVertically { -it / 2 },
        exit = fadeOut() + slideOutVertically { -it / 2 },
    ) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isBusy) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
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
private fun ImagePage(item: JchuGalleryItem, errorIcon: ImageVector, isActive: Boolean, onTap: () -> Unit) {
    val zoomState = rememberJchuZoomState(maxScale = 3f)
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
        if (isLoading) CircularProgressIndicator(color = Color.White)
        if (failed) {
            Icon(
                imageVector = errorIcon,
                contentDescription = stringResource(Res.string.jchu_gallery_load_error),
                tint = Color.White.copy(alpha = 0.78f),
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
                modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(bottom = 92.dp),
            )
        } else {
            item.thumbnailUrl?.let {
                AsyncImage(model = it, contentDescription = item.title, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
            }
        }
    }
}

private const val NOTICE_MILLIS = 2500L
