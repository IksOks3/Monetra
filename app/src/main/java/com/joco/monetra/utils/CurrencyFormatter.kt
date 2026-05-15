package com.joco.monetra.utils

fun formatCurrency(
    amount: Double,
    symbol: String
): String {
    return "$symbol${"%.2f".format(amount)}"
}