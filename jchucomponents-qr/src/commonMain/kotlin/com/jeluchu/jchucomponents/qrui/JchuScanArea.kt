package com.jeluchu.jchucomponents.qrui

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.min

/**
 * Where the codes are looked for, and where the frame is drawn.
 *
 * @param widthFraction Share of the width of the screen.
 * @param aspectRatio Width divided by height: 1 for QR codes, around 1.8 for barcodes.
 * @param verticalBias Position of its center: 0 is the top of the screen, 1 the bottom.
 * @param maxWidth Limit for tablets.
 */
@Immutable
data class JchuScanArea(
    val widthFraction: Float = 0.72f,
    val aspectRatio: Float = 1f,
    val verticalBias: Float = 0.45f,
    val maxWidth: Dp = 360.dp,
) {
    init {
        require(widthFraction > 0f && widthFraction <= 1f) { "widthFraction must be in (0, 1]" }
        require(aspectRatio > 0f) { "aspectRatio must be positive" }
        require(verticalBias in 0f..1f) { "verticalBias must be in [0, 1]" }
    }

    companion object {
        val Square: JchuScanArea = JchuScanArea()
        val Barcode: JchuScanArea = JchuScanArea(widthFraction = 0.8f, aspectRatio = 1.8f)

        /** [Barcode] when every format is one-dimensional, [Square] otherwise. */
        fun of(formats: Set<JchuScanFormat>): JchuScanArea =
            if (formats.isNotEmpty() && JchuScanFormat.Barcodes.containsAll(formats)) Barcode else Square
    }
}

/** The area in pixels inside [container]. It shrinks, keeping its shape, when the screen is too short. */
internal fun scanAreaRect(container: Size, area: JchuScanArea, maxWidthPx: Float): Rect {
    var width = min(container.width * area.widthFraction, maxWidthPx)
    var height = width / area.aspectRatio
    val maxHeight = container.height * MAX_HEIGHT_FRACTION
    if (height > maxHeight) {
        height = maxHeight
        width = height * area.aspectRatio
    }
    val centerY = (container.height * area.verticalBias).coerceIn(height / 2, maxOf(height / 2, container.height - height / 2))
    return Rect(Offset((container.width - width) / 2, centerY - height / 2), Size(width, height))
}

private const val MAX_HEIGHT_FRACTION = 0.6f
