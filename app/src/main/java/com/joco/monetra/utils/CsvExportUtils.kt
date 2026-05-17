package com.joco.monetra.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.joco.monetra.ui.screens.budget.CategoryBudgetUi
import com.joco.monetra.ui.screens.home.TransactionUi
import com.joco.monetra.viewmodel.RecurringBillUi
import java.io.File

// Creates and shares a CSV financial report with transactions, recurring bills, and budgets.
fun shareFinancialReportCsv(
    context: Context,
    transactions: List<TransactionUi>,
    recurringBills: List<RecurringBillUi>,
    categoryBudgets: List<CategoryBudgetUi>,
    monthlyBudget: Double,
    monthlyIncome: Double
) {

    // Builds the CSV file content.
    val builder = StringBuilder()

    builder.appendLine("MONETRA FINANCIAL REPORT")
    builder.appendLine()

    // Adds monthly summary section.
    builder.appendLine("MONTHLY SUMMARY")
    builder.appendLine("Monthly Income,$monthlyIncome")
    builder.appendLine("Monthly Budget,$monthlyBudget")
    builder.appendLine()

    // Adds transactions section header.
    builder.appendLine("TRANSACTIONS")
    builder.appendLine("Title,Category,Amount,Date,Notes")

    // Adds all transactions to the CSV file.
    transactions.forEach { transaction ->

        builder.appendLine(
            listOf(
                transaction.title,
                transaction.category,
                transaction.amount.toString(),
                transaction.date,
                transaction.notes
            ).joinToString(",") { value ->

                // Escapes quotes so CSV values stay valid.
                "\"${value.replace("\"", "\"\"")}\""
            }
        )
    }

    builder.appendLine()

    // Adds recurring bills section header.
    builder.appendLine("RECURRING BILLS")
    builder.appendLine("Name,Category,Amount,Due Day,Last Paid")

    // Adds all recurring bills to the CSV file.
    recurringBills.forEach { bill ->

        builder.appendLine(
            listOf(
                bill.name,
                bill.category,
                bill.amount.toString(),
                bill.dueDay.toString(),
                bill.lastPaidDate ?: "Not paid"
            ).joinToString(",") { value ->

                // Escapes quotes so CSV values stay valid.
                "\"${value.replace("\"", "\"\"")}\""
            }
        )
    }

    builder.appendLine()

    // Adds category budgets section header.
    builder.appendLine("CATEGORY BUDGETS")
    builder.appendLine("Category,Spent,Limit,Remaining")

    // Adds all category budgets to the CSV file.
    categoryBudgets.forEach { budget ->

        builder.appendLine(
            listOf(
                budget.category,
                budget.spent.toString(),
                budget.limit.toString(),
                budget.remaining.toString()
            ).joinToString(",") { value ->

                // Escapes quotes so CSV values stay valid.
                "\"${value.replace("\"", "\"\"")}\""
            }
        )
    }

    // Creates export folder inside app cache.
    val exportDir = File(
        context.cacheDir,
        "exports"
    )

    if (!exportDir.exists()) {
        exportDir.mkdirs()
    }

    // Creates the CSV report file.
    val csvFile = File(
        exportDir,
        "monetra_financial_report.csv"
    )

    // Writes generated CSV content to the file.
    csvFile.writeText(builder.toString())

    // Creates a secure content URI for sharing the file.
    val fileUri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        csvFile
    )

    // Prepares intent for sharing the CSV file.
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_SUBJECT, "Monetra Financial Report")
        putExtra(Intent.EXTRA_STREAM, fileUri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    // Opens Android share chooser.
    val shareIntent = Intent.createChooser(
        sendIntent,
        "Export financial report"
    )

    context.startActivity(shareIntent)
}