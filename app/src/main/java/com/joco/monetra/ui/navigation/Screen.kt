package com.joco.monetra.ui.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Analytics : Screen("analytics")
    data object Budget : Screen("budget")
    data object Settings : Screen("settings")
    data object AddExpense : Screen("add_expense")
    data object AddRecurringBill : Screen("add_recurring_bill")
    data object AllTransactions : Screen("all_transactions")

    data object EditTransaction : Screen("edit_transaction/{transactionId}") {
        fun createRoute(transactionId: Int): String {
            return "edit_transaction/$transactionId"
        }
    }
}