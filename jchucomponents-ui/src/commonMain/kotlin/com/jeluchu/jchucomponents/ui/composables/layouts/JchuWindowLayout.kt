package com.jeluchu.jchucomponents.ui.composables.layouts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Width buckets, aligned with the Material window size classes: compact < 600dp, medium < 840dp, expanded >= 840dp.
 *
 * An unfolded foldable, a tablet or a phone in landscape usually lands in medium or expanded.
 */
enum class JchuWindowWidthClass { Compact, Medium, Expanded }

/**
 * Height buckets, aligned with the Material window size classes: compact < 480dp, medium < 900dp, expanded >= 900dp.
 *
 * A phone in landscape is almost always compact in height.
 */
enum class JchuWindowHeightClass { Compact, Medium, Expanded }

/** Size of the window the app is drawn in, with the buckets a layout usually depends on. */
@Immutable
data class JchuWindowLayout(
    val width: Dp,
    val height: Dp
) {
    val widthClass: JchuWindowWidthClass
        get() =
            when {
                width < 600.dp -> JchuWindowWidthClass.Compact
                width < 840.dp -> JchuWindowWidthClass.Medium
                else -> JchuWindowWidthClass.Expanded
            }

    val heightClass: JchuWindowHeightClass
        get() =
            when {
                height < 480.dp -> JchuWindowHeightClass.Compact
                height < 900.dp -> JchuWindowHeightClass.Medium
                else -> JchuWindowHeightClass.Expanded
            }

    val isLandscape: Boolean get() = width > height

    /** Not much vertical room: a phone in landscape, split screen or the cover screen of a foldable. */
    val isCompactHeight: Boolean get() = heightClass == JchuWindowHeightClass.Compact

    /** Enough horizontal room to place content side by side. */
    val isWide: Boolean get() = widthClass != JchuWindowWidthClass.Compact

    /** Whether two panes pay off: the window is wide, or it is a small landscape one with little height. */
    val useTwoPane: Boolean get() = isWide || (isLandscape && isCompactHeight)
}

/** Current [JchuWindowLayout], updated on rotation, fold, split screen and window resizes. */
@Composable
fun rememberJchuWindowLayout(): JchuWindowLayout {
    val size = LocalWindowInfo.current.containerSize
    val density = LocalDensity.current
    return remember(size, density) {
        with(density) { JchuWindowLayout(width = size.width.toDp(), height = size.height.toDp()) }
    }
}

/** Default widths for [JchuContentMaxWidth] and [JchuHorizontalSafeArea]. */
object JchuWindowLayoutDefaults {
    /** Widest a single column of content gets before it is centered instead of stretched. */
    val ContentMaxWidth: Dp = 640.dp

    /** Widest a whole screen, bars included, gets before it is centered. */
    val ScreenMaxWidth: Dp = 840.dp
}

/**
 * Keeps [content] centered and no wider than [maxWidth].
 *
 * It changes nothing on a phone in portrait; on tablets, unfolded foldables and landscape it stops the content from
 * stretching.
 */
@Composable
fun JchuContentMaxWidth(
    modifier: Modifier = Modifier,
    maxWidth: Dp = JchuWindowLayoutDefaults.ContentMaxWidth,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Box(modifier = Modifier.widthIn(max = maxWidth).fillMaxWidth(), content = content)
    }
}

/**
 * Keeps [content] clear of the display cutout and the side system bars, painting the gutters with [color] so no band of
 * another color shows.
 *
 * Vertical insets are left to the scaffold of each screen.
 *
 * @param maxContentWidth widest the content gets before it is centered, or [Dp.Unspecified] for no limit.
 */
@Composable
fun JchuHorizontalSafeArea(
    color: Color,
    modifier: Modifier = Modifier,
    maxContentWidth: Dp = JchuWindowLayoutDefaults.ScreenMaxWidth,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(color)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        contentAlignment = Alignment.TopCenter
    ) {
        // widthIn ignores an unspecified maximum, so Dp.Unspecified needs no special case.
        Box(modifier = Modifier.widthIn(max = maxContentWidth).fillMaxSize(), content = content)
    }
}
