package com.jeluchu.jchucomponents.media

import androidx.compose.runtime.Composable

/**
 * Keeps the screen on while [player] plays and pauses it when the app is no longer visible.
 * Returns true while the app is in picture-in-picture.
 */
@Composable
internal expect fun videoScreenLifecycle(player: JchuMediaPlayer): Boolean

@Composable
internal expect fun VideoBackHandler(onBack: () -> Unit)

/** Whether [JchuLandscapeImmersiveEffect] does something on this platform. */
internal expect val canToggleLandscape: Boolean
