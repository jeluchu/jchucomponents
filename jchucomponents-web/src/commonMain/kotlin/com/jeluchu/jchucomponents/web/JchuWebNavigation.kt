package com.jeluchu.jchucomponents.web

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import com.jeluchu.jchucomponents.navigation3.JchuWebRoute
import com.jeluchu.jchucomponents.navigation3.extensions.back

private const val DURATION = 350

/**
 * The web screen as a destination: it rises over the screen that opens it and goes down when closed.
 *
 * ```
 * entryProvider = entryProvider {
 *     jchuWebEntry(backStack)
 * }
 * ```
 *
 * @param screen The screen of a page, to set its colors, fonts or functions.
 */
fun EntryProviderScope<NavKey>.jchuWebEntry(
    backStack: NavBackStack<NavKey>,
    screen: @Composable (route: JchuWebRoute, onBack: () -> Unit) -> Unit = { route, onBack ->
        JchuWebScreen(url = route.url, onBack = onBack, title = route.title)
    },
) {
    entry<JchuWebRoute>(metadata = webTransitions()) { route ->
        screen(route) { backStack.back() }
    }
}

private fun webTransitions(): Map<String, Any> {
    val close = {
        // The screen below stays still while the page leaves.
        EnterTransition.None togetherWith
            slideOutVertically(tween(DURATION, easing = FastOutSlowInEasing)) { it } +
            fadeOut(tween(DURATION), targetAlpha = 0.6f)
    }
    return NavDisplay.transitionSpec {
        slideInVertically(tween(DURATION, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(DURATION), initialAlpha = 0.6f) togetherWith
            ExitTransition.KeepUntilTransitionsFinished
    } + NavDisplay.popTransitionSpec { close() } + NavDisplay.predictivePopTransitionSpec { close() }
}
