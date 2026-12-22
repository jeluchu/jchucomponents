package com.jeluchu.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardDoubleArrowRight
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeluchu.jchucomponents.charts.JchuAnnotationAnchor
import com.jeluchu.jchucomponents.charts.JchuSectorAnnotation
import com.jeluchu.jchucomponents.charts.JchuBarChart
import com.jeluchu.jchucomponents.charts.JchuChartColors
import com.jeluchu.jchucomponents.charts.JchuChartPoint
import com.jeluchu.jchucomponents.charts.JchuDonutChart
import com.jeluchu.jchucomponents.charts.JchuDonutSlice
import com.jeluchu.jchucomponents.charts.JchuLineChart
import com.jeluchu.jchucomponents.charts.JchuPieChart
import com.jeluchu.jchucomponents.charts.JchuRing
import com.jeluchu.jchucomponents.charts.JchuRingsChart

private val chartMonths = listOf("J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")
private val chartSales = listOf(40.0, 0.0, 120.0, 60.0, 0.0, 210.0, 90.0, 15.0, 300.0, 75.0, 160.0, 95.0)

private fun chartPoints(values: List<Double>) =
    values.mapIndexed { index, value -> JchuChartPoint(label = chartMonths[index], value = value, description = "Month ${index + 1}") }

val chartsDemos: List<Demo> by lazy {
    listOf(
        Demo(
            "Charts", "JchuBarChart", "Compose", "Apple-style bar chart: bars rise one after another, dashed gridlines carry the scale, an optional line marks the average and a highlight glides between bars as you tap or drag.",
            """var selected by remember { mutableStateOf<Int?>(null) }

JchuBarChart(
    points = months.map { JchuChartPoint(it.label, it.value) },
    colors = JchuChartColors.from(primary = green, content = onSurface),
    selectedIndex = selected,
    onSelectedIndexChange = { selected = it },
    emptyContent = { Text("No data yet") }
)"""
        ) {
            val p = LocalPalette.current
            var selected by remember { mutableStateOf<Int?>(null) }
            var empty by remember { mutableStateOf(false) }
            val values = if (empty) List(12) { 0.0 } else chartSales
            Column(Modifier.widthIn(max = 420.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(selected?.let { values[it].toLong().toString() } ?: values.sum().toLong().toString(), color = p.fg, fontSize = 28.sp, fontWeight = FontWeight.Black)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Empty", color = p.muted, fontSize = 13.sp)
                        Switch(checked = empty, onCheckedChange = { empty = it; selected = null })
                    }
                }
                JchuBarChart(
                    points = chartPoints(values),
                    colors = JchuChartColors.from(primary = p.accent, content = p.fg),
                    selectedIndex = selected,
                    onSelectedIndexChange = { selected = it },
                    emptyContent = { Text("No data yet", color = p.fg, fontSize = 13.sp) }
                )
            }
        },
        Demo(
            "Charts", "JchuLineChart", "Compose", "Smooth line chart with a gradient area. The line draws itself from left to right and a marker snaps to the nearest point.",
            """var selected by remember { mutableStateOf<Int?>(null) }

JchuLineChart(
    points = months.map { JchuChartPoint(it.label, it.value) },
    colors = JchuChartColors.from(primary = green, content = onSurface),
    selectedIndex = selected,
    onSelectedIndexChange = { selected = it }
)"""
        ) {
            val p = LocalPalette.current
            var selected by remember { mutableStateOf<Int?>(null) }
            Column(Modifier.widthIn(max = 420.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(selected?.let { chartSales[it].toLong().toString() } ?: chartSales.max().toLong().toString(), color = p.fg, fontSize = 28.sp, fontWeight = FontWeight.Black)
                JchuLineChart(
                    points = chartPoints(chartSales),
                    colors = JchuChartColors.from(primary = p.accent, content = p.fg),
                    selectedIndex = selected,
                    onSelectedIndexChange = { selected = it }
                )
            }
        },
        Demo(
            "Charts", "JchuDonutChart", "Compose", "Donut chart in the style of Apple's SectorMark: ring sectors with rounded corners and a thin gap, values inside the slices, a tapped slice grows and centerContent fills the hole.",
            """var selected by remember { mutableStateOf<Int?>(null) }

JchuDonutChart(
    slices = listOf(JchuDonutSlice("Food", 45.0, green), JchuDonutSlice("Shops", 30.0, orange)),
    selectedIndex = selected,
    onSelectedIndexChange = { selected = it },
    showValues = true,
    centerContent = { Text(selected?.let { "${'$'}{slices[it].value}%" } ?: "100%") }
)"""
        ) {
            val p = LocalPalette.current
            var selected by remember { mutableStateOf<Int?>(null) }
            val slices = listOf(
                JchuDonutSlice("Food", 45.0, Color(0xFF66BB6A)),
                JchuDonutSlice("Shops", 30.0, Color(0xFFFFA726)),
                JchuDonutSlice("Services", 15.0, Color(0xFF42A5F5)),
                JchuDonutSlice("Other", 10.0, Color(0xFFAB47BC))
            )
            Column(Modifier.widthIn(max = 320.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(selected?.let { slices[it].label } ?: "Tap a slice", color = p.fg, fontSize = 28.sp, fontWeight = FontWeight.Black)
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    JchuDonutChart(
                        slices = slices,
                        selectedIndex = selected,
                        onSelectedIndexChange = { selected = it },
                        showValues = true,
                        trackColor = p.line,
                        centerContent = {
                            Text(selected?.let { "${slices[it].value.toInt()}%" } ?: "100%", color = p.fg, fontSize = 24.sp, fontWeight = FontWeight.Black)
                        }
                    )
                }
            }
        },
        Demo(
            "Charts", "JchuSectorAnnotation", "Compose", "Labels outside a donut or pie chart, joined to a slice by a dotted line that starts at its start, middle or end.",
            """JchuDonutChart(
    slices = slices,
    annotations = slices.indices.map { i ->
        JchuSectorAnnotation(i, runningTotal(i).toString(), JchuAnnotationAnchor.End)
    }
)"""
        ) {
            val p = LocalPalette.current
            val slices = listOf(
                JchuDonutSlice("Food", 45.0, Color(0xFF66BB6A)),
                JchuDonutSlice("Shops", 30.0, Color(0xFFFFA726)),
                JchuDonutSlice("Services", 15.0, Color(0xFF42A5F5)),
                JchuDonutSlice("Other", 10.0, Color(0xFFAB47BC))
            )
            Box(Modifier.widthIn(max = 360.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                JchuDonutChart(
                    slices = slices,
                    trackColor = p.line,
                    annotations = slices.indices.map { i ->
                        JchuSectorAnnotation(i, slices.take(i + 1).sumOf { it.value }.toInt().toString(), JchuAnnotationAnchor.End)
                    },
                    annotationColor = p.muted
                )
            }
        },
        Demo(
            "Charts", "JchuPieChart", "Compose", "Pie chart in the style of Apple's SectorMark: rounded slices that meet in the middle with a thin gap, with values inside and selection.",
            """var selected by remember { mutableStateOf<Int?>(null) }

JchuPieChart(
    slices = slices,
    selectedIndex = selected,
    onSelectedIndexChange = { selected = it },
    showValues = true
)"""
        ) {
            val p = LocalPalette.current
            var selected by remember { mutableStateOf<Int?>(null) }
            val slices = listOf(
                JchuDonutSlice("Food", 5.5, Color(0xFF8DD3C7)),
                JchuDonutSlice("Shops", 4.7, Color(0xFFFFFFB3)),
                JchuDonutSlice("Services", 4.0, Color(0xFFBEBADA)),
                JchuDonutSlice("Travel", 3.2, Color(0xFFFB8072)),
                JchuDonutSlice("Other", 2.4, Color(0xFF80B1D3))
            )
            Column(Modifier.widthIn(max = 320.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(selected?.let { slices[it].label } ?: "Tap a slice", color = p.fg, fontSize = 28.sp, fontWeight = FontWeight.Black)
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    JchuPieChart(slices = slices, selectedIndex = selected, onSelectedIndexChange = { selected = it }, showValues = true, valueColor = Color(0xFF1F2A23))
                }
            }
        },
        Demo(
            "Charts", "JchuRingsChart", "Compose", "Concentric activity rings in the style of Apple's Activity app: rounded ends, a gradient that darkens towards the start and rings that wrap past 100%.",
            """JchuRingsChart(
    rings = listOf(
        JchuRing("Move", .8f, pink, Icons.AutoMirrored.Filled.ArrowForward),
        JchuRing("Exercise", 1.15f, green, Icons.Filled.KeyboardDoubleArrowRight),
        JchuRing("Stand", .55f, cyan, Icons.Filled.KeyboardArrowUp)
    )
)"""
        ) {
            val p = LocalPalette.current
            Column(Modifier.widthIn(max = 320.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Move 80%", color = p.fg, fontSize = 28.sp, fontWeight = FontWeight.Black)
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    JchuRingsChart(
                        rings = listOf(
                            JchuRing("Move", .8f, Color(0xFFFF2D6F), Icons.AutoMirrored.Filled.ArrowForward),
                            JchuRing("Exercise", 1.15f, Color(0xFF9DF700), Icons.Filled.KeyboardDoubleArrowRight),
                            JchuRing("Stand", .55f, Color(0xFF00E5E0), Icons.Filled.KeyboardArrowUp)
                        )
                    )
                }
            }
        }
    )
}
