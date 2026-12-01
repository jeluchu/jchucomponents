package com.jeluchu.jchucomponents.ui.graphics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer

/**
 * Holds what a composable drew so it can be turned into an image later, on Android and iOS
 * (and desktop and web, which share the same API).
 *
 * Attach it with [captureable] and call [capture] (or [captureToPngBytes]) from a coroutine:
 *
 * ```
 * val capture = rememberJchuCaptureState()
 * Card(Modifier.captureable(capture)) { ... }
 * scope.launch { val png = capture.captureToPngBytes() }
 * ```
 *
 * The captured composable has to be in the composition and laid out; it is rendered at its on-screen size and density.
 */
@Stable
class JchuCaptureState internal constructor(
    internal val layer: GraphicsLayer
) {
    /** Renders what the modified composable currently shows as an [ImageBitmap]. */
    suspend fun capture(): ImageBitmap = layer.toImageBitmap()

    /** Same as [capture], encoded as PNG. Null when the platform could not encode it. */
    suspend fun captureToPngBytes(): ByteArray? = capture().toPngBytesOrNull()

    /** Same as [capture], encoded as JPEG ([quality] 0..100). The result has no transparency. */
    suspend fun captureToJpegBytes(quality: Int = 90): ByteArray? = capture().toJpegBytesOrNull(quality)
}

/** Remembers a [JchuCaptureState] to use with [captureable]. */
@Composable
fun rememberJchuCaptureState(): JchuCaptureState {
    val layer = rememberGraphicsLayer()
    return remember(layer) { JchuCaptureState(layer) }
}

/** Records this composable's content into [state] while still drawing it normally, so it can be captured as an image. */
fun Modifier.captureable(state: JchuCaptureState): Modifier =
    drawWithContent {
        state.layer.record { this@drawWithContent.drawContent() }
        drawLayer(state.layer)
    }
