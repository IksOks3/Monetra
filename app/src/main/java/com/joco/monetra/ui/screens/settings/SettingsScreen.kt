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

// Main settings screen used for app preferences and data actions.
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: HomeViewModel
) {

    // Controls reset confirmation dialog visibility.
    var showResetDialog by remember { mutableStateOf(false) }

    // Controls currency picker dialog visibility.
    var showCurrencyDialog by remember { mutableStateOf(false) }

    // Collects selected currency from ViewModel.
    val selectedCurrency by viewModel.selectedCurrency.collectAsStateWithLifecycle()

    val context = LocalContext.current

    // Collects app data used for export feature.
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val recurringBills by viewModel.recurringBills.collectAsStateWithLifecycle()
    val categoryBudgets by viewModel.categoryBudgets.collectAsStateWithLifecycle()
    val monthlyBudget by viewModel.monthlyBudget.collectAsStateWithLifecycle()
    val monthlyIncome by viewModel.monthlyIncome.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Midnight,

        // Bottom navigation bar.
        bottomBar = {
            MonetraBottomBar(navController = navController)
        }
    ) { paddingValues ->

        // Main scrollable settings content.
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

            // Screen title.
            Text(
                text = "Settings",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            // Data settings section.
            SettingsSectionCard(
                title = "Data",
                items = listOf(

                    // Export transactions option.
                    SettingsItemUi(
                        title = "Export transactions",
                        subtitle = "Download your expense history as a CSV file.",
                        iconType = SettingsIconType.Export,
                        actionText = "Export",
                        isDanger = false,
                        onClick = {

                            // Exports financial report as CSV file.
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

                    // Reset all app data option.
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

            // Preferences settings section.
            SettingsSectionCard(
                title = "Preferences",
                items = listOf(

                    // Currency selection option.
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

                    // Theme information option.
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

            // About app section.
            SettingsSectionCard(
                title = "About",
                items = listOf(

                    // App information item.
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

    // Reset confirmation dialog.
    if (showResetDialog) {

        AlertDialog(
            onDismissRequest = {
                showResetDialog = false
            },
            containerColor = CardDark,

            // Dialog title.
            title = {
                Text(
                    text = "Reset all data?",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },

            // Dialog message.
            text = {
                Text(
                    text = "This will permanently remove all expenses, budgets, income and recurring bills.",
                    color = TextSecondary
                )
            },

            // Confirm reset button.
            confirmButton = {
                TextButton(
                    onClick = {

                        // Clears all saved app data.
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

            // Cancel dialog button.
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

    // Currency selection dialog.
    if (showCurrencyDialog) {

        CurrencyPickerDialog(
            onDismiss = {
                showCurrencyDialog = false
            },

            // Saves selected currency.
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

// UI model used for settings row data.
private data class SettingsItemUi(
    val title: String,
    val subtitle: String,
    val iconType: SettingsIconType,
    val actionText: String,
    val isDanger: Boolean,
    val onClick: () -> Unit
)

// Enum defining available settings icons.
private enum class SettingsIconType {
    Export,
    Delete,
    Currency,
    Theme,
    Info
}

// Reusable card section used in settings screen.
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

            // Section title.
            Text(
                text = title,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            // Displays all rows inside section.
            items.forEachIndexed { index, item ->

                SettingsRow(item = item)

                // Divider between rows.
                if (index != items.lastIndex) {
                    HorizontalDivider(color = Midnight)
                }
            }
        }
    }
}

// Single settings row item.
@Composable
private fun SettingsRow(
    item: SettingsItemUi
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Left section with icon and text.
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Displays icon based on settings type.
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

            // Title and subtitle section.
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

        // Action button.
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

// Dialog used for selecting app currency.
@Composable
private fun CurrencyPickerDialog(
    onDismiss: () -> Unit,
    onCurrencySelected: (String, String) -> Unit
) {

    // Available currency options.
    val currencies = listOf(
        "EUR" to "€",
        "USD" to "$",
        "GBP" to "£",
        "BAM" to "KM"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,

        // Dialog title.
        title = {
            Text(
                text = "Choose currency",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },

        // Currency selection buttons.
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

        // Cancel dialog button.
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