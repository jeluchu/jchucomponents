package com.jeluchu.jchucomponents.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/** Where a [JchuMediaPlayer] is in its lifecycle. */
enum class JchuPlaybackState {
    /** No media loaded. */
    Idle,

    /** Loading or waiting for data. */
    Buffering,

    /** Loaded and able to play (see [JchuMediaPlayer.isPlaying]). */
    Ready,

    /** Reached the end of the last item and is not repeating. */
    Ended
}

/** What happens when an item or the whole playlist ends. */
enum class JchuRepeatMode {
    /** Stops after the last item. */
    Off,

    /** Repeats the current item. */
    One,

    /** Repeats the whole playlist. */
    All
}

/**
 * One entry of a playlist. [url] is an http(s) URL (a file, or an HLS, DASH or Smooth Streaming manifest on Android; HLS
 * on iOS) or a local file path. The rest is optional and only informs your UI through [JchuMediaPlayer.currentItem].
 */
data class JchuMediaItem(
    val url: String,
    val title: String? = null,
    val artist: String? = null,
    val artworkUrl: String? = null
)

/** Options for a [JchuMediaPlayer]. */
data class JchuMediaPlayerConfig(
    /** Requests audio focus and pauses when another app takes it (Android) or is interrupted (iOS). */
    val handleAudioFocus: Boolean = true,
    /** Pauses when headphones are unplugged or the Bluetooth device disconnects (Android). */
    val pauseWhenAudioBecomesNoisy: Boolean = true,
    /** Follows redirects between http and https, which many CDNs and podcast hosts use (Android). */
    val allowCrossProtocolRedirects: Boolean = true,
    /** Extra HTTP headers sent with every request, for example `Authorization` or `Referer`. */
    val httpHeaders: Map<String, String> = emptyMap()
)

/**
 * A video or audio player for Android (Media3) and iOS (AVPlayer) with the same API, with playlists.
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

    /** Index of the item being played in the playlist. */
    var currentIndex by mutableIntStateOf(0)
        internal set

    /** Number of items in the playlist. */
    var itemCount by mutableIntStateOf(0)
        internal set

    /** The item being played, or null when the playlist is empty. */
    var currentItem by mutableStateOf<JchuMediaItem?>(null)
        internal set

    private var volumeState by mutableFloatStateOf(1f)
    private var speedState by mutableFloatStateOf(1f)
    private var repeatState by mutableStateOf(JchuRepeatMode.Off)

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

    /** What happens at the end of an item or of the playlist. */
    var repeatMode: JchuRepeatMode
        get() = repeatState
        set(value) {
            repeatState = value
            applyRepeatMode(value)
        }

    /** Shortcut for `repeatMode == JchuRepeatMode.One`. */
    var isLooping: Boolean
        get() = repeatState == JchuRepeatMode.One
        set(value) {
            repeatMode = if (value) JchuRepeatMode.One else JchuRepeatMode.Off
        }

    /** Whether [next] would go somewhere. */
    val hasNext: Boolean
        get() = currentIndex < itemCount - 1 || (repeatState == JchuRepeatMode.All && itemCount > 1)

    /** Whether [previous] would go to another item (it always restarts the current one after a few seconds). */
    val hasPrevious: Boolean
        get() = currentIndex > 0 || (repeatState == JchuRepeatMode.All && itemCount > 1)

    /** Replaces the playlist with [items] and prepares the one at [startIndex] without starting it. */
    abstract fun setPlaylist(items: List<JchuMediaItem>, startIndex: Int = 0)

    /** Loads a single [url] (an http(s) URL or a local file path). Pass null to unload. */
    fun setSource(url: String?) = setPlaylist(if (url == null) emptyList() else listOf(JchuMediaItem(url)))

    abstract fun play()

    abstract fun pause()

    /** Moves to [positionMs] (milliseconds) inside the current item. */
    abstract fun seekTo(positionMs: Long)

    /** Goes to the next item, wrapping to the first one when repeating the playlist. Does nothing if there is none. */
    abstract fun next()

    /** Restarts the current item if it has played for a few seconds, otherwise goes to the previous one. */
    abstract fun previous()

    /** Goes to the item at [index] and starts it from the beginning. */
    abstract fun seekToItem(index: Int)

    /** Frees the native player. Done for you when it comes from [rememberJchuMediaPlayer]. */
    abstract fun release()

    fun togglePlayPause() = if (isPlaying) pause() else play()

    internal abstract fun applyVolume(value: Float)

    internal abstract fun applySpeed(value: Float)

    internal abstract fun applyRepeatMode(mode: JchuRepeatMode)
}

/**
 * Remembers a [JchuMediaPlayer] that loads [url] (reloads when it changes) and is released when it leaves the composition.
 *
 * @param autoPlay start playing as soon as [url] is loaded.
 * @param loop repeat the item when it ends.
 */
@Composable
fun rememberJchuMediaPlayer(
    url: String?,
    autoPlay: Boolean = false,
    loop: Boolean = false,
    config: JchuMediaPlayerConfig = JchuMediaPlayerConfig()
): JchuMediaPlayer =
    rememberJchuMediaPlayer(
        items = remember(url) { if (url == null) emptyList() else listOf(JchuMediaItem(url)) },
        autoPlay = autoPlay,
        repeatMode = if (loop) JchuRepeatMode.One else JchuRepeatMode.Off,
        config = config
    )

/**
 * Remembers a [JchuMediaPlayer] that plays the playlist [items] (reloads when the list changes) and is released when it
 * leaves the composition.
 *
 * @param startIndex item to start from.
 * @param autoPlay start playing as soon as the playlist is loaded.
 */
@Composable
fun rememberJchuMediaPlayer(
    items: List<JchuMediaItem>,
    startIndex: Int = 0,
    autoPlay: Boolean = false,
    repeatMode: JchuRepeatMode = JchuRepeatMode.Off,
    config: JchuMediaPlayerConfig = JchuMediaPlayerConfig()
): JchuMediaPlayer {
    val player = rememberPlatformMediaPlayer(config)
    DisposableEffect(player) { onDispose { player.release() } }
    LaunchedEffect(player, repeatMode) { player.repeatMode = repeatMode }
    LaunchedEffect(player, items, startIndex) {
        player.setPlaylist(items, startIndex)
        if (items.isNotEmpty() && autoPlay) player.play()
    }
    return player
}

@Composable
internal expect fun rememberPlatformMediaPlayer(config: JchuMediaPlayerConfig): JchuMediaPlayer
