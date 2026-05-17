package com.joco.monetra

import android.app.Application
import androidx.room.Room
import com.joco.monetra.data.local.MonetraDatabase
import com.joco.monetra.data.repository.ExpenseRepository

class MonetraApp : Application() {

    lateinit var database: MonetraDatabase
    lateinit var repository: ExpenseRepository

    override fun onCreate() {
        super.onCreate()

        database = Room.databaseBuilder(
            applicationContext,
            MonetraDatabase::class.java,
            "monetra_database"
        )
            .fallbackToDestructiveMigration()
            .build()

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