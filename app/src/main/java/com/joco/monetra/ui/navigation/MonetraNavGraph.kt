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

// Main navigation graph that connects all screens in the app.
@Composable
fun MonetraNavGraph() {

    // Creates and remembers the navigation controller.
    val navController = rememberNavController()

    // Gets the application instance to access the shared repository.
    val context = LocalContext.current.applicationContext as MonetraApp

    // Creates one shared ViewModel used across all main screens.
    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(context.repository)
    )

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {

        // Home screen route.
        composable(Screen.Home.route) {
            HomeScreen(
                navController = navController,
                viewModel = homeViewModel
            )
        }

        // Analytics screen route.
        composable(Screen.Analytics.route) {
            AnalyticsScreen(
                navController = navController,
                viewModel = homeViewModel
            )
        }

        // Budget screen route.
        composable(Screen.Budget.route) {
            BudgetScreen(
                navController = navController,
                viewModel = homeViewModel
            )
        }

        // Settings screen route.
        composable(Screen.Settings.route) {
            SettingsScreen(
                navController = navController,
                viewModel = homeViewModel
            )
        }

        // Screen used for adding a new expense.
        composable(Screen.AddExpense.route) {
            AddExpenseScreen(
                navController = navController,
                viewModel = homeViewModel
            )
        }

        // Screen used for adding a new recurring bill.
        composable(Screen.AddRecurringBill.route) {
            AddRecurringBillScreen(
                navController = navController,
                viewModel = homeViewModel
            )
        }

        // Screen that shows all saved transactions.
        composable(Screen.AllTransactions.route) {
            AllTransactionsScreen(
                navController = navController,
                viewModel = homeViewModel
            )
        }

        // Edit transaction route with transaction ID argument.
        composable(
            route = Screen.EditTransaction.route,
            arguments = listOf(
                navArgument("transactionId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            // Reads transaction ID from navigation arguments.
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