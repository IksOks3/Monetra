package com.joco.monetra.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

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
    abstract fun expenseDao(): ExpenseDao
    abstract fun budgetDao(): BudgetDao
    abstract fun incomeDao(): IncomeDao
    abstract fun recurringBillDao(): RecurringBillDao
    abstract fun appSettingsDao(): AppSettingsDao
    abstract fun categoryBudgetDao(): CategoryBudgetDao
}