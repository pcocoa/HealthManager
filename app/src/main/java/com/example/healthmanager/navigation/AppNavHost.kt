package com.example.healthmanager.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navArgument
import androidx.navigation.compose.rememberNavController
import com.example.healthmanager.ui.HealthViewModel
import com.example.healthmanager.ui.components.AppBottomBar
import com.example.healthmanager.ui.screens.IndicatorAddScreen
import com.example.healthmanager.ui.screens.IndicatorsScreen
import com.example.healthmanager.ui.screens.ProfileScreen
import com.example.healthmanager.ui.screens.RecordAddScreen
import com.example.healthmanager.ui.screens.RecordDetailScreen
import com.example.healthmanager.ui.screens.RecordsScreen
import com.example.healthmanager.ui.screens.SelfCheckScreen

@Composable
fun AppNavHost() {
    val navController: NavHostController = rememberNavController()
    val viewModel: HealthViewModel = viewModel()

    val recordIdArg = navArgument("recordId") { type = NavType.LongType }
    val indicatorNameArg = navArgument("indicatorName") { type = NavType.StringType }

    Scaffold(
        bottomBar = { AppBottomBar(navController = navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Records.route,
            modifier = androidx.compose.ui.Modifier.padding(innerPadding)
        ) {
            composable(Screen.Records.route) {
                RecordsScreen(
                    viewModel = viewModel,
                    onOpenRecord = { id -> navController.navigate(Routes.recordDetail(id)) },
                    onAddRecord = { navController.navigate(Routes.RECORD_ADD) }
                )
            }
            composable(Screen.Indicators.route) {
                IndicatorsScreen(
                    viewModel = viewModel,
                    onAddDataPoint = { name -> navController.navigate(Routes.indicatorAdd(name)) }
                )
            }
            composable(Screen.SelfCheck.route) { SelfCheckScreen() }
            composable(Screen.Profile.route) { ProfileScreen() }

            composable(
                route = Routes.RECORD_DETAIL,
                arguments = listOf(recordIdArg)
            ) { backStackEntry ->
                val recordId = backStackEntry.arguments?.getLong("recordId") ?: -1L
                val records by viewModel.records.collectAsState()
                val record = records.find { it.id == recordId }
                if (record != null) {
                    RecordDetailScreen(
                        record = record,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(Routes.RECORD_ADD) {
                RecordAddScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.INDICATOR_ADD,
                arguments = listOf(indicatorNameArg)
            ) { backStackEntry ->
                val name = backStackEntry.arguments?.getString("indicatorName") ?: ""
                IndicatorAddScreen(
                    indicatorName = name,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
