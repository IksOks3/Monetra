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

// Main analytics screen that displays spending statistics and insights.
@Composable
fun AnalyticsScreen(
    navController: NavController,
    viewModel: HomeViewModel
) {

    // Collects analytics data from ViewModel.
    val totalSpent by viewModel.totalSpent.collectAsState()
    val transactionCount by viewModel.transactionCount.collectAsState()
    val topCategory by viewModel.topCategory.collectAsState()
    val categorySpending by viewModel.categorySpending.collectAsState()
    val selectedCurrency by viewModel.selectedCurrency.collectAsState()
    val currencySymbol = selectedCurrency.symbol
    val weeklyAnalytics by viewModel.weeklyAnalytics.collectAsState()

    Scaffold(
        containerColor = Midnight,

        // Bottom navigation bar.
        bottomBar = {
            MonetraBottomBar(navController = navController)
        }
    ) { paddingValues ->

        // Main scrollable analytics content.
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

            // Screen title.
            Text(
                text = "Analytics",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            // Card showing total monthly spending.
            SummaryCard(
                title = "Monthly Spending",
                value = formatCurrency(totalSpent, currencySymbol)
            )

            // Row with small analytics cards.
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // Shows total transaction count.
                MiniStatCard(
                    title = "Transactions",
                    value = transactionCount.toString(),
                    modifier = Modifier.weight(1f)
                )

                // Shows most used expense category.
                MiniStatCard(
                    title = "Top Category",
                    value = topCategory,
                    modifier = Modifier.weight(1f)
                )
            }

            // Weekly spending trend section.
            TrendCard(
                weeklySpent = weeklyAnalytics.weeklySpent,
                weeklyBudget = weeklyAnalytics.weeklyBudget,
                progress = weeklyAnalytics.progress,
                message = weeklyAnalytics.message,
                currencySymbol = currencySymbol
            )

            // Displays spending distribution by category.
            CategorySpendingCard(
                categories = categorySpending,
                currencySymbol = currencySymbol
            )

            // Displays generated financial insight.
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

    // Large analytics summary card.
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

            // Summary title text.
            Text(
                text = title,
                color = TextSecondary
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // Main highlighted value.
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

    // Small analytics card used for quick statistics.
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

            // Card title text.
            Text(
                text = title,
                color = TextSecondary
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            // Card value text.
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

    // Card that displays weekly spending progress.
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

            // Trend section title.
            Text(
                text = "Weekly Spending Trend",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            // Displays spent amount compared to weekly budget.
            Text(
                text = "This week: ${formatCurrency(weeklySpent, currencySymbol)} / ${formatCurrency(weeklyBudget, currencySymbol)}",
                color = TextSecondary
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // Progress bar showing weekly spending percentage.
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // Additional spending insight message.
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

    // Card that displays automatically generated financial insight.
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

            // Insight section title.
            Text(
                text = "Smart Insight",
                color = AccentBlue,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            // Shows dynamic analytics message based on expense data.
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

    // Card showing spending grouped by categories.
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

            // Section title.
            Text(
                text = "Spending by Category",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            // Shows message if there are no expenses yet.
            if (categories.isEmpty()) {
                Text(
                    text = "Add expenses to see category breakdown.",
                    color = TextSecondary
                )
            } else {

                // Displays each category spending row.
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

    // Single row showing category spending and progress.
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        // Displays category name and amount spent.
        Text(
            text = "${category.category} • ${formatCurrency(category.amount, currencySymbol)}",
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )

        // Progress bar representing category spending percentage.
        LinearProgressIndicator(
            progress = { category.progress },
            modifier = Modifier.fillMaxWidth()
        )
    }
}