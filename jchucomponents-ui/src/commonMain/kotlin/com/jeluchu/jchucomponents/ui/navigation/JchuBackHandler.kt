package com.jeluchu.jchucomponents.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState

/**
 * Calls [onBack] when the person goes back while [enabled]: the button or the gesture on Android, the swipe from the
 * edge on iOS and the Escape key on desktop and web.
 *
 * Enable it only while there is something to undo inside the screen. Otherwise it takes the gesture from the
 * navigation, and with it the animation to leave the screen.
 */
@Composable
expect fun JchuBackHandler(enabled: Boolean = true, onBack: () -> Unit)

/** For the platforms without a handler of their own. Does nothing where no window dispatches the gesture. */
@Composable
internal fun NavigationEventBackHandler(enabled: Boolean, onBack: () -> Unit) {
    if (LocalNavigationEventDispatcherOwner.current == null) return
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = enabled,
        onBackCompleted = onBack
    )
}
