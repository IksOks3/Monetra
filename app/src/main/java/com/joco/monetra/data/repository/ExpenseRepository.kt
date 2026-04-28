package com.joco.monetra.data.repository

import com.joco.monetra.data.local.BudgetDao
import com.joco.monetra.data.local.BudgetEntity
import com.joco.monetra.data.local.ExpenseDao
import com.joco.monetra.data.local.ExpenseEntity
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(
    private val expenseDao: ExpenseDao,
    private val budgetDao: BudgetDao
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

    fun getBudget(): Flow<BudgetEntity?> {
        return budgetDao.getBudget()
    }

    suspend fun saveBudget(monthlyLimit: Double) {
        budgetDao.saveBudget(
            BudgetEntity(monthlyLimit = monthlyLimit)
        )
    }

    suspend fun updateExpense(expense: ExpenseEntity) {
        expenseDao.updateExpense(expense)
    }
}