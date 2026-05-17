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

// Repository that handles all data operations between ViewModel and Room database.
class ExpenseRepository(
    private val expenseDao: ExpenseDao,
    private val budgetDao: BudgetDao,
    private val incomeDao: IncomeDao,
    private val recurringBillDao: RecurringBillDao,
    private val appSettingsDao: AppSettingsDao,
    private val categoryBudgetDao: CategoryBudgetDao
) {

    // Returns all saved expenses.
    fun getAllExpenses(): Flow<List<ExpenseEntity>> {
        return expenseDao.getAllExpenses()
    }

    // Inserts a new expense into the database.
    suspend fun insertExpense(expense: ExpenseEntity) {
        expenseDao.insertExpense(expense)
    }

    // Deletes a selected expense.
    suspend fun deleteExpense(expense: ExpenseEntity) {
        expenseDao.deleteExpense(expense)
    }

    // Updates an existing expense.
    suspend fun updateExpense(expense: ExpenseEntity) {
        expenseDao.updateExpense(expense)
    }

    // Returns the saved monthly budget.
    fun getBudget(): Flow<BudgetEntity?> {
        return budgetDao.getBudget()
    }

    // Saves the monthly budget value.
    suspend fun saveBudget(monthlyLimit: Double) {
        budgetDao.saveBudget(
            BudgetEntity(monthlyLimit = monthlyLimit)
        )
    }

    // Returns the saved monthly income.
    fun getIncome(): Flow<IncomeEntity?> {
        return incomeDao.getIncome()
    }

    // Saves the monthly income value.
    suspend fun saveIncome(monthlyIncome: Double) {
        incomeDao.saveIncome(
            IncomeEntity(monthlyIncome = monthlyIncome)
        )
    }

    // Returns all recurring bills.
    fun getRecurringBills() =
        recurringBillDao.getRecurringBills()

    // Adds a new recurring bill to the database.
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

    // Returns all category budget limits.
    fun getCategoryBudgets() =
        categoryBudgetDao.getAllCategoryBudgets()

    // Saves or updates a category budget limit.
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

    // Deletes a selected recurring bill.
    suspend fun deleteRecurringBill(bill: RecurringBillEntity) {
        recurringBillDao.deleteRecurringBill(bill)
    }

    // Updates an existing recurring bill.
    suspend fun updateRecurringBill(bill: RecurringBillEntity) {
        recurringBillDao.updateRecurringBill(bill)
    }

    // Clears all saved app data from the database.
    suspend fun resetAllData() {
        expenseDao.deleteAllExpenses()
        budgetDao.deleteBudget()
        incomeDao.deleteIncome()
        recurringBillDao.deleteAllRecurringBills()
        appSettingsDao.deleteSettings()
        categoryBudgetDao.deleteAllCategoryBudgets()
    }

    // Returns saved app settings like selected currency.
    fun getSettings() = appSettingsDao.getSettings()

    // Saves selected currency settings.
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