package com.joco.monetra.utils

// Formats a number into a currency string with 2 decimal places.
fun formatCurrency(
    amount: Double,
    symbol: String
): String {

    // Returns formatted currency value with selected symbol.
    return "$symbol${"%.2f".format(amount)}"
}