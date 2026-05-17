package com.joco.monetra.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

// Main Room database class that contains all app entities and DAOs.
@Database(
    entities = [
        ExpenseEntity::class,
        BudgetEntity::class,
        IncomeEntity::class,
        RecurringBillEntity::class,
        AppSettingsEntity::class,
        CategoryBudgetEntity::class
    ],
    version = 7,
    exportSchema = false
)
abstract class MonetraDatabase : RoomDatabase() {

    // Provides access to expense database operations.
    abstract fun expenseDao(): ExpenseDao

    // Provides access to budget database operations.
    abstract fun budgetDao(): BudgetDao

    // Provides access to income database operations.
    abstract fun incomeDao(): IncomeDao

    // Provides access to recurring bills database operations.
    abstract fun recurringBillDao(): RecurringBillDao

    // Provides access to app settings database operations.
    abstract fun appSettingsDao(): AppSettingsDao

    // Provides access to category budget database operations.
    abstract fun categoryBudgetDao(): CategoryBudgetDao
}