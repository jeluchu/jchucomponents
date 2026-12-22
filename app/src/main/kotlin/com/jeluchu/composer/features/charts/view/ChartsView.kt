package com.jeluchu.composer.features.charts.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardDoubleArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.jeluchu.composer.core.ui.theme.milky
import com.jeluchu.composer.core.ui.theme.primary
import com.jeluchu.composer.core.ui.theme.secondary
import com.jeluchu.composer.core.utils.Names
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
import com.jeluchu.jchucomponents.navigation3.BackStackBack
import com.jeluchu.jchucomponents.navigation3.Screen
import com.jeluchu.jchucomponents.ui.composables.column.JchuScrollableColumn

private val Months = listOf("E", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")
private val Sales = listOf(40.0, 0.0, 120.0, 60.0, 0.0, 210.0, 90.0, 15.0, 300.0, 75.0, 160.0, 95.0)

private fun points(values: List<Double>) = values.mapIndexed { index, value ->
    JchuChartPoint(label = Months[index], value = value, description = "Month ${index + 1}")
}

@Composable
@Screen(graph = "Charts")
fun ChartsView(@BackStackBack onBack: () -> Unit) {
    Charts(onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Charts(onBack: () -> Unit) =
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text(text = Names.charts, color = milky, fontWeight = FontWeight.ExtraBold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = secondary),
            )
        },
        containerColor = secondary,
    ) { contentPadding ->
        var empty by remember { mutableStateOf(false) }
        var barSelection by remember { mutableStateOf<Int?>(null) }
        var lineSelection by remember { mutableStateOf<Int?>(null) }
        var donutSelection by remember { mutableStateOf<Int?>(null) }
        var pieSelection by remember { mutableStateOf<Int?>(null) }
        val values = if (empty) List(12) { 0.0 } else Sales
        val colors = JchuChartColors.from(primary = Color(0xFF81C784), content = milky)
        val slices = listOf(
            JchuDonutSlice("Food", 45.0, Color(0xFF81C784)),
            JchuDonutSlice("Shops", 30.0, Color(0xFFFFB74D)),
            JchuDonutSlice("Services", 15.0, Color(0xFF64B5F6)),
            JchuDonutSlice("Other", 10.0, Color(0xFFCE93D8)),
        )

        JchuScrollableColumn(
            modifier = Modifier.padding(contentPadding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Empty data", color = milky, fontWeight = FontWeight.Bold)
                Switch(checked = empty, onCheckedChange = { empty = it; barSelection = null; lineSelection = null })
            }

            ChartCard(
                title = "Bar chart",
                value = barSelection?.let { values[it].toLong().toString() } ?: values.sum().toLong().toString(),
            ) {
                JchuBarChart(
                    points = points(values),
                    colors = colors,
                    selectedIndex = barSelection,
                    onSelectedIndexChange = { barSelection = it },
                    emptyContent = {
                        Text(
                            text = "No data yet",
                            color = milky,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = .35f))
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    },
                )
            }

            ChartCard(
                title = "Line and area chart",
                value = lineSelection?.let { values[it].toLong().toString() } ?: values.max().toLong().toString(),
            ) {
                JchuLineChart(
                    points = points(values),
                    colors = colors,
                    selectedIndex = lineSelection,
                    onSelectedIndexChange = { lineSelection = it },
                )
            }

            ChartCard(
                title = "Donut chart",
                value = donutSelection?.let { slices[it].label } ?: "Tap a slice",
            ) {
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
                                color = milky,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                            )
                        },
                    )
                }
            }

            ChartCard(title = "Donut with annotations", value = "Running total") {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    JchuDonutChart(
                        slices = slices,
                        modifier = Modifier.fillMaxWidth(),
                        annotations = slices.indices.map { i ->
                            JchuSectorAnnotation(i, slices.take(i + 1).sumOf { it.value }.toInt().toString(), JchuAnnotationAnchor.End)
                        },
                        annotationColor = milky,
                    )
                }
            }

            ChartCard(
                title = "Pie chart",
                value = pieSelection?.let { slices[it].label } ?: "Tap a slice",
            ) {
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

            ChartCard(title = "Activity rings", value = "Move 80%") {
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
            .background(primary.copy(alpha = .35f))
            .padding(16.dp),
    ) {
        Text(title, color = milky.copy(alpha = .75f), fontSize = 13.sp)
        Text(value, color = milky, fontSize = 30.sp, fontWeight = FontWeight.Black)
        content()
    }
}
