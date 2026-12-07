package com.example.healthmanager.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Science
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.healthmanager.ui.theme.HealthGreen
import com.example.healthmanager.ui.theme.HealthOrange
import com.example.healthmanager.ui.theme.HealthPurple

// 自诊功能项
data class SelfCheckItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: androidx.compose.ui.graphics.Color
)

object SampleData {

    // 默认指标名称顺序（新建指标后会追加到持久化存储的列表里）
    val defaultIndicatorNames = listOf("铁蛋白", "血清氯", "血清钠", "血清钾", "甘油三酯", "总胆固醇")

    // 首次启动时的初始种子数据（后续用户的增删改都走本地存储，不再使用这里的数据）
    fun seedRecords(): List<MedicalRecord> = listOf(
        MedicalRecord(
            id = 1L,
            date = "2026-06-18",
            hospital = "宁波市第一医院",
            note = "常规体检复查",
            metrics = listOf(
                RecordMetric("糖化血红蛋白", "5.5", "%"),
                RecordMetric("甘油三酯", "1.08", "mmol/L"),
                RecordMetric("高密度脂蛋白胆固醇", "1.94", "mmol/L"),
                RecordMetric("低密度脂蛋白胆固醇", "4.07", "mmol/L"),
                RecordMetric("总胆固醇", "6.72", "mmol/L")
            )
        ),
        MedicalRecord(
            id = 2L,
            date = "2026-03-07",
            hospital = "宁波市第一医院",
            note = "季度复查",
            metrics = listOf(
                RecordMetric("糖化血红蛋白", "5.8", "%"),
                RecordMetric("甘油三酯", "1.01", "mmol/L"),
                RecordMetric("总胆固醇", "8.0", "mmol/L"),
                RecordMetric("高密度脂蛋白胆固醇", "2.0", "mmol/L"),
                RecordMetric("低密度脂蛋白胆固醇", "4.96", "mmol/L")
            )
        ),
        MedicalRecord(
            id = 3L,
            date = "2026-01-22",
            hospital = "宁波市第一医院",
            note = "",
            metrics = listOf(
                RecordMetric("空腹胰岛素值", "4.33", "μIU/mL"),
                RecordMetric("血清钾", "4.3", "mmol/L"),
                RecordMetric("血清钠", "138.8", "mmol/L"),
                RecordMetric("血清氯", "100", "mmol/L"),
                RecordMetric("甘油三酯", "1.23", "mmol/L")
            )
        )
    )

    fun seedIndicatorSeries(): Map<String, IndicatorSeries> = mapOf(
        "铁蛋白" to IndicatorSeries(
            name = "铁蛋白", unit = "ng/ml", refMin = 23.9, refMax = 336.2,
            points = listOf(
                IndicatorPoint("2025-10-18", 410.2),
                IndicatorPoint("2026-01-22", 452.7),
                IndicatorPoint("2026-03-07", 470.3),
                IndicatorPoint("2026-06-18", 488.19)
            )
        ),
        "血清氯" to IndicatorSeries(
            name = "血清氯", unit = "mmol/L", refMin = 96.0, refMax = 108.0,
            points = listOf(
                IndicatorPoint("2025-10-18", 99.0),
                IndicatorPoint("2026-01-22", 100.0),
                IndicatorPoint("2026-03-07", 101.2),
                IndicatorPoint("2026-06-18", 100.6)
            )
        ),
        "血清钠" to IndicatorSeries(
            name = "血清钠", unit = "mmol/L", refMin = 135.0, refMax = 145.0,
            points = listOf(
                IndicatorPoint("2025-10-18", 137.4),
                IndicatorPoint("2026-01-22", 138.8),
                IndicatorPoint("2026-03-07", 139.1),
                IndicatorPoint("2026-06-18", 140.0)
            )
        ),
        "血清钾" to IndicatorSeries(
            name = "血清钾", unit = "mmol/L", refMin = 3.5, refMax = 5.5,
            points = listOf(
                IndicatorPoint("2025-10-18", 4.1),
                IndicatorPoint("2026-01-22", 4.3),
                IndicatorPoint("2026-03-07", 4.4),
                IndicatorPoint("2026-06-18", 4.2)
            )
        ),
        "甘油三酯" to IndicatorSeries(
            name = "甘油三酯", unit = "mmol/L", refMin = 0.4, refMax = 1.7,
            points = listOf(
                IndicatorPoint("2025-10-18", 0.95),
                IndicatorPoint("2026-01-22", 1.23),
                IndicatorPoint("2026-03-07", 1.01),
                IndicatorPoint("2026-06-18", 1.08)
            )
        ),
        "总胆固醇" to IndicatorSeries(
            name = "总胆固醇", unit = "mmol/L", refMin = 3.0, refMax = 5.2,
            points = listOf(
                IndicatorPoint("2025-10-18", 7.6),
                IndicatorPoint("2026-01-22", 8.1),
                IndicatorPoint("2026-03-07", 8.0),
                IndicatorPoint("2026-06-18", 6.72)
            )
        )
    )

    val selfCheckItems = listOf(
        SelfCheckItem(
            title = "智能诊断",
            subtitle = "描述症状，获取可能病因参考",
            icon = Icons.Filled.Biotech,
            tint = HealthOrange
        ),
        SelfCheckItem(
            title = "化验单解读",
            subtitle = "上传化验单，自动识别并解读指标",
            icon = Icons.Filled.Science,
            tint = HealthGreen
        ),
        SelfCheckItem(
            title = "疾病百科",
            subtitle = "常见疾病知识库，科学了解病因与护理",
            icon = Icons.Filled.MenuBook,
            tint = HealthPurple
        )
    )
}
