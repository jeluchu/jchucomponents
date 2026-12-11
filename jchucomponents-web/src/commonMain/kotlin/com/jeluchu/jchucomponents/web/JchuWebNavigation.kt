package com.jeluchu.jchucomponents.web

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.jeluchu.jchucomponents.navigation3.JchuWebRoute
import com.jeluchu.jchucomponents.navigation3.extensions.back

/**
 * The web screen as a destination. It opens and closes with the transitions of the app's `NavDisplay`, like any
 * other screen.
 *
 * ```
 * entryProvider = entryProvider {
 *     jchuWebEntry(backStack)
 * }
 * ```
 *
 * @param metadata Metadata of the entry, to give this destination transitions of its own.
 * @param screen The screen of a page, to set its colors, fonts or functions.
 */
fun EntryProviderScope<NavKey>.jchuWebEntry(
    backStack: NavBackStack<NavKey>,
    metadata: Map<String, Any> = emptyMap(),
    screen: @Composable (route: JchuWebRoute, onBack: () -> Unit) -> Unit = { route, onBack ->
        JchuWebScreen(url = route.url, onBack = onBack, title = route.title)
    },
) {
    entry<JchuWebRoute>(metadata = metadata) { route ->
        screen(route) { backStack.back() }
    }
}
