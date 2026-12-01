package com.jeluchu.jchucomponents.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberJchuPictureInPicture(): JchuPictureInPicture = remember { JchuPictureInPicture(isSupported = false) {} }

@Composable
actual fun JchuLandscapeImmersiveEffect() = Unit
