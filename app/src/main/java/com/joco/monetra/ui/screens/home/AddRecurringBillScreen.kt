package com.joco.monetra.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.joco.monetra.ui.theme.*
import com.joco.monetra.viewmodel.HomeViewModel

// Screen used for adding a new recurring bill.
@Composable
fun AddRecurringBillScreen(
    navController: NavController,
    viewModel: HomeViewModel
) {

    // State variables used for recurring bill form inputs.
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var dueDay by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Bills") }

    // Available categories for recurring bills.
    val categories =
        listOf(
            "Bills",
            "Subscriptions",
            "Utilities",
            "Other"
        )

    Scaffold(
        containerColor = Midnight
    ) { padding ->

        // Main screen layout.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Midnight)
                .padding(padding)
                .navigationBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // Screen title.
            Text(
                text = "Add Recurring Bill",
                color = TextPrimary,
                style = MaterialTheme.typography.headlineSmall
            )

            // Input field for bill name.
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Bill name") },
                modifier = Modifier.fillMaxWidth()
            )

            // Input field for bill amount.
            OutlinedTextField(
                value = amount,
                onValueChange = {

                    // Allows only digits and decimal point.
                    amount = it.filter { c ->
                        c.isDigit() || c == '.'
                    }
                },
                label = { Text("Amount") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Input field for monthly due day.
            OutlinedTextField(
                value = dueDay,
                onValueChange = {

                    // Allows only number input.
                    dueDay = it.filter { c ->
                        c.isDigit()
                    }
                },
                label = { Text("Due day (1-31)") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Category chips used for selecting bill category.
            categories.forEach {
                FilterChip(
                    selected = category == it,
                    onClick = {
                        category = it
                    },
                    label = {
                        Text(it)
                    }
                )
            }

            // Saves the recurring bill if input values are valid.
            Button(
                onClick = {

                    val parsedAmount =
                        amount.toDoubleOrNull()

                    val parsedDay =
                        dueDay.toIntOrNull()

                    if (
                        name.isNotBlank() &&
                        parsedAmount != null &&
                        parsedDay != null
                    ) {

                        viewModel.addRecurringBill(
                            name = name,
                            amount = parsedAmount,
                            dueDay = parsedDay,
                            category = category
                        )

                        // Returns to previous screen after saving.
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentBlue
                ),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text("Save Bill")
            }
        }
    }
}