package com.joco.monetra.ui.screens.home

data class TransactionUi(
    val id: Int,
    val title: String,
    val category: String,
    val amount: Double,
    val date: String,
    val notes: String,
    val isExpense: Boolean
)