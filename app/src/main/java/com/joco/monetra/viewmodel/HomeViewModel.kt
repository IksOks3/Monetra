package com.joco.monetra.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.joco.monetra.data.local.ExpenseEntity
import com.joco.monetra.data.repository.ExpenseRepository
import com.joco.monetra.ui.screens.home.TransactionUi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    private val _transactions = MutableStateFlow<List<TransactionUi>>(emptyList())
    val transactions: StateFlow<List<TransactionUi>> = _transactions.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllExpenses().collect { expenses ->
                _transactions.value = expenses.map { expense ->
                    TransactionUi(
                        title = expense.title,
                        category = expense.category,
                        amount = "-€%.2f".format(expense.amount),
                        date = expense.date,
                        isExpense = true
                    )
                }
            }
        }
    }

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