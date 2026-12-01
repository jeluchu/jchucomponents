package com.jeluchu.jchucomponents.media

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitViewController
import kotlinx.cinterop.useContents
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.setActive
import platform.AVFoundation.AVLayerVideoGravityResize
import platform.AVFoundation.AVLayerVideoGravityResizeAspect
import platform.AVFoundation.AVLayerVideoGravityResizeAspectFill
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVPlayerItemDidPlayToEndTimeNotification
import platform.AVFoundation.AVPlayerItemStatusFailed
import platform.AVFoundation.AVPlayerTimeControlStatusPlaying
import platform.AVFoundation.AVPlayerTimeControlStatusWaitingToPlayAtSpecifiedRate
import platform.AVFoundation.currentItem
import platform.AVFoundation.currentTime
import platform.AVFoundation.defaultRate
import platform.AVFoundation.duration
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.rate
import platform.AVFoundation.replaceCurrentItemWithPlayerItem
import platform.AVFoundation.seekToTime
import platform.AVFoundation.timeControlStatus
import platform.AVFoundation.volume
import platform.AVKit.AVPlayerViewController
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSURL

private const val POSITION_TICK_MS = 250L

internal class IosJchuMediaPlayer : JchuMediaPlayer() {
    internal val avPlayer = AVPlayer()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var endObserver: Any? = null
    private var hasEnded = false

    init {
        // Without this, audio is muted by the silent switch and stops when the app is not in the foreground.
        AVAudioSession.sharedInstance().apply {
            setCategory(AVAudioSessionCategoryPlayback, error = null)
            setActive(true, error = null)
        }
        scope.launch {
            while (true) {
                delay(POSITION_TICK_MS)
                refresh()
            }
        }
    }

    private fun refresh() {
        val item = avPlayer.currentItem
        if (item == null) {
            state = JchuPlaybackState.Idle
            isPlaying = false
            return
        }
        if (item.status == AVPlayerItemStatusFailed) {
            error = item.error?.localizedDescription ?: "Playback failed"
            state = JchuPlaybackState.Idle
            isPlaying = false
            return
        }
        isPlaying = avPlayer.timeControlStatus == AVPlayerTimeControlStatusPlaying
        state =
            when {
                hasEnded -> JchuPlaybackState.Ended
                avPlayer.timeControlStatus == AVPlayerTimeControlStatusWaitingToPlayAtSpecifiedRate ||
                    item.duration.useContents { flags.toInt() and 1 == 0 } -> JchuPlaybackState.Buffering
                else -> JchuPlaybackState.Ready
            }
        positionMs = seconds(avPlayer.currentTime()).times(1000).toLong().coerceAtLeast(0L)
        val total = seconds(item.duration)
        durationMs = if (total.isFinite() && total > 0) (total * 1000).toLong() else 0L
    }

    private fun seconds(time: kotlinx.cinterop.CValue<platform.CoreMedia.CMTime>): Double = CMTimeGetSeconds(time)

    override fun setSource(url: String?) {
        error = null
        hasEnded = false
        positionMs = 0L
        durationMs = 0L
        removeEndObserver()
        if (url == null) {
            avPlayer.pause()
            avPlayer.replaceCurrentItemWithPlayerItem(null)
            state = JchuPlaybackState.Idle
            return
        }
        val nsUrl = NSURL.URLWithString(url)?.takeIf { it.scheme != null } ?: NSURL.fileURLWithPath(url)
        val item = AVPlayerItem(uRL = nsUrl)
        endObserver =
            NSNotificationCenter.defaultCenter.addObserverForName(
                name = AVPlayerItemDidPlayToEndTimeNotification,
                `object` = item,
                queue = NSOperationQueue.mainQueue
            ) {
                if (isLooping) {
                    seekTo(0L)
                    play()
                } else {
                    hasEnded = true
                    isPlaying = false
                    positionMs = durationMs
                    state = JchuPlaybackState.Ended
                }
            }
        avPlayer.replaceCurrentItemWithPlayerItem(item)
        state = JchuPlaybackState.Buffering
    }

    override fun play() {
        if (avPlayer.currentItem == null) return
        if (hasEnded) seekTo(0L)
        hasEnded = false
        avPlayer.defaultRate = speed
        avPlayer.play()
    }

    override fun pause() = avPlayer.pause()

    override fun seekTo(positionMs: Long) {
        hasEnded = false
        avPlayer.seekToTime(CMTimeMakeWithSeconds(positionMs.coerceAtLeast(0L) / 1000.0, 1000))
        this.positionMs = positionMs.coerceAtLeast(0L)
    }

    override fun release() {
        scope.cancel()
        removeEndObserver()
        avPlayer.pause()
        avPlayer.replaceCurrentItemWithPlayerItem(null)
    }

    private fun removeEndObserver() {
        endObserver?.let { NSNotificationCenter.defaultCenter.removeObserver(it) }
        endObserver = null
    }

    override fun applyVolume(value: Float) {
        avPlayer.volume = value
    }

    override fun applySpeed(value: Float) {
        avPlayer.defaultRate = value
        if (isPlaying) avPlayer.rate = value
    }

    override fun applyLooping(value: Boolean) = Unit
}

@Composable
actual fun rememberJchuMediaPlayer(
    url: String?,
    autoPlay: Boolean,
    loop: Boolean
): JchuMediaPlayer {
    val player = remember { IosJchuMediaPlayer() }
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
    val avPlayer = (player as IosJchuMediaPlayer).avPlayer
    val gravity =
        when (scale) {
            JchuVideoScale.Fit -> AVLayerVideoGravityResizeAspect
            JchuVideoScale.Crop -> AVLayerVideoGravityResizeAspectFill
            JchuVideoScale.Fill -> AVLayerVideoGravityResize
        }
    UIKitViewController(
        factory = {
            AVPlayerViewController().also {
                it.player = avPlayer
                it.showsPlaybackControls = showNativeControls
                it.videoGravity = gravity
            }
        },
        modifier = modifier.background(Color.Black),
        update = {
            it.player = avPlayer
            it.showsPlaybackControls = showNativeControls
            it.videoGravity = gravity
        },
        // With custom controls the Compose layer on top has to receive the touches.
        properties = UIKitInteropProperties(isInteractive = showNativeControls, isNativeAccessibilityEnabled = true)
    )
}
