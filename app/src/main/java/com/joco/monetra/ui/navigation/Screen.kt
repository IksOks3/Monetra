package com.joco.monetra.ui.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Analytics : Screen("analytics")
    data object Budget : Screen("budget")
    data object AddExpense : Screen("add_expense")
}