package com.joco.monetra.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Room entity that stores the user's monthly budget limit.
@Entity(tableName = "budget")
data class BudgetEntity(

    // Fixed ID used for storing a single budget record.
    @PrimaryKey
    val id: Int = 1,

    // Monthly spending limit set by the user.
    val monthlyLimit: Double
)