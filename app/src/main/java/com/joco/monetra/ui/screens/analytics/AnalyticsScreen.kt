package com.joco.monetra.ui.screens.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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

@Composable
fun AnalyticsScreen(
    viewModel: HomeViewModel
) {
    val totalSpent by viewModel.totalSpent.collectAsState()
    val transactionCount by viewModel.transactionCount.collectAsState()
    val topCategory by viewModel.topCategory.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Midnight)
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
            value = "€${"%.2f".format(totalSpent)}"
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

        TrendCard()

        InsightCard()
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
fun TrendCard() {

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
                text = "Week Progress",
                color = TextSecondary
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            LinearProgressIndicator(
                progress = { 0.72f },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text = "72% of weekly budget used",
                color = TextSecondary
            )
        }
    }
}

@Composable
fun InsightCard() {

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
                text = "You spent 30% more this week on food than last week.",
                color = TextPrimary
            )
        }
    }
}