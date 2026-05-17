package com.joco.monetra

import android.app.Application
import androidx.room.Room
import com.joco.monetra.data.local.MonetraDatabase
import com.joco.monetra.data.repository.ExpenseRepository

// Custom Application class used for initializing database and repository.
class MonetraApp : Application() {

    // Room database instance available across the app.
    lateinit var database: MonetraDatabase

    // Repository instance used for handling app data operations.
    lateinit var repository: ExpenseRepository

    override fun onCreate() {
        super.onCreate()

        // Creates the Room database instance.
        database = Room.databaseBuilder(
            applicationContext,
            MonetraDatabase::class.java,
            "monetra_database"
        )

            // Recreates database if migration version is missing.
            .fallbackToDestructiveMigration()
            .build()

        // Initializes repository with all required DAOs.
        repository = ExpenseRepository(
            expenseDao = database.expenseDao(),
            budgetDao = database.budgetDao(),
            incomeDao = database.incomeDao(),
            recurringBillDao = database.recurringBillDao(),
            appSettingsDao = database.appSettingsDao(),
            categoryBudgetDao = database.categoryBudgetDao()
        )
    }
}