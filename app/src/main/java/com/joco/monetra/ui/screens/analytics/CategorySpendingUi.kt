package com.joco.monetra.ui.screens.analytics

// UI model used to display spending data for one category.
data class CategorySpendingUi(

    // Category name shown in analytics.
    val category: String,

    // Total amount spent in this category.
    val amount: Double,

    // Progress value used for the category spending bar.
    val progress: Float
)