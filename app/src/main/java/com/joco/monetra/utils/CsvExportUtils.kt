package com.joco.monetra.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.joco.monetra.ui.screens.home.TransactionUi
import java.io.File

fun shareTransactionsCsv(
    context: Context,
    transactions: List<TransactionUi>
) {
    val csvHeader = "Title,Category,Amount,Date,Notes\n"

    val csvRows = transactions.joinToString(separator = "\n") { transaction ->
        listOf(
            transaction.title,
            transaction.category,
            transaction.amount.toString(),
            transaction.date,
            transaction.notes
        ).joinToString(separator = ",") { value ->
            "\"${value.replace("\"", "\"\"")}\""
        }
    }

    val csvContent = csvHeader + csvRows

    val exportDir = File(
        context.cacheDir,
        "exports"
    )

    if (!exportDir.exists()) {
        exportDir.mkdirs()
    }

    val csvFile = File(
        exportDir,
        "monetra_transactions.csv"
    )

    csvFile.writeText(csvContent)

    val fileUri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        csvFile
    )

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_SUBJECT, "Monetra Transactions Export")
        putExtra(Intent.EXTRA_STREAM, fileUri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    val shareIntent = Intent.createChooser(
        sendIntent,
        "Export transactions"
    )

    context.startActivity(shareIntent)
}