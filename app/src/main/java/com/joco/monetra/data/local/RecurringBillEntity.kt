package com.joco.monetra.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Room entity that represents a recurring monthly bill.
@Entity(tableName = "recurring_bills")
data class RecurringBillEntity(

    // Auto-generated unique ID for each recurring bill.
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Name or title of the recurring bill.
    val name: String,

    // Amount that needs to be paid.
    val amount: Double,

    // Day of the month when the bill is due.
    val dueDay: Int,

    // Category used to organize the recurring bill.
    val category: String,

    // Stores the last date when the bill was paid.
    val lastPaidDate: String? = null
)