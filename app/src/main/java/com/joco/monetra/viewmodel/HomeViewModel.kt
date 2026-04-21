package com.joco.monetra.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.joco.monetra.ui.screens.home.TransactionUi

class HomeViewModel : ViewModel() {

    private val _transactions = mutableStateListOf<TransactionUi>()
    val transactions: List<TransactionUi> = _transactions

    init {
        _transactions.addAll(
            listOf(
                TransactionUi("Supermarket", "Groceries", "-€48.20", "Today", true),
                TransactionUi("Netflix", "Subscription", "-€9.99", "Yesterday", true),
                TransactionUi("Salary", "Income", "+€2,400.00", "Apr 18", false)
            )
        )
    }

    fun addTransaction(transaction: TransactionUi) {
        _transactions.add(0, transaction)
    }
}