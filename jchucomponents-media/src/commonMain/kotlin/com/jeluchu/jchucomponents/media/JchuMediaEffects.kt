package com.jeluchu.jchucomponents.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable

/**
 * Picture-in-picture. [isSupported] is false when the device, the OS version or the app (on Android the activity needs
 * `android:supportsPictureInPicture="true"`) cannot do it, so hide your button then. On iOS it is false: the native controls
 * of [JchuVideoPlayer] already include the system button, but PiP cannot be started from your own controls.
 */
@Stable
class JchuPictureInPicture internal constructor(
    val isSupported: Boolean,
    private val action: () -> Unit
) {
    /** Sends the app to picture-in-picture. Does nothing when [isSupported] is false. */
    fun enter() {
        if (isSupported) action()
    }
}

@Composable
expect fun rememberJchuPictureInPicture(): JchuPictureInPicture

/**
 * While it is in the composition, forces landscape and hides the system bars (Android). On iOS orientation is decided by the
 * host app, so it does nothing there.
 *
 * On Android, declare `android:configChanges="orientation|screenSize|screenLayout|smallestScreenSize"` on the activity.
 * Otherwise forcing landscape recreates it: the video starts over, and an edge-to-edge app can be left with black strips
 * behind the system bars after leaving the screen.
 */
@Composable
expect fun JchuLandscapeImmersiveEffect()
