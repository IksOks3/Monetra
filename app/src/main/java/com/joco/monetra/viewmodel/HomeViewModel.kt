package com.joco.monetra.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.joco.monetra.data.local.ExpenseEntity
import com.joco.monetra.data.repository.ExpenseRepository
import com.joco.monetra.ui.screens.home.TransactionUi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.joco.monetra.ui.screens.budget.CategoryBudgetUi
import com.joco.monetra.ui.screens.analytics.CategorySpendingUi
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Calendar

// UI model used for recurring bills.
data class RecurringBillUi(
    val id: Int,
    val name: String,
    val amount: Double,
    val dueDay: Int,
    val category: String,
    val lastPaidDate: String?
)

// UI model used for selected currency settings.
data class CurrencyUi(
    val code: String,
    val symbol: String
)

// UI model used for weekly analytics information.
data class WeeklyAnalyticsUi(
    val weeklySpent: Double,
    val weeklyBudget: Double,
    val progress: Float,
    val message: String
)

// Returns today's date formatted as yyyy-MM-dd.
private fun getTodayDateString(): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
}

// Main ViewModel responsible for app business logic and UI state.
class HomeViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    // Flow containing all saved expenses.
    private val expensesFlow =
        repository.getAllExpenses()

    // StateFlow containing expense list.
    val expenses: StateFlow<List<ExpenseEntity>> =
        expensesFlow
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    // Converts database expenses into UI transaction models.
    val transactions: StateFlow<List<TransactionUi>> =
        expenses
            .map { expenseList ->
                expenseList.map { expense ->
                    TransactionUi(
                        id = expense.id,
                        title = expense.title,
                        category = expense.category,
                        amount = expense.amount,
                        date = expense.date,
                        notes = expense.notes,
                        isExpense = true
                    )
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    // Calculates total spent amount.
    val totalSpent: StateFlow<Double> =
        expenses
            .map { list ->
                list.sumOf { it.amount }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0.0
            )

    // Calculates total transaction count.
    val transactionCount: StateFlow<Int> =
        expenses
            .map { it.size }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0
            )

    // Finds the most used expense category.
    val topCategory: StateFlow<String> =
        expenses
            .map { expenseList ->
                if (expenseList.isEmpty()) {
                    "No data"
                } else {
                    expenseList
                        .groupBy { it.category }
                        .maxByOrNull { it.value.size }
                        ?.key ?: "No data"
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = "No data"
            )

    // Calculates spending distribution by category.
    val categorySpending: StateFlow<List<CategorySpendingUi>> =
        expenses
            .map { expenseList ->
                val total = expenseList.sumOf { it.amount }

                expenseList
                    .groupBy { it.category }
                    .map { (category, expenses) ->
                        val amount = expenses.sumOf { it.amount }

                        CategorySpendingUi(
                            category = category,
                            amount = amount,
                            progress = if (total <= 0.0) 0f else (amount / total).toFloat()
                        )
                    }
                    .sortedByDescending { it.amount }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    // Loads recurring bills and converts them into UI models.
    val recurringBills =
        repository.getRecurringBills()
            .map { bills ->
                bills.map {
                    RecurringBillUi(
                        id = it.id,
                        name = it.name,
                        amount = it.amount,
                        dueDay = it.dueDay,
                        category = it.category,
                        lastPaidDate = it.lastPaidDate
                    )
                }
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    // Calculates total recurring bill costs.
    val recurringBillsTotal: StateFlow<Double> =
        recurringBills
            .map { bills ->
                bills.sumOf { it.amount }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0.0
            )

    // Counts recurring bills paid today.
    val paidRecurringBillsCount: StateFlow<Int> =
        recurringBills
            .map { bills ->
                val today = getTodayDateString()
                bills.count { it.lastPaidDate == today }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0
            )

    // Loads saved monthly budget.
    val monthlyBudget: StateFlow<Double> =
        repository.getBudget()
            .map { budget ->
                budget?.monthlyLimit ?: 0.0
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0.0
            )

    // Loads saved monthly income.
    val monthlyIncome: StateFlow<Double> =
        repository.getIncome()
            .map { income ->
                income?.monthlyIncome ?: 5000.0
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 5000.0
            )

    // Calculates remaining monthly budget.
    val remainingBudget: StateFlow<Double> =
        monthlyBudget
            .combine(totalSpent) { budget, spent ->
                budget - spent
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0.0
            )

    // Calculates monthly budget progress percentage.
    val budgetProgress: StateFlow<Float> =
        monthlyBudget
            .combine(totalSpent) { budget, spent ->
                if (budget <= 0.0) 0f else (spent / budget).toFloat().coerceIn(0f, 1f)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0f
            )

    // Calculates weekly spending analytics.
    val weeklyAnalytics: StateFlow<WeeklyAnalyticsUi> =
        combine(
            expenses,
            monthlyBudget
        ) { expenseList, budget ->

            val weeklySpent = expenseList
                .filter { isDateInCurrentWeek(it.date) }
                .sumOf { it.amount }

            val weeklyBudget = if (budget <= 0.0) {
                0.0
            } else {
                budget / 4.345
            }

            val progress = if (weeklyBudget <= 0.0) {
                0f
            } else {
                (weeklySpent / weeklyBudget).toFloat().coerceIn(0f, 1f)
            }

            val percent = (progress * 100).toInt()

            val message = when {
                weeklyBudget <= 0.0 -> "Set a monthly budget to track weekly progress."
                weeklySpent <= 0.0 -> "No expenses recorded this week."
                progress >= 1f -> "You have used 100% or more of this week's budget."
                else -> "$percent% of weekly budget used."
            }

            WeeklyAnalyticsUi(
                weeklySpent = weeklySpent,
                weeklyBudget = weeklyBudget,
                progress = progress,
                message = message
            )
        }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = WeeklyAnalyticsUi(
                    weeklySpent = 0.0,
                    weeklyBudget = 0.0,
                    progress = 0f,
                    message = "No weekly analytics yet."
                )
            )

    // Combines category expenses with saved category limits.
    val categoryBudgets: StateFlow<List<CategoryBudgetUi>> =
        combine(
            expenses,
            repository.getCategoryBudgets()
        ) { expenseList, savedBudgets ->

            val spentByCategory = expenseList
                .groupBy { it.category }
                .mapValues { entry -> entry.value.sumOf { it.amount } }

            val savedLimits = savedBudgets.associateBy { it.category }

            // Default categories shown in budget screen.
            val defaultCategories = listOf(
                "Food",
                "Transport",
                "Bills",
                "Shopping",
                "Entertainment",
                "Other"
            )

            defaultCategories.map { category ->
                CategoryBudgetUi(
                    category = category,
                    spent = spentByCategory[category] ?: 0.0,
                    limit = savedLimits[category]?.limit ?: 0.0
                )
            }
        }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    // Loads currently selected currency settings.
    val selectedCurrency: StateFlow<CurrencyUi> =
        repository.getSettings()
            .map { settings ->
                CurrencyUi(
                    code = settings?.currencyCode ?: "EUR",
                    symbol = settings?.currencySymbol ?: "€"
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = CurrencyUi(
                    code = "EUR",
                    symbol = "€"
                )
            )

    // Generates warning messages for budgets and category limits.
    val budgetAlert: StateFlow<String?> =
        combine(
            categoryBudgets,
            selectedCurrency
        ) { categories, currency ->

            val overLimit = categories.firstOrNull {
                it.isOverLimit
            }

            when {
                overLimit != null ->
                    "${overLimit.category} exceeded budget by ${currency.symbol}${"%.2f".format(-overLimit.remaining)}"

                budgetProgress.value >= 0.8f ->
                    "Warning: You have used over 80% of monthly budget"

                else ->
                    null
            }
        }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )

    // Adds a new expense.
    fun addExpense(
        title: String,
        category: String,
        amount: Double,
        date: String,
        notes: String
    ) {
        viewModelScope.launch {
            repository.insertExpense(
                ExpenseEntity(
                    title = title,
                    category = category,
                    amount = amount,
                    date = date,
                    notes = notes
                )
            )
        }
    }

    // Deletes a selected transaction.
    fun deleteTransaction(transaction: TransactionUi) {
        viewModelScope.launch {
            repository.deleteExpense(
                ExpenseEntity(
                    id = transaction.id,
                    title = transaction.title,
                    category = transaction.category,
                    amount = transaction.amount,
                    date = transaction.date,
                    notes = transaction.notes
                )
            )
        }
    }

    // Updates an existing transaction.
    fun updateTransaction(
        id: Int,
        title: String,
        category: String,
        amount: Double,
        date: String,
        notes: String
    ) {
        viewModelScope.launch {
            repository.updateExpense(
                ExpenseEntity(
                    id = id,
                    title = title,
                    category = category,
                    amount = amount,
                    date = date,
                    notes = notes
                )
            )
        }
    }

    // Saves monthly budget value.
    fun saveBudget(monthlyLimit: Double) {
        viewModelScope.launch {
            repository.saveBudget(monthlyLimit)
        }
    }

    // Saves monthly income value.
    fun saveIncome(monthlyIncome: Double) {
        viewModelScope.launch {
            repository.saveIncome(monthlyIncome)
        }
    }

    // Adds a new recurring bill.
    fun addRecurringBill(
        name: String,
        amount: Double,
        dueDay: Int,
        category: String
    ) {
        viewModelScope.launch {
            repository.addRecurringBill(
                name,
                amount,
                dueDay,
                category
            )
        }
    }

    // Deletes a recurring bill.
    fun deleteRecurringBill(bill: RecurringBillUi) {
        viewModelScope.launch {
            repository.deleteRecurringBill(
                com.joco.monetra.data.local.RecurringBillEntity(
                    id = bill.id,
                    name = bill.name,
                    amount = bill.amount,
                    dueDay = bill.dueDay,
                    category = bill.category,
                    lastPaidDate = bill.lastPaidDate
                )
            )
        }
    }

    // Marks recurring bill as paid and creates expense entry.
    fun payRecurringBill(bill: RecurringBillUi) {
        viewModelScope.launch {

            val today = getTodayDateString()

            // Adds recurring bill payment as expense.
            repository.insertExpense(
                ExpenseEntity(
                    title = bill.name,
                    category = bill.category,
                    amount = bill.amount,
                    date = today,
                    notes = "Paid recurring bill"
                )
            )

            // Updates recurring bill payment date.
            repository.updateRecurringBill(
                com.joco.monetra.data.local.RecurringBillEntity(
                    id = bill.id,
                    name = bill.name,
                    amount = bill.amount,
                    dueDay = bill.dueDay,
                    category = bill.category,
                    lastPaidDate = today
                )
            )
        }
    }

    // Removes all saved app data.
    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllData()
        }
    }

    // Saves selected currency settings.
    fun saveCurrency(
        code: String,
        symbol: String
    ) {
        viewModelScope.launch {
            repository.saveCurrency(
                currencyCode = code,
                currencySymbol = symbol
            )
        }
    }

    // Saves category spending limit.
    fun saveCategoryBudget(
        category: String,
        limit: Double
    ) {
        viewModelScope.launch {
            repository.saveCategoryBudget(
                category = category,
                limit = limit
            )
        }
    }
}

// Checks if a date belongs to the current week.
private fun isDateInCurrentWeek(dateText: String): Boolean {

    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    val expenseDate = try {
        formatter.parse(dateText)
    } catch (e: Exception) {
        null
    } ?: return false

    val now = Calendar.getInstance()

    // Calculates start of current week.
    val startOfWeek = Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    // Calculates end of current week.
    val endOfWeek = Calendar.getInstance().apply {
        time = startOfWeek.time
        add(Calendar.DAY_OF_WEEK, 7)
    }

    return expenseDate.time >= startOfWeek.timeInMillis &&
            expenseDate.time < endOfWeek.timeInMillis
}

// Factory used for creating HomeViewModel with repository dependency.
class HomeViewModelFactory(
    private val repository: ExpenseRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {

            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}