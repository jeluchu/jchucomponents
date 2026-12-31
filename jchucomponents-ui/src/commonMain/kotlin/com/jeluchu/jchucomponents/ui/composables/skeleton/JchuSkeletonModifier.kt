package com.jeluchu.jchucomponents.ui.composables.skeleton

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.SemanticsModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.invalidateSemantics
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Covers this element with a skeleton of its same size while [visible], and fades it out to reveal the content.
 *
 * Put it on the real layout, filled with sample data, so nothing moves when the data arrives:
 *
 * ```
 * Text(text = user?.name ?: "Name Surname", modifier = Modifier.jchuSkeleton(visible = user == null))
 * ```
 *
 * The covered content is hidden from screen readers but still takes touches, so disable its clicks while it loads.
 */
@Composable
fun Modifier.jchuSkeleton(
    visible: Boolean = true,
    theme: JchuSkeletonTheme = LocalJchuSkeletonTheme.current,
    shape: Shape = theme.shape
): Modifier {
    val color = theme.color.takeOrElse { MaterialTheme.colorScheme.surfaceContainerHighest }
    val highlight = theme.highlightColor.takeOrElse { color.lighter() }
    return this then SkeletonElement(visible, theme.style, color, highlight, shape)
}

/** White at the same strength would dazzle on a dark block and hardly show on a light one. */
private fun Color.lighter(): Color = lerp(this, Color.White, if (luminance() < 0.5f) 0.12f else 0.6f)

private data class SkeletonElement(
    val visible: Boolean,
    val style: JchuSkeletonStyle,
    val color: Color,
    val highlight: Color,
    val shape: Shape
) : ModifierNodeElement<SkeletonNode>() {
    override fun create() = SkeletonNode(visible, style, color, highlight, shape)

    override fun update(node: SkeletonNode) = node.update(visible, style, color, highlight, shape)

    override fun InspectorInfo.inspectableProperties() {
        name = "jchuSkeleton"
        properties["visible"] = visible
        properties["style"] = style
    }
}

private class SkeletonNode(
    private var visible: Boolean,
    private var style: JchuSkeletonStyle,
    private var color: Color,
    private var highlight: Color,
    private var shape: Shape
) : Modifier.Node(),
    DrawModifierNode,
    GlobalPositionAwareModifierNode,
    SemanticsModifierNode {
    private val cover = Animatable(if (visible) 1f else 0f)
    private var progress = 0f
    private var position = Offset.Zero
    private var root = IntSize.Zero
    private var motion: Job? = null

    override val shouldAutoInvalidate = false
    override val shouldClearDescendantSemantics get() = visible

    override fun SemanticsPropertyReceiver.applySemantics() = Unit

    override fun onAttach() {
        coroutineScope.launch { cover.snapTo(if (visible) 1f else 0f) }
        if (visible) move()
    }

    override fun onDetach() {
        motion = null
    }

    fun update(visible: Boolean, style: JchuSkeletonStyle, color: Color, highlight: Color, shape: Shape) {
        val wasVisible = this.visible
        val styleChanged = this.style != style
        this.visible = visible
        this.style = style
        this.color = color
        this.highlight = highlight
        this.shape = shape
        if (wasVisible != visible) {
            invalidateSemantics()
            coroutineScope.launch {
                if (visible) {
                    cover.snapTo(1f)
                } else {
                    cover.animateTo(0f, tween(FADE_OUT_MILLIS))
                    if (!this@SkeletonNode.visible) stop()
                }
            }
        }
        if (visible && (!wasVisible || styleChanged)) move()
        invalidateDraw()
    }

    private fun stop() {
        motion?.cancel()
        motion = null
    }

    /** Reads the time of the frame instead of keeping its own, so all the blocks are at the same point. */
    private fun move() {
        stop()
        progress = 0f
        val duration = style.durationMillis
        if (duration <= 0) return
        motion =
            coroutineScope.launch {
                if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) return@launch
                while (true) {
                    withInfiniteAnimationFrameMillis { time -> progress = (time % duration).toFloat() / duration }
                    invalidateDraw()
                }
            }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        val newPosition = coordinates.positionInRoot()
        val newRoot = coordinates.findRootCoordinates().size
        if (newPosition == position && newRoot == root) return
        position = newPosition
        root = newRoot
        invalidateDraw()
    }

    override fun ContentDrawScope.draw() {
        val alpha = cover.value
        if (alpha < 1f) drawContent()
        if (alpha <= 0f) return
        val outline: Outline = shape.createOutline(size, layoutDirection, this)
        drawOutline(outline = outline, brush = brush(), alpha = alpha)
    }

    private fun ContentDrawScope.brush(): Brush =
        when (val style = style) {
            is JchuSkeletonStyle.Shimmer -> shimmer(style)
            is JchuSkeletonStyle.Pulse -> SolidColor(glow(progress))
            is JchuSkeletonStyle.Wave -> SolidColor(glow(progress - position.y / root.height.coerceAtLeast(1)))
            JchuSkeletonStyle.Still -> SolidColor(color)
        }

    private fun glow(turns: Float): Color = lerp(color, highlight, (1f - cos(turns * 2 * PI.toFloat())) / 2)

    /** The band lives in the coordinates of the screen: each block draws the part of it that crosses its place. */
    private fun ContentDrawScope.shimmer(style: JchuSkeletonStyle.Shimmer): Brush {
        val radians = style.angle * PI.toFloat() / 180
        val direction = Offset(if (layoutDirection == LayoutDirection.Rtl) -cos(radians) else cos(radians), sin(radians))
        val corners = listOf(0f, root.width * direction.x, root.height * direction.y, root.width * direction.x + root.height * direction.y)
        val band = style.bandWidth.toPx()
        val start = corners.min() - band + progress * (corners.max() - corners.min() + band)
        return Brush.linearGradient(
            colors = listOf(color, highlight, color),
            start = direction * start - position,
            end = direction * (start + band) - position
        )
    }
}

private val JchuSkeletonStyle.durationMillis: Int
    get() =
        when (this) {
            is JchuSkeletonStyle.Shimmer -> durationMillis
            is JchuSkeletonStyle.Pulse -> durationMillis
            is JchuSkeletonStyle.Wave -> durationMillis
            JchuSkeletonStyle.Still -> 0
        }

private const val FADE_OUT_MILLIS = 250
