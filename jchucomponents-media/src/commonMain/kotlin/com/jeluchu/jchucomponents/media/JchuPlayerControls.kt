@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.jeluchu.jchucomponents.media

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private const val SKIP_MS = 10_000L

/**
 * Material 3 Expressive controls to draw on top of a video: play/pause (its shape morphs when toggled), skip back and
 * forward, a seek bar with times, and a speed button. Tap the video to show or hide them; they hide by themselves after
 * [autoHideMillis] while playing. Shows a loading indicator while buffering and the error, if any.
 *
 * Use it as the `controls` of [JchuVideoPlayer]. It follows the surrounding `MaterialTheme`.
 *
 * ```
 * JchuVideoPlayer(player, controls = { JchuPlayerControls(player) })
 * ```
 */
@Composable
fun BoxScope.JchuPlayerControls(
    player: JchuMediaPlayer,
    modifier: Modifier = Modifier,
    autoHideMillis: Long = 3_000L
) {
    var visible by remember { mutableStateOf(true) }
    var interactions by remember { mutableStateOf(0) }

    LaunchedEffect(visible, player.isPlaying, interactions) {
        if (visible && player.isPlaying) {
            delay(autoHideMillis)
            visible = false
        }
    }

    Box(
        modifier =
            modifier
                .matchParentSize()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    visible = !visible
                }
    ) {
        AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.fillMaxSize()) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.35f), Color.Black.copy(alpha = 0.6f))))
            ) {
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (player.itemCount > 1) {
                        IconButton(onClick = {
                            interactions++
                            player.previous()
                        }, enabled = player.hasPrevious || player.positionMs > 0L) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                    }
                    IconButton(onClick = {
                        interactions++
                        player.seekTo(player.positionMs - SKIP_MS)
                    }) { Icon(Icons.Rounded.Replay10, contentDescription = "Back 10 seconds", tint = Color.White, modifier = Modifier.size(32.dp)) }
                    JchuPlayPauseButton(player, onClick = { interactions++ })
                    IconButton(onClick = {
                        interactions++
                        player.seekTo((player.positionMs + SKIP_MS).coerceAtMost(player.durationMs.takeIf { it > 0 } ?: Long.MAX_VALUE))
                    }) { Icon(Icons.Rounded.Forward10, contentDescription = "Forward 10 seconds", tint = Color.White, modifier = Modifier.size(32.dp)) }
                    if (player.itemCount > 1) {
                        IconButton(onClick = {
                            interactions++
                            player.next()
                        }, enabled = player.hasNext) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                    }
                }
                player.currentItem?.title?.let {
                    Text(
                        it,
                        modifier = Modifier.align(Alignment.TopStart).padding(16.dp),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1
                    )
                }

                Column(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
                    JchuSeekBar(player, onInteraction = { interactions++ }, contentColor = Color.White)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${formatMillis(player.positionMs)} / ${formatMillis(player.durationMs)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                        JchuSpeedButton(player, onClick = { interactions++ })
                    }
                }
            }
        }

        if (player.state == JchuPlaybackState.Buffering) {
            LoadingIndicator(modifier = Modifier.align(Alignment.Center).size(48.dp), color = Color.White)
        }
        player.error?.let {
            Surface(
                modifier = Modifier.align(Alignment.TopCenter).padding(12.dp),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Text(it, modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
    }
}

/**
 * Material 3 Expressive bar for audio (or any player without a surface): play/pause, seek bar, times and speed.
 * Put it in a card, a bottom bar or wherever fits.
 */
@Composable
fun JchuAudioPlayerBar(
    player: JchuMediaPlayer,
    modifier: Modifier = Modifier,
    title: String? = null
) {
    Surface(modifier = modifier, shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    (player.currentItem?.title ?: title)?.let { Text(it, style = MaterialTheme.typography.titleMedium, maxLines = 1) }
                    player.currentItem?.artist?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        "${formatMillis(player.positionMs)} / ${formatMillis(player.durationMs)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                JchuRepeatButton(player)
                JchuSpeedButton(player, tonal = true)
            }
            JchuSeekBar(player)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (player.itemCount > 1) {
                    IconButton(onClick = { player.previous() }, enabled = player.hasPrevious || player.positionMs > 0L) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(32.dp))
                    }
                }
                JchuPlayPauseButton(player, containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
                if (player.itemCount > 1) {
                    IconButton(onClick = { player.next() }, enabled = player.hasNext) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next", modifier = Modifier.size(32.dp))
                    }
                }
            }
        }
    }
}

/** Play/pause toggle with the Material 3 Expressive shape morph. Buffering shows a loading indicator instead of the icon. */
@Composable
fun JchuPlayPauseButton(
    player: JchuMediaPlayer,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    onClick: () -> Unit = {}
) {
    FilledIconToggleButton(
        checked = player.isPlaying,
        onCheckedChange = {
            onClick()
            player.togglePlayPause()
        },
        modifier = modifier.size(IconButtonDefaults.mediumContainerSize()),
        shapes = IconButtonDefaults.toggleableShapes(),
        colors =
            IconButtonDefaults.filledIconToggleButtonColors(
                containerColor = containerColor,
                contentColor = contentColor,
                checkedContainerColor = containerColor,
                checkedContentColor = contentColor
            )
    ) {
        if (player.state == JchuPlaybackState.Buffering && !player.isPlaying) {
            LoadingIndicator(modifier = Modifier.size(28.dp), color = contentColor)
        } else {
            Icon(
                imageVector = if (player.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (player.isPlaying) "Pause" else "Play",
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

/** Seek bar bound to [player]: dragging seeks when released. */
@Composable
fun JchuSeekBar(
    player: JchuMediaPlayer,
    modifier: Modifier = Modifier,
    contentColor: Color = MaterialTheme.colorScheme.primary,
    onInteraction: () -> Unit = {}
) {
    var dragging by remember { mutableStateOf<Float?>(null) }
    val duration = player.durationMs.coerceAtLeast(1L).toFloat()
    Slider(
        value = dragging ?: player.positionMs.toFloat().coerceIn(0f, duration),
        onValueChange = {
            onInteraction()
            dragging = it
        },
        onValueChangeFinished = {
            dragging?.let { player.seekTo(it.toLong()) }
            dragging = null
        },
        valueRange = 0f..duration,
        modifier = modifier.fillMaxWidth(),
        enabled = player.durationMs > 0L,
        colors =
            androidx.compose.material3.SliderDefaults.colors(
                thumbColor = contentColor,
                activeTrackColor = contentColor,
                inactiveTrackColor = contentColor.copy(alpha = 0.3f)
            )
    )
}

/** Button that cycles [JchuMediaPlayer.repeatMode] through off, repeat one and repeat all. */
@Composable
fun JchuRepeatButton(
    player: JchuMediaPlayer,
    modifier: Modifier = Modifier
) {
    val active = player.repeatMode != JchuRepeatMode.Off
    IconButton(
        onClick = {
            player.repeatMode =
                when (player.repeatMode) {
                    JchuRepeatMode.Off -> JchuRepeatMode.All
                    JchuRepeatMode.All -> JchuRepeatMode.One
                    JchuRepeatMode.One -> JchuRepeatMode.Off
                }
        },
        modifier = modifier
    ) {
        Icon(
            imageVector = if (player.repeatMode == JchuRepeatMode.One) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
            contentDescription = "Repeat ${player.repeatMode.name}",
            tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Button that cycles the playback speed through 1x, 1.5x, 2x and 0.5x. */
@Composable
fun JchuSpeedButton(
    player: JchuMediaPlayer,
    modifier: Modifier = Modifier,
    tonal: Boolean = false,
    onClick: () -> Unit = {}
) {
    val speeds = listOf(1f, 1.5f, 2f, 0.5f)
    val next = {
        onClick()
        player.speed = speeds[(speeds.indexOfFirst { it == player.speed } + 1).mod(speeds.size)]
    }
    if (tonal) {
        FilledTonalButton(onClick = next, modifier = modifier) { Text("${player.speed}x") }
    } else {
        FilledTonalButton(
            onClick = next,
            modifier = modifier,
            colors =
                androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                    containerColor = Color.White.copy(alpha = 0.2f),
                    contentColor = Color.White
                )
        ) { Text("${player.speed}x") }
    }
}

internal fun formatMillis(millis: Long): String {
    val totalSeconds = (millis / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}
