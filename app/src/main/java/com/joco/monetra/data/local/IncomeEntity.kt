package com.joco.monetra.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Room entity that stores the user's monthly income.
@Entity(tableName = "income")
data class IncomeEntity(

    // Fixed ID used for storing a single income record.
    @PrimaryKey
    val id: Int = 1,

    // Monthly income amount entered by the user.
    val monthlyIncome: Double
)