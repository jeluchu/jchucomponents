package com.jeluchu.jchucomponents.charts

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

private val GrowOnSelect = 6.dp
private val AnnotationLine = 16.dp

private fun Double.toRadians(): Double = this * PI / 180.0
private fun Float.toRadiansF(): Float = (this * PI / 180.0).toFloat()
private fun Float.toDegreesF(): Float = (this * 180.0 / PI).toFloat()

/**
 * Draws one sector of a ring (or of a pie when [innerRadius] is 0) the way Apple's `SectorMark` does: every
 * corner rounded by [cornerRadius] and a straight [gap] between neighbours, the same width at any radius.
 *
 * The trick is to build the sector shrunk by [cornerRadius] on every side and then stroke it with a round join
 * that is twice as wide, which rounds every corner exactly.
 */
internal fun DrawScope.drawRoundedSector(
    center: Offset,
    innerRadius: Float,
    outerRadius: Float,
    startDegrees: Float,
    endDegrees: Float,
    gap: Float,
    cornerRadius: Float,
    color: Color,
) {
    val span = endDegrees - startDegrees
    if (span <= 0f) return
    val thickness = outerRadius - innerRadius
    if (thickness <= 0f) return
    if (span >= 359.5f) {
        // A single slice has no neighbours, so no gap and no corners.
        if (innerRadius <= 0f) {
            drawCircle(color, outerRadius, center)
        } else {
            drawCircle(color, (innerRadius + outerRadius) / 2f, center, style = Stroke(width = thickness))
        }
        return
    }
    var corner = cornerRadius.coerceIn(0f, if (innerRadius <= 0f) outerRadius / 3f else thickness / 2f - 0.5f).coerceAtLeast(0f)
    var gapWidth = gap
    // A thin slice has no room for the full gap and corners: shrink both with it, so it stays visible.
    val room = (if (innerRadius > 0f) innerRadius else outerRadius) * sin((span / 2f).toRadiansF())
    val wanted = gapWidth / 2f + corner
    if (wanted > room * 0.7f && wanted > 0f) {
        val scale = room * 0.7f / wanted
        corner *= scale
        gapWidth *= scale
    }
    val offset = gapWidth / 2f + corner
    val ro = outerRadius - corner
    val ri = innerRadius + corner
    if (ro <= 0f || offset >= ro) return

    fun point(radius: Float, degrees: Float) =
        Offset(center.x + radius * cos(degrees.toRadiansF()), center.y + radius * sin(degrees.toRadiansF()))

    // A straight edge offset by [offset] from the radial line meets a circle of radius r at asin(offset / r).
    val outerStart = startDegrees + asin(offset / ro).toDegreesF()
    val outerEnd = endDegrees - asin(offset / ro).toDegreesF()
    if (outerEnd <= outerStart) return

    val path = Path()
    path.arcTo(Rect(center.x - ro, center.y - ro, center.x + ro, center.y + ro), outerStart, outerEnd - outerStart, true)
    if (innerRadius > 0f && ri > offset) {
        val innerStart = startDegrees + asin(offset / ri).toDegreesF()
        val innerEnd = endDegrees - asin(offset / ri).toDegreesF()
        if (innerEnd <= innerStart) return
        path.lineTo(point(ri, innerEnd).x, point(ri, innerEnd).y)
        path.arcTo(Rect(center.x - ri, center.y - ri, center.x + ri, center.y + ri), innerEnd, -(innerEnd - innerStart), false)
    } else {
        // The two offset edges of a pie slice meet on its bisector.
        val half = (span / 2f).toRadiansF().toDouble()
        val vertex = (offset / sin(half)).toFloat().coerceAtMost(ro)
        val tip = point(vertex, (startDegrees + endDegrees) / 2f)
        path.lineTo(tip.x, tip.y)
    }
    path.close()
    drawPath(path, color)
    if (corner > 0f) drawPath(path, color, style = Stroke(width = corner * 2f, join = StrokeJoin.Round))
}

/** Radii of the ring (or pie) for a square of side [minDimension], leaving room for a selected slice to grow. */
private fun sectorRadii(minDimension: Float, thicknessPx: Float?, growPx: Float): Pair<Float, Float> {
    val outer = minDimension / 2f - growPx
    val inner = if (thicknessPx == null) 0f else (outer - thicknessPx).coerceAtLeast(0f)
    return inner to outer
}

/** Shared by [JchuDonutChart] and [JchuPieChart]: a ring when [thickness] is set, a full pie when it is null. */
@Composable
internal fun JchuSectorChart(
    slices: List<JchuDonutSlice>,
    modifier: Modifier,
    selectedIndex: Int?,
    onSelectedIndexChange: ((Int?) -> Unit)?,
    thickness: Dp?,
    cornerRadius: Dp,
    gap: Dp,
    trackColor: Color?,
    showValues: Boolean,
    valueFormatter: (Double) -> String,
    valueColor: Color,
    annotations: List<JchuSectorAnnotation>,
    annotationColor: Color,
    centerContent: (@Composable BoxScope.() -> Unit)?,
    contentDescription: String?,
) {
    var ownSelection by remember { mutableStateOf<Int?>(null) }
    val selected = if (onSelectedIndexChange != null) selectedIndex else ownSelection
    val select: (Int?) -> Unit = { index ->
        ownSelection = index
        onSelectedIndexChange?.invoke(index)
    }
    // The gesture handlers outlive recompositions, so they read the selection through these.
    val currentSelected by rememberUpdatedState(selected)
    val currentSelect by rememberUpdatedState(select)
    val total = slices.sumOf { it.value.coerceAtLeast(0.0) }
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(slices) {
        sweep.snapTo(0f)
        sweep.animateTo(1f, tween(durationMillis = 1_000, easing = FastOutSlowInEasing))
    }
    val focus = slices.indices.map { index ->
        // Keyed by slice, so a change in the number of slices does not shift the animation states.
        key(index) {
            animateFloatAsState(
                targetValue = if (selected == index) 1f else 0f,
                animationSpec = tween(durationMillis = 240),
                label = "sector-slice-$index",
            )
        }
    }
    val textMeasurer = rememberTextMeasurer()
    val valueStyle = remember(valueColor) { TextStyle(color = valueColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
    val annotationStyle = remember(annotationColor) { TextStyle(color = annotationColor, fontSize = 12.sp, fontWeight = FontWeight.Medium) }
    val density = LocalDensity.current
    // Room kept around the ring: enough for a slice to grow and, with annotations, for a line and the widest text.
    val inset = remember(annotations, annotationStyle, density) {
        if (annotations.isEmpty()) {
            GrowOnSelect
        } else {
            val widest = annotations.maxOf { textMeasurer.measure(it.text, annotationStyle).size.width }
            GrowOnSelect + with(density) { widest.toDp() } + AnnotationLine + 12.dp
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .semantics {
                contentDescription?.let { this.contentDescription = it }
                    ?: run { this.contentDescription = slices.joinToString { "${it.label}: ${jchuDefaultValueFormat(it.value)}" } }
            },
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .pointerInput(slices, total, thickness, inset) {
                    detectTapGestures { offset ->
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val dx = offset.x - c.x
                        val dy = offset.y - c.y
                        val radius = sqrt(dx * dx + dy * dy)
                        val grow = GrowOnSelect.toPx()
                        val (inner, outer) = sectorRadii(minOf(size.width, size.height).toFloat(), thickness?.toPx(), inset.toPx())
                        if (total <= 0.0 || radius > outer + grow || radius < inner) {
                            currentSelect(null)
                            return@detectTapGestures
                        }
                        // Angle clockwise from 12 o'clock, in 0..360.
                        var angle = atan2(dy, dx) * 180f / PI.toFloat() + 90f
                        if (angle < 0f) angle += 360f
                        var start = 0f
                        for ((index, slice) in slices.withIndex()) {
                            val span = JchuChartMath.fraction(slice.value.coerceAtLeast(0.0), total) * 360f
                            if (angle >= start && angle < start + span) {
                                currentSelect(if (currentSelected == index) null else index)
                                return@detectTapGestures
                            }
                            start += span
                        }
                        currentSelect(null)
                    }
                },
        ) {
            val grow = GrowOnSelect.toPx()
            val (inner, outer) = sectorRadii(size.minDimension, thickness?.toPx(), inset.toPx())
            val center = Offset(size.width / 2f, size.height / 2f)
            if (trackColor != null && thickness != null) {
                drawCircle(trackColor, (inner + outer) / 2f, center, style = Stroke(width = outer - inner))
            }
            if (total <= 0.0) return@Canvas
            var start = -90f
            slices.forEachIndexed { index, slice ->
                val span = JchuChartMath.fraction(slice.value.coerceAtLeast(0.0), total) * 360f
                val visible = span * sweep.value
                val f = focus[index].value
                val outerRadius = outer + grow * f
                drawRoundedSector(
                    center = center,
                    innerRadius = inner,
                    outerRadius = outerRadius,
                    startDegrees = start,
                    endDegrees = start + visible,
                    gap = if (slices.size > 1) gap.toPx() else 0f,
                    cornerRadius = cornerRadius.toPx(),
                    color = slice.color,
                )
                if (showValues && sweep.value > 0.6f) {
                    val text = textMeasurer.measure(valueFormatter(slice.value), valueStyle)
                    val radius = if (thickness == null) outerRadius * 0.62f else (inner + outerRadius) / 2f
                    val arcLength = visible.toRadiansF() * radius
                    if (arcLength > text.size.width + 12.dp.toPx() && outerRadius - inner > text.size.height) {
                        val mid = (start + visible / 2f).toRadiansF()
                        val at = Offset(center.x + radius * cos(mid), center.y + radius * sin(mid))
                        drawText(
                            text,
                            topLeft = Offset(at.x - text.size.width / 2f, at.y - text.size.height / 2f),
                            alpha = ((sweep.value - 0.6f) / 0.4f).coerceIn(0f, 1f),
                        )
                    }
                }
                start += visible
            }
            if (annotations.isNotEmpty() && sweep.value > 0.8f) {
                val alpha = ((sweep.value - 0.8f) / 0.2f).coerceIn(0f, 1f)
                val dotted = PathEffect.dashPathEffect(floatArrayOf(0.1f, 5.dp.toPx()))
                var from = -90f
                val starts = slices.map { slice ->
                    val begin = from
                    from += JchuChartMath.fraction(slice.value.coerceAtLeast(0.0), total) * 360f
                    begin
                }
                class Placed(val slice: Int, val angle: Float, val lineEnd: Offset, val text: androidx.compose.ui.text.TextLayoutResult, var y: Float)
                val placed = annotations.mapNotNull { note ->
                    val slice = slices.getOrNull(note.sliceIndex) ?: return@mapNotNull null
                    val span = JchuChartMath.fraction(slice.value.coerceAtLeast(0.0), total) * 360f
                    val angle = when (note.anchor) {
                        JchuAnnotationAnchor.Start -> starts[note.sliceIndex]
                        JchuAnnotationAnchor.Middle -> starts[note.sliceIndex] + span / 2f
                        JchuAnnotationAnchor.End -> starts[note.sliceIndex] + span
                    }.toRadiansF()
                    val reach = outer + grow * focus[note.sliceIndex].value
                    val end = Offset(center.x + (reach + AnnotationLine.toPx()) * cos(angle), center.y + (reach + AnnotationLine.toPx()) * sin(angle))
                    Placed(note.sliceIndex, angle, end, textMeasurer.measure(note.text, annotationStyle), end.y)
                }
                // Labels on the same side that would overlap are pushed apart vertically, keeping their order.
                val spacing = 2.dp.toPx()
                for (right in listOf(true, false)) {
                    val side = placed.filter { (cos(it.angle) >= 0f) == right }.sortedBy { it.lineEnd.y }
                    for (k in 1 until side.size) {
                        side[k].y = maxOf(side[k].y, side[k - 1].y + side[k - 1].text.size.height + spacing)
                    }
                    if (side.isNotEmpty()) {
                        val limit = size.height - side.last().text.size.height / 2f
                        if (side.last().y > limit) {
                            side.last().y = limit
                            for (k in side.size - 2 downTo 0) {
                                side[k].y = minOf(side[k].y, side[k + 1].y - side[k].text.size.height - spacing)
                            }
                        }
                    }
                }
                placed.forEach { item ->
                    val color = annotationColor.copy(alpha = annotationColor.alpha * alpha)
                    val reach = outer + grow * focus[item.slice].value
                    val begin = Offset(center.x + (reach + 3.dp.toPx()) * cos(item.angle), center.y + (reach + 3.dp.toPx()) * sin(item.angle))
                    drawLine(color, begin, item.lineEnd, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round, pathEffect = dotted)
                    val anchor = Offset(item.lineEnd.x, item.y)
                    // A label that had to move keeps a dotted elbow to its line.
                    if (kotlin.math.abs(item.y - item.lineEnd.y) > 1f) {
                        drawLine(color, item.lineEnd, anchor, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round, pathEffect = dotted)
                    }
                    val gapToLine = 4.dp.toPx()
                    val x = if (cos(item.angle) >= 0f) anchor.x + gapToLine else anchor.x - gapToLine - item.text.size.width
                    drawText(item.text, topLeft = Offset(x, anchor.y - item.text.size.height / 2f), alpha = alpha)
                }
            }
        }
        centerContent?.invoke(this)
    }
}
