package com.example.healthmanager.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.healthmanager.data.RecordMetric
import com.example.healthmanager.ui.HealthViewModel
import com.example.healthmanager.ui.theme.AppShapes
import com.example.healthmanager.ui.theme.BluePrimary
import com.example.healthmanager.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class MetricInput(val name: String, val value: String, val unit: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordAddScreen(
    viewModel: HealthViewModel,
    onBack: () -> Unit
) {
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(Date()) }
    var date by remember { mutableStateOf(today) }
    var hospital by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var metrics by remember { mutableStateOf(listOf(MetricInput("", "", ""))) }

    val canSave = hospital.isNotBlank() && date.isNotBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("新增病历", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        },
        bottomBar = {
            Surface(shadowElevation = 4.dp) {
                Button(
                    onClick = {
                        val finalMetrics = metrics
                            .filter { it.name.isNotBlank() && it.value.isNotBlank() }
                            .map { RecordMetric(it.name, it.value, it.unit) }
                        viewModel.addRecord(date, hospital, note, finalMetrics)
                        onBack()
                    },
                    enabled = canSave,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                    shape = AppShapes.pill
                ) {
                    Text("保存病历")
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("日期 (yyyy-MM-dd)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.cardSmall
                )
            }
            item {
                OutlinedTextField(
                    value = hospital,
                    onValueChange = { hospital = it },
                    label = { Text("医院名称") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.cardSmall
                )
            }
            item {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("备注（可选）") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.cardSmall
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("化验指标（可选）", fontWeight = FontWeight.Bold)
                    TextButton(onClick = { metrics = metrics + MetricInput("", "", "") }) {
                        Text("+ 添加一项")
                    }
                }
            }

            itemsIndexed(metrics) { index, metric ->
                MetricInputRow(
                    metric = metric,
                    onChange = { updated ->
                        metrics = metrics.toMutableList().also { it[index] = updated }
                    },
                    onRemove = {
                        metrics = metrics.toMutableList().also { it.removeAt(index) }
                    },
                    showRemove = metrics.size > 1
                )
            }
        }
    }
}

@Composable
private fun MetricInputRow(
    metric: MetricInput,
    onChange: (MetricInput) -> Unit,
    onRemove: () -> Unit,
    showRemove: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.cardSmall,
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = metric.name,
                    onValueChange = { onChange(metric.copy(name = it)) },
                    label = { Text("指标名称") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = AppShapes.cardSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = metric.value,
                        onValueChange = { onChange(metric.copy(value = it)) },
                        label = { Text("数值") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = AppShapes.cardSmall
                    )
                    OutlinedTextField(
                        value = metric.unit,
                        onValueChange = { onChange(metric.copy(unit = it)) },
                        label = { Text("单位") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = AppShapes.cardSmall
                    )
                }
            }
            if (showRemove) {
                IconButton(onClick = onRemove) {
                    Icon(Icons.Filled.Close, contentDescription = "移除", tint = TextSecondary)
                }
            }
        }
    }
}
