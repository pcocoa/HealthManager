package com.example.healthmanager.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.healthmanager.data.IndicatorSeries
import com.example.healthmanager.data.SampleData
import com.example.healthmanager.ui.HealthViewModel
import com.example.healthmanager.ui.theme.AppShapes
import com.example.healthmanager.ui.theme.BluePrimary
import com.example.healthmanager.ui.theme.RangeFillGreen
import com.example.healthmanager.ui.theme.RangeLineGreen
import com.example.healthmanager.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndicatorsScreen(
    viewModel: HealthViewModel,
    onAddDataPoint: (String) -> Unit
) {
    val indicatorsMap by viewModel.indicators.collectAsState()
    // 展示顺序：先按默认顺序，再补上用户新建的自定义指标名
    val names = remember(indicatorsMap) {
        val defaults = SampleData.defaultIndicatorNames
        val extras = indicatorsMap.keys.filterNot { it in defaults }
        defaults.filter { it in indicatorsMap.keys || it in SampleData.defaultIndicatorNames } + extras
    }.distinct()

    var selected by remember(names) { mutableStateOf(names.firstOrNull() ?: "") }
    val series = indicatorsMap[selected]

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("指标", fontWeight = FontWeight.Bold) })
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(names) { name ->
                    val isSelected = name == selected
                    Box(
                        modifier = Modifier
                            .clip(AppShapes.pill)
                            .background(if (isSelected) BluePrimary else Color(0xFFEFEFEF))
                            .clickable { selected = name }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = name,
                            color = if (isSelected) Color.White else TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            if (series != null && series.points.isNotEmpty()) {
                Column(modifier = Modifier.padding(16.dp).weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "参考值: ${series.refMin}--${series.refMax}  单位: ${series.unit}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        TextButton(onClick = { onAddDataPoint(selected) }) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("记录新数值")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    IndicatorChart(series = series)
                    Spacer(modifier = Modifier.height(20.dp))
                    IndicatorTable(series = series)
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("暂无数据", color = TextSecondary)
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = { onAddDataPoint(selected) }) {
                            Text("记录第一条数值")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IndicatorChart(series: IndicatorSeries) {
    val points = series.points
    if (points.isEmpty()) return

    val maxDataValue = points.maxOf { it.value }
    val minDataValue = points.minOf { it.value }
    val chartMax = maxOf(maxDataValue, series.refMax) * 1.1
    val chartMin = minOf(minDataValue, series.refMin) * 0.9

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .background(Color.White, AppShapes.cardMedium)
            .border(1.dp, Color(0xFFEDEDED), AppShapes.cardMedium)
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val range = (chartMax - chartMin).takeIf { it > 0 } ?: 1.0

            fun yFor(value: Double): Float {
                val ratio = (value - chartMin) / range
                return (h - (ratio * h)).toFloat()
            }

            val refTopY = yFor(series.refMax)
            val refBottomY = yFor(series.refMin)
            drawRect(
                color = RangeFillGreen,
                topLeft = Offset(0f, refTopY),
                size = androidx.compose.ui.geometry.Size(w, refBottomY - refTopY)
            )
            drawLine(RangeLineGreen, Offset(0f, refTopY), Offset(w, refTopY), strokeWidth = 2f)
            drawLine(RangeLineGreen, Offset(0f, refBottomY), Offset(w, refBottomY), strokeWidth = 2f)

            if (points.size == 1) {
                val x = w / 2f
                val y = yFor(points[0].value)
                drawCircle(BluePrimary, radius = 6f, center = Offset(x, y))
            } else {
                val stepX = w / (points.size - 1)
                val offsets = points.mapIndexed { index, p ->
                    Offset(index * stepX, yFor(p.value))
                }
                for (i in 0 until offsets.size - 1) {
                    drawLine(
                        color = BluePrimary,
                        start = offsets[i],
                        end = offsets[i + 1],
                        strokeWidth = 4f
                    )
                }
                offsets.forEach { offset ->
                    drawCircle(BluePrimary, radius = 5f, center = offset)
                    drawCircle(Color.White, radius = 2.5f, center = offset)
                }
            }
        }

        Text(
            text = points.last().value.toString(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .background(BluePrimary, AppShapes.cardSmall)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            color = Color.White,
            style = TextStyle(fontSize = 12.sp)
        )
    }

    Spacer(modifier = Modifier.height(6.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        points.forEach { p ->
            Text(text = p.date.takeLast(5), fontSize = 11.sp, color = TextSecondary)
        }
    }
}

@Composable
private fun IndicatorTable(series: IndicatorSeries) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, AppShapes.cardMedium)
            .border(1.dp, Color(0xFFEDEDED), AppShapes.cardMedium)
            .padding(12.dp)
    ) {
        Text(text = "历史记录", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))
        series.points.reversed().forEach { p ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = p.date, color = TextSecondary, fontSize = 13.sp)
                val inRange = p.value in series.refMin..series.refMax
                Text(
                    text = "${p.value} ${series.unit}",
                    color = if (inRange) Color(0xFF222222) else Color(0xFFFF5C5C),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
