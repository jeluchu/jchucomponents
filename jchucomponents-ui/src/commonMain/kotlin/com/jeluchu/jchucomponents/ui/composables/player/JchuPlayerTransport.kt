package com.jeluchu.jchucomponents.ui.composables.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** One thing a player button does: its icon, the text a screen reader says and the action. */
class JchuPlayerAction(
    val icon: ImageVector,
    val description: String,
    val enabled: Boolean = true,
    val onClick: () -> Unit
)

@Composable
private fun ActionIcon(
    action: JchuPlayerAction,
    size: Dp
) {
    Icon(action.icon, contentDescription = action.description, modifier = Modifier.size(size))
}

/**
 * The round transport row that sits over a video: previous, back, play or pause, forward and next. The middle button is
 * larger, a circle while paused and a soft square while playing.
 *
 * @param playPause the icon and text must already match [isPlaying].
 * @param previous left out (with [next]) when the queue has nowhere to go.
 * @param compact smaller buttons and gaps, so five of them fit from 320 dp.
 * @param playModifier applied to the middle button only, for instance to give it the initial focus.
 * @param decoration applied to every button with its current shape.
 */
@Composable
fun JchuPlayerTransport(
    isPlaying: Boolean,
    playPause: JchuPlayerAction,
    rewind: JchuPlayerAction,
    forward: JchuPlayerAction,
    modifier: Modifier = Modifier,
    previous: JchuPlayerAction? = null,
    next: JchuPlayerAction? = null,
    compact: Boolean = false,
    container: Color = Color.Black.copy(alpha = 0.45f),
    content: Color = Color.White,
    playModifier: Modifier = Modifier,
    decoration: @Composable Modifier.(Shape) -> Modifier = { this }
) {
    val side = if (compact) 48.dp else 56.dp

    @Composable
    fun round(
        action: JchuPlayerAction,
        size: Dp = side,
        iconSize: Dp = 28.dp,
        buttonModifier: Modifier = Modifier,
        squared: Boolean = false
    ) {
        JchuPlayerButton(
            onClick = action.onClick,
            size = size,
            modifier = buttonModifier,
            enabled = action.enabled,
            squared = squared,
            container = container,
            content = content,
            decoration = decoration
        ) { ActionIcon(action, iconSize) }
    }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        previous?.let { round(it) }
        round(rewind)
        round(playPause, if (compact) 76.dp else 88.dp, 48.dp, playModifier, squared = isPlaying)
        round(forward)
        next?.let { round(it) }
    }
}

/**
 * The transport of an audio player as one button group across the width: play is the wide one, filled with
 * [playContainer], and its corners change between paused and playing.
 *
 * @param isBusy shows a loading indicator in place of the play icon.
 * @param narrow tighter gaps between the buttons.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun JchuPlayerTransportGroup(
    isPlaying: Boolean,
    previous: JchuPlayerAction,
    rewind: JchuPlayerAction,
    playPause: JchuPlayerAction,
    forward: JchuPlayerAction,
    next: JchuPlayerAction,
    playContainer: Color,
    playContent: Color,
    modifier: Modifier = Modifier,
    isBusy: Boolean = false,
    narrow: Boolean = false,
    container: Color = Color.White.copy(alpha = 0.12f),
    content: Color = Color.White,
    playModifier: Modifier = Modifier,
    decoration: @Composable Modifier.(Shape) -> Modifier = { this }
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(if (narrow) 4.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        @Composable
        fun side(action: JchuPlayerAction) {
            JchuPlayerButton(
                onClick = action.onClick,
                size = 56.dp,
                modifier = Modifier.weight(1f),
                enabled = action.enabled,
                container = container,
                content = content,
                fillWidth = true,
                decoration = decoration
            ) { ActionIcon(action, 30.dp) }
        }
        side(previous)
        side(rewind)
        JchuPlayerButton(
            onClick = playPause.onClick,
            size = 72.dp,
            modifier = Modifier.weight(1.6f).then(playModifier),
            enabled = playPause.enabled,
            squared = isPlaying,
            container = playContainer,
            content = playContent,
            fillWidth = true,
            decoration = decoration
        ) {
            if (isBusy) {
                LoadingIndicator(Modifier.size(40.dp), color = playContent)
            } else {
                ActionIcon(playPause, 40.dp)
            }
        }
        side(forward)
        side(next)
    }
}

/** A toggle or action above the transport: filled with [activeContainer], and squared, while [on]. */
@Composable
fun JchuPlayerToggleButton(
    on: Boolean,
    onClick: () -> Unit,
    activeContainer: Color,
    activeContent: Color,
    modifier: Modifier = Modifier,
    content: Color = Color.White.copy(alpha = 0.8f),
    decoration: @Composable Modifier.(Shape) -> Modifier = { this },
    icon: @Composable () -> Unit
) {
    JchuPlayerButton(
        onClick = onClick,
        size = 48.dp,
        modifier = modifier.semantics { selected = on },
        squared = on,
        container = if (on) activeContainer else Color.Transparent,
        content = if (on) activeContent else content,
        decoration = decoration,
        icon = icon
    )
}
