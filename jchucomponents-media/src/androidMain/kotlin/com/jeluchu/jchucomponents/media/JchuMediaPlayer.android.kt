package com.jeluchu.jchucomponents.media

import android.content.Context
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val POSITION_TICK_MS = 250L

/** The software H.264 decoder of Android emulators is broken on many images; skipping it makes the next decoder be used. */
private fun isAndroidEmulator(): Boolean =
    Build.FINGERPRINT.startsWith("generic") ||
        Build.FINGERPRINT.startsWith("unknown") ||
        Build.HARDWARE.contains("goldfish") ||
        Build.HARDWARE.contains("ranchu") ||
        Build.MODEL.contains("google_sdk", ignoreCase = true) ||
        Build.MODEL.contains("emulator", ignoreCase = true) ||
        Build.MODEL.contains("android sdk built for", ignoreCase = true)

@UnstableApi
private fun buildExoPlayer(
    context: Context,
    config: JchuMediaPlayerConfig
): ExoPlayer {
    val renderers =
        DefaultRenderersFactory(context)
            // Tries the next decoder when the preferred one fails, which fixes many "format supported but does not play" cases.
            .setEnableDecoderFallback(true)
            .also { factory ->
                if (isAndroidEmulator()) {
                    factory.setMediaCodecSelector { mimeType, secure, tunneling ->
                        MediaCodecSelector.DEFAULT
                            .getDecoderInfos(mimeType, secure, tunneling)
                            .filterNot { it.name == "c2.goldfish.h264.decoder" }
                    }
                }
            }
    val http =
        DefaultHttpDataSource
            .Factory()
            .setAllowCrossProtocolRedirects(config.allowCrossProtocolRedirects)
            .setDefaultRequestProperties(config.httpHeaders)
    return ExoPlayer
        .Builder(context.applicationContext, renderers)
        .setMediaSourceFactory(DefaultMediaSourceFactory(DefaultDataSource.Factory(context.applicationContext, http)))
        .setAudioAttributes(AudioAttributes.DEFAULT, config.handleAudioFocus)
        .setHandleAudioBecomingNoisy(config.pauseWhenAudioBecomesNoisy)
        .build()
}

@UnstableApi
internal class AndroidJchuMediaPlayer(
    context: Context,
    config: JchuMediaPlayerConfig
) : JchuMediaPlayer(),
    Player.Listener {
    internal val exoPlayer: ExoPlayer = buildExoPlayer(context, config)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var items: List<JchuMediaItem> = emptyList()

    init {
        exoPlayer.addListener(this)
        scope.launch {
            while (true) {
                delay(POSITION_TICK_MS)
                if (exoPlayer.mediaItemCount > 0) {
                    positionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                    durationMs = exoPlayer.duration.takeIf { it >= 0L } ?: 0L
                }
            }
        }
    }

    override fun setPlaylist(
        items: List<JchuMediaItem>,
        startIndex: Int
    ) {
        this.items = items
        error = null
        positionMs = 0L
        durationMs = 0L
        itemCount = items.size
        if (items.isEmpty()) {
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
            currentIndex = 0
            currentItem = null
            state = JchuPlaybackState.Idle
            return
        }
        val start = startIndex.coerceIn(0, items.lastIndex)
        currentIndex = start
        currentItem = items[start]
        exoPlayer.setMediaItems(items.map { it.toMediaItem() }, start, 0L)
        exoPlayer.prepare()
    }

    private fun JchuMediaItem.toMediaItem(): MediaItem =
        MediaItem
            .Builder()
            .setUri(url)
            .setMediaMetadata(
                MediaMetadata
                    .Builder()
                    .setTitle(title)
                    .setArtist(artist)
                    .setArtworkUri(artworkUrl?.toUri())
                    .build()
            ).build()

    override fun play() {
        if (exoPlayer.playbackState == Player.STATE_ENDED) exoPlayer.seekToDefaultPosition(0)
        exoPlayer.play()
    }

    override fun pause() = exoPlayer.pause()

    override fun seekTo(positionMs: Long) {
        exoPlayer.seekTo(positionMs.coerceAtLeast(0L))
        this.positionMs = positionMs.coerceAtLeast(0L)
    }

    override fun next() = exoPlayer.seekToNextMediaItem()

    override fun previous() = exoPlayer.seekToPrevious()

    override fun seekToItem(index: Int) {
        if (index !in items.indices) return
        exoPlayer.seekTo(index, 0L)
        exoPlayer.play()
    }

    override fun release() {
        scope.cancel()
        exoPlayer.removeListener(this)
        exoPlayer.release()
    }

    override fun applyVolume(value: Float) {
        exoPlayer.volume = value
    }

    override fun applySpeed(value: Float) = exoPlayer.setPlaybackSpeed(value)

    override fun applyRepeatMode(mode: JchuRepeatMode) {
        exoPlayer.repeatMode =
            when (mode) {
                JchuRepeatMode.Off -> Player.REPEAT_MODE_OFF
                JchuRepeatMode.One -> Player.REPEAT_MODE_ONE
                JchuRepeatMode.All -> Player.REPEAT_MODE_ALL
            }
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
        state =
            when (playbackState) {
                Player.STATE_BUFFERING -> JchuPlaybackState.Buffering
                Player.STATE_READY -> JchuPlaybackState.Ready
                Player.STATE_ENDED -> JchuPlaybackState.Ended
                else -> if (exoPlayer.mediaItemCount == 0) JchuPlaybackState.Idle else state
            }
        if (playbackState == Player.STATE_ENDED) positionMs = exoPlayer.duration.takeIf { it >= 0L } ?: positionMs
        if (playbackState == Player.STATE_READY) durationMs = exoPlayer.duration.takeIf { it >= 0L } ?: 0L
    }

    override fun onMediaItemTransition(
        mediaItem: MediaItem?,
        reason: Int
    ) {
        val index = exoPlayer.currentMediaItemIndex
        currentIndex = index
        currentItem = items.getOrNull(index)
        error = null
        positionMs = 0L
    }

    override fun onTimelineChanged(
        timeline: Timeline,
        reason: Int
    ) {
        if (timeline.windowCount > 0) itemCount = timeline.windowCount
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        this.isPlaying = isPlaying
    }

    override fun onPlayerError(error: PlaybackException) {
        this.error = error.message ?: error.errorCodeName
        state = JchuPlaybackState.Idle
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
internal actual fun rememberPlatformMediaPlayer(config: JchuMediaPlayerConfig): JchuMediaPlayer {
    val context = LocalContext.current
    return remember(config) { AndroidJchuMediaPlayer(context, config) }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
internal actual fun JchuVideoSurface(
    player: JchuMediaPlayer,
    modifier: Modifier,
    scale: JchuVideoScale,
    showNativeControls: Boolean
) {
    val exoPlayer = (player as AndroidJchuMediaPlayer).exoPlayer
    val resizeMode =
        when (scale) {
            JchuVideoScale.Fit -> AspectRatioFrameLayout.RESIZE_MODE_FIT
            JchuVideoScale.Crop -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            JchuVideoScale.Fill -> AspectRatioFrameLayout.RESIZE_MODE_FILL
        }
    AndroidView(
        modifier = modifier.background(Color.Black),
        factory = { context ->
            PlayerView(context).apply {
                this.player = exoPlayer
                useController = showNativeControls
                this.resizeMode = resizeMode
            }
        },
        update = {
            it.player = exoPlayer
            it.useController = showNativeControls
            it.resizeMode = resizeMode
        }
    )
}

internal actual val unsupportedExtensions: Set<String> = commonUnsupportedExtensions

/**
 * Creates a [JchuMediaPlayer] outside of a composition, for example inside a ViewModel that lives longer than any screen.
 * Call [JchuMediaPlayer.release] when you are done with it. Inside composables prefer [rememberJchuMediaPlayer].
 */
@androidx.annotation.OptIn(UnstableApi::class)
fun createJchuMediaPlayer(
    context: Context,
    config: JchuMediaPlayerConfig = JchuMediaPlayerConfig()
): JchuMediaPlayer = AndroidJchuMediaPlayer(context, config)
