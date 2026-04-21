package com.joco.monetra.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ExpenseEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MonetraDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
}