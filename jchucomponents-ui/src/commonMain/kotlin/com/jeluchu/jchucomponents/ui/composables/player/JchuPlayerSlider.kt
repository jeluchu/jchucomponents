package com.jeluchu.jchucomponents.ui.composables.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val HandleWidth = 4.dp
private val HandleGap = 4.dp

/**
 * A thick seek bar with a slim upright handle and a gap on both sides of it. It stays a Material slider, so dragging,
 * keys and screen readers work as usual.
 *
 * @param value position as a fraction.
 * @param color the played part and the handle.
 * @param marks chapter boundaries as fractions.
 * @param wavy draws the played part as the expressive wave, moving while [playing] and flat while paused.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun JchuPlayerSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
    color: Color = MaterialTheme.colorScheme.primary,
    marks: List<Float> = emptyList(),
    wavy: Boolean = false,
    playing: Boolean = false,
    trackHeight: Dp = 10.dp,
    handleHeight: Dp = 28.dp
) {
    val played = if (enabled) color else color.copy(alpha = 0.5f)
    val rest = Color.White.copy(alpha = if (enabled) 0.28f else 0.18f)
    val amplitude by animateFloatAsState(
        targetValue = if (playing) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
        label = "wave"
    )
    val state = remember { SliderState(value) }
    state.value = value
    Slider(
        state = state,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        enabled = enabled,
        modifier = modifier,
        thumb = { Box(Modifier.size(HandleWidth, handleHeight).background(if (enabled) color else played, CircleShape)) },
        track = {
            if (wavy) {
                val stroke = with(LocalDensity.current) { Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round) }
                LinearWavyProgressIndicator(
                    progress = { value },
                    modifier = Modifier.fillMaxWidth().height(14.dp).clearAndSetSemantics {},
                    color = played,
                    trackColor = rest,
                    stroke = stroke,
                    trackStroke = stroke,
                    gapSize = HandleGap * 2,
                    amplitude = { amplitude },
                    wavelength = 32.dp
                )
            } else {
                Canvas(Modifier.fillMaxWidth().height(trackHeight)) {
                    // The canvas is the handle's travel, so x is where the handle's centre sits.
                    val x = size.width * value.coerceIn(0f, 1f)
                    val space = (HandleWidth / 2 + HandleGap).toPx()
                    segment(0f, x - space, played, outerLeft = true, outerRight = false)
                    segment(x + space, size.width, rest, outerLeft = false, outerRight = true)
                    // Chapter boundaries, as thin cuts across the bar.
                    val cut = 2.dp.toPx()
                    marks.forEach { fraction ->
                        drawRect(
                            Color.Black.copy(alpha = 0.7f),
                            topLeft = Offset(size.width * fraction - cut / 2, 0f),
                            size = Size(cut, size.height)
                        )
                    }
                }
            }
        }
    )
}

/** Part of the track: round on the ends of the bar, nearly square next to the handle. */
private fun DrawScope.segment(
    start: Float,
    end: Float,
    color: Color,
    outerLeft: Boolean,
    outerRight: Boolean
) {
    if (end <= start) return
    val outer = CornerRadius(size.height / 2)
    val inner = CornerRadius(2.dp.toPx())
    val left = if (outerLeft) outer else inner
    val right = if (outerRight) outer else inner
    drawPath(Path().apply { addRoundRect(RoundRect(Rect(start, 0f, end, size.height), left, right, right, left)) }, color)
}
