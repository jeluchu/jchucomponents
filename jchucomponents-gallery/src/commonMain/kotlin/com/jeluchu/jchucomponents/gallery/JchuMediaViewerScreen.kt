package com.jeluchu.jchucomponents.gallery

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.jeluchu.jchucomponents.gallery.resources.Res
import com.jeluchu.jchucomponents.gallery.resources.jchu_gallery_back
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
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

/**
 * Full screen viewer: swipe between [items], pinch or double tap to zoom images and play videos.
 * A tap on an image hides the bars.
 *
 * Saving needs `NSPhotoLibraryAddUsageDescription` in the app's Info.plist on iOS and Android 10 or
 * later; the button is hidden otherwise.
 *
 * @param initialIndex Item shown first.
 * @param showShare Shows the share button, which sends the file itself.
 * @param showSave Shows the button that saves the file to the device's photo library.
 * @param actions Extra buttons for the item on screen, placed before share and save.
 */
@Composable
fun JchuMediaViewerScreen(
    items: List<JchuGalleryItem>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialIndex: Int = 0,
    showShare: Boolean = true,
    showSave: Boolean = true,
    actions: @Composable (JchuGalleryItem) -> Unit = {},
) {
    val pagerState = rememberPagerState(initialPage = initialIndex.coerceIn(0, maxOf(items.lastIndex, 0))) { items.size }
    var showBars by rememberSaveable { mutableStateOf(true) }
    var isBusy by remember { mutableStateOf(false) }
    val exporter = rememberGalleryExporter()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val current = items.getOrNull(pagerState.currentPage)

    fun export(error: suspend () -> String, success: (suspend () -> String)? = null, action: suspend () -> Unit) {
        if (isBusy) return
        isBusy = true
        scope.launch {
            val message = try {
                action()
                success?.invoke()
            } catch (cause: CancellationException) {
                throw cause
            } catch (cause: Exception) {
                error()
            } finally {
                isBusy = false
            }
            message?.let { snackbar.showSnackbar(it) }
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
                    isActive = page == pagerState.settledPage,
                    onTap = { showBars = !showBars },
                )
            }
        }

        // Videos keep the bars: their taps belong to the native controls.
        AnimatedVisibility(
            visible = showBars || current?.type == JchuGalleryItemType.Video,
            modifier = Modifier.align(Alignment.TopCenter),
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            CompositionLocalProvider(LocalContentColor provides Color.White) {
                Column(modifier = Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.6f))) {
                    Row(
                        modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(Res.string.jchu_gallery_back),
                            )
                        }
                        Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                            current?.title?.let {
                                Text(it, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
                            }
                            Text("${pagerState.currentPage + 1} / ${items.size}", style = MaterialTheme.typography.labelMedium)
                        }
                        if (current != null) {
                            actions(current)
                            if (showShare) {
                                IconButton(
                                    enabled = !isBusy,
                                    onClick = {
                                        export(error = { getString(Res.string.jchu_gallery_share_error) }) {
                                            exporter.share(current)
                                        }
                                    },
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = stringResource(Res.string.jchu_gallery_share))
                                }
                            }
                            if (showSave && exporter.canSave) {
                                IconButton(
                                    enabled = !isBusy,
                                    onClick = {
                                        export(
                                            error = { getString(Res.string.jchu_gallery_save_error) },
                                            success = { getString(Res.string.jchu_gallery_saved) },
                                        ) { exporter.save(current) }
                                    },
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = stringResource(Res.string.jchu_gallery_save))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isBusy) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.align(Alignment.Center).size(48.dp))
        }

        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding(),
        ) { Snackbar(it) }
    }
}

@Composable
private fun ImagePage(item: JchuGalleryItem, isActive: Boolean, onTap: () -> Unit) {
    val zoomState = rememberJchuZoomState()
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
        if (failed) Text(stringResource(Res.string.jchu_gallery_load_error), color = Color.White)
    }
}

@Composable
private fun VideoPage(item: JchuGalleryItem, isActive: Boolean) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        // Only the page on screen owns a player, so neighbours neither sound nor buffer.
        if (isActive) {
            val player = rememberJchuMediaPlayer(url = item.url, autoPlay = true, loop = true)
            JchuVideoPlayer(player = player, modifier = Modifier.fillMaxSize().navigationBarsPadding().statusBarsPadding())
        } else {
            item.thumbnailUrl?.let {
                AsyncImage(model = it, contentDescription = item.title, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
            }
        }
    }
}
