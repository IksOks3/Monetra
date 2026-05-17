package com.joco.monetra.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.joco.monetra.ui.screens.budget.CategoryBudgetUi
import com.joco.monetra.ui.screens.home.TransactionUi
import com.joco.monetra.viewmodel.RecurringBillUi
import java.io.File

fun shareFinancialReportCsv(
    context: Context,
    transactions: List<TransactionUi>,
    recurringBills: List<RecurringBillUi>,
    categoryBudgets: List<CategoryBudgetUi>,
    monthlyBudget: Double,
    monthlyIncome: Double
) {

    val builder = StringBuilder()

    builder.appendLine("MONETRA FINANCIAL REPORT")
    builder.appendLine()

    builder.appendLine("MONTHLY SUMMARY")
    builder.appendLine("Monthly Income,$monthlyIncome")
    builder.appendLine("Monthly Budget,$monthlyBudget")
    builder.appendLine()

    builder.appendLine("TRANSACTIONS")
    builder.appendLine("Title,Category,Amount,Date,Notes")

    transactions.forEach { transaction ->

        builder.appendLine(
            listOf(
                transaction.title,
                transaction.category,
                transaction.amount.toString(),
                transaction.date,
                transaction.notes
            ).joinToString(",") { value ->
                "\"${value.replace("\"", "\"\"")}\""
            }
        )
    }

    builder.appendLine()

    builder.appendLine("RECURRING BILLS")
    builder.appendLine("Name,Category,Amount,Due Day,Last Paid")

    recurringBills.forEach { bill ->

        builder.appendLine(
            listOf(
                bill.name,
                bill.category,
                bill.amount.toString(),
                bill.dueDay.toString(),
                bill.lastPaidDate ?: "Not paid"
            ).joinToString(",") { value ->
                "\"${value.replace("\"", "\"\"")}\""
            }
        )
    }

    builder.appendLine()

    builder.appendLine("CATEGORY BUDGETS")
    builder.appendLine("Category,Spent,Limit,Remaining")

    categoryBudgets.forEach { budget ->

        builder.appendLine(
            listOf(
                budget.category,
                budget.spent.toString(),
                budget.limit.toString(),
                budget.remaining.toString()
            ).joinToString(",") { value ->
                "\"${value.replace("\"", "\"\"")}\""
            }
        )
    }

    val exportDir = File(
        context.cacheDir,
        "exports"
    )

    if (!exportDir.exists()) {
        exportDir.mkdirs()
    }

    val csvFile = File(
        exportDir,
        "monetra_financial_report.csv"
    )

    csvFile.writeText(builder.toString())

    val fileUri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        csvFile
    )

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_SUBJECT, "Monetra Financial Report")
        putExtra(Intent.EXTRA_STREAM, fileUri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    val shareIntent = Intent.createChooser(
        sendIntent,
        "Export financial report"
    )

    context.startActivity(shareIntent)
}