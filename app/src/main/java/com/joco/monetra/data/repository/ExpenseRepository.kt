package com.joco.monetra.data.repository

import com.joco.monetra.data.local.BudgetDao
import com.joco.monetra.data.local.BudgetEntity
import com.joco.monetra.data.local.ExpenseDao
import com.joco.monetra.data.local.ExpenseEntity
import com.joco.monetra.data.local.IncomeDao
import com.joco.monetra.data.local.IncomeEntity
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(
    private val expenseDao: ExpenseDao,
    private val budgetDao: BudgetDao,
    private val incomeDao: IncomeDao
) {
    fun getAllExpenses(): Flow<List<ExpenseEntity>> {
        return expenseDao.getAllExpenses()
    }

    suspend fun insertExpense(expense: ExpenseEntity) {
        expenseDao.insertExpense(expense)
    }

    suspend fun deleteExpense(expense: ExpenseEntity) {
        expenseDao.deleteExpense(expense)
    }

    suspend fun updateExpense(expense: ExpenseEntity) {
        expenseDao.updateExpense(expense)
    }

    fun getBudget(): Flow<BudgetEntity?> {
        return budgetDao.getBudget()
    }

    suspend fun saveBudget(monthlyLimit: Double) {
        budgetDao.saveBudget(
            BudgetEntity(monthlyLimit = monthlyLimit)
        )
    }

    fun getIncome(): Flow<IncomeEntity?> {
        return incomeDao.getIncome()
    }

    suspend fun saveIncome(monthlyIncome: Double) {
        incomeDao.saveIncome(
            IncomeEntity(monthlyIncome = monthlyIncome)
        )
    }
}