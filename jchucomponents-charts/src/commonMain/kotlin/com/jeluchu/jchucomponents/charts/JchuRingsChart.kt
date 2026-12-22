package com.jeluchu.jchucomponents.charts

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private fun Float.toRadiansDegrees(): Float = (this * PI / 180.0).toFloat()

/**
 * One ring of a [JchuRingsChart]: its [label], how far it got ([progress], 1 is a full lap and more wraps
 * around), its [color] and an optional [icon] drawn at the start of the ring, as Apple's Activity rings do.
 */
public data class JchuRing(
    val label: String,
    val progress: Float,
    val color: Color,
    val icon: ImageVector? = null,
)

/**
 * Concentric activity rings in the style of Apple's Activity app: each ring fills clockwise from the top with a
 * rounded end and a gradient that darkens towards its start, and the first ring is the outermost. A ring past 1
 * wraps around over itself and its head casts a shadow on the lap below. A ring can carry an icon at its start
 * ([JchuRing.icon], tinted [iconColor]). The rings fill together, each a little behind the one outside it, with a spring that keeps its velocity when a
 * value changes mid-animation; [centerContent] is drawn in the middle.
 */
@Composable
public fun JchuRingsChart(
    rings: List<JchuRing>,
    modifier: Modifier = Modifier,
    thickness: Dp = Dp.Unspecified,
    spacing: Dp = 2.dp,
    trackAlpha: Float = .22f,
    iconColor: Color = Color.Black,
    centerContent: (@Composable BoxScope.() -> Unit)? = null,
    contentDescription: String? = null,
) {
    val filled = remember(rings.size) { rings.map { Animatable(0f) } }
    val icons = rings.map { ring -> ring.icon?.let { rememberVectorPainter(it) } }
    LaunchedEffect(rings.map { it.progress }) {
        // Every ring runs on its own, slightly behind the previous one. A critically damped spring keeps the
        // velocity when the value changes in the middle of an animation, so it never jerks.
        coroutineScope {
            rings.forEachIndexed { index, ring ->
                launch {
                    delay(index * 120L)
                    filled[index].animateTo(
                        ring.progress.coerceAtLeast(0f),
                        spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 45f, visibilityThreshold = 0.0005f),
                    )
                }
            }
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
            val spacingPx = spacing.toPx()
            // By default the rings leave a hole of about a third of the radius, as Apple's do.
            val stroke = if (thickness.isSpecified) {
                thickness.toPx()
            } else {
                (size.minDimension / 2f * 0.68f - (rings.size - 1).coerceAtLeast(0) * spacingPx) / rings.size.coerceAtLeast(1)
            }
            val center = Offset(size.width / 2f, size.height / 2f)
            rings.forEachIndexed { index, ring ->
                val radius = size.minDimension / 2f - stroke / 2f - index * (stroke + spacingPx)
                if (radius <= stroke / 2f) return@forEachIndexed
                val topLeft = Offset(center.x - radius, center.y - radius)
                val arcSize = Size(radius * 2f, radius * 2f)
                drawCircle(ring.color.copy(alpha = trackAlpha), radius, center, style = Stroke(width = stroke))
                val progress = filled[index].value
                if (progress > 0f) {
                    val dark = lerp(ring.color, Color.Black, .12f)
                    // Starts at 3 o'clock, so it is turned up to 12 o'clock.
                    rotate(-90f, pivot = center) {
                        var lap = 0
                        while (lap < 2 && progress > lap) {
                            val part = (progress - lap).coerceAtMost(1f)
                            if (lap == 1) {
                                // The head of the second lap shades the first one, so the overlap reads as depth.
                                val angle = (part * 360f).toRadiansDegrees()
                                // The shadow falls ahead of the head, on the lap underneath.
                                val ahead = stroke * 0.35f
                                val shadow = Offset(
                                    center.x + radius * cos(angle) - ahead * sin(angle),
                                    center.y + radius * sin(angle) + ahead * cos(angle),
                                )
                                val ringBand = Path().apply {
                                    fillType = PathFillType.EvenOdd
                                    addOval(Rect(center, radius + stroke / 2f))
                                    addOval(Rect(center, radius - stroke / 2f))
                                }
                                // It fades in as the second lap starts, so it never pops into view.
                                val strength = (part * 12f).coerceAtMost(1f)
                                clipPath(ringBand) {
                                    // Stretched along the ring, like the soft shadow of the rounded head.
                                    rotate(angle * 180f / PI.toFloat(), pivot = shadow) {
                                        scale(1f, 1.7f, pivot = shadow) {
                                            drawCircle(
                                                brush = Brush.radialGradient(
                                                    0f to Color.Black.copy(alpha = .6f * strength),
                                                    .45f to Color.Black.copy(alpha = .28f * strength),
                                                    .8f to Color.Black.copy(alpha = .07f * strength),
                                                    1f to Color.Transparent,
                                                    center = shadow,
                                                    radius = stroke * 0.95f,
                                                ),
                                                radius = stroke * 0.95f,
                                                center = shadow,
                                            )
                                        }
                                    }
                                }
                            }
                            val closed = part >= 0.999f
                            // The second lap starts with the colour the first one ends in, so nothing cuts at 12
                            // o'clock, and brightens towards its head instead.
                            val startColor = if (lap == 0) dark else ring.color
                            val headColor = if (lap == 0) ring.color else lerp(ring.color, Color.White, .12f)
                            val sweepDegrees = (part * 360f).coerceAtLeast(0.01f)
                            val capRadius = stroke / 2f
                            // The caps are circles drawn by hand: a round cap at the start would pick up the
                            // gradient's wrapped colour and show as a bright bump next to the dark start.
                            if (lap == 0 && !closed) {
                                drawCircle(startColor, capRadius, Offset(center.x + radius, center.y))
                            }
                            drawArc(
                                brush = Brush.sweepGradient(0f to startColor, part.coerceAtLeast(0.01f) to headColor, 1f to headColor, center = center),
                                startAngle = 0f,
                                sweepAngle = sweepDegrees,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = stroke, cap = StrokeCap.Butt),
                            )
                            if (!closed) {
                                val head = (sweepDegrees).toRadiansDegrees()
                                drawCircle(headColor, capRadius, Offset(center.x + radius * cos(head), center.y + radius * sin(head)))
                            }
                            lap++
                        }
                    }
                }
                // The icon sits at 12 o'clock, on the start of the ring, like the arrows of Apple's rings.
                icons[index]?.let { painter ->
                    val iconSize = stroke * 0.7f
                    translate(center.x - iconSize / 2f, center.y - radius - iconSize / 2f) {
                        with(painter) { draw(Size(iconSize, iconSize), colorFilter = ColorFilter.tint(iconColor)) }
                    }
                }
            }
        }
        centerContent?.invoke(this)
    }
}
