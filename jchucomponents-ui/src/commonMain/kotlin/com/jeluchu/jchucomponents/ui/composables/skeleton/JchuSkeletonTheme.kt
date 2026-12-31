package com.jeluchu.jchucomponents.ui.composables.skeleton

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** How a skeleton moves while the content loads. The blocks of a screen always move together. */
@Immutable
sealed interface JchuSkeletonStyle {
    /**
     * A band of light that crosses the whole screen, passing from one block to the next.
     *
     * @param bandWidth How wide the light is.
     * @param angle Tilt of the band in degrees; 0 moves it straight to the end side.
     */
    data class Shimmer(
        val durationMillis: Int = 1_300,
        val bandWidth: Dp = 240.dp,
        val angle: Float = 20f
    ) : JchuSkeletonStyle

    /** Every block brightens and dims at once. The quietest one, for small areas. */
    data class Pulse(
        val durationMillis: Int = 1_600
    ) : JchuSkeletonStyle

    /** As [Pulse], but the blocks follow one another from top to bottom. */
    data class Wave(
        val durationMillis: Int = 1_800
    ) : JchuSkeletonStyle

    /** No movement. The others also stay still when the device asks to remove animations. */
    data object Still : JchuSkeletonStyle
}

/**
 * Look of the skeletons below [LocalJchuSkeletonTheme]. Colors left unspecified come from the Material theme.
 *
 * @param highlightColor What the light, or the brightest moment, is made of.
 */
@Immutable
data class JchuSkeletonTheme(
    val style: JchuSkeletonStyle = JchuSkeletonStyle.Shimmer(),
    val color: Color = Color.Unspecified,
    val highlightColor: Color = Color.Unspecified,
    val shape: Shape = RoundedCornerShape(8.dp)
)

/** Provide it once in the theme of the app to give every skeleton the same look. */
val LocalJchuSkeletonTheme = staticCompositionLocalOf { JchuSkeletonTheme() }
