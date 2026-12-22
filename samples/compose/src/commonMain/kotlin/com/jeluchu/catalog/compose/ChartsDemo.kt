package com.jeluchu.catalog.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardDoubleArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

private val Months = listOf("E", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")
private val Sales = listOf(40.0, 0.0, 120.0, 60.0, 0.0, 210.0, 90.0, 15.0, 300.0, 75.0, 160.0, 95.0)

private fun points(values: List<Double>) =
    values.mapIndexed { index, value -> JchuChartPoint(label = Months[index], value = value, description = "Month ${index + 1}") }

@Composable
internal fun ChartsDemo(onOpen: () -> Unit) {
    Text("Charts", style = MaterialTheme.typography.titleLarge)
    Button(onClick = onOpen) { Text("Open the charts") }
}

@Composable
internal fun ChartsDemoScreen(onBack: () -> Unit) {
    // The catalog theme is always light, so this screen follows the system to show the charts in both.
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
        Surface(color = MaterialTheme.colorScheme.background) { ChartsDemoContent(onBack) }
    }
}

@Composable
private fun ChartsDemoContent(onBack: () -> Unit) {
    var empty by remember { mutableStateOf(false) }
    var barSelection by remember { mutableStateOf<Int?>(null) }
    var lineSelection by remember { mutableStateOf<Int?>(null) }
    var donutSelection by remember { mutableStateOf<Int?>(null) }
    var pieSelection by remember { mutableStateOf<Int?>(null) }
    val values = if (empty) List(12) { 0.0 } else Sales
    val colors = JchuChartColors.from(primary = if (isSystemInDarkTheme()) Color(0xFF81C784) else Color(0xFF2E7D32), content = MaterialTheme.colorScheme.onSurface)
    val slices = listOf(
        JchuDonutSlice("Food", 45.0, Color(0xFF66BB6A)),
        JchuDonutSlice("Shops", 30.0, Color(0xFFFFA726)),
        JchuDonutSlice("Services", 15.0, Color(0xFF42A5F5)),
        JchuDonutSlice("Other", 10.0, Color(0xFFAB47BC)),
    )

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TextButton(onClick = onBack) { Text("Back") }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Empty data", fontWeight = FontWeight.Bold)
            Switch(checked = empty, onCheckedChange = { empty = it; barSelection = null; lineSelection = null })
        }

        ChartCard("Bar chart", barSelection?.let { values[it].toLong().toString() } ?: values.sum().toLong().toString()) {
            JchuBarChart(
                points = points(values),
                colors = colors,
                selectedIndex = barSelection,
                onSelectedIndexChange = { barSelection = it },
                emptyContent = { Text("No data yet", fontSize = 13.sp) },
            )
        }
        ChartCard("Line and area chart", lineSelection?.let { values[it].toLong().toString() } ?: values.max().toLong().toString()) {
            JchuLineChart(
                points = points(values),
                colors = colors,
                selectedIndex = lineSelection,
                onSelectedIndexChange = { lineSelection = it },
            )
        }
        ChartCard("Donut chart", donutSelection?.let { slices[it].label } ?: "Tap a slice") {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                JchuDonutChart(
                    slices = slices,
                    modifier = Modifier.fillMaxWidth(.7f),
                    selectedIndex = donutSelection,
                    onSelectedIndexChange = { donutSelection = it },
                    showValues = true,
                    centerContent = {
                        Text(
                            text = donutSelection?.let { "${slices[it].value.toInt()}%" } ?: "100%",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                        )
                    },
                )
            }
        }
        ChartCard("Donut with annotations", "Running total") {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                JchuDonutChart(
                    slices = slices,
                    modifier = Modifier.fillMaxWidth(),
                    annotations = slices.indices.map { i ->
                        JchuSectorAnnotation(i, slices.take(i + 1).sumOf { it.value }.toInt().toString(), JchuAnnotationAnchor.End)
                    },
                    annotationColor = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        ChartCard("Pie chart", pieSelection?.let { slices[it].label } ?: "Tap a slice") {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                JchuPieChart(
                    slices = slices,
                    modifier = Modifier.fillMaxWidth(.7f),
                    selectedIndex = pieSelection,
                    onSelectedIndexChange = { pieSelection = it },
                    showValues = true,
                )
            }
        }
        ChartCard("Activity rings", "Move 80%") {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                JchuRingsChart(
                    rings = listOf(
                        JchuRing("Move", .8f, Color(0xFFFF2D6F), Icons.AutoMirrored.Filled.ArrowForward),
                        JchuRing("Exercise", 1.15f, Color(0xFF9DF700), Icons.Filled.KeyboardDoubleArrowRight),
                        JchuRing("Stand", .55f, Color(0xFF00E5E0), Icons.Filled.KeyboardArrowUp),
                    ),
                    modifier = Modifier.fillMaxWidth(.7f),
                )
            }
        }
    }
}

@Composable
private fun ChartCard(title: String, value: String, content: @Composable () -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp),
    ) {
        Text(title, fontSize = 13.sp)
        Text(value, fontSize = 30.sp, fontWeight = FontWeight.Black)
        content()
    }
}
