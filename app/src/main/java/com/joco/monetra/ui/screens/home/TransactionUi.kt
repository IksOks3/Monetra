package com.joco.monetra.ui.screens.home

// UI model used to display a transaction on the screen.
data class TransactionUi(

    // Unique transaction ID.
    val id: Int,

    // Transaction title or name.
    val title: String,

    // Category assigned to the transaction.
    val category: String,

    // Transaction amount.
    val amount: Double,

    // Date when the transaction was created.
    val date: String,

    // Optional notes for the transaction.
    val notes: String,

    // Shows whether this transaction is an expense.
    val isExpense: Boolean
)