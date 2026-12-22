package com.jeluchu.jchucomponents.charts

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * One value of a bar or line chart: the [label] drawn under it, its [value] and a [description] that
 * accessibility services read (defaults to the label).
 */
@Immutable
public data class JchuChartPoint(
    val label: String,
    val value: Double,
    val description: String = label,
)

/** One slice of a [JchuDonutChart]. */
@Immutable
public data class JchuDonutSlice(
    val label: String,
    val value: Double,
    val color: Color,
)

/** Where along a slice an annotation points: its start, its middle or its end (clockwise). */
public enum class JchuAnnotationAnchor { Start, Middle, End }

/**
 * A label drawn outside a [JchuDonutChart] or [JchuPieChart], joined to the slice at [sliceIndex] by a dotted
 * line that starts at the [anchor] angle of the slice.
 */
@Immutable
public data class JchuSectorAnnotation(
    val sliceIndex: Int,
    val text: String,
    val anchor: JchuAnnotationAnchor = JchuAnnotationAnchor.Middle,
)

/** Colours of the bar and line charts. */
@Immutable
public data class JchuChartColors(
    /** Bars, line and area. */
    val primary: Color,
    /** Gridlines, baseline and the stub of an empty bar. */
    val grid: Color,
    /** Axis labels. */
    val label: Color,
    /** The average line. */
    val average: Color = Color(0xFFFFB74D),
) {
    public companion object {
        /** Derives grid and label colours from one [content] colour, so it works on any background. */
        public fun from(primary: Color, content: Color, average: Color = Color(0xFFFFB74D)): JchuChartColors =
            JchuChartColors(primary = primary, grid = content.copy(alpha = .25f), label = content.copy(alpha = .7f), average = average)
    }
}

/** Default text for the values on the scale: whole numbers without decimals, others with one. */
public fun jchuDefaultValueFormat(value: Double): String =
    if (value % 1.0 == 0.0) value.toLong().toString() else ((value * 10).toLong() / 10.0).toString()
