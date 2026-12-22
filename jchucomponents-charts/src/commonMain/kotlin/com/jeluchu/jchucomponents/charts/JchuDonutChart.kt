package com.jeluchu.jchucomponents.charts

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Donut chart in the style of Apple's `SectorMark`: every slice is a ring sector with rounded corners
 * ([cornerRadius]) and a thin gap ([gap]) between neighbours. The slices sweep in clockwise, a tapped slice grows
 * and tapping it again or the empty space clears it. [centerContent] is drawn in the hole (the total, or the
 * selected slice). With [showValues] each slice shows its value when it is wide enough, and [annotations] put
 * labels outside the ring, joined to a slice by a dotted line. Selection is hoisted like
 * in the other charts.
 */
@Composable
public fun JchuDonutChart(
    slices: List<JchuDonutSlice>,
    modifier: Modifier = Modifier,
    selectedIndex: Int? = null,
    onSelectedIndexChange: ((Int?) -> Unit)? = null,
    thickness: Dp = 44.dp,
    cornerRadius: Dp = 8.dp,
    gap: Dp = 3.dp,
    trackColor: Color = Color.Gray.copy(alpha = .15f),
    showValues: Boolean = false,
    valueFormatter: (Double) -> String = ::jchuDefaultValueFormat,
    valueColor: Color = Color.White,
    annotations: List<JchuSectorAnnotation> = emptyList(),
    annotationColor: Color = Color.Gray,
    centerContent: (@Composable BoxScope.() -> Unit)? = null,
    contentDescription: String? = null,
) {
    JchuSectorChart(
        slices = slices,
        modifier = modifier,
        selectedIndex = selectedIndex,
        onSelectedIndexChange = onSelectedIndexChange,
        thickness = thickness,
        cornerRadius = cornerRadius,
        gap = gap,
        trackColor = trackColor,
        showValues = showValues,
        valueFormatter = valueFormatter,
        valueColor = valueColor,
        annotations = annotations,
        annotationColor = annotationColor,
        centerContent = centerContent,
        contentDescription = contentDescription,
    )
}

/**
 * Pie chart in the style of Apple's `SectorMark` without an inner radius: rounded slices that meet in the
 * middle with a thin gap. It animates, selects and shows values like [JchuDonutChart].
 */
@Composable
public fun JchuPieChart(
    slices: List<JchuDonutSlice>,
    modifier: Modifier = Modifier,
    selectedIndex: Int? = null,
    onSelectedIndexChange: ((Int?) -> Unit)? = null,
    cornerRadius: Dp = 10.dp,
    gap: Dp = 4.dp,
    showValues: Boolean = false,
    valueFormatter: (Double) -> String = ::jchuDefaultValueFormat,
    valueColor: Color = Color.White,
    annotations: List<JchuSectorAnnotation> = emptyList(),
    annotationColor: Color = Color.Gray,
    contentDescription: String? = null,
) {
    JchuSectorChart(
        slices = slices,
        modifier = modifier,
        selectedIndex = selectedIndex,
        onSelectedIndexChange = onSelectedIndexChange,
        thickness = null,
        cornerRadius = cornerRadius,
        gap = gap,
        trackColor = null,
        showValues = showValues,
        valueFormatter = valueFormatter,
        valueColor = valueColor,
        annotations = annotations,
        annotationColor = annotationColor,
        centerContent = null,
        contentDescription = contentDescription,
    )
}
