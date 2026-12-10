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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Texts used as content descriptions (for screen readers) by the player controls. The defaults are English; pass your own to
 * translate them.
 */
data class JchuPlayerLabels(
    val play: String = "Play",
    val pause: String = "Pause",
    val previous: String = "Previous",
    val next: String = "Next",
    val back: String = "Back",
    val skipBack: String = "Rewind",
    val skipForward: String = "Forward",
    val mute: String = "Mute",
    val unmute: String = "Unmute",
    val fullScreen: String = "Full screen",
    val exitFullScreen: String = "Exit full screen",
    val pictureInPicture: String = "Picture in picture",
    val repeat: String = "Repeat"
)

/**
 * Material 3 Expressive controls to draw on top of a video, with the layout most players have:
 * - Top: a back button ([onBack]), the [title] (or the title of the current playlist item), and picture-in-picture
 *   ([pictureInPicture], only when supported) and full screen ([onToggleFullScreen]) buttons.
 * - Center: previous and next (for playlists), skip back and forward by [skipMillis], and play/pause, whose shape morphs
 *   when toggled.
 * - Bottom: a seek bar with the position and duration, the speed button and a mute button.
 *
 * Every button is optional: the back, picture-in-picture and full screen buttons only appear when you pass them. Tap the
 * video to show or hide the controls; they hide by themselves after [autoHideMillis] while playing. It shows a loading
 * indicator while buffering and the error, if any. Gradients only cover the top and the bottom, so the picture stays
 * visible. It follows the surrounding `MaterialTheme`.
 *
 * Use it as the `controls` of [JchuVideoPlayer]:
 *
 * ```
 * JchuVideoPlayer(player, controls = { JchuPlayerControls(player, title = "My video", onBack = ::goBack) })
 * ```
 *
 * @param showError show the playback error over the video; turn it off to draw your own (read [JchuMediaPlayer.error]).
 * @param skipMillis how far the skip buttons move; 5, 10 and 30 seconds have a matching icon (others show the 10 s one).
 * @param icons icons of the buttons.
 * @param windowInsets space the buttons keep away from, such as `WindowInsets.safeDrawing` on a full screen video;
 *   the gradients still reach the edges.
 * @param topActions extra buttons in the top bar.
 */
@Composable
fun BoxScope.JchuPlayerControls(
    player: JchuMediaPlayer,
    modifier: Modifier = Modifier,
    title: String? = null,
    onBack: (() -> Unit)? = null,
    onToggleFullScreen: (() -> Unit)? = null,
    isFullScreen: Boolean = false,
    pictureInPicture: JchuPictureInPicture? = null,
    skipMillis: Long = 10_000L,
    autoHideMillis: Long = 4_000L,
    showError: Boolean = true,
    labels: JchuPlayerLabels = JchuPlayerLabels(),
    icons: JchuPlayerIcons = JchuPlayerDefaults.icons(skipMillis),
    windowInsets: WindowInsets = WindowInsets(0),
    topActions: @Composable RowScope.() -> Unit = {}
) {
    var visible by remember { mutableStateOf(true) }
    var interactions by remember { mutableStateOf(0) }

    LaunchedEffect(visible, player.isPlaying, interactions) {
        if (visible && player.isPlaying) {
            delay(autoHideMillis)
            visible = false
        }
    }

    // The end of the video brings the controls back, so there is a way to replay or leave.
    LaunchedEffect(player.state) {
        if (player.state == JchuPlaybackState.Ended) visible = true
    }

    BoxWithConstraints(
        modifier =
            modifier
                .matchParentSize()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    visible = !visible
                }
    ) {
        val compact = maxHeight < COMPACT_HEIGHT

        AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top bar: back, title and window actions over a gradient that fades into the video.
                Row(
                    modifier =
                        Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.7f), Color.Transparent)))
                            .windowInsetsPadding(windowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                            .padding(start = 8.dp, end = 8.dp, top = if (compact) 4.dp else 8.dp, bottom = if (compact) 4.dp else 32.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(icons.back, contentDescription = labels.back, tint = Color.White)
                        }
                    }
                    Text(
                        text = title ?: player.currentItem?.title.orEmpty(),
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    topActions()
                    if (pictureInPicture?.isSupported == true) {
                        IconButton(onClick = {
                            interactions++
                            pictureInPicture.enter()
                        }) { Icon(icons.pictureInPicture, contentDescription = labels.pictureInPicture, tint = Color.White) }
                    }
                    if (onToggleFullScreen != null) {
                        IconButton(onClick = {
                            interactions++
                            onToggleFullScreen()
                        }) {
                            Icon(
                                imageVector = if (isFullScreen) icons.exitFullScreen else icons.fullScreen,
                                contentDescription = if (isFullScreen) labels.exitFullScreen else labels.fullScreen,
                                tint = Color.White
                            )
                        }
                    }
                }

                // Center: transport controls.
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (player.itemCount > 1) {
                        IconButton(colors = overlayIconButtonColors(), onClick = {
                            interactions++
                            player.previous()
                        }, enabled = player.hasPrevious || player.positionMs > 0L) {
                            Icon(icons.previous, contentDescription = labels.previous, tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                    }
                    IconButton(colors = overlayIconButtonColors(), onClick = {
                        interactions++
                        player.seekTo(player.positionMs - skipMillis)
                    }) { Icon(icons.skipBack, contentDescription = labels.skipBack, tint = Color.White, modifier = Modifier.size(36.dp)) }
                    JchuPlayPauseButton(player, labels = labels, icons = icons, onClick = { interactions++ })
                    IconButton(colors = overlayIconButtonColors(), onClick = {
                        interactions++
                        player.seekTo((player.positionMs + skipMillis).coerceAtMost(player.durationMs.takeIf { it > 0 } ?: Long.MAX_VALUE))
                    }) { Icon(icons.skipForward, contentDescription = labels.skipForward, tint = Color.White, modifier = Modifier.size(36.dp)) }
                    if (player.itemCount > 1) {
                        IconButton(colors = overlayIconButtonColors(), onClick = {
                            interactions++
                            player.next()
                        }, enabled = player.hasNext) {
                            Icon(icons.next, contentDescription = labels.next, tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                    }
                }

                // Bottom: seek bar with times, speed and mute, over a gradient.
                val speedButton: @Composable () -> Unit = { JchuSpeedButton(player, onClick = { interactions++ }) }
                val muteButton: @Composable () -> Unit = {
                    JchuMuteButton(player, labels = labels, tint = Color.White, icons = icons, onClick = { interactions++ })
                }
                Column(
                    modifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))))
                            .windowInsetsPadding(windowInsets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                            .padding(
                                start = 16.dp,
                                end = if (compact) 4.dp else 16.dp,
                                top = if (compact) 4.dp else 40.dp,
                                bottom = if (compact) 4.dp else 8.dp
                            )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(formatMillis(player.positionMs), style = MaterialTheme.typography.labelLarge, color = Color.White)
                        JchuSeekBar(player, modifier = Modifier.weight(1f), onInteraction = { interactions++ }, contentColor = Color.White)
                        Text(formatMillis(player.durationMs), style = MaterialTheme.typography.labelLarge, color = Color.White)
                        if (compact) {
                            speedButton()
                            muteButton()
                        }
                    }
                    if (!compact) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            speedButton()
                            muteButton()
                        }
                    }
                }
            }
        }

        if (player.state == JchuPlaybackState.Buffering) {
            LoadingIndicator(modifier = Modifier.align(Alignment.Center).size(48.dp), color = Color.White)
        }
        player.error?.takeIf { showError }?.let {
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

@Composable
private fun overlayIconButtonColors() =
    IconButtonDefaults.iconButtonColors(
        containerColor = Color.Black.copy(alpha = 0.4f),
        contentColor = Color.White,
        disabledContainerColor = Color.Black.copy(alpha = 0.2f),
        disabledContentColor = Color.White.copy(alpha = 0.4f)
    )

/**
 * Material 3 Expressive bar for audio (or any player without a surface): play/pause, seek bar, times and speed.
 * Put it in a card, a bottom bar or wherever fits.
 */
@Composable
fun JchuAudioPlayerBar(
    player: JchuMediaPlayer,
    modifier: Modifier = Modifier,
    title: String? = null,
    labels: JchuPlayerLabels = JchuPlayerLabels(),
    icons: JchuPlayerIcons = JchuPlayerDefaults.icons()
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
                JchuRepeatButton(player, icons = icons)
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
                        Icon(icons.previous, contentDescription = labels.previous, modifier = Modifier.size(32.dp))
                    }
                }
                JchuPlayPauseButton(player, labels = labels, icons = icons, containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
                if (player.itemCount > 1) {
                    IconButton(onClick = { player.next() }, enabled = player.hasNext) {
                        Icon(icons.next, contentDescription = labels.next, modifier = Modifier.size(32.dp))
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
    labels: JchuPlayerLabels = JchuPlayerLabels(),
    icons: JchuPlayerIcons = JchuPlayerDefaults.icons(),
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
                imageVector = if (player.isPlaying) icons.pause else icons.play,
                contentDescription = if (player.isPlaying) labels.pause else labels.play,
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
    modifier: Modifier = Modifier,
    icons: JchuPlayerIcons = JchuPlayerDefaults.icons()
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
            imageVector = if (player.repeatMode == JchuRepeatMode.One) icons.repeatOne else icons.repeat,
            contentDescription = "Repeat ${player.repeatMode.name}",
            tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Toggles between full volume and silence. Shows the speaker icon that matches the current state. */
@Composable
fun JchuMuteButton(
    player: JchuMediaPlayer,
    modifier: Modifier = Modifier,
    labels: JchuPlayerLabels = JchuPlayerLabels(),
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    icons: JchuPlayerIcons = JchuPlayerDefaults.icons(),
    onClick: () -> Unit = {}
) {
    val muted = player.volume == 0f
    IconButton(
        onClick = {
            onClick()
            player.volume = if (muted) 1f else 0f
        },
        modifier = modifier
    ) {
        Icon(
            imageVector = if (muted) icons.unmute else icons.mute,
            contentDescription = if (muted) labels.unmute else labels.mute,
            tint = tint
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

private val COMPACT_HEIGHT = 280.dp

internal fun formatMillis(millis: Long): String {
    val totalSeconds = (millis / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}
