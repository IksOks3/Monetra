package com.joco.monetra.ui.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Analytics : Screen("analytics")
    data object Budget : Screen("budget")
    data object AddExpense : Screen("add_expense")

    data object EditTransaction : Screen("edit_transaction/{transactionId}") {
        fun createRoute(transactionId: Int): String {
            return "edit_transaction/$transactionId"
        }
    }
}