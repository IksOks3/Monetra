package com.joco.monetra.ui.screens.home

data class TransactionUi(
    val title: String,
    val category: String,
    val amount: String,
    val date: String,
    val isExpense: Boolean
)