package com.jeluchu.jchucomponents.qrui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.jeluchu.jchucomponents.navigation3.JchuScanRoute
import com.jeluchu.jchucomponents.navigation3.JchuScanType
import com.jeluchu.jchucomponents.navigation3.extensions.back

/** What the scanner destination does after reading a code. */
enum class JchuScanOutcome {
    /** Goes back and gives the code to [JchuScanResultEffect] with the same request key. */
    Close,

    /** Keeps reading. */
    Stay,

    /** Nothing: the app has already navigated. */
    Handled,
}

/** The codes waiting for the screen that asked for them. They are lost if the process dies. */
internal object JchuScanResults {
    private val pending = mutableStateMapOf<String, JchuScanResult>()

    fun peek(requestKey: String): JchuScanResult? = pending[requestKey]

    fun put(requestKey: String, result: JchuScanResult) {
        pending[requestKey] = result
    }

    fun take(requestKey: String): JchuScanResult? = pending.remove(requestKey)
}

/**
 * Receives, once, the code read by the scanner opened with [requestKey]. Place it in the screen that opens it.
 */
@Composable
fun JchuScanResultEffect(requestKey: String = "", onResult: (JchuScanResult) -> Unit) {
    val currentOnResult by rememberUpdatedState(onResult)
    val pending = JchuScanResults.peek(requestKey)
    LaunchedEffect(requestKey, pending) {
        if (pending != null) JchuScanResults.take(requestKey)?.let(currentOnResult)
    }
}

/** The formats a [JchuScanType] stands for. */
val JchuScanType.formats: Set<JchuScanFormat>
    get() = when (this) {
        JchuScanType.Qr -> JchuScanFormat.Qr
        JchuScanType.Barcode -> JchuScanFormat.Barcodes
        JchuScanType.All -> JchuScanFormat.All
    }

/**
 * The scanner as a destination. It opens and closes with the transitions of the app's `NavDisplay`, like any other
 * screen. Register [JchuScanRoute] in the serializers of the back stack, open it with `@NavigateToScan` in a
 * generated screen (or `backStack.add(JchuScanRoute("product"))`) and receive the code with [JchuScanResultEffect].
 *
 * To do something else with the code, decide it here:
 *
 * ```
 * jchuScannerEntry(backStack, onScanned = { result, route ->
 *     if (route.requestKey != "product") return@jchuScannerEntry JchuScanOutcome.Close
 *     backStack.removeLastOrNull()
 *     backStack.add(ProductRoute(result.value))
 *     JchuScanOutcome.Handled
 * })
 * ```
 *
 * @param metadata Metadata of the entry, to give this destination transitions of its own.
 * @param onScanned What to do with a code.
 * @param screen The screen of a route, to set its style, icons or extra content. Pass it the three callbacks.
 */
fun EntryProviderScope<NavKey>.jchuScannerEntry(
    backStack: NavBackStack<NavKey>,
    metadata: Map<String, Any> = emptyMap(),
    onScanned: (result: JchuScanResult, route: JchuScanRoute) -> JchuScanOutcome = { _, _ -> JchuScanOutcome.Close },
    screen: @Composable (
        route: JchuScanRoute,
        state: JchuScannerState,
        onScanned: (JchuScanResult) -> Unit,
        onBack: () -> Unit,
    ) -> Unit = { route, state, onCode, onBack ->
        JchuScannerScreen(
            onScanned = onCode,
            onBack = onBack,
            state = state,
            formats = route.type.formats,
            title = route.title,
            message = route.message,
        )
    },
) {
    entry<JchuScanRoute>(metadata = metadata) { route ->
        val state = rememberJchuScannerState()
        // A result nobody collected must not reach the next request.
        LaunchedEffect(route) { JchuScanResults.take(route.requestKey) }
        screen(
            route,
            state,
            { result ->
                when (onScanned(result, route)) {
                    JchuScanOutcome.Close -> {
                        JchuScanResults.put(route.requestKey, result)
                        backStack.back()
                    }
                    JchuScanOutcome.Stay -> state.keepReading()
                    JchuScanOutcome.Handled -> Unit
                }
            },
            { backStack.back() },
        )
    }
}
