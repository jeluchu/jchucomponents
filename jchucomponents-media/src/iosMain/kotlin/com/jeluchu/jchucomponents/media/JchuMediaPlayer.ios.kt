package com.jeluchu.jchucomponents.media

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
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
import platform.AVFoundation.AVURLAsset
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

/** Past this position, [JchuMediaPlayer.previous] restarts the item instead of going to the previous one. */
private const val RESTART_THRESHOLD_MS = 3_000L

internal class IosJchuMediaPlayer(
    private val config: JchuMediaPlayerConfig
) : JchuMediaPlayer() {
    internal val avPlayer = AVPlayer()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var endObserver: Any? = null
    private var hasEnded = false
    private var items: List<JchuMediaItem> = emptyList()

    init {
        if (config.handleAudioFocus) {
            // Without this, audio is muted by the silent switch and stops when the app is not in the foreground.
            AVAudioSession.sharedInstance().apply {
                setCategory(AVAudioSessionCategoryPlayback, error = null)
                setActive(true, error = null)
            }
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
            if (items.isEmpty()) state = JchuPlaybackState.Idle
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

    override fun setPlaylist(
        items: List<JchuMediaItem>,
        startIndex: Int
    ) {
        this.items = items
        error = null
        itemCount = items.size
        if (items.isEmpty()) {
            removeEndObserver()
            avPlayer.pause()
            avPlayer.replaceCurrentItemWithPlayerItem(null)
            currentIndex = 0
            currentItem = null
            positionMs = 0L
            durationMs = 0L
            state = JchuPlaybackState.Idle
            return
        }
        load(startIndex.coerceIn(0, items.lastIndex))
    }

    /** Prepares the item at [index] and leaves it paused. */
    private fun load(index: Int) {
        val item = items[index]
        removeEndObserver()
        hasEnded = false
        error = null
        positionMs = 0L
        durationMs = 0L
        currentIndex = index
        currentItem = item
        val url = NSURL.URLWithString(item.url)?.takeIf { it.scheme != null } ?: NSURL.fileURLWithPath(item.url)
        val asset =
            if (config.httpHeaders.isEmpty()) {
                AVURLAsset(uRL = url, options = null)
            } else {
                // Documented by Apple in practice only; the key is the one every iOS player library uses for custom headers.
                AVURLAsset(uRL = url, options = mapOf<Any?, Any?>("AVURLAssetHTTPHeaderFieldsKey" to config.httpHeaders))
            }
        val playerItem = AVPlayerItem(asset = asset)
        endObserver =
            NSNotificationCenter.defaultCenter.addObserverForName(
                name = AVPlayerItemDidPlayToEndTimeNotification,
                `object` = playerItem,
                queue = NSOperationQueue.mainQueue
            ) { onItemEnded() }
        avPlayer.replaceCurrentItemWithPlayerItem(playerItem)
        state = JchuPlaybackState.Buffering
    }

    private fun onItemEnded() {
        when {
            repeatMode == JchuRepeatMode.One -> {
                seekTo(0L)
                play()
            }
            currentIndex < items.lastIndex -> {
                load(currentIndex + 1)
                play()
            }
            repeatMode == JchuRepeatMode.All && items.size > 1 -> {
                load(0)
                play()
            }
            repeatMode == JchuRepeatMode.All -> {
                seekTo(0L)
                play()
            }
            else -> {
                hasEnded = true
                isPlaying = false
                positionMs = durationMs
                state = JchuPlaybackState.Ended
            }
        }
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

    override fun next() {
        if (items.isEmpty()) return
        val target =
            when {
                currentIndex < items.lastIndex -> currentIndex + 1
                repeatMode == JchuRepeatMode.All -> 0
                else -> return
            }
        val wasPlaying = isPlaying || hasEnded
        load(target)
        if (wasPlaying) play()
    }

    override fun previous() {
        if (items.isEmpty()) return
        if (positionMs > RESTART_THRESHOLD_MS || (currentIndex == 0 && repeatMode != JchuRepeatMode.All)) {
            seekTo(0L)
            return
        }
        val wasPlaying = isPlaying || hasEnded
        load(if (currentIndex > 0) currentIndex - 1 else items.lastIndex)
        if (wasPlaying) play()
    }

    override fun seekToItem(index: Int) {
        if (index !in items.indices) return
        load(index)
        play()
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

    override fun applyRepeatMode(mode: JchuRepeatMode) = Unit
}

@Composable
internal actual fun rememberPlatformMediaPlayer(config: JchuMediaPlayerConfig): JchuMediaPlayer = remember(config) { IosJchuMediaPlayer(config) }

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

internal actual val unsupportedExtensions: Set<String> = commonUnsupportedExtensions + setOf("mkv", "webm", "ogg", "oga", "ogv", "opus", "wma", "amr", "mid", "midi")

/**
 * Creates a [JchuMediaPlayer] outside of a composition, for example inside a ViewModel that lives longer than any screen.
 * Call [JchuMediaPlayer.release] when you are done with it. Inside composables prefer [rememberJchuMediaPlayer].
 */
fun createJchuMediaPlayer(config: JchuMediaPlayerConfig = JchuMediaPlayerConfig()): JchuMediaPlayer = IosJchuMediaPlayer(config)
