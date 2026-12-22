package com.jeluchu.jchucomponents.charts

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val LineAxisWidth = 36.dp

/**
 * Smooth line chart with an optional gradient area under it. The line draws itself from left to right,
 * the scale sits on the right like [JchuBarChart], and tapping or dragging snaps a marker to the nearest
 * point. [selectedIndex] and [onSelectedIndexChange] are hoisted like in the bar chart.
 */
@Composable
public fun JchuLineChart(
    points: List<JchuChartPoint>,
    colors: JchuChartColors,
    modifier: Modifier = Modifier,
    selectedIndex: Int? = null,
    onSelectedIndexChange: ((Int?) -> Unit)? = null,
    showArea: Boolean = true,
    scaleFormatter: (Double) -> String = ::jchuDefaultValueFormat,
    height: Dp = 180.dp,
    contentDescription: String? = null,
) {
    if (points.isEmpty()) return
    var ownSelection by remember { mutableStateOf<Int?>(null) }
    val selected = if (onSelectedIndexChange != null) selectedIndex else ownSelection
    val select: (Int?) -> Unit = { index ->
        ownSelection = index
        onSelectedIndexChange?.invoke(index)
    }
    // The gesture handlers outlive recompositions, so they read the selection through these.
    val currentSelected by rememberUpdatedState(selected)
    val currentSelect by rememberUpdatedState(select)

    val values = points.map { it.value.coerceAtLeast(0.0) }
    val maxScale = JchuChartMath.niceMax(values.max())
    val shownScale by animateFloatAsState(
        targetValue = maxScale.toFloat(),
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
    )
    val drawn = remember { Animatable(0f) }
    LaunchedEffect(points) {
        drawn.snapTo(0f)
        drawn.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
    }
    val marker by animateFloatAsState(
        targetValue = if (selected != null) 1f else 0f,
        animationSpec = tween(durationMillis = 220),
    )
    var lastSelected by remember { mutableStateOf(0) }
    selected?.let { lastSelected = it }

    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    // The scale labels grow with the font size, so the axis column does too.
    val axisWidthPx = with(density) { LineAxisWidth.toPx() * fontScale.coerceAtLeast(1f) }
    val labelStyle = TextStyle(color = colors.label, fontSize = 11.sp)
    // With many points, only some labels fit.
    val labelEvery = if (points.size > 8) 2 else 1

    Box(
        modifier = modifier.semantics {
            contentDescription?.let { this.contentDescription = it }
                ?: run { this.contentDescription = points.joinToString { "${it.description}: ${scaleFormatter(it.value)}" } }
        },
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .pointerInput(points.size) {
                    detectTapGestures { offset ->
                        val plotWidth = size.width - axisWidthPx
                        if (offset.x <= plotWidth + 12.dp.toPx()) {
                            val index = JchuChartMath.nearestPointIndex(offset.x, plotWidth, points.size)
                            currentSelect(if (currentSelected == index) null else index)
                        }
                    }
                }
                .pointerInput(points.size) {
                    detectHorizontalDragGestures { change, _ ->
                        currentSelect(JchuChartMath.nearestPointIndex(change.position.x, size.width - axisWidthPx, points.size))
                    }
                },
        ) {
            val labelHeight = 20.dp.toPx()
            val chartHeight = size.height - labelHeight
            val plotWidth = size.width - axisWidthPx
            val inset = 6.dp.toPx()
            val step = if (points.size > 1) (plotWidth - inset * 2) / (points.size - 1) else 0f
            fun x(i: Int) = if (points.size > 1) inset + step * i else plotWidth / 2f
            fun y(i: Int) = chartHeight - (values[i] / shownScale).toFloat().coerceIn(0f, 1f) * chartHeight

            val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 8f))
            for (s in 0..2) {
                val gy = chartHeight - chartHeight * s / 2f
                drawLine(
                    color = colors.grid,
                    start = Offset(0f, gy),
                    end = Offset(plotWidth, gy),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = if (s == 0) null else dash,
                )
                val label = textMeasurer.measure(scaleFormatter((shownScale * s / 2f).roundToInt().toDouble()), labelStyle)
                drawText(label, topLeft = Offset(plotWidth + 8.dp.toPx(), gy - label.size.height / 2f))
            }

            points.forEachIndexed { i, point ->
                if (i % labelEvery != 0) return@forEachIndexed
                val label = textMeasurer.measure(point.label, labelStyle)
                drawText(label, topLeft = Offset(x(i) - label.size.width / 2f, chartHeight + 4.dp.toPx()))
            }

            // A smooth curve through the points (horizontal tangents between neighbours).
            val line = Path().apply {
                moveTo(x(0), y(0))
                for (i in 1 until points.size) {
                    val mid = (x(i - 1) + x(i)) / 2f
                    cubicTo(mid, y(i - 1), mid, y(i), x(i), y(i))
                }
            }
            clipRect(left = 0f, top = 0f, right = plotWidth * drawn.value + inset, bottom = size.height) {
                if (showArea && points.size > 1) {
                    val area = Path().apply {
                        addPath(line)
                        lineTo(x(points.lastIndex), chartHeight)
                        lineTo(x(0), chartHeight)
                        close()
                    }
                    drawPath(
                        path = area,
                        brush = Brush.verticalGradient(
                            colors = listOf(colors.primary.copy(alpha = .35f), colors.primary.copy(alpha = 0f)),
                            startY = 0f,
                            endY = chartHeight,
                        ),
                    )
                }
                drawPath(
                    path = line,
                    color = colors.primary,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }

            if (marker > 0.01f) {
                val i = lastSelected.coerceIn(0, points.lastIndex)
                drawLine(
                    color = colors.primary.copy(alpha = .35f * marker),
                    start = Offset(x(i), 0f),
                    end = Offset(x(i), chartHeight),
                    strokeWidth = 1.5.dp.toPx(),
                )
                drawCircle(color = colors.primary.copy(alpha = marker), radius = 6.dp.toPx(), center = Offset(x(i), y(i)))
                drawCircle(color = colors.label.copy(alpha = marker), radius = 2.5.dp.toPx(), center = Offset(x(i), y(i)))
            }
        }
    }
}
