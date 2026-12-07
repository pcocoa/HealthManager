package com.example.healthmanager.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.healthmanager.data.MedicalRecord
import com.example.healthmanager.ui.HealthViewModel
import com.example.healthmanager.ui.theme.AppShapes
import com.example.healthmanager.ui.theme.BluePrimary
import com.example.healthmanager.ui.theme.TextSecondary
import com.example.healthmanager.ui.theme.TextTertiary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordsScreen(
    viewModel: HealthViewModel,
    onOpenRecord: (Long) -> Unit,
    onAddRecord: () -> Unit
) {
    val records by viewModel.records.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("病历", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onAddRecord) {
                        Icon(Icons.Filled.Add, contentDescription = "新增病历")
                    }
                }
            )
        }
    ) { padding ->
        if (records.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("暂无病历记录，点击右上角 + 新增", color = TextSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(records, key = { it.id }) { record ->
                    RecordCard(record = record, onClick = { onOpenRecord(record.id) })
                }
            }
        }
    }
}

@Composable
private fun RecordCard(record: MedicalRecord, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = AppShapes.cardMedium,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = record.date, style = MaterialTheme.typography.titleMedium)
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextTertiary)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = record.hospital,
                color = BluePrimary,
                style = MaterialTheme.typography.bodyMedium
            )
            if (record.metrics.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                val summary = record.metrics.joinToString("，") { "${it.name}:${it.value}" }
                Text(
                    text = summary,
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
