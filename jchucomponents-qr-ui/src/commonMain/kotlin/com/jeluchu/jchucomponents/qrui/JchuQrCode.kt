package com.jeluchu.jchucomponents.qrui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.jeluchu.jchucomponents.qrui.resources.Res
import com.jeluchu.jchucomponents.qrui.resources.jchu_qr_description
import com.jeluchu.qr.EncodeHintType
import com.jeluchu.qr.qrcode.decoder.ErrorCorrectionLevel
import com.jeluchu.qr.qrcode.encoder.ByteMatrix
import com.jeluchu.qr.qrcode.encoder.Encoder
import org.jetbrains.compose.resources.stringResource
import kotlin.math.ceil
import kotlin.math.roundToInt

/** Shape of the modules of a [JchuQrCode]. */
enum class JchuQrStyle {
    /** Neighbouring modules melt into rounded shapes and the three finder squares have curved corners. */
    Rounded,

    /** Plain squares. */
    Square,
}

/**
 * A square QR code of [content], with the quiet zone readers need around it. Draws nothing when the content
 * cannot be encoded (empty or too long).
 *
 * Keep [color] much darker than [background]; many readers cannot scan the opposite.
 *
 * @param logo Drawn in a gap left in the middle, about a fifth of the code wide.
 * @param quietZone Empty modules around the code; keep some margin of the background color around it.
 */
@Composable
fun JchuQrCode(
    content: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    background: Color = Color.White,
    style: JchuQrStyle = JchuQrStyle.Rounded,
    logo: Painter? = null,
    quietZone: Int = 2,
) {
    val matrix = remember(content) { qrMatrixOf(content) } ?: return
    val description = stringResource(Res.string.jchu_qr_description)

    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .background(background)
            .semantics { contentDescription = description },
    ) {
        val module = size.minDimension / (matrix.width + quietZone * 2)
        val grid = QrGrid(matrix, logoModules = if (logo != null) logoModulesFor(matrix.width) else 0)
        translate(left = quietZone * module, top = quietZone * module) {
            when (style) {
                JchuQrStyle.Rounded -> drawRounded(grid, module, color, background)
                JchuQrStyle.Square -> drawSquare(grid, module, color)
            }
            if (logo != null) {
                // A little smaller than the gap so the modules around do not touch it.
                val side = (grid.logoModules - LOGO_MARGIN) * module
                val start = (matrix.width * module - side) / 2
                translate(left = start, top = start) { with(logo) { draw(Size(side, side)) } }
            }
        }
    }
}

/** Dark modules of the code, leaving out the gap of the logo. */
internal class QrGrid(private val matrix: ByteMatrix, val logoModules: Int) {
    val width = matrix.width
    private val logoStart = (width - logoModules) / 2

    fun isDark(x: Int, y: Int): Boolean {
        if (x < 0 || y < 0 || x >= width || y >= width) return false
        val inLogo = x >= logoStart && x < logoStart + logoModules && y >= logoStart && y < logoStart + logoModules
        return !inLogo && matrix[x, y] == 1.toByte()
    }

    fun isFinder(x: Int, y: Int): Boolean {
        val left = x < FINDER
        val top = y < FINDER
        return (left && top) || (x >= width - FINDER && top) || (left && y >= width - FINDER)
    }

    fun isModule(x: Int, y: Int): Boolean = isDark(x, y) && !isFinder(x, y)
}

/** Odd or even like the code itself so the gap is centred; error correction recovers what it hides. */
internal fun logoModulesFor(width: Int): Int {
    val blocks = (width / LOGO_RATIO).roundToInt()
    return if (blocks % 2 == width % 2) blocks else blocks + 1
}

private fun DrawScope.drawSquare(grid: QrGrid, module: Float, color: Color) {
    // Whole pixels per module edge avoid hairlines between neighbours.
    val side = ceil(module)
    for (y in 0 until grid.width) {
        for (x in 0 until grid.width) {
            if (grid.isDark(x, y)) drawRect(color, Offset(x * module, y * module), Size(side, side))
        }
    }
}

private fun DrawScope.drawRounded(grid: QrGrid, module: Float, color: Color, background: Color) {
    val far = (grid.width - FINDER) * module
    listOf(Offset.Zero, Offset(far, 0f), Offset(0f, far)).forEach { finder ->
        fun square(inset: Int, fill: Color, radius: Float) =
            drawRoundRect(
                color = fill,
                topLeft = finder + Offset(inset * module, inset * module),
                size = Size((FINDER - inset * 2) * module, (FINDER - inset * 2) * module),
                cornerRadius = CornerRadius(radius * module),
            )
        square(0, color, FINDER / 3f)
        square(1, color, 0f)
        square(1, background, FINDER / 4f)
        square(2, color, (FINDER - 2) / 4f)
    }

    // One path for everything, so touching modules do not show seams.
    val path = Path()
    val radius = module / 2
    for (y in 0 until grid.width) {
        for (x in 0 until grid.width) {
            if (grid.isFinder(x, y)) continue
            val left = x * module
            val top = y * module
            val up = grid.isModule(x, y - 1)
            val down = grid.isModule(x, y + 1)
            val before = grid.isModule(x - 1, y)
            val after = grid.isModule(x + 1, y)
            if (grid.isModule(x, y)) {
                fun corner(rounded: Boolean) = if (rounded) CornerRadius(radius) else CornerRadius.Zero
                path.addRoundRect(
                    RoundRect(
                        rect = Rect(left, top, left + module, top + module),
                        topLeft = corner(!up && !before),
                        topRight = corner(!up && !after),
                        bottomRight = corner(!down && !after),
                        bottomLeft = corner(!down && !before),
                    ),
                    Path.Direction.Clockwise,
                )
            } else {
                // Empty modules get the inner curve where two dark neighbours meet.
                if (up && before && grid.isModule(x - 1, y - 1)) path.addInnerCorner(left, top, radius, radius)
                if (up && after && grid.isModule(x + 1, y - 1)) path.addInnerCorner(left + module, top, -radius, radius)
                if (down && before && grid.isModule(x - 1, y + 1)) path.addInnerCorner(left, top + module, radius, -radius)
                if (down && after && grid.isModule(x + 1, y + 1)) {
                    path.addInnerCorner(left + module, top + module, -radius, -radius)
                }
            }
        }
    }
    drawPath(path, color)
}

/** The area between the corner at [x], [y] and a quarter circle; [dx] and [dy] point into the module. */
private fun Path.addInnerCorner(x: Float, y: Float, dx: Float, dy: Float) {
    val keepX = dx * (1 - CIRCLE)
    val keepY = dy * (1 - CIRCLE)
    moveTo(x, y)
    // Always clockwise, like the modules, so shared edges add up.
    if (dx * dy > 0) {
        lineTo(x + dx, y)
        cubicTo(x + keepX, y, x, y + keepY, x, y + dy)
    } else {
        lineTo(x, y + dy)
        cubicTo(x, y + keepY, x + keepX, y, x + dx, y)
    }
    close()
}

internal fun qrMatrixOf(content: String): ByteMatrix? {
    if (content.isEmpty()) return null
    // Anything beyond ASCII has to say it is UTF-8, or readers may garble it.
    val hints = if (content.all { it.code < 128 }) {
        null
    } else {
        hashMapOf<EncodeHintType, Any?>(EncodeHintType.CHARACTER_SET to "UTF-8")
    }
    return try {
        Encoder.encode(content, ErrorCorrectionLevel.M, hints).matrix
    } catch (_: Exception) {
        null
    }
}

private const val FINDER = 7
private const val LOGO_RATIO = 4.65f
private const val LOGO_MARGIN = 0.8f
private const val CIRCLE = 0.5523f
