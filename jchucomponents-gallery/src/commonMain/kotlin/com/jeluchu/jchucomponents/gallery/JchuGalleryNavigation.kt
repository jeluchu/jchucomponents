package com.jeluchu.jchucomponents.gallery

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.jeluchu.jchucomponents.navigation3.extensions.back
import kotlinx.serialization.Serializable

/**
 * The full screen viewer of images and videos as a destination of the back stack.
 *
 * @param items What the viewer pages through.
 * @param initialIndex Item shown first.
 */
@Serializable
data class JchuMediaViewerRoute(
    val items: List<JchuGalleryItem>,
    val initialIndex: Int = 0,
) : NavKey

/**
 * The media viewer as a destination. It opens and closes with the transitions of the app's `NavDisplay`, like any
 * other screen. Register [JchuMediaViewerRoute] in the serializers of the back stack, and open it from the grid:
 *
 * ```
 * JchuGalleryScreen(
 *     items = items,
 *     onBack = { backStack.back() },
 *     onItemClick = { openable, index -> backStack.add(JchuMediaViewerRoute(openable, index)) },
 * )
 * ```
 *
 * ```
 * entryProvider = entryProvider {
 *     jchuMediaViewerEntry(backStack)
 * }
 * ```
 *
 * @param metadata Metadata of the entry, to give this destination transitions of its own.
 * @param screen The screen of a route, to set its options, icons or extra buttons.
 */
fun EntryProviderScope<NavKey>.jchuMediaViewerEntry(
    backStack: NavBackStack<NavKey>,
    metadata: Map<String, Any> = emptyMap(),
    screen: @Composable (route: JchuMediaViewerRoute, onBack: () -> Unit) -> Unit = { route, onBack ->
        JchuMediaViewerScreen(items = route.items, initialIndex = route.initialIndex, onBack = onBack)
    },
) {
    entry<JchuMediaViewerRoute>(metadata = metadata) { route ->
        screen(route) { backStack.back() }
    }
}
