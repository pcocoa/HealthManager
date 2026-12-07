package com.example.healthmanager.data

import kotlinx.serialization.Serializable

// 病历中的单条化验指标（详情页展示用）
@Serializable
data class RecordMetric(
    val name: String,
    val value: String,
    val unit: String = ""
)

// 病历记录条目
@Serializable
data class MedicalRecord(
    val id: Long,
    val date: String,       // yyyy-MM-dd
    val hospital: String,
    val note: String = "",
    val metrics: List<RecordMetric> = emptyList()
)

// 单条指标数据点
@Serializable
data class IndicatorPoint(
    val date: String,       // yyyy-MM-dd
    val value: Double
)

// 指标定义：名称、单位、参考范围、历史数据点
@Serializable
data class IndicatorSeries(
    val name: String,
    val unit: String,
    val refMin: Double,
    val refMax: Double,
    val points: List<IndicatorPoint> = emptyList()
)
