package com.joco.monetra.utils

import java.text.SimpleDateFormat
import java.util.Locale

fun formatDisplayDate(
    dateText: String
): String {

    val cleanedDate = dateText.trim().take(10)

    val inputFormatter = SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.getDefault()
    )

    val outputFormatter = SimpleDateFormat(
        "MMM dd, yyyy",
        Locale.getDefault()
    )

    return try {

        val parsedDate = inputFormatter.parse(cleanedDate)

        if (parsedDate != null) {
            outputFormatter.format(parsedDate)
        } else {
            cleanedDate
        }

    } catch (e: Exception) {
        cleanedDate
    }
}