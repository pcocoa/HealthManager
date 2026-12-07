package com.example.healthmanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.healthmanager.ui.theme.AppShapes
import com.example.healthmanager.ui.theme.BluePrimary
import com.example.healthmanager.ui.theme.TextSecondary
import com.example.healthmanager.ui.theme.TextTertiary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen() {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("我", fontWeight = FontWeight.Bold) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .background(BluePrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(text = "pcocoa", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(text = "点击完善个人资料", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SettingsGroup(items = listOf("清空缓存" to "0.00KB", "版本检测" to "V1.0"))
            Spacer(modifier = Modifier.height(12.dp))

            SettingsGroup(
                items = listOf(
                    "用户协议" to null,
                    "隐私政策" to null,
                    "意见反馈" to null,
                    "关于我们" to null
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            SettingsGroup(items = listOf("绑定手机" to null, "退出登录" to null))
        }
    }
}

@Composable
private fun SettingsGroup(items: List<Pair<String, String?>>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.cardMedium,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            items.forEachIndexed { index, (label, value) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = label, style = MaterialTheme.typography.bodyLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (value != null) {
                            Text(text = value, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextTertiary)
                    }
                }
                if (index != items.lastIndex) {
                    Divider(color = Color(0xFFF0F1F3), thickness = 1.dp, modifier = Modifier.padding(start = 16.dp))
                }
            }
        }
    }
}
