package com.joco.monetra.ui.screens.addexpense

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.joco.monetra.ui.screens.home.TransactionUi
import com.joco.monetra.ui.theme.AccentBlue
import com.joco.monetra.ui.theme.CardDark
import com.joco.monetra.ui.theme.Midnight
import com.joco.monetra.ui.theme.TextPrimary
import com.joco.monetra.ui.theme.TextSecondary
import com.joco.monetra.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    navController: NavController,
    viewModel: HomeViewModel
) {
    val title = remember { mutableStateOf("") }
    val amount = remember { mutableStateOf("") }
    val category = remember { mutableStateOf("") }
    val date = remember { mutableStateOf("") }
    val notes = remember { mutableStateOf("") }

    Scaffold(
        containerColor = Midnight,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Add Expense",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Midnight
                )
            )
        }
    ) { paddingValues ->
        AddExpenseContent(
            paddingValues = paddingValues,
            title = title.value,
            onTitleChange = { title.value = it },
            amount = amount.value,
            onAmountChange = { amount.value = it },
            category = category.value,
            onCategoryChange = { category.value = it },
            date = date.value,
            onDateChange = { date.value = it },
            notes = notes.value,
            onNotesChange = { notes.value = it },
            onSaveClick = {
                if (title.value.isNotBlank() && amount.value.isNotBlank()) {
                    viewModel.addTransaction(
                        TransactionUi(
                            title = title.value,
                            category = category.value.ifBlank { "Other" },
                            amount = "-€${amount.value}",
                            date = if (date.value.isBlank()) "Today" else date.value,
                            isExpense = true
                        )
                    )
                }

                navController.popBackStack()
            }
        )
    }
}

@Composable
private fun AddExpenseContent(
    paddingValues: PaddingValues,
    title: String,
    onTitleChange: (String) -> Unit,
    amount: String,
    onAmountChange: (String) -> Unit,
    category: String,
    onCategoryChange: (String) -> Unit,
    date: String,
    onDateChange: (String) -> Unit,
    notes: String,
    onNotesChange: (String) -> Unit,
    onSaveClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Midnight)
            .padding(paddingValues)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Expense Details",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Fill in the fields below to track a new expense.",
                    color = TextSecondary
                )

                MonetraTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    label = "Title"
                )

                MonetraTextField(
                    value = amount,
                    onValueChange = onAmountChange,
                    label = "Amount"
                )

                MonetraTextField(
                    value = category,
                    onValueChange = onCategoryChange,
                    label = "Category"
                )

                MonetraTextField(
                    value = date,
                    onValueChange = onDateChange,
                    label = "Date"
                )

                MonetraTextField(
                    value = notes,
                    onValueChange = onNotesChange,
                    label = "Notes"
                )
            }
        }

        Button(
            onClick = onSaveClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentBlue
            ),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            Text(
                text = "Save Expense",
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun MonetraTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = {
            Text(text = label)
        },
        shape = RoundedCornerShape(16.dp),
        singleLine = label != "Notes"
    )
}