package com.joco.monetra.ui.screens.edittransaction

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.joco.monetra.ui.theme.AccentBlue
import com.joco.monetra.ui.theme.CardDark
import com.joco.monetra.ui.theme.Midnight
import com.joco.monetra.ui.theme.TextPrimary
import com.joco.monetra.ui.theme.TextSecondary
import com.joco.monetra.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTransactionScreen(
    navController: NavController,
    viewModel: HomeViewModel,
    transactionId: Int
) {

    // Collects all transactions from ViewModel.
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()

    // Finds the transaction that matches the selected ID.
    val transaction = transactions.firstOrNull { it.id == transactionId }

    // State variables used for editable form fields.
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    // Loads existing transaction data into the form.
    LaunchedEffect(transaction) {
        transaction?.let {
            title = it.title
            amount = it.amount.toString()
            category = it.category
            date = it.date
            notes = it.notes
        }
    }

    // Converts entered amount to Double value.
    val parsedAmount = amount.toDoubleOrNull()

    // Validates form fields before enabling save button.
    val isFormValid =
        title.isNotBlank() &&
                category.isNotBlank() &&
                parsedAmount != null &&
                parsedAmount > 0.0

    Scaffold(
        containerColor = Midnight,

        // Top app bar with title and back button.
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Edit Transaction",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {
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

        // Shows message if transaction does not exist.
        if (transaction == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Midnight)
                    .padding(paddingValues)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Transaction not found",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Go back and try again.",
                    color = TextSecondary
                )
            }
        } else {

            // Main editable transaction content.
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

                // Card containing editable transaction fields.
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
                            text = "Update Details",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        // Transaction title input field.
                        OutlinedTextField(
                            value = title,
                            onValueChange = {
                                title = it
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                Text("Title")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp)
                        )

                        // Transaction amount input field.
                        OutlinedTextField(
                            value = amount,
                            onValueChange = { input ->

                                // Allows only digits and decimal point.
                                amount = input.filter { it.isDigit() || it == '.' }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                Text("Amount")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal
                            )
                        )

                        // Transaction category input field.
                        OutlinedTextField(
                            value = category,
                            onValueChange = {
                                category = it
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                Text("Category")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp)
                        )

                        // Transaction date input field.
                        OutlinedTextField(
                            value = date,
                            onValueChange = {
                                date = it
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                Text("Date")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp)
                        )

                        // Optional notes input field.
                        OutlinedTextField(
                            value = notes,
                            onValueChange = {
                                notes = it
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                Text("Notes")
                            },
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }

                // Button used for saving edited transaction.
                Button(
                    onClick = {
                        if (parsedAmount != null) {

                            // Updates transaction with new values.
                            viewModel.updateTransaction(
                                id = transactionId,
                                title = title,
                                category = category,
                                amount = parsedAmount,
                                date = if (date.isBlank()) "Today" else date,
                                notes = notes
                            )

                            // Returns to previous screen after saving.
                            navController.popBackStack()
                        }
                    },
                    enabled = isFormValid,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentBlue
                    ),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    Text(
                        text = "Save Changes",
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}