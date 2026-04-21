package com.joco.monetra.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.joco.monetra.ui.screens.addexpense.AddExpenseScreen
import com.joco.monetra.ui.screens.analytics.AnalyticsScreen
import com.joco.monetra.ui.screens.budget.BudgetScreen
import com.joco.monetra.ui.screens.home.HomeScreen

@Composable
fun MonetraNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }

        composable(Screen.Analytics.route) {
            AnalyticsScreen(navController = navController)
        }

        composable(Screen.Budget.route) {
            BudgetScreen(navController = navController)
        }

        composable(Screen.AddExpense.route) {
            AddExpenseScreen(navController = navController)
        }
    }
}