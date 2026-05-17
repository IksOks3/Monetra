package com.joco.monetra.ui.navigation

// Defines all navigation routes used in the app.
sealed class Screen(val route: String) {

    // Main home screen route.
    data object Home : Screen("home")

    // Analytics screen route.
    data object Analytics : Screen("analytics")

    // Budget management screen route.
    data object Budget : Screen("budget")

    // Settings screen route.
    data object Settings : Screen("settings")

    // Screen used for adding a new expense.
    data object AddExpense : Screen("add_expense")

    // Screen used for adding a recurring bill.
    data object AddRecurringBill : Screen("add_recurring_bill")

    // Screen that displays all transactions.
    data object AllTransactions : Screen("all_transactions")

    // Screen used for editing a specific transaction.
    data object EditTransaction : Screen("edit_transaction/{transactionId}") {

        // Creates a navigation route with the selected transaction ID.
        fun createRoute(transactionId: Int): String {
            return "edit_transaction/$transactionId"
        }
    }
}