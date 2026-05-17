package com.joco.monetra.data.repository

import com.joco.monetra.data.local.BudgetDao
import com.joco.monetra.data.local.BudgetEntity
import com.joco.monetra.data.local.ExpenseDao
import com.joco.monetra.data.local.ExpenseEntity
import com.joco.monetra.data.local.IncomeDao
import com.joco.monetra.data.local.IncomeEntity
import kotlinx.coroutines.flow.Flow
import com.joco.monetra.data.local.RecurringBillEntity
import com.joco.monetra.data.local.RecurringBillDao
import com.joco.monetra.data.local.AppSettingsDao
import com.joco.monetra.data.local.AppSettingsEntity
import com.joco.monetra.data.local.CategoryBudgetDao
import com.joco.monetra.data.local.CategoryBudgetEntity

class ExpenseRepository(
    private val expenseDao: ExpenseDao,
    private val budgetDao: BudgetDao,
    private val incomeDao: IncomeDao,
    private val recurringBillDao: RecurringBillDao,
    private val appSettingsDao: AppSettingsDao,
    private val categoryBudgetDao: CategoryBudgetDao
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

    fun getRecurringBills() =
        recurringBillDao.getRecurringBills()

    suspend fun addRecurringBill(
        name: String,
        amount: Double,
        dueDay: Int,
        category: String
    ) {
        recurringBillDao.insertRecurringBill(
            RecurringBillEntity(
                name = name,
                amount = amount,
                dueDay = dueDay,
                category = category
            )
        )
    }

    fun getCategoryBudgets() =
        categoryBudgetDao.getAllCategoryBudgets()

    suspend fun saveCategoryBudget(
        category: String,
        limit: Double
    ) {
        categoryBudgetDao.saveCategoryBudget(
            CategoryBudgetEntity(
                category = category,
                limit = limit
            )
        )
    }

    suspend fun deleteRecurringBill(bill: RecurringBillEntity) {
        recurringBillDao.deleteRecurringBill(bill)
    }

    suspend fun updateRecurringBill(bill: RecurringBillEntity) {
        recurringBillDao.updateRecurringBill(bill)
    }

    suspend fun resetAllData() {
        expenseDao.deleteAllExpenses()
        budgetDao.deleteBudget()
        incomeDao.deleteIncome()
        recurringBillDao.deleteAllRecurringBills()
        appSettingsDao.deleteSettings()
        categoryBudgetDao.deleteAllCategoryBudgets()
    }

    fun getSettings() = appSettingsDao.getSettings()

    suspend fun saveCurrency(
        currencyCode: String,
        currencySymbol: String
    ) {
        appSettingsDao.saveSettings(
            AppSettingsEntity(
                currencyCode = currencyCode,
                currencySymbol = currencySymbol
            )
        )
    }
}