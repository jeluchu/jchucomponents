package com.jeluchu.jchucomponents.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/** Where a [JchuMediaPlayer] is in its lifecycle. */
enum class JchuPlaybackState {
    /** No media loaded. */
    Idle,

    /** Loading or waiting for data. */
    Buffering,

    /** Loaded and able to play (see [JchuMediaPlayer.isPlaying]). */
    Ready,

    /** Reached the end and is not looping. */
    Ended
}

/**
 * A video or audio player for Android (Media3) and iOS (AVPlayer) with the same API.
 *
 * Every property is Compose state, so reading one in a composable recomposes it when it changes. Audio and video use the
 * same player: show a video with [JchuVideoPlayer], or just don't show a surface to play audio.
 *
 * Positions and durations are in milliseconds. Get one with [rememberJchuMediaPlayer]; it is released automatically when
 * it leaves the composition.
 */
@Stable
abstract class JchuMediaPlayer internal constructor() {
    /** Current [JchuPlaybackState]. */
    var state by mutableStateOf(JchuPlaybackState.Idle)
        internal set

    /** True while audio or video is actually playing (not paused or buffering). */
    var isPlaying by mutableStateOf(false)
        internal set

    /** Current position in milliseconds. */
    var positionMs by mutableLongStateOf(0L)
        internal set

    /** Total duration in milliseconds, or 0 while unknown (for example in a live stream). */
    var durationMs by mutableLongStateOf(0L)
        internal set

    /** Description of the last playback error, or null. It is cleared when a new source is set. */
    var error by mutableStateOf<String?>(null)
        internal set

    private var volumeState by mutableFloatStateOf(1f)
    private var speedState by mutableFloatStateOf(1f)
    private var loopingState by mutableStateOf(false)

    /** Volume from 0 to 1. */
    var volume: Float
        get() = volumeState
        set(value) {
            volumeState = value.coerceIn(0f, 1f)
            applyVolume(volumeState)
        }

    /** Playback speed from 0.25 to 4, 1 is normal. */
    var speed: Float
        get() = speedState
        set(value) {
            speedState = value.coerceIn(0.25f, 4f)
            applySpeed(speedState)
        }

    /** Whether playback restarts when it reaches the end. */
    var isLooping: Boolean
        get() = loopingState
        set(value) {
            loopingState = value
            applyLooping(value)
        }

    /** Loads [url] (an http(s) URL or a local file path) and stops what was playing. Pass null to unload. */
    abstract fun setSource(url: String?)

    abstract fun play()

    abstract fun pause()

    /** Moves to [positionMs] (milliseconds). */
    abstract fun seekTo(positionMs: Long)

    /** Frees the native player. Done for you when it comes from [rememberJchuMediaPlayer]. */
    abstract fun release()

    fun togglePlayPause() = if (isPlaying) pause() else play()

    internal abstract fun applyVolume(value: Float)

    internal abstract fun applySpeed(value: Float)

    internal abstract fun applyLooping(value: Boolean)
}

/**
 * Remembers a [JchuMediaPlayer] that loads [url] (reloads when it changes) and is released when it leaves the composition.
 *
 * @param autoPlay start playing as soon as [url] is loaded.
 */
@Composable
expect fun rememberJchuMediaPlayer(
    url: String?,
    autoPlay: Boolean = false,
    loop: Boolean = false
): JchuMediaPlayer

/**
 * Shows the video of [player] with the platform's native controls ([showControls]).
 * Does nothing visible for audio-only media.
 */
@Composable
expect fun JchuVideoPlayer(
    player: JchuMediaPlayer,
    modifier: Modifier = Modifier,
    showControls: Boolean = true
)
