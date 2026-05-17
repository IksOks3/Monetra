package com.joco.monetra.ui.screens.budget

// UI model used to display budget status for one category.
data class CategoryBudgetUi(
    val category: String,
    val spent: Double,
    val limit: Double
) {

    // Calculates how much money is left in this category.
    val remaining: Double
        get() = limit - spent

    // Calculates progress value for the category budget bar.
    val progress: Float
        get() = if (limit <= 0.0) 0f else (spent / limit).toFloat().coerceIn(0f, 1f)

    // Checks if spending is over the category limit.
    val isOverLimit: Boolean
        get() = spent > limit
}