package com.jeluchu.jchucomponents.media

import androidx.compose.runtime.Composable

// iOS already keeps the screen on during video playback and pauses it in the background.
@Composable
internal actual fun videoScreenLifecycle(player: JchuMediaPlayer): Boolean = false

@Composable
internal actual fun VideoBackHandler(onBack: () -> Unit) = Unit

internal actual val canToggleLandscape: Boolean = false
