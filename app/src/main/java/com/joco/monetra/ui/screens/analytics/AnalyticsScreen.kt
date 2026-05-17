package com.joco.monetra.ui.screens.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.joco.monetra.ui.theme.*
import com.joco.monetra.viewmodel.HomeViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import com.joco.monetra.ui.components.MonetraBottomBar
import com.joco.monetra.utils.formatCurrency

@Composable
fun AnalyticsScreen(
    navController: NavController,
    viewModel: HomeViewModel
) {
    val totalSpent by viewModel.totalSpent.collectAsState()
    val transactionCount by viewModel.transactionCount.collectAsState()
    val topCategory by viewModel.topCategory.collectAsState()
    val categorySpending by viewModel.categorySpending.collectAsState()
    val selectedCurrency by viewModel.selectedCurrency.collectAsState()
    val currencySymbol = selectedCurrency.symbol
    val weeklyAnalytics by viewModel.weeklyAnalytics.collectAsState()

    Scaffold(
        containerColor = Midnight,
        bottomBar = {
            MonetraBottomBar(navController = navController)
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Midnight)
                .padding(paddingValues)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            Text(
                text = "Analytics",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            SummaryCard(
                title = "Monthly Spending",
                value = formatCurrency(totalSpent, currencySymbol)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                MiniStatCard(
                    title = "Transactions",
                    value = transactionCount.toString(),
                    modifier = Modifier.weight(1f)
                )

                MiniStatCard(
                    title = "Top Category",
                    value = topCategory,
                    modifier = Modifier.weight(1f)
                )
            }

            TrendCard(
                weeklySpent = weeklyAnalytics.weeklySpent,
                weeklyBudget = weeklyAnalytics.weeklyBudget,
                progress = weeklyAnalytics.progress,
                message = weeklyAnalytics.message,
                currencySymbol = currencySymbol
            )

            CategorySpendingCard(
                categories = categorySpending,
                currencySymbol = currencySymbol
            )

            InsightCard(
                totalSpent = totalSpent,
                topCategory = topCategory,
                currencySymbol = currencySymbol
            )
        }
    }
}

@Composable
fun SummaryCard(
    title: String,
    value: String
) {

    Card(
        colors = CardDefaults.cardColors(
            containerColor = CardDark
        ),
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(24.dp)
        ) {

            Text(
                text = title,
                color = TextSecondary
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text = value,
                color = AccentBlue,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun MiniStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = CardDark
        ),
        shape = RoundedCornerShape(24.dp)
    ) {

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            Text(
                text = title,
                color = TextSecondary
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = value,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TrendCard(
    weeklySpent: Double,
    weeklyBudget: Double,
    progress: Float,
    message: String,
    currencySymbol: String
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = CardDark
        ),
        shape = RoundedCornerShape(28.dp)
    ) {

        Column(
            modifier = Modifier.padding(24.dp)
        ) {

            Text(
                text = "Weekly Spending Trend",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            Text(
                text = "This week: ${formatCurrency(weeklySpent, currencySymbol)} / ${formatCurrency(weeklyBudget, currencySymbol)}",
                color = TextSecondary
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text = message,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun InsightCard(
    totalSpent: Double,
    topCategory: String,
    currencySymbol: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = CardDark
        ),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "Smart Insight",
                color = AccentBlue,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            Text(
                text = if (totalSpent == 0.0) {
                    "No analytics yet. Add your first expense to generate insights."
                } else {
                    "You've recorded ${formatCurrency(totalSpent, currencySymbol)} in expenses so far. Your top category is $topCategory."
                },
                color = TextPrimary
            )
        }
    }
}

@Composable
fun CategorySpendingCard(
    categories: List<CategorySpendingUi>,
    currencySymbol: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = CardDark
        ),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Spending by Category",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            if (categories.isEmpty()) {
                Text(
                    text = "Add expenses to see category breakdown.",
                    color = TextSecondary
                )
            } else {
                categories.forEach { category ->
                    CategorySpendingRow(
                        category = category,
                        currencySymbol = currencySymbol
                    )
                }
            }
        }
    }
}

@Composable
fun CategorySpendingRow(
    category: CategorySpendingUi,
    currencySymbol: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "${category.category} • ${formatCurrency(category.amount, currencySymbol)}",
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )

        LinearProgressIndicator(
            progress = { category.progress },
            modifier = Modifier.fillMaxWidth()
        )
    }
}