package com.joco.monetra.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.joco.monetra.ui.components.MonetraBottomBar
import com.joco.monetra.ui.theme.AccentBlue
import com.joco.monetra.ui.theme.CardDark
import com.joco.monetra.ui.theme.DangerRed
import com.joco.monetra.ui.theme.Midnight
import com.joco.monetra.ui.theme.TextPrimary
import com.joco.monetra.ui.theme.TextSecondary
import com.joco.monetra.utils.shareFinancialReportCsv
import com.joco.monetra.viewmodel.HomeViewModel

@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: HomeViewModel
) {
    var showResetDialog by remember { mutableStateOf(false) }

    var showCurrencyDialog by remember { mutableStateOf(false) }
    val selectedCurrency by viewModel.selectedCurrency.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()

    val recurringBills by viewModel.recurringBills.collectAsStateWithLifecycle()
    val categoryBudgets by viewModel.categoryBudgets.collectAsStateWithLifecycle()
    val monthlyBudget by viewModel.monthlyBudget.collectAsStateWithLifecycle()
    val monthlyIncome by viewModel.monthlyIncome.collectAsStateWithLifecycle()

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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = "Settings",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            SettingsSectionCard(
                title = "Data",
                items = listOf(
                    SettingsItemUi(
                        title = "Export transactions",
                        subtitle = "Download your expense history as a CSV file.",
                        iconType = SettingsIconType.Export,
                        actionText = "Export",
                        isDanger = false,
                        onClick = {
                            shareFinancialReportCsv(
                                context = context,
                                transactions = transactions,
                                recurringBills = recurringBills,
                                categoryBudgets = categoryBudgets,
                                monthlyBudget = monthlyBudget,
                                monthlyIncome = monthlyIncome
                            )
                        }
                    ),
                    SettingsItemUi(
                        title = "Reset all data",
                        subtitle = "Remove all expenses, budgets, income and recurring bills.",
                        iconType = SettingsIconType.Delete,
                        actionText = "Reset",
                        isDanger = true,
                        onClick = {
                            showResetDialog = true
                        }
                    )
                )
            )

            SettingsSectionCard(
                title = "Preferences",
                items = listOf(
                    SettingsItemUi(
                        title = "Currency",
                        subtitle = "${selectedCurrency.code} (${selectedCurrency.symbol})",
                        iconType = SettingsIconType.Currency,
                        actionText = "Change",
                        isDanger = false,
                        onClick = {
                            showCurrencyDialog = true
                        }
                    ),
                    SettingsItemUi(
                        title = "Theme",
                        subtitle = "Dark mode enabled",
                        iconType = SettingsIconType.Theme,
                        actionText = "Edit",
                        isDanger = false,
                        onClick = {}
                    )
                )
            )

            SettingsSectionCard(
                title = "About",
                items = listOf(
                    SettingsItemUi(
                        title = "Monetra",
                        subtitle = "Smart expense tracker portfolio app • Version 1.0",
                        iconType = SettingsIconType.Info,
                        actionText = "Info",
                        isDanger = false,
                        onClick = {}
                    )
                )
            )
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = {
                showResetDialog = false
            },
            containerColor = CardDark,
            title = {
                Text(
                    text = "Reset all data?",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "This will permanently remove all expenses, budgets, income and recurring bills.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetAllData()
                        showResetDialog = false
                    }
                ) {
                    Text(
                        text = "Reset",
                        color = DangerRed
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                    }
                ) {
                    Text(
                        text = "Cancel",
                        color = AccentBlue
                    )
                }
            }
        )
    }

    if (showCurrencyDialog) {
        CurrencyPickerDialog(
            onDismiss = {
                showCurrencyDialog = false
            },
            onCurrencySelected = { code, symbol ->
                viewModel.saveCurrency(
                    code = code,
                    symbol = symbol
                )
                showCurrencyDialog = false
            }
        )
    }
}

private data class SettingsItemUi(
    val title: String,
    val subtitle: String,
    val iconType: SettingsIconType,
    val actionText: String,
    val isDanger: Boolean,
    val onClick: () -> Unit
)

private enum class SettingsIconType {
    Export,
    Delete,
    Currency,
    Theme,
    Info
}

@Composable
private fun SettingsSectionCard(
    title: String,
    items: List<SettingsItemUi>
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
            Text(
                text = title,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            items.forEachIndexed { index, item ->
                SettingsRow(item = item)

                if (index != items.lastIndex) {
                    HorizontalDivider(color = Midnight)
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(
    item: SettingsItemUi
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when (item.iconType) {
                    SettingsIconType.Export -> Icons.Outlined.FileDownload
                    SettingsIconType.Delete -> Icons.Outlined.DeleteSweep
                    SettingsIconType.Currency -> Icons.Outlined.Payments
                    SettingsIconType.Theme -> Icons.Outlined.Palette
                    SettingsIconType.Info -> Icons.Outlined.Info
                },
                contentDescription = item.title,
                tint = if (item.isDanger) DangerRed else AccentBlue
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.title,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = item.subtitle,
                    color = TextSecondary
                )
            }
        }

        TextButton(
            onClick = item.onClick
        ) {
            Text(
                text = item.actionText,
                color = if (item.isDanger) DangerRed else AccentBlue
            )
        }
    }
}

@Composable
private fun CurrencyPickerDialog(
    onDismiss: () -> Unit,
    onCurrencySelected: (String, String) -> Unit
) {
    val currencies = listOf(
        "EUR" to "€",
        "USD" to "$",
        "GBP" to "£",
        "BAM" to "KM"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = {
            Text(
                text = "Choose currency",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                currencies.forEach { (code, symbol) ->
                    TextButton(
                        onClick = {
                            onCurrencySelected(code, symbol)
                        }
                    ) {
                        Text(
                            text = "$code ($symbol)",
                            color = AccentBlue
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    color = TextSecondary
                )
            }
        }
    )
}