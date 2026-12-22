package com.jeluchu.jchucomponents.charts

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * One ring of a [JchuRingsChart]: its [label], how far it got ([progress], 1 is a full lap and more wraps
 * around) and its [color].
 */
public data class JchuRing(
    val label: String,
    val progress: Float,
    val color: Color,
)

/**
 * Concentric activity rings in the style of Apple's Activity app: each ring fills clockwise from the top with a
 * rounded end and a gradient that darkens towards its start, and the first ring is the outermost. A ring past 1
 * wraps around over itself. The rings fill one after another; [centerContent] is drawn in the middle.
 */
@Composable
public fun JchuRingsChart(
    rings: List<JchuRing>,
    modifier: Modifier = Modifier,
    thickness: Dp = 28.dp,
    spacing: Dp = 4.dp,
    trackAlpha: Float = .22f,
    centerContent: (@Composable BoxScope.() -> Unit)? = null,
    contentDescription: String? = null,
) {
    val filled = remember(rings.size) { rings.map { Animatable(0f) } }
    LaunchedEffect(rings.map { it.progress }) {
        rings.forEachIndexed { index, ring ->
            val animation = filled[index]
            delay(index * 150L)
            animation.animateTo(ring.progress.coerceAtLeast(0f), tween(durationMillis = 900, easing = FastOutSlowInEasing))
        }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .semantics {
                contentDescription?.let { this.contentDescription = it }
                    ?: run { this.contentDescription = rings.joinToString { "${it.label}: ${(it.progress * 100).roundToInt()}%" } }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
            val stroke = thickness.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)
            rings.forEachIndexed { index, ring ->
                val radius = size.minDimension / 2f - stroke / 2f - index * (stroke + spacing.toPx())
                if (radius <= stroke / 2f) return@forEachIndexed
                val topLeft = Offset(center.x - radius, center.y - radius)
                val arcSize = Size(radius * 2f, radius * 2f)
                drawCircle(ring.color.copy(alpha = trackAlpha), radius, center, style = Stroke(width = stroke))
                val progress = filled[index].value
                if (progress <= 0f) return@forEachIndexed
                val dark = lerp(ring.color, Color.Black, .22f)
                // Starts at 3 o'clock, so it is turned up to 12 o'clock.
                rotate(-90f, pivot = center) {
                    var lap = 0
                    while (lap < 2 && progress > lap) {
                        val part = (progress - lap).coerceAtMost(1f)
                        val sweepDegrees = (part * 360f).coerceAtLeast(0.01f)
                        val reach = part.coerceAtLeast(0.01f)
                        drawArc(
                            brush = Brush.sweepGradient(0f to dark, reach to ring.color, 1f to ring.color, center = center),
                            startAngle = 0f,
                            sweepAngle = sweepDegrees,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                        lap++
                    }
                }
            }
        }
        centerContent?.invoke(this)
    }
}
