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

class HomeViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    private val expensesFlow =
        repository.getAllExpenses()

    val expenses: StateFlow<List<ExpenseEntity>> =
        expensesFlow
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val transactions: StateFlow<List<TransactionUi>> =
        expenses
            .map { expenseList ->
                expenseList.map { expense ->
                    TransactionUi(
                        title = expense.title,
                        category = expense.category,
                        amount = "-€%.2f".format(expense.amount),
                        date = expense.date,
                        isExpense = true
                    )
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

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

    val transactionCount: StateFlow<Int> =
        expenses
            .map { it.size }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0
            )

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

    fun saveBudget(monthlyLimit: Double) {
        viewModelScope.launch {
            repository.saveBudget(monthlyLimit)
        }
    }
}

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