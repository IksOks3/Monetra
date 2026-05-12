package com.joco.monetra.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowOutward
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.joco.monetra.ui.components.MonetraBottomBar
import com.joco.monetra.ui.navigation.Screen
import com.joco.monetra.ui.theme.AccentBlue
import com.joco.monetra.ui.theme.AccentCyan
import com.joco.monetra.ui.theme.AccentGreen
import com.joco.monetra.ui.theme.CardDark
import com.joco.monetra.ui.theme.DangerRed
import com.joco.monetra.ui.theme.Midnight
import com.joco.monetra.ui.theme.TextPrimary
import com.joco.monetra.ui.theme.TextSecondary
import com.joco.monetra.viewmodel.HomeViewModel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel
) {
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val totalSpent by viewModel.totalSpent.collectAsStateWithLifecycle()
    val recurringBills by viewModel.recurringBills.collectAsStateWithLifecycle()
    val recurringBillsTotal by viewModel.recurringBillsTotal.collectAsStateWithLifecycle()
    val topCategory by viewModel.topCategory.collectAsStateWithLifecycle()
    val budgetAlert by viewModel.budgetAlert.collectAsStateWithLifecycle()
    val paidRecurringBillsCount by viewModel.paidRecurringBillsCount.collectAsStateWithLifecycle()

    var selectedTransaction by remember { mutableStateOf<TransactionUi?>(null) }
    var transactionPendingDelete by remember { mutableStateOf<TransactionUi?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    var selectedSort by remember {
        mutableStateOf("Newest")
    }

    var recurringBillPendingDelete by remember {
        mutableStateOf<com.joco.monetra.viewmodel.RecurringBillUi?>(null)
    }

    val categories = listOf(
        "All",
        "Food",
        "Bills",
        "Transport",
        "Shopping",
        "Entertainment",
        "Education",
        "Health",
        "Other"
    )

    val monthlyIncome by viewModel.monthlyIncome.collectAsStateWithLifecycle()
    val remainingBalance = monthlyIncome - totalSpent

    val homeInsightText = when {
        totalSpent == 0.0 ->
            "Add your first expense to start receiving smart spending insights."

        budgetAlert != null ->
            budgetAlert ?: ""

        paidRecurringBillsCount > 0 ->
            "You paid $paidRecurringBillsCount recurring bill(s) today. Your spending has been updated."

        topCategory != "No data" ->
            "$topCategory is currently your biggest spending category this month."

        remainingBalance < 0 ->
            "You are spending more than your monthly income. Review your budget."

        else ->
            "You are managing your spending well this month."
    }

    val filteredTransactions =
        transactions
            .filter { transaction ->

                val matchesSearch =
                    transaction.title.contains(
                        searchQuery,
                        ignoreCase = true
                    )

                val matchesCategory =
                    selectedCategory == "All" ||
                            transaction.category == selectedCategory

                matchesSearch && matchesCategory
            }
            .let { list ->

                when (selectedSort) {

                    "Highest Amount" ->
                        list.sortedByDescending {
                            it.amount
                                .replace("-€", "")
                                .toDoubleOrNull() ?: 0.0
                        }

                    "Lowest Amount" ->
                        list.sortedBy {
                            it.amount
                                .replace("-€", "")
                                .toDoubleOrNull() ?: 0.0
                        }

                    else ->
                        list.reversed()
                }
            }

    val isFiltering = searchQuery.isNotBlank() || selectedCategory != "All"

    Scaffold(
        containerColor = Midnight,
        bottomBar = {
            MonetraBottomBar(navController = navController)
        }
    ) { paddingValues ->
        HomeContent(
            paddingValues = paddingValues,
            transactions = filteredTransactions,
            navController = navController,
            monthlyIncome = monthlyIncome,
            totalSpent = totalSpent,
            remainingBalance = remainingBalance,
            searchQuery = searchQuery,
            recurringBillsTotal = recurringBillsTotal,
            homeInsightText = homeInsightText,
            paidRecurringBillsCount = paidRecurringBillsCount,
            onSearchChange = { searchQuery = it },
            categories = categories,
            selectedCategory = selectedCategory,
            onCategorySelected = { selectedCategory = it },
            selectedSort = selectedSort,
            onSortSelected = { selectedSort = it },
            isFiltering = isFiltering,
            onDeleteRecurringBill = { bill ->
                recurringBillPendingDelete = bill
            },
            recurringBills = recurringBills,
            onSaveIncome = { income ->
                viewModel.saveIncome(income)
            },
            onPayRecurringBill = { bill ->
                viewModel.payRecurringBill(bill)
            },
            onExportTransactions = {
                shareTransactionsCsv(
                    context = context,
                    transactions = transactions
                )
            },
            onTransactionClick = { selectedTransaction = it }
        )
    }

    selectedTransaction?.let { transaction ->
        TransactionDetailsDialog(
            transaction = transaction,
            onDismiss = {
                selectedTransaction = null
            },
            onDelete = {
                transactionPendingDelete = transaction
                selectedTransaction = null
            },
            onEdit = {
                selectedTransaction = null
                navController.navigate(
                    Screen.EditTransaction.createRoute(transaction.id)
                )
            }
        )
    }

    transactionPendingDelete?.let { transaction ->
        DeleteConfirmationDialog(
            title = "Delete transaction?",
            message = "This will permanently remove ${transaction.title} from your records.",
            onConfirm = {
                viewModel.deleteTransaction(transaction)
                transactionPendingDelete = null
            },
            onDismiss = {
                transactionPendingDelete = null
            }
        )
    }

    recurringBillPendingDelete?.let { bill ->
        DeleteConfirmationDialog(
            title = "Delete recurring bill?",
            message = "This will remove ${bill.name} from your recurring bills.",
            onConfirm = {
                viewModel.deleteRecurringBill(bill)
                recurringBillPendingDelete = null
            },
            onDismiss = {
                recurringBillPendingDelete = null
            }
        )
    }
}

@Composable
private fun HomeContent(
    paddingValues: PaddingValues,
    transactions: List<TransactionUi>,
    navController: NavController,
    monthlyIncome: Double,
    totalSpent: Double,
    remainingBalance: Double,
    homeInsightText: String,
    onSaveIncome: (Double) -> Unit,
    searchQuery: String,
    recurringBillsTotal: Double,
    paidRecurringBillsCount: Int,
    onSearchChange: (String) -> Unit,
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    selectedSort: String,
    onSortSelected: (String) -> Unit,
    isFiltering: Boolean,
    onExportTransactions: () -> Unit,
    onDeleteRecurringBill: (com.joco.monetra.viewmodel.RecurringBillUi) -> Unit,
    recurringBills: List<com.joco.monetra.viewmodel.RecurringBillUi>,
    onPayRecurringBill: (com.joco.monetra.viewmodel.RecurringBillUi) -> Unit,
    onTransactionClick: (TransactionUi) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Midnight)
            .padding(paddingValues)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            HomeHeader()
        }

        item {
            BalanceCard(
                monthlyIncome = monthlyIncome,
                totalSpent = totalSpent,
                remainingBalance = remainingBalance
            )
        }

        item {
            IncomeSettingCard(
                monthlyIncome = monthlyIncome,
                onSaveIncome = onSaveIncome
            )
        }

        item {
            UpcomingBillsCard(
                bills = recurringBills,
                recurringBillsTotal = recurringBillsTotal,
                paidRecurringBillsCount = paidRecurringBillsCount,
                navController = navController,
                onDeleteBill = onDeleteRecurringBill,
                onPayBill = onPayRecurringBill
            )
        }

        item {
            QuickActionsSection(
                onAddExpenseClick = {
                    navController.navigate(Screen.AddExpense.route)
                }
            )
        }

        item {
            InsightCard(
                insightText = homeInsightText
            )
        }

        item {
            SearchSection(
                query = searchQuery,
                onQueryChange = onSearchChange
            )
        }

        item {
            CategoryFilterChips(
                categories = categories,
                selectedCategory = selectedCategory,
                onCategorySelected = onCategorySelected
            )
        }

        item {
            SortSection(
                selectedSort = selectedSort,
                onSortSelected = onSortSelected
            )
        }

        item {
            ExportTransactionsCard(
                onExportTransactions = onExportTransactions
            )
        }

        item {
            RecentTransactionsSection(
                transactions = transactions,
                isFiltering = isFiltering,
                onTransactionClick = onTransactionClick
            )
        }
    }
}

@Composable
private fun HomeHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Welcome back, Joco",
                color = TextSecondary
            )
            Text(
                text = "Your financial overview",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(CardDark),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "J",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun BalanceCard(
    monthlyIncome: Double,
    totalSpent: Double,
    remainingBalance: Double
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(AccentBlue, AccentCyan, AccentGreen)
                    )
                )
                .padding(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Available Balance",
                    color = TextPrimary
                )

                Text(
                    text = "€${"%.2f".format(remainingBalance)}",
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BalanceInfoBlock(
                        label = "Income",
                        value = "€${"%.2f".format(monthlyIncome)}"
                    )
                    BalanceInfoBlock(
                        label = "Expenses",
                        value = "€${"%.2f".format(totalSpent)}"
                    )
                }
            }
        }
    }
}

@Composable
private fun BalanceInfoBlock(
    label: String,
    value: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            color = TextPrimary
        )
        Text(
            text = value,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun QuickActionsSection(
    onAddExpenseClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Quick Actions",
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ActionCard(
                modifier = Modifier.weight(1f),
                title = "Add Expense",
                subtitle = "Track spending",
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Add Expense",
                        tint = TextPrimary
                    )
                },
                onClick = onAddExpenseClick
            )

            ActionCard(
                modifier = Modifier.weight(1f),
                title = "Budgets",
                subtitle = "Set limits",
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Savings,
                        contentDescription = "Budgets",
                        tint = TextPrimary
                    )
                },
                onClick = { }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ActionCard(
                modifier = Modifier.weight(1f),
                title = "Reports",
                subtitle = "See trends",
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.ReceiptLong,
                        contentDescription = "Reports",
                        tint = TextPrimary
                    )
                },
                onClick = { }
            )

            ActionCard(
                modifier = Modifier.weight(1f),
                title = "Transfer",
                subtitle = "Move money",
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.ArrowOutward,
                        contentDescription = "Transfer",
                        tint = TextPrimary
                    )
                },
                onClick = { }
            )
        }
    }
}

@Composable
private fun ActionCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Midnight),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun InsightCard(
    insightText: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Smart Insight",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = insightText,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun SearchSection(
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        label = {
            Text("Search transactions")
        },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
private fun CategoryFilterChips(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        categories.forEach { category ->
            FilterChip(
                selected = category == selectedCategory,
                onClick = {
                    onCategorySelected(category)
                },
                label = {
                    Text(category)
                }
            )
        }
    }
}

@Composable
private fun RecentTransactionsSection(
    transactions: List<TransactionUi>,
    isFiltering: Boolean,
    onTransactionClick: (TransactionUi) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Transactions",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                TextButton(onClick = { }) {
                    Text(text = "See all")
                }
            }

            if (transactions.isEmpty()) {
                if (isFiltering) {
                    EmptySearchState()
                } else {
                    EmptyTransactionsState()
                }
            } else {
                transactions.forEachIndexed { index, transaction ->
                    TransactionRow(
                        transaction = transaction,
                        onClick = {
                            onTransactionClick(transaction)
                        }
                    )

                    if (index != transactions.lastIndex) {
                        HorizontalDivider(color = Midnight)
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionRow(
    transaction: TransactionUi,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Midnight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.MoreHoriz,
                    contentDescription = transaction.title,
                    tint = TextPrimary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = transaction.title,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${transaction.category} • ${transaction.date}",
                    color = TextSecondary
                )
            }
        }

        Text(
            text = transaction.amount,
            color = if (transaction.isExpense) TextPrimary else AccentGreen,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun TransactionDetailsDialog(
    transaction: TransactionUi,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = {
            Text(
                text = transaction.title,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Amount: ${transaction.amount}",
                    color = TextPrimary
                )
                Text(
                    text = "Category: ${transaction.category}",
                    color = TextSecondary
                )
                Text(
                    text = "Date: ${transaction.date}",
                    color = TextSecondary
                )
                Text(
                    text = "Notes: ${transaction.notes.ifBlank { "No notes" }}",
                    color = TextSecondary
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDelete) {
                Text(
                    text = "Delete",
                    color = DangerRed
                )
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onEdit) {
                    Text(
                        text = "Edit",
                        color = AccentBlue
                    )
                }

                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Close",
                        color = TextSecondary
                    )
                }
            }
        }
    )
}

@Composable
private fun EmptyTransactionsState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "No transactions yet",
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Add your first expense to start tracking your spending.",
            color = TextSecondary
        )
    }
}

@Composable
private fun EmptySearchState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "No matching transactions",
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Try another search or category.",
            color = TextSecondary
        )
    }
}

@Composable
private fun SortSection(
    selectedSort: String,
    onSortSelected: (String) -> Unit
) {

    val sortOptions = listOf(
        "Newest",
        "Highest Amount",
        "Lowest Amount"
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        Text(
            text = "Sort By",
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )

        Row(
            modifier = Modifier.horizontalScroll(
                rememberScrollState()
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            sortOptions.forEach { option ->

                FilterChip(
                    selected = option == selectedSort,
                    onClick = {
                        onSortSelected(option)
                    },
                    label = {
                        Text(option)
                    }
                )
            }
        }
    }
}

@Composable
private fun IncomeSettingCard(
    monthlyIncome: Double,
    onSaveIncome: (Double) -> Unit
) {
    var incomeInput by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Monthly Income",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Current: €${"%.2f".format(monthlyIncome)}",
                color = TextSecondary
            )

            OutlinedTextField(
                value = incomeInput,
                onValueChange = {
                    incomeInput = it.filter { char -> char.isDigit() || char == '.' }
                },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text("Set monthly income")
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )

            Button(
                onClick = {
                    val parsedIncome = incomeInput.toDoubleOrNull()

                    if (parsedIncome != null && parsedIncome > 0.0) {
                        onSaveIncome(parsedIncome)
                        incomeInput = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                contentPadding = PaddingValues(vertical = 14.dp)
            ) {
                Text(
                    text = "Save Income",
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun UpcomingBillsCard(
    bills: List<com.joco.monetra.viewmodel.RecurringBillUi>,
    recurringBillsTotal: Double,
    paidRecurringBillsCount: Int,
    navController: NavController,
    onDeleteBill: (com.joco.monetra.viewmodel.RecurringBillUi) -> Unit,
    onPayBill: (com.joco.monetra.viewmodel.RecurringBillUi) -> Unit
){
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Upcoming Bills",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                TextButton(
                    onClick = {
                        navController.navigate(Screen.AddRecurringBill.route)
                    }
                ) {
                    Text(
                        text = "Add",
                        color = AccentBlue
                    )
                }
            }

            Text(
                text = "${bills.size} bills • €${"%.2f".format(recurringBillsTotal)} fixed costs • $paidRecurringBillsCount paid",
                color = TextSecondary
            )

            if (bills.isEmpty()) {
                Text(
                    text = "No recurring bills yet.",
                    color = TextSecondary
                )
            } else {
                bills.forEachIndexed { index, bill ->
                    val isPaidToday = bill.lastPaidDate == "Today"

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = bill.name,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = "${bill.category} • Due day ${bill.dueDay}",
                                color = TextSecondary
                            )

                            Text(
                                text = bill.lastPaidDate?.let { "Last paid: $it" } ?: "Not paid yet",
                                color = TextSecondary
                            )
                        }

                        Text(
                            text = "€${"%.2f".format(bill.amount)}",
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        TextButton(
                            onClick = {
                                onDeleteBill(bill)
                            }
                        ) {
                            Text(
                                text = "Delete",
                                color = DangerRed
                            )
                        }

                        TextButton(
                            enabled = !isPaidToday,
                            onClick = {
                                onPayBill(bill)
                            }
                        ) {
                            Text(
                                text = if (isPaidToday) "Paid" else "Pay",
                                color = if (isPaidToday) TextSecondary else AccentBlue
                            )
                        }
                    }

                    if (index != bills.lastIndex) {
                        HorizontalDivider(color = Midnight)
                    }
                }
            }
        }
    }
}

@Composable
private fun DeleteConfirmationDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = {
            Text(
                text = title,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = message,
                color = TextSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = "Delete",
                    color = DangerRed
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    color = AccentBlue
                )
            }
        }
    )
}

@Composable
private fun ExportTransactionsCard(
    onExportTransactions: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Export Data",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Export your transactions as a CSV file.",
                color = TextSecondary
            )

            TextButton(
                onClick = onExportTransactions
            ) {
                Text(
                    text = "Export Transactions",
                    color = AccentBlue
                )
            }
        }
    }
}

private fun shareTransactionsCsv(
    context: android.content.Context,
    transactions: List<TransactionUi>
) {
    val csvHeader = "Title,Category,Amount,Date,Notes\n"

    val csvRows = transactions.joinToString(separator = "\n") { transaction ->
        listOf(
            transaction.title,
            transaction.category,
            transaction.amount,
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