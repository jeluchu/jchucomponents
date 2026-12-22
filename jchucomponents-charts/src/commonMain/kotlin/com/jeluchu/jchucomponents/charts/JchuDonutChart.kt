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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * Donut chart in the Apple style: slices with rounded ends sweep in clockwise, with a small gap between them
 * ([gapDegrees] is the visible gap between two rounded ends). Tapping a slice makes it
 * grow a little; tapping it again or the centre clears it. [centerContent] is drawn in the hole (the
 * total, or the selected slice). Selection is hoisted like in the other charts.
 */
@Composable
public fun JchuDonutChart(
    slices: List<JchuDonutSlice>,
    modifier: Modifier = Modifier,
    selectedIndex: Int? = null,
    onSelectedIndexChange: ((Int?) -> Unit)? = null,
    thickness: Dp = 28.dp,
    gapDegrees: Float = 4f,
    trackColor: Color = Color.Gray.copy(alpha = .2f),
    centerContent: (@Composable BoxScope.() -> Unit)? = null,
    contentDescription: String? = null,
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
                label = "donut-slice-$index",
            )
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
                .pointerInput(slices, total) {
                    detectTapGestures { offset ->
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val dx = offset.x - c.x
                        val dy = offset.y - c.y
                        val radius = sqrt(dx * dx + dy * dy)
                        val outer = minOf(size.width, size.height) / 2f
                        if (total <= 0.0 || radius > outer || radius < outer - thickness.toPx() * 1.6f) {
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
            val stroke = thickness.toPx()
            val grow = stroke * 0.25f
            val outer = size.minDimension / 2f - grow
            val rect = Size(outer * 2f - stroke, outer * 2f - stroke)
            val topLeft = Offset(size.width / 2f - rect.width / 2f, size.height / 2f - rect.height / 2f)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = rect,
                style = Stroke(width = stroke),
            )
            if (total <= 0.0) return@Canvas
            var start = -90f
            val midRadius = rect.width / 2f
            slices.forEachIndexed { index, slice ->
                val span = JchuChartMath.fraction(slice.value.coerceAtLeast(0.0), total) * 360f
                val gap = if (slices.size > 1 && span > gapDegrees) gapDegrees else 0f
                val f = focus[index].value
                val width = stroke + grow * f
                // The round caps stick out half a stroke past each end of the arc, so the arc is shortened by that
                // angle and the visible slice still ends where the gap starts.
                val capDegrees = (width / 2f / (midRadius + grow * f)) * 180f / PI.toFloat()
                val visible = (span - gap) * sweep.value
                drawArc(
                    color = slice.color,
                    startAngle = start + gap / 2f + capDegrees,
                    sweepAngle = (visible - capDegrees * 2f).coerceAtLeast(0.01f),
                    useCenter = false,
                    topLeft = topLeft - Offset(grow * f, grow * f),
                    size = Size(rect.width + grow * 2f * f, rect.height + grow * 2f * f),
                    style = Stroke(width = width, cap = StrokeCap.Round),
                )
                start += span * sweep.value
            }
        }
        centerContent?.invoke(this)
    }
}
