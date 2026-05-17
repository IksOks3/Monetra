package com.joco.monetra.utils

import java.text.SimpleDateFormat
import java.util.Locale

// Converts a date from yyyy-MM-dd format into a readable display format.
fun formatDisplayDate(
    dateText: String
): String {

    // Cleans input and keeps only the date part.
    val cleanedDate = dateText.trim().take(10)

    // Formatter used for parsing saved dates.
    val inputFormatter = SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.getDefault()
    )

    // Formatter used for displaying readable dates.
    val outputFormatter = SimpleDateFormat(
        "MMM dd, yyyy",
        Locale.getDefault()
    )

    return try {

        // Attempts to parse the input date string.
        val parsedDate = inputFormatter.parse(cleanedDate)

        // Returns formatted date if parsing succeeds.
        if (parsedDate != null) {
            outputFormatter.format(parsedDate)
        } else {
            cleanedDate
        }

    } catch (e: Exception) {

        // Returns original date if parsing fails.
        cleanedDate
    }
}