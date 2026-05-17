package com.joco.monetra.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.joco.monetra.MonetraApp
import com.joco.monetra.ui.screens.addexpense.AddExpenseScreen
import com.joco.monetra.ui.screens.analytics.AnalyticsScreen
import com.joco.monetra.ui.screens.budget.BudgetScreen
import com.joco.monetra.ui.screens.edittransaction.EditTransactionScreen
import com.joco.monetra.ui.screens.home.AddRecurringBillScreen
import com.joco.monetra.ui.screens.home.HomeScreen
import com.joco.monetra.ui.screens.settings.SettingsScreen
import com.joco.monetra.ui.screens.transactions.AllTransactionsScreen
import com.joco.monetra.viewmodel.HomeViewModel
import com.joco.monetra.viewmodel.HomeViewModelFactory

@Composable
fun MonetraNavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current.applicationContext as MonetraApp

    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(context.repository)
    )

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                navController = navController,
                viewModel = homeViewModel
            )
        }

        composable(Screen.Analytics.route) {
            AnalyticsScreen(
                navController = navController,
                viewModel = homeViewModel
            )
        }

        composable(Screen.Budget.route) {
            BudgetScreen(
                navController = navController,
                viewModel = homeViewModel
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                navController = navController,
                viewModel = homeViewModel
            )
        }

        composable(Screen.AddExpense.route) {
            AddExpenseScreen(
                navController = navController,
                viewModel = homeViewModel
            )
        }

        composable(Screen.AddRecurringBill.route) {
            AddRecurringBillScreen(
                navController = navController,
                viewModel = homeViewModel
            )
        }

        composable(Screen.AllTransactions.route) {
            AllTransactionsScreen(
                navController = navController,
                viewModel = homeViewModel
            )
        }

        composable(
            route = Screen.EditTransaction.route,
            arguments = listOf(
                navArgument("transactionId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val transactionId =
                backStackEntry.arguments?.getInt("transactionId") ?: return@composable

            EditTransactionScreen(
                navController = navController,
                viewModel = homeViewModel,
                transactionId = transactionId
            )
        }
    }
}