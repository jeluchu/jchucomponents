package com.jeluchu.jchucomponents.media

import androidx.compose.runtime.Composable

// iOS already keeps the screen on during video playback and pauses it in the background.
@Composable
internal actual fun videoScreenLifecycle(player: JchuMediaPlayer): Boolean = false

// There is no landscape mode to leave first, so the host keeps the gesture and its animation to leave the screen.
@Composable
internal actual fun VideoBackHandler(onBack: () -> Unit) = Unit

internal actual val canToggleLandscape: Boolean = false
