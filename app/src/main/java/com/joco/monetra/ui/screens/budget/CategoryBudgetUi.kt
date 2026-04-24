package com.joco.monetra.ui.screens.budget

data class CategoryBudgetUi(
    val category: String,
    val spent: Double,
    val limit: Double
) {
    val remaining: Double
        get() = limit - spent

    val progress: Float
        get() = if (limit <= 0.0) 0f else (spent / limit).toFloat().coerceIn(0f, 1f)

    val isOverLimit: Boolean
        get() = spent > limit
}