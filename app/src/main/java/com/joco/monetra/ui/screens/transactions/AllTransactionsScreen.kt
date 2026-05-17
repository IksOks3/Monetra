package com.joco.monetra.ui.screens.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.joco.monetra.ui.components.MonetraBottomBar
import com.joco.monetra.ui.screens.home.TransactionUi
import com.joco.monetra.ui.theme.AccentGreen
import com.joco.monetra.ui.theme.CardDark
import com.joco.monetra.ui.theme.Midnight
import com.joco.monetra.ui.theme.TextPrimary
import com.joco.monetra.ui.theme.TextSecondary
import com.joco.monetra.utils.formatCurrency
import com.joco.monetra.viewmodel.HomeViewModel
import com.joco.monetra.utils.formatDisplayDate

// Screen that displays all saved transactions.
@Composable
fun AllTransactionsScreen(
    navController: NavController,
    viewModel: HomeViewModel
) {

    // Collects transaction list from ViewModel.
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()

    // Collects selected currency settings.
    val selectedCurrency by viewModel.selectedCurrency.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Midnight,

        // Bottom navigation bar.
        bottomBar = {
            MonetraBottomBar(navController = navController)
        }
    ) { paddingValues ->

        // Main scrollable transaction list.
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Midnight)
                .padding(paddingValues)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // Screen title.
            item {
                Text(
                    text = "All Transactions",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            // Card containing transaction list.
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CardDark)
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {

                        // Empty state if there are no transactions.
                        if (transactions.isEmpty()) {

                            Text(
                                text = "No transactions yet",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Add your first expense to start tracking your spending.",
                                color = TextSecondary
                            )

                        } else {

                            // Displays all saved transactions.
                            transactions.forEachIndexed { index, transaction ->

                                TransactionListRow(
                                    transaction = transaction,
                                    currencySymbol = selectedCurrency.symbol
                                )

                                // Divider between transaction rows.
                                if (index != transactions.lastIndex) {
                                    HorizontalDivider(color = Midnight)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Single transaction row used inside all transactions screen.
@Composable
private fun TransactionListRow(
    transaction: TransactionUi,
    currencySymbol: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Circular icon container.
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

        // Transaction information section.
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {

            // Transaction title.
            Text(
                text = transaction.title,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {

                // Transaction category.
                Text(
                    text = transaction.category,
                    color = TextSecondary,
                    maxLines = 1
                )

                // Formatted transaction date.
                Text(
                    text = formatDisplayDate(transaction.date),
                    color = TextSecondary,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Transaction amount.
        Text(
            text = "-${formatCurrency(transaction.amount, currencySymbol)}",
            color = if (transaction.isExpense) TextPrimary else AccentGreen,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}