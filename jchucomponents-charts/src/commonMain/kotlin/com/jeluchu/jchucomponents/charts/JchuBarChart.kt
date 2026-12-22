package com.jeluchu.jchucomponents.charts

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private val AxisWidth = 36.dp

/**
 * Apple-style bar chart: bars flat on the baseline with a rounded top that rise one after another with a
 * little bounce, dashed gridlines with the scale on the right, a label under each bar, an optional average
 * line, and a highlight that glides between bars when you tap or drag across them.
 *
 * The selection is hoisted: pass [selectedIndex] and [onSelectedIndexChange] to show the selected value
 * elsewhere (a big figure above the chart, for instance). Without them the chart keeps its own selection.
 * When every value is zero the bars stay as faint stubs and [emptyContent], if any, is shown over them,
 * so the chart never changes height between states.
 */
@Composable
public fun JchuBarChart(
    points: List<JchuChartPoint>,
    colors: JchuChartColors,
    modifier: Modifier = Modifier,
    selectedIndex: Int? = null,
    onSelectedIndexChange: ((Int?) -> Unit)? = null,
    showAverage: Boolean = true,
    scaleFormatter: (Double) -> String = ::jchuDefaultValueFormat,
    height: Dp = 180.dp,
    emptyContent: (@Composable BoxScope.() -> Unit)? = null,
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
    val average = if (showAverage) JchuChartMath.averageFromFirstActive(values) else 0.0
    val isEmpty = values.all { it == 0.0 }

    val shownScale by animateFloatAsState(
        targetValue = maxScale.toFloat(),
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
    )
    val shownAverage by animateFloatAsState(
        targetValue = average.toFloat(),
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
    )
    // One height per bar: they rise in a cascade with a little bounce, and morph when the data changes.
    val barHeights = remember(points.size) { List(points.size) { Animatable(0f) } }
    LaunchedEffect(values, maxScale) {
        values.forEachIndexed { index, value ->
            launch {
                delay(index * 45L)
                barHeights[index].animateTo(
                    targetValue = (value / maxScale).toFloat().coerceIn(0f, 1f),
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessLow),
                )
            }
        }
    }
    // The highlight is a single value that glides between bars, so a dragging finger slides it along.
    var lastSelected by remember { mutableStateOf(0) }
    selected?.let { lastSelected = it }
    val focusPosition by animateFloatAsState(
        targetValue = lastSelected.toFloat(),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium),
    )
    val focusAmount by animateFloatAsState(
        targetValue = if (selected != null) 1f else 0f,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
    )
    val emptyAlpha by animateFloatAsState(
        targetValue = if (isEmpty) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
    )

    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    // The scale labels grow with the font size, so the axis column does too.
    val axisWidthPx = with(density) { AxisWidth.toPx() * fontScale.coerceAtLeast(1f) }
    val axisStyle = TextStyle(color = colors.label, fontSize = 11.sp)

    Box(
        contentAlignment = Alignment.Center,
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
                        if (offset.x <= plotWidth) {
                            val index = JchuChartMath.slotIndexAt(offset.x, plotWidth, points.size)
                            currentSelect(if (currentSelected == index) null else index)
                        }
                    }
                }
                .pointerInput(points.size) {
                    detectHorizontalDragGestures { change, _ ->
                        val plotWidth = size.width - axisWidthPx
                        currentSelect(JchuChartMath.slotIndexAt(change.position.x, plotWidth, points.size))
                    }
                },
        ) {
            val labelHeight = 20.dp.toPx()
            val chartHeight = size.height - labelHeight
            val plotWidth = size.width - axisWidthPx
            val slot = plotWidth / points.size
            val barWidth = slot * 0.58f

            // Dashed gridlines with the scale on the right.
            val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 8f))
            for (step in 0..2) {
                val y = chartHeight - chartHeight * step / 2f
                drawLine(
                    color = colors.grid.copy(alpha = colors.grid.alpha * if (step == 0) 1.4f else 0.8f),
                    start = Offset(0f, y),
                    end = Offset(plotWidth, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = if (step == 0) null else dash,
                )
                val label = textMeasurer.measure(scaleFormatter((shownScale * step / 2f).roundToInt().toDouble()), axisStyle)
                drawText(label, topLeft = Offset(plotWidth + 8.dp.toPx(), y - label.size.height / 2f))
            }

            points.forEachIndexed { index, point ->
                // 1 on the highlighted bar, fading to 0 one bar away.
                val strength = (1f - abs(index - focusPosition)).coerceIn(0f, 1f) * focusAmount
                val grown = barHeights[index].value
                val barHeight = (grown.coerceIn(0f, 1.04f) * chartHeight).coerceAtLeast(3.dp.toPx())
                // A bar with nothing in it is a faint stub; it warms into a real bar as it grows.
                val fill = (grown / 0.04f).coerceIn(0f, 1f)
                val widthNow = barWidth * (1f + 0.14f * strength)
                val left = index * slot + (slot - widthNow) / 2f
                val alpha = 1f - focusAmount * (1f - strength) * 0.65f
                // Flat on the baseline, rounded only at the top.
                val topRadius = CornerRadius(minOf(widthNow / 4f, barHeight))
                drawPath(
                    path = Path().apply {
                        addRoundRect(
                            RoundRect(
                                left = left,
                                top = chartHeight - barHeight,
                                right = left + widthNow,
                                bottom = chartHeight,
                                topLeftCornerRadius = topRadius,
                                topRightCornerRadius = topRadius,
                            ),
                        )
                    },
                    color = lerp(colors.grid.copy(alpha = .2f), colors.primary.copy(alpha = alpha), fill),
                )
                val label = textMeasurer.measure(
                    point.label,
                    axisStyle.copy(
                        fontWeight = if (strength > .5f) FontWeight.Bold else FontWeight.Normal,
                        color = colors.label.copy(alpha = colors.label.alpha * (0.65f + 0.35f * (1f - focusAmount * (1f - strength)))),
                    ),
                )
                drawText(label, topLeft = Offset(index * slot + (slot - label.size.width) / 2f, chartHeight + 4.dp.toPx()))
            }

            if (average > 0.0) {
                val y = chartHeight - (shownAverage / shownScale).coerceIn(0f, 1f) * chartHeight
                drawLine(
                    color = colors.average,
                    start = Offset(0f, y),
                    end = Offset(plotWidth, y),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
        if (emptyContent != null && emptyAlpha > 0.01f) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
                    // Centred over the bars only, clear of the scale and the labels.
                    .padding(bottom = 24.dp, end = with(density) { axisWidthPx.toDp() })
                    .graphicsAlpha(emptyAlpha),
                content = emptyContent,
            )
        }
    }
}
