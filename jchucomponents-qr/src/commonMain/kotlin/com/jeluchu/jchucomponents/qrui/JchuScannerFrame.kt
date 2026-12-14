package com.jeluchu.jchucomponents.qrui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect

/** The scrim, the outline and the animation of the scan area. */
@Composable
fun JchuScannerFrame(
    area: Rect,
    modifier: Modifier = Modifier,
    style: JchuScannerStyle = JchuScannerStyle(),
    colors: JchuScannerColors = JchuScannerColors(),
    isScanning: Boolean = true,
) {
    val progress by rememberInfiniteTransition().animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(style.animationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
    )
    val frameColor by animateColorAsState(if (isScanning) colors.frame else colors.success)

    Canvas(modifier.fillMaxSize()) {
        val radius = CornerRadius(style.cornerRadius.toPx())
        val hole = Path().apply { addRoundRect(RoundRect(area, radius)) }
        val scrim = Path().apply {
            fillType = PathFillType.EvenOdd
            addRect(Rect(Offset.Zero, size))
            addPath(hole)
        }
        drawPath(scrim, colors.scrim)

        val stroke = style.strokeWidth.toPx()
        val pulse = if (isScanning && style.animation == JchuScanAnimation.Pulse) progress else 0f
        val outline = area.inflate(pulse * stroke * 2)
        val outlineColor = frameColor.copy(alpha = frameColor.alpha * (1f - pulse * 0.5f))
        when (style.frame) {
            JchuScanFrame.Border -> drawRoundRect(outlineColor, outline.topLeft, outline.size, radius, Stroke(stroke))
            JchuScanFrame.Corners -> {
                val length = style.cornerLength.toPx()
                // Only the corners of the same rounded rectangle are let through.
                listOf(
                    outline.topLeft,
                    Offset(outline.right - length, outline.top),
                    Offset(outline.left, outline.bottom - length),
                    Offset(outline.right - length, outline.bottom - length),
                ).forEach { corner ->
                    val left = if (corner.x == outline.left) corner.x - stroke else corner.x
                    val top = if (corner.y == outline.top) corner.y - stroke else corner.y
                    clipRect(left, top, left + length + stroke, top + length + stroke) {
                        drawRoundRect(outlineColor, outline.topLeft, outline.size, radius, Stroke(stroke, cap = StrokeCap.Round))
                    }
                }
            }
            JchuScanFrame.None -> Unit
        }

        if (isScanning && style.animation == JchuScanAnimation.Line) {
            val y = area.top + area.height * progress
            val glow = area.height * 0.12f
            clipPath(hole) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, colors.animation.copy(alpha = 0.3f), Color.Transparent),
                        startY = y - glow,
                        endY = y + glow,
                    ),
                    topLeft = Offset(area.left, y - glow),
                    size = Size(area.width, glow * 2),
                )
                drawLine(colors.animation, Offset(area.left, y), Offset(area.right, y), stroke / 2)
            }
        }
    }
}
