@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.jeluchu.jchucomponents.media

import androidx.compose.ui.text.TextStyle
import androidx.compose.material3.LocalTextStyle
import com.jeluchu.jchucomponents.ui.composables.features.JchuFeature
import com.jeluchu.jchucomponents.ui.composables.features.JchuFeatureState
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.foundation.layout.Spacer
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
    val repeat: String = "Repeat",
    val seekBar: String = "Seek bar"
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
 * @param features which functions show, and which are premium.
 * @param colors colors of the controls.
 * @param onLockedClick a premium function was pressed; open the app's subscription screen from here.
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
    topActions: @Composable RowScope.() -> Unit = {},
    features: JchuPlayerFeatures = JchuPlayerFeatures(),
    colors: JchuPlayerColors = JchuPlayerColors(),
    typography: JchuPlayerTypography = JchuPlayerTypography(),
    onLockedClick: (JchuPlayerFeature) -> Unit = {}
) {
    var visible by remember { mutableStateOf(true) }
    var interactions by remember { mutableStateOf(0) }

    val content = colors.content.takeOrElse { Color.White }
    val scrim = colors.scrim.takeOrElse { Color.Black }
    val locked: @Composable (JchuFeatureState, JchuPlayerFeature, String, @Composable () -> Unit) -> Unit =
        { state, feature, label, button ->
            JchuFeature(
                state = state,
                lockIcon = icons.lock,
                label = label,
                onLockedClick = {
                    interactions++
                    onLockedClick(feature)
                },
                lockContainerColor = colors.lockContainer,
                lockContentColor = colors.lockContent,
                content = button
            )
        }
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
                            .background(Brush.verticalGradient(listOf(scrim.copy(alpha = 0.7f), Color.Transparent)))
                            .windowInsetsPadding(windowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                            .padding(start = 8.dp, end = 8.dp, top = if (compact) 4.dp else 8.dp, bottom = if (compact) 4.dp else 32.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBack != null && features.showBack) {
                        IconButton(onClick = onBack) {
                            Icon(icons.back, contentDescription = labels.back, tint = content)
                        }
                    }
                    Text(
                        text = if (features.showTitle) title ?: player.currentItem?.title.orEmpty() else "",
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                        style = MaterialTheme.typography.titleMedium.merge(typography.title),
                        color = content,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    topActions()
                    if (pictureInPicture?.isSupported == true) {
                        locked(features.pictureInPicture, JchuPlayerFeature.PictureInPicture, labels.pictureInPicture) {
                            IconButton(onClick = {
                                interactions++
                                pictureInPicture.enter()
                            }) { Icon(icons.pictureInPicture, contentDescription = labels.pictureInPicture, tint = content) }
                        }
                    }
                    if (onToggleFullScreen != null) {
                        val label = if (isFullScreen) labels.exitFullScreen else labels.fullScreen
                        locked(features.fullScreen, JchuPlayerFeature.FullScreen, label) {
                            IconButton(onClick = {
                                interactions++
                                onToggleFullScreen()
                            }) {
                                Icon(
                                    imageVector = if (isFullScreen) icons.exitFullScreen else icons.fullScreen,
                                    contentDescription = label,
                                    tint = content
                                )
                            }
                        }
                    }
                }

                // Center: transport controls.
                val transportColors = overlayIconButtonColors(colors.buttonContainer, content)
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (player.itemCount > 1) {
                        locked(features.previousNext, JchuPlayerFeature.PreviousNext, labels.previous) {
                            IconButton(colors = transportColors, onClick = {
                                interactions++
                                player.previous()
                            }, enabled = player.hasPrevious || player.positionMs > 0L) {
                                Icon(icons.previous, contentDescription = labels.previous, modifier = Modifier.size(32.dp))
                            }
                        }
                    }
                    locked(features.skip, JchuPlayerFeature.Skip, labels.skipBack) {
                        IconButton(colors = transportColors, onClick = {
                            interactions++
                            player.seekTo(player.positionMs - skipMillis)
                        }) { Icon(icons.skipBack, contentDescription = labels.skipBack, modifier = Modifier.size(36.dp)) }
                    }
                    if (features.showPlayPause) {
                        JchuPlayPauseButton(
                            player,
                            containerColor = colors.playContainer.takeOrElse { MaterialTheme.colorScheme.primaryContainer },
                            contentColor = colors.playContent.takeOrElse { MaterialTheme.colorScheme.onPrimaryContainer },
                            labels = labels,
                            icons = icons,
                            onClick = { interactions++ }
                        )
                    }
                    locked(features.skip, JchuPlayerFeature.Skip, labels.skipForward) {
                        IconButton(colors = transportColors, onClick = {
                            interactions++
                            player.seekTo((player.positionMs + skipMillis).coerceAtMost(player.durationMs.takeIf { it > 0 } ?: Long.MAX_VALUE))
                        }) { Icon(icons.skipForward, contentDescription = labels.skipForward, modifier = Modifier.size(36.dp)) }
                    }
                    if (player.itemCount > 1) {
                        locked(features.previousNext, JchuPlayerFeature.PreviousNext, labels.next) {
                            IconButton(colors = transportColors, onClick = {
                                interactions++
                                player.next()
                            }, enabled = player.hasNext) {
                                Icon(icons.next, contentDescription = labels.next, modifier = Modifier.size(32.dp))
                            }
                        }
                    }
                }

                // Bottom: seek bar with times, speed and mute, over a gradient.
                val speedButton: @Composable () -> Unit = {
                    locked(features.speed, JchuPlayerFeature.Speed, "${player.speed}x") {
                        JchuSpeedButton(player, speeds = features.speeds, contentColor = content, onClick = { interactions++ }, textStyle = typography.speed)
                    }
                }
                val muteButton: @Composable () -> Unit = {
                    locked(features.mute, JchuPlayerFeature.Mute, labels.mute) {
                        JchuMuteButton(player, labels = labels, tint = content, icons = icons, onClick = { interactions++ })
                    }
                }
                Column(
                    modifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, scrim.copy(alpha = 0.75f))))
                            .windowInsetsPadding(windowInsets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                            .padding(
                                start = 16.dp,
                                end = if (compact) 4.dp else 16.dp,
                                top = if (compact) 4.dp else 40.dp,
                                bottom = if (compact) 4.dp else 8.dp
                            )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (features.showTime) {
                            Text(formatMillis(player.positionMs), style = MaterialTheme.typography.labelLarge.merge(typography.time), color = content)
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            locked(features.seekBar, JchuPlayerFeature.SeekBar, labels.seekBar) {
                                JchuSeekBar(player, onInteraction = { interactions++ }, contentColor = content)
                            }
                        }
                        if (features.showTime) {
                            Text(formatMillis(player.durationMs), style = MaterialTheme.typography.labelLarge.merge(typography.time), color = content)
                        }
                        if (compact) {
                            speedButton()
                            muteButton()
                        }
                    }
                    if (!compact) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            speedButton()
                            Spacer(Modifier.weight(1f))
                            muteButton()
                        }
                    }
                }
            }
        }

        if (player.state == JchuPlaybackState.Buffering) {
            LoadingIndicator(modifier = Modifier.align(Alignment.Center).size(48.dp), color = content)
        }
        player.error?.takeIf { showError }?.let {
            Surface(
                modifier = Modifier.align(Alignment.TopCenter).padding(12.dp),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Text(
                    text = it,
                    modifier = Modifier.padding(12.dp),
                    style = LocalTextStyle.current.merge(typography.error),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
private fun overlayIconButtonColors(
    container: Color,
    content: Color
) = IconButtonDefaults.iconButtonColors(
    containerColor = container.takeOrElse { Color.Black.copy(alpha = 0.4f) },
    contentColor = content,
    disabledContainerColor = container.takeOrElse { Color.Black.copy(alpha = 0.4f) }.copy(alpha = 0.2f),
    disabledContentColor = content.copy(alpha = 0.4f)
)

/**
 * Material 3 Expressive bar for audio (or any player without a surface): play/pause, seek bar, times and speed.
 * Put it in a card, a bottom bar or wherever fits.
 *
 * @param features which functions show, and which are premium.
 * @param colors `background`, `content`, `playContainer`, `playContent` and the padlock.
 * @param onLockedClick a premium function was pressed; open the app's subscription screen from here.
 */
@Composable
fun JchuAudioPlayerBar(
    player: JchuMediaPlayer,
    modifier: Modifier = Modifier,
    title: String? = null,
    labels: JchuPlayerLabels = JchuPlayerLabels(),
    icons: JchuPlayerIcons = JchuPlayerDefaults.icons(),
    features: JchuPlayerFeatures = JchuPlayerFeatures(),
    colors: JchuPlayerColors = JchuPlayerColors(),
    typography: JchuPlayerTypography = JchuPlayerTypography(),
    onLockedClick: (JchuPlayerFeature) -> Unit = {}
) {
    val content = colors.content.takeOrElse { MaterialTheme.colorScheme.onSurface }
    val secondary = colors.content.takeOrElse { MaterialTheme.colorScheme.onSurfaceVariant }
    val locked: @Composable (JchuFeatureState, JchuPlayerFeature, String, @Composable () -> Unit) -> Unit =
        { state, feature, label, button ->
            JchuFeature(
                state = state,
                lockIcon = icons.lock,
                label = label,
                onLockedClick = { onLockedClick(feature) },
                lockContainerColor = colors.lockContainer,
                lockContentColor = colors.lockContent,
                content = button
            )
        }
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.background.takeOrElse { MaterialTheme.colorScheme.surfaceContainerHigh },
        contentColor = content
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    if (features.showTitle) {
                        (player.currentItem?.title ?: title)?.let { Text(it, style = MaterialTheme.typography.titleMedium.merge(typography.title), maxLines = 1) }
                        player.currentItem?.artist?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall.merge(typography.subtitle), maxLines = 1, color = secondary)
                        }
                    }
                    if (features.showTime) {
                        Text(
                            "${formatMillis(player.positionMs)} / ${formatMillis(player.durationMs)}",
                            style = MaterialTheme.typography.labelLarge.merge(typography.time),
                            color = secondary
                        )
                    }
                }
                locked(features.repeat, JchuPlayerFeature.Repeat, labels.repeat) { JchuRepeatButton(player, icons = icons) }
                locked(features.speed, JchuPlayerFeature.Speed, "${player.speed}x") {
                    JchuSpeedButton(player, tonal = true, speeds = features.speeds, textStyle = typography.speed)
                }
            }
            locked(features.seekBar, JchuPlayerFeature.SeekBar, labels.seekBar) {
                JchuSeekBar(player, contentColor = colors.content.takeOrElse { MaterialTheme.colorScheme.primary })
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (player.itemCount > 1) {
                    locked(features.previousNext, JchuPlayerFeature.PreviousNext, labels.previous) {
                        IconButton(onClick = { player.previous() }, enabled = player.hasPrevious || player.positionMs > 0L) {
                            Icon(icons.previous, contentDescription = labels.previous, modifier = Modifier.size(32.dp))
                        }
                    }
                }
                if (features.showPlayPause) {
                    JchuPlayPauseButton(
                        player,
                        labels = labels,
                        icons = icons,
                        containerColor = colors.playContainer.takeOrElse { MaterialTheme.colorScheme.primary },
                        contentColor = colors.playContent.takeOrElse { MaterialTheme.colorScheme.onPrimary }
                    )
                }
                if (player.itemCount > 1) {
                    locked(features.previousNext, JchuPlayerFeature.PreviousNext, labels.next) {
                        IconButton(onClick = { player.next() }, enabled = player.hasNext) {
                            Icon(icons.next, contentDescription = labels.next, modifier = Modifier.size(32.dp))
                        }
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

/** Button that cycles the playback speed through [speeds]. */
@Composable
fun JchuSpeedButton(
    player: JchuMediaPlayer,
    modifier: Modifier = Modifier,
    tonal: Boolean = false,
    speeds: List<Float> = listOf(1f, 1.5f, 2f, 0.5f),
    contentColor: Color = Color.White,
    onClick: () -> Unit = {},
    textStyle: TextStyle = TextStyle.Default
) {
    val next = {
        onClick()
        if (speeds.isNotEmpty()) player.speed = speeds[(speeds.indexOfFirst { it == player.speed } + 1).mod(speeds.size)]
    }
    if (tonal) {
        FilledTonalButton(onClick = next, modifier = modifier) { Text("${player.speed}x", style = LocalTextStyle.current.merge(textStyle)) }
    } else {
        FilledTonalButton(
            onClick = next,
            modifier = modifier,
            colors =
                androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                    containerColor = contentColor.copy(alpha = 0.2f),
                    contentColor = contentColor
                )
        ) { Text("${player.speed}x", style = LocalTextStyle.current.merge(textStyle)) }
    }
}

private val COMPACT_HEIGHT = 280.dp

internal fun formatMillis(millis: Long): String {
    val totalSeconds = (millis / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}
