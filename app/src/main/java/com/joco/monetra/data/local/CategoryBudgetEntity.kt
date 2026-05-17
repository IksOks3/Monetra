package com.joco.monetra.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Room entity that stores spending limits for individual categories.
@Entity(tableName = "category_budgets")
data class CategoryBudgetEntity(

    // Category name used as the unique identifier.
    @PrimaryKey
    val category: String,

    // Spending limit assigned to the category.
    val limit: Double
)