package com.joco.monetra.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "income")
data class IncomeEntity(
    @PrimaryKey
    val id: Int = 1,
    val monthlyIncome: Double
)