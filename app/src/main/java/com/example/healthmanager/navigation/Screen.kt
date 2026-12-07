package com.example.healthmanager.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import java.net.URLEncoder

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Records : Screen("records", "病历", Icons.Filled.Favorite)
    object Indicators : Screen("indicators", "指标", Icons.Filled.PieChart)
    object SelfCheck : Screen("self_check", "自诊", Icons.Filled.MedicalServices)
    object Profile : Screen("profile", "我", Icons.Filled.Person)

    companion object {
        val bottomItems = listOf(Records, Indicators, SelfCheck, Profile)
    }
}

// 非底部导航的二级路由
object Routes {
    const val RECORD_DETAIL = "record_detail/{recordId}"
    fun recordDetail(id: Long) = "record_detail/$id"

    const val RECORD_ADD = "record_add"
    const val INDICATOR_ADD = "indicator_add/{indicatorName}"
    fun indicatorAdd(name: String) =
        "indicator_add/${runCatching { URLEncoder.encode(name, "UTF-8") }.getOrDefault(name)}"
}
