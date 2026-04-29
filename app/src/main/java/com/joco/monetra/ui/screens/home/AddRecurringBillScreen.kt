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

@Composable
fun AddRecurringBillScreen(
    navController: NavController,
    viewModel: HomeViewModel
) {

    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var dueDay by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Bills") }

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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Midnight)
                .padding(padding)
                .navigationBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            Text(
                text = "Add Recurring Bill",
                color = TextPrimary,
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Bill name") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = amount,
                onValueChange = {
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

            OutlinedTextField(
                value = dueDay,
                onValueChange = {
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