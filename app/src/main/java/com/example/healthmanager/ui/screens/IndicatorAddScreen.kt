package com.example.healthmanager.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.healthmanager.data.SampleData
import com.example.healthmanager.ui.HealthViewModel
import com.example.healthmanager.ui.theme.AppShapes
import com.example.healthmanager.ui.theme.BluePrimary
import com.example.healthmanager.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndicatorAddScreen(
    indicatorName: String,
    viewModel: HealthViewModel,
    onBack: () -> Unit
) {
    val indicatorsMap by viewModel.indicators.collectAsState()
    val existing = indicatorsMap[indicatorName]

    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(Date()) }
    var date by remember { mutableStateOf(today) }
    var value by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf(existing?.unit ?: "") }
    var refMin by remember { mutableStateOf(existing?.refMin?.toString() ?: "") }
    var refMax by remember { mutableStateOf(existing?.refMax?.toString() ?: "") }

    val canSave = value.toDoubleOrNull() != null && date.isNotBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("记录数值 · $indicatorName", fontWeight = FontWeight.Bold) },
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
                        val v = value.toDoubleOrNull() ?: return@Button
                        val min = refMin.toDoubleOrNull() ?: existing?.refMin ?: 0.0
                        val max = refMax.toDoubleOrNull() ?: existing?.refMax ?: 0.0
                        viewModel.addIndicatorPoint(indicatorName, unit, min, max, date, v)
                        onBack()
                    },
                    enabled = canSave,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                    shape = AppShapes.pill
                ) {
                    Text("保存")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (existing == null) {
                Text(
                    "这是一个新指标，请补充单位和参考范围（可选）",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("检测日期 (yyyy-MM-dd)") },
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.cardSmall
            )
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text("数值") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = AppShapes.cardSmall
            )
            OutlinedTextField(
                value = unit,
                onValueChange = { unit = it },
                label = { Text("单位") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = existing == null,
                shape = AppShapes.cardSmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = refMin,
                    onValueChange = { refMin = it },
                    label = { Text("参考值下限") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    enabled = existing == null,
                    shape = AppShapes.cardSmall
                )
                OutlinedTextField(
                    value = refMax,
                    onValueChange = { refMax = it },
                    label = { Text("参考值上限") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    enabled = existing == null,
                    shape = AppShapes.cardSmall
                )
            }
        }
    }
}
