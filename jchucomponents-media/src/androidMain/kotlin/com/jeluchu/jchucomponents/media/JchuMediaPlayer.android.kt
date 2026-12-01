package com.jeluchu.jchucomponents.media

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val POSITION_TICK_MS = 250L

internal class AndroidJchuMediaPlayer(
    context: Context
) : JchuMediaPlayer(),
    Player.Listener {
    internal val exoPlayer: ExoPlayer = ExoPlayer.Builder(context.applicationContext).build()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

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

    override fun setSource(url: String?) {
        error = null
        positionMs = 0L
        durationMs = 0L
        if (url == null) {
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
            state = JchuPlaybackState.Idle
        } else {
            exoPlayer.setMediaItem(MediaItem.fromUri(url))
            exoPlayer.prepare()
        }
    }

    override fun play() = exoPlayer.play()

    override fun pause() = exoPlayer.pause()

    override fun seekTo(positionMs: Long) {
        exoPlayer.seekTo(positionMs.coerceAtLeast(0L))
        this.positionMs = positionMs.coerceAtLeast(0L)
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

    override fun applyLooping(value: Boolean) {
        exoPlayer.repeatMode = if (value) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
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

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        this.isPlaying = isPlaying
    }

    override fun onPlayerError(error: PlaybackException) {
        this.error = error.message ?: error.errorCodeName
        state = JchuPlaybackState.Idle
    }
}

@Composable
actual fun rememberJchuMediaPlayer(
    url: String?,
    autoPlay: Boolean,
    loop: Boolean
): JchuMediaPlayer {
    val context = LocalContext.current
    val player = remember { AndroidJchuMediaPlayer(context) }
    DisposableEffect(player) { onDispose { player.release() } }
    LaunchedEffect(player, loop) { player.isLooping = loop }
    LaunchedEffect(player, url) {
        player.setSource(url)
        if (url != null && autoPlay) player.play()
    }
    return player
}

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
