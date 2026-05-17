package com.joco.monetra.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Room entity that represents a single expense record.
@Entity(tableName = "expenses")
data class ExpenseEntity(

    // Auto-generated unique ID for each expense.
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Title or name of the expense.
    val title: String,

    // Category used to organize the expense.
    val category: String,

    // Amount of money spent.
    val amount: Double,

    // Date when the expense was created.
    val date: String,

    // Optional notes or description for the expense.
    val notes: String
)