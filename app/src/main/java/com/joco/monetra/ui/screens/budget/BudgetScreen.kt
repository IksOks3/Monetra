package com.joco.monetra.ui.screens.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import com.joco.monetra.utils.formatCurrency
import com.joco.monetra.viewmodel.HomeViewModel

// Main budget screen used for managing monthly and category budgets.
@Composable
fun BudgetScreen(
    navController: NavController,
    viewModel: HomeViewModel
) {

    // Collects budget-related data from ViewModel.
    val monthlyBudget by viewModel.monthlyBudget.collectAsStateWithLifecycle()
    val totalSpent by viewModel.totalSpent.collectAsStateWithLifecycle()
    val remainingBudget by viewModel.remainingBudget.collectAsStateWithLifecycle()
    val budgetProgress by viewModel.budgetProgress.collectAsStateWithLifecycle()
    val categoryBudgets by viewModel.categoryBudgets.collectAsStateWithLifecycle()
    val budgetAlert by viewModel.budgetAlert.collectAsStateWithLifecycle()
    val selectedCurrency by viewModel.selectedCurrency.collectAsStateWithLifecycle()
    val currencySymbol = selectedCurrency.symbol

    // State used for budget input field.
    var budgetInput by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Midnight,

        // Bottom navigation bar.
        bottomBar = {
            MonetraBottomBar(navController = navController)
        }
    ) { paddingValues ->

        // Main scrollable budget content.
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
                text = "Smart Budget",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            // Shows intro card if budget has not been set yet.
            if (monthlyBudget == 0.0) {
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
                            text = "Set your first monthly budget",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Once you set a budget, Monetra will track your spending and warn you when you're close to the limit.",
                            color = TextSecondary
                        )
                    }
                }
            }

            // Displays budget warning alert if needed.
            budgetAlert?.let { alert ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = DangerRed.copy(alpha = 0.18f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = "Budget Alert",
                            color = DangerRed,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = alert,
                            color = TextPrimary
                        )
                    }
                }
            }

            // Card used for setting and displaying monthly budget.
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
                        text = "Monthly Budget",
                        color = TextSecondary
                    )

                    // Displays current monthly budget value.
                    Text(
                        text = if (monthlyBudget == 0.0) {
                            "Not set"
                        } else {
                            formatCurrency(monthlyBudget, currencySymbol)
                        },
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    // Input field for entering budget amount.
                    OutlinedTextField(
                        value = budgetInput,
                        onValueChange = {

                            // Allows only numbers and decimal point.
                            budgetInput = it.filter { char -> char.isDigit() || char == '.' }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text("Set monthly budget")
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp)
                    )

                    // Saves entered monthly budget.
                    Button(
                        onClick = {
                            val parsed = budgetInput.toDoubleOrNull()

                            if (parsed != null && parsed > 0.0) {
                                viewModel.saveBudget(parsed)
                                budgetInput = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                        contentPadding = PaddingValues(vertical = 14.dp)
                    ) {
                        Text(
                            text = "Save Budget",
                            color = TextPrimary
                        )
                    }
                }
            }

            // Card displaying current budget statistics.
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
                        text = "Budget Overview",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    // Displays total amount spent.
                    Text(
                        text = "Spent: ${formatCurrency(totalSpent, currencySymbol)}",
                        color = TextSecondary
                    )

                    // Displays remaining budget and progress bar.
                    if (monthlyBudget > 0) {

                        Text(
                            text = "Remaining: ${formatCurrency(remainingBudget, currencySymbol)}",
                            color = if (remainingBudget < 0) DangerRed else TextSecondary
                        )

                        LinearProgressIndicator(
                            progress = { budgetProgress },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Displays dynamic budget status message.
                    Text(
                        text = when {
                            monthlyBudget == 0.0 -> "Set a monthly budget to track your progress."
                            remainingBudget < 0 -> "You have exceeded your monthly budget."
                            budgetProgress >= 0.8f -> "Warning: You have used more than 80% of your budget."
                            else -> "You are managing your budget well."
                        },
                        color = TextPrimary
                    )
                }
            }

            // Card displaying category budget limits.
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardDark)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    Text(
                        text = "Category Budgets",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    // Displays all category budget rows.
                    categoryBudgets.forEach { budget ->
                        CategoryBudgetRow(
                            budget = budget,
                            currencySymbol = currencySymbol,
                            onSaveLimit = viewModel::saveCategoryBudget
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryBudgetRow(
    budget: CategoryBudgetUi,
    currencySymbol: String,
    onSaveLimit: (String, Double) -> Unit
) {

    // Controls visibility of edit dialog.
    var showEditDialog by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 16.dp)
    ) {

        // Displays category name.
        Text(
            text = budget.category,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )

        // Displays spent amount and category limit.
        Text(
            text = "${formatCurrency(budget.spent, currencySymbol)} / ${formatCurrency(budget.limit, currencySymbol)}",
            color = if (budget.isOverLimit) DangerRed else TextSecondary
        )

        // Progress bar showing category spending usage.
        LinearProgressIndicator(
            progress = { budget.progress },
            modifier = Modifier.fillMaxWidth()
        )

        // Displays remaining or exceeded amount.
        Text(
            text = if (budget.isOverLimit) {
                "Over limit by ${formatCurrency(-budget.remaining, currencySymbol)}"
            } else {
                "Remaining ${formatCurrency(budget.remaining, currencySymbol)}"
            },
            color = if (budget.isOverLimit) DangerRed else TextSecondary
        )

        // Opens category limit edit dialog.
        OutlinedButton(
            onClick = {
                showEditDialog = true
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            Text(
                text = "Edit limit",
                color = TextPrimary
            )
        }
    }

    // Shows dialog for editing category budget limit.
    if (showEditDialog) {
        EditCategoryBudgetDialog(
            category = budget.category,
            currentLimit = budget.limit,
            currencySymbol = currencySymbol,
            onDismiss = {
                showEditDialog = false
            },
            onSave = { newLimit ->
                onSaveLimit(budget.category, newLimit)
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun EditCategoryBudgetDialog(
    category: String,
    currentLimit: Double,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {

    // Stores editable category limit input.
    var limitInput by remember(currentLimit) {
        mutableStateOf(
            if (currentLimit > 0.0) currentLimit.toString() else ""
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,

        // Dialog title.
        title = {
            Text(
                text = "Edit $category Limit",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },

        // Dialog content.
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // Displays current category limit.
                Text(
                    text = "Current limit: ${formatCurrency(currentLimit, currencySymbol)}",
                    color = TextSecondary
                )

                // Input field for new limit value.
                OutlinedTextField(
                    value = limitInput,
                    onValueChange = {

                        // Allows only numbers and decimal point.
                        limitInput = it.filter { char -> char.isDigit() || char == '.' }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text("New limit")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
            }
        },

        // Save button.
        confirmButton = {
            TextButton(
                onClick = {
                    val parsed = limitInput.toDoubleOrNull()

                    if (parsed != null && parsed >= 0.0) {
                        onSave(parsed)
                    }
                }
            ) {
                Text(
                    text = "Save",
                    color = AccentBlue
                )
            }
        },

        // Cancel button.
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(
                    text = "Cancel",
                    color = TextSecondary
                )
            }
        }
    )
}