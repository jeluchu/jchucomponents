package com.jeluchu.jchucomponents.media

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** How the video is fitted inside [JchuVideoPlayer]. */
enum class JchuVideoScale {
    /** Shows the whole video, with bars when the aspect ratio differs. */
    Fit,

    /** Fills the area and crops what does not fit, keeping the aspect ratio. */
    Crop,

    /** Fills the area stretching the video. */
    Fill
}

/**
 * Shows the video of [player].
 *
 * Controls, from least to most custom:
 * - Default: the platform's native controls ([showControls] = true).
 * - The library's Material 3 Expressive controls: pass `{ JchuPlayerControls(player) }` as [controls].
 * - Your own: pass any composable as [controls]; it is drawn on top of the video and can use [player] to react to and
 *   drive playback. When [controls] is set the native controls are not shown.
 *
 * Does nothing visible for audio-only media.
 */
@Composable
fun JchuVideoPlayer(
    player: JchuMediaPlayer,
    modifier: Modifier = Modifier,
    scale: JchuVideoScale = JchuVideoScale.Fit,
    showControls: Boolean = true,
    controls: (@Composable BoxScope.() -> Unit)? = null
) {
    Box(modifier = modifier) {
        JchuVideoSurface(
            player = player,
            modifier = Modifier.matchParentSize(),
            scale = scale,
            showNativeControls = showControls && controls == null
        )
        controls?.invoke(this)
    }
}

@Composable
internal expect fun JchuVideoSurface(
    player: JchuMediaPlayer,
    modifier: Modifier,
    scale: JchuVideoScale,
    showNativeControls: Boolean
)
