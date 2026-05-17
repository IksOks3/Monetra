package com.joco.monetra.ui.screens.addexpense

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.joco.monetra.ui.theme.AccentBlue
import com.joco.monetra.ui.theme.CardDark
import com.joco.monetra.ui.theme.Midnight
import com.joco.monetra.ui.theme.TextPrimary
import com.joco.monetra.ui.theme.TextSecondary
import com.joco.monetra.viewmodel.HomeViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// List of available expense categories shown in dropdown menu.
private val expenseCategories = listOf(
    "Food",
    "Transport",
    "Bills",
    "Shopping",
    "Health",
    "Entertainment",
    "Education",
    "Other"
)

// Returns today's date formatted as yyyy-MM-dd.
private fun getTodayDateString(): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    navController: NavController,
    viewModel: HomeViewModel
) {

    // State variables used for expense form inputs.
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    // Validation checks for form fields.
    val titleError = title.isBlank()
    val amountValue = amount.toDoubleOrNull()
    val amountError = amount.isBlank() || amountValue == null || amountValue <= 0.0
    val categoryError = category.isBlank()

    // Checks if the entire form is valid.
    val isFormValid = !titleError && !amountError && !categoryError

    Scaffold(
        containerColor = Midnight,

        // Top app bar with screen title and back button.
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

        // Main content of the add expense screen.
        AddExpenseContent(
            paddingValues = paddingValues,
            title = title,
            onTitleChange = { title = it },
            amount = amount,

            // Allows only digits and decimal point for amount input.
            onAmountChange = { input ->
                amount = input.filter { it.isDigit() || it == '.' }
            },

            category = category,
            onCategoryChange = { category = it },
            date = date,
            onDateChange = { date = it },
            notes = notes,
            onNotesChange = { notes = it },
            titleError = titleError,
            amountError = amountError,
            categoryError = categoryError,
            isFormValid = isFormValid,

            // Saves expense if all fields are valid.
            onSaveClick = {
                val parsedAmount = amount.toDoubleOrNull()

                if (
                    title.isNotBlank() &&
                    parsedAmount != null &&
                    parsedAmount > 0.0 &&
                    category.isNotBlank()
                ) {
                    viewModel.addExpense(
                        title = title,
                        category = category,
                        amount = parsedAmount,
                        date = if (date.isBlank()) getTodayDateString() else date,
                        notes = notes
                    )

                    // Returns to previous screen after saving.
                    navController.popBackStack()
                }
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
    titleError: Boolean,
    amountError: Boolean,
    categoryError: Boolean,
    isFormValid: Boolean,
    onSaveClick: () -> Unit
) {

    // Main vertical layout for expense form.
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

        // Card container for expense input fields.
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

                // Section title.
                Text(
                    text = "Expense Details",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                // Section description text.
                Text(
                    text = "Fill in the fields below to track a new expense.",
                    color = TextSecondary
                )

                // Expense title input field.
                MonetraTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    label = "Title",
                    isError = titleError,
                    errorMessage = "Title is required"
                )

                // Expense amount input field.
                MonetraTextField(
                    value = amount,
                    onValueChange = onAmountChange,
                    label = "Amount",
                    isError = amountError,
                    errorMessage = "Enter a valid amount",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                // Category selection dropdown field.
                CategoryDropdownField(
                    selectedCategory = category,
                    onCategorySelected = onCategoryChange,
                    isError = categoryError,
                    errorMessage = "Category is required"
                )

                // Optional date input field.
                MonetraTextField(
                    value = date,
                    onValueChange = onDateChange,
                    label = "Date",
                    isError = false,
                    errorMessage = null
                )

                // Optional notes input field.
                MonetraTextField(
                    value = notes,
                    onValueChange = onNotesChange,
                    label = "Notes",
                    isError = false,
                    errorMessage = null
                )
            }
        }

        // Button used for saving the expense.
        Button(
            onClick = onSaveClick,
            enabled = isFormValid,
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
    label: String,
    isError: Boolean,
    errorMessage: String?,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {

    // Reusable text field component with validation support.
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(text = label)
            },
            shape = RoundedCornerShape(16.dp),

            // Notes field allows multiple lines.
            singleLine = label != "Notes",

            isError = isError,
            keyboardOptions = keyboardOptions
        )

        // Displays validation error message.
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                color = androidx.compose.material3.MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun CategoryDropdownField(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    isError: Boolean,
    errorMessage: String?
) {

    // Controls dropdown expanded state.
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {

        Box(modifier = Modifier.fillMaxWidth()) {

            // Read-only text field used for category selection.
            OutlinedTextField(
                value = selectedCategory,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(text = "Category")
                },
                shape = RoundedCornerShape(16.dp),
                readOnly = true,
                isError = isError,
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = null
                    )
                }
            )

            // Transparent clickable layer used to open dropdown menu.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { expanded = true }
            )
        }

        // Dropdown menu with expense categories.
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            expenseCategories.forEach { category ->
                DropdownMenuItem(
                    text = { Text(text = category) },

                    // Selects category and closes menu.
                    onClick = {
                        onCategorySelected(category)
                        expanded = false
                    }
                )
            }
        }

        // Displays validation error message.
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                color = androidx.compose.material3.MaterialTheme.colorScheme.error
            )
        }
    }
}