package com.example.mad_assignment.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mad_assignment.WorkoutApplication
import com.example.mad_assignment.auth.AuthManager
import com.example.mad_assignment.data.User
import com.example.mad_assignment.data.UserViewModel
import com.example.mad_assignment.data.UserViewModelFactory
import com.example.mad_assignment.ui.theme.FitNestCyan
import com.example.mad_assignment.ui.theme.TextWhite
import java.util.Calendar
import kotlinx.coroutines.delay

private fun isPasswordValid(password: String): Boolean {
    val hasUppercase = password.any { it.isUpperCase() }
    val hasLowercase = password.any { it.isLowerCase() }
    val hasDigit = password.any { it.isDigit() }
    val hasSpecialChar = password.any { !it.isLetterOrDigit() }
    return hasUppercase && hasLowercase && hasDigit && hasSpecialChar
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navController: NavController) {
    val context = LocalContext.current
    val userViewModel: UserViewModel = viewModel(
        factory = UserViewModelFactory((context.applicationContext as WorkoutApplication).userRepository)
    )
    val coroutineScope = rememberCoroutineScope()

    var username by remember { mutableStateOf("") }
    var usernameError by remember { mutableStateOf<String?>(null) }
    var password by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPassword by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    val genderOptions = listOf("Male", "Female", "Non-Binary", "Prefer not to say")
    var selectedGender by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var mobileNumberError by remember { mutableStateOf<String?>(null) }
    var receiveUpdates by remember { mutableStateOf(false) }
    var yearOfBirth by remember { mutableStateOf("") }
    var overallErrorMessage by remember { mutableStateOf<String?>(null) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)

    // Initialize date picker with a reasonable default (30 years ago)
    val initialYear = currentYear - 30
    val calendar = Calendar.getInstance()
    calendar.set(initialYear, 0, 1)
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = calendar.timeInMillis,
        yearRange = (currentYear - 100)..currentYear
    )

    val passwordMismatch = remember(password, confirmPassword) {
        confirmPassword.isNotEmpty() && password != confirmPassword
    }
    
    // Check if any fields have been filled
    val hasFormInput = username.isNotEmpty() ||
                       password.isNotEmpty() ||
                       confirmPassword.isNotEmpty() ||
                       email.isNotEmpty() ||
                       mobileNumber.isNotEmpty() ||
                       yearOfBirth.isNotEmpty() ||
                       selectedGender.isNotEmpty() ||
                       receiveUpdates

    LaunchedEffect(username, password, confirmPassword, email, selectedGender, mobileNumber, yearOfBirth) {
        overallErrorMessage = null
    }

    fun validateAndRegister() {
        // Generate specific error messages for the first error found.
        val error = when {
            passwordMismatch -> "Passwords do not match"
            username.isBlank() -> "Username cannot be empty"
            password.isBlank() -> "Password cannot be empty"
            !isPasswordValid(password) -> "Password must contain uppercase, lowercase, a number, and a special character"
            confirmPassword.isBlank() -> "Please confirm your password"
            email.isBlank() -> "Email cannot be empty"
            !email.contains("@") -> "Invalid email format"
            mobileNumber.isBlank() -> "Mobile number cannot be empty"
            mobileNumber.length != 8 -> "Mobile number must be 8 digits"
            selectedGender.isBlank() -> "Please select a gender"
            yearOfBirth.isBlank() -> "Please select your year of birth"
            else -> null
        }

        if (error != null) {
            overallErrorMessage = error
        } else {
            overallErrorMessage = null

            // Save the user profile to the database
            coroutineScope.launch {
                val newUser = User(
                    id = 0, // Auto-generate ID for multiple users
                    name = username,
                    password = password, // Save password for authentication
                    email = email,
                    gender = selectedGender,
                    mobileNumber = mobileNumber,
                    yearOfBirth = yearOfBirth,
                    receiveUpdates = receiveUpdates
                )
                val userId = userViewModel.updateUser(newUser)

                // Save authentication state
                AuthManager.login(context, userId.toInt(), username)

                navController.navigate("landing") { popUpTo("login") { inclusive = true } }
            }
        }
    }

    val textFieldColors = TextFieldDefaults.colors(
        focusedTextColor = TextWhite,
        unfocusedTextColor = TextWhite,
        cursorColor = TextWhite,
        unfocusedContainerColor = Color.Black.copy(alpha = 0.2f),
        focusedContainerColor = Color.Black.copy(alpha = 0.2f),
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        unfocusedPlaceholderColor = TextWhite.copy(alpha = 0.7f),
        focusedPlaceholderColor = TextWhite.copy(alpha = 0.7f),
        disabledTextColor = TextWhite,
        disabledContainerColor = Color.Black.copy(alpha = 0.2f),
        disabledIndicatorColor = Color.Transparent,
        disabledPlaceholderColor = TextWhite.copy(alpha = 0.7f),
        disabledTrailingIconColor = TextWhite.copy(alpha = 0.7f),
        errorIndicatorColor = MaterialTheme.colorScheme.error
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Registration", style = MaterialTheme.typography.headlineMedium, color = TextWhite, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            item { 
                TextField(
                    value = username, 
                    onValueChange = { 
                        username = it 
                        usernameError = if (it.isBlank()) "Username cannot be empty" else null
                    }, 
                    placeholder = { Text("Enter user name") }, 
                    modifier = Modifier.fillMaxWidth(), 
                    colors = textFieldColors, 
                    shape = MaterialTheme.shapes.medium, 
                    singleLine = true, 
                    isError = usernameError != null, 
                    supportingText = { if (usernameError != null) Text(usernameError!!, color = MaterialTheme.colorScheme.error) }
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
            item { 
                TextField(
                    value = password, 
                    onValueChange = { 
                        password = it
                        passwordError = if (it.isBlank()) "Password cannot be empty" else if (!isPasswordValid(it)) "Password must contain uppercase, lowercase, a number, and a special character" else null
                    }, 
                    placeholder = { Text("Enter password") }, 
                    modifier = Modifier.fillMaxWidth(), 
                    colors = textFieldColors, 
                    shape = MaterialTheme.shapes.medium, 
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        val text = if (passwordVisible) "Hide" else "Show"
                        TextButton(onClick = { passwordVisible = !passwordVisible }) {
                            Text(text, color = FitNestCyan)
                        }
                    },
                    isError = passwordError != null,
                    supportingText = { if (passwordError != null) Text(passwordError!!, color = MaterialTheme.colorScheme.error) }
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
            item { 
                TextField(
                    value = confirmPassword, 
                    onValueChange = { confirmPassword = it }, 
                    placeholder = { Text("Confirm password") }, 
                    modifier = Modifier.fillMaxWidth(), 
                    colors = textFieldColors, 
                    shape = MaterialTheme.shapes.medium, 
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        val text = if (passwordVisible) "Hide" else "Show"
                        TextButton(onClick = { passwordVisible = !passwordVisible }) {
                            Text(text, color = FitNestCyan)
                        }
                    },
                    isError = passwordMismatch,
                    supportingText = if (passwordMismatch) { { Text("Passwords do not match", color = MaterialTheme.colorScheme.error) } } else { null }
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
            item { 
                TextField(
                    value = email, 
                    onValueChange = { 
                        email = it
                        emailError = if (it.isBlank()) "Email cannot be empty" else if (!it.contains("@")) "Invalid email format" else null
                    }, 
                    placeholder = { Text("Enter email") }, 
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), 
                    modifier = Modifier.fillMaxWidth(), 
                    colors = textFieldColors, 
                    shape = MaterialTheme.shapes.medium, 
                    singleLine = true,
                    isError = emailError != null,
                    supportingText = { if (emailError != null) Text(emailError!!, color = MaterialTheme.colorScheme.error) }
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
            item { 
                TextField(
                    value = mobileNumber, 
                    onValueChange = { 
                        mobileNumber = it
                        mobileNumberError = if (it.isBlank()) "Mobile number cannot be empty" else if (it.length != 8) "Mobile number must be 8 digits" else null
                    }, 
                    placeholder = { Text("Enter mobile number") }, 
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), 
                    modifier = Modifier.fillMaxWidth(), 
                    colors = textFieldColors, 
                    shape = MaterialTheme.shapes.medium, 
                    singleLine = true,
                    isError = mobileNumberError != null,
                    supportingText = { if (mobileNumberError != null) Text(mobileNumberError!!, color = MaterialTheme.colorScheme.error) }
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
            item {
                TextField(
                    value = yearOfBirth,
                    onValueChange = {},
                    placeholder = { Text("Select Year of birth") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true },
                    enabled = false,
                    trailingIcon = {
                        Icon(
                            Icons.Default.DateRange,
                            contentDescription = "Select Year",
                            tint = FitNestCyan
                        )
                    },
                    colors = textFieldColors,
                    shape = MaterialTheme.shapes.medium,
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
            item {
                Column(Modifier.fillMaxWidth()) {
                    Text("Gender", style = MaterialTheme.typography.titleMedium, color = TextWhite)
                    genderOptions.forEach {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selectedGender == it, onClick = { selectedGender = it }, colors = RadioButtonDefaults.colors(selectedColor = FitNestCyan, unselectedColor = TextWhite))
                            Text(it, color = TextWhite)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = receiveUpdates, onCheckedChange = { receiveUpdates = it }, colors = CheckboxDefaults.colors(checkedColor = FitNestCyan, checkmarkColor = Color.Black))
                    Text("To receive updates via email", color = TextWhite)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        if (overallErrorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = overallErrorMessage!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.CenterHorizontally))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Button(
                onClick = { validateAndRegister() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FitNestCyan, contentColor = Color.White),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Text("Submit Registration", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    if (hasFormInput) {
                        showExitDialog = true
                    } else {
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Cancel Registration", color = FitNestCyan)
            }
        }
    }

    // Professional Date Picker Dialog
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val selectedCalendar = Calendar.getInstance()
                            selectedCalendar.timeInMillis = millis
                            yearOfBirth = selectedCalendar.get(Calendar.YEAR).toString()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK", color = FitNestCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = TextWhite.copy(alpha = 0.7f))
                }
            },
            colors = DatePickerDefaults.colors(
                containerColor = com.example.mad_assignment.ui.theme.FitNestDarkBlue,
                titleContentColor = TextWhite,
                headlineContentColor = TextWhite,
                weekdayContentColor = TextWhite.copy(alpha = 0.7f),
                subheadContentColor = TextWhite,
                yearContentColor = TextWhite,
                currentYearContentColor = FitNestCyan,
                selectedYearContentColor = Color.Black,
                selectedYearContainerColor = FitNestCyan,
                dayContentColor = TextWhite,
                selectedDayContentColor = Color.Black,
                selectedDayContainerColor = FitNestCyan,
                todayContentColor = FitNestCyan,
                todayDateBorderColor = FitNestCyan,
                dayInSelectionRangeContentColor = TextWhite,
                navigationContentColor = TextWhite,
                dateTextFieldColors = TextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    cursorColor = FitNestCyan,
                    focusedContainerColor = Color.Black.copy(alpha = 0.2f),
                    unfocusedContainerColor = Color.Black.copy(alpha = 0.2f),
                    focusedIndicatorColor = FitNestCyan,
                    unfocusedIndicatorColor = TextWhite.copy(alpha = 0.5f),
                    focusedLabelColor = FitNestCyan,
                    unfocusedLabelColor = TextWhite.copy(alpha = 0.7f)
                )
            )
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = true,
                title = {
                    Text(
                        "Select Year of Birth",
                        modifier = Modifier.padding(16.dp),
                        color = TextWhite,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                headline = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val selectedCalendar = Calendar.getInstance()
                        selectedCalendar.timeInMillis = millis
                        val year = selectedCalendar.get(Calendar.YEAR)
                        Text(
                            text = year.toString(),
                            modifier = Modifier.padding(start = 24.dp, end = 12.dp, bottom = 12.dp),
                            color = TextWhite,
                            style = MaterialTheme.typography.headlineLarge
                        )
                    }
                },
                colors = DatePickerDefaults.colors(
                    containerColor = com.example.mad_assignment.ui.theme.FitNestDarkBlue,
                    titleContentColor = TextWhite,
                    headlineContentColor = TextWhite,
                    weekdayContentColor = TextWhite.copy(alpha = 0.7f),
                    subheadContentColor = TextWhite,
                    yearContentColor = TextWhite,
                    currentYearContentColor = FitNestCyan,
                    selectedYearContentColor = Color.Black,
                    selectedYearContainerColor = FitNestCyan,
                    dayContentColor = TextWhite,
                    selectedDayContentColor = Color.Black,
                    selectedDayContainerColor = FitNestCyan,
                    todayContentColor = FitNestCyan,
                    todayDateBorderColor = FitNestCyan,
                    dividerColor = TextWhite.copy(alpha = 0.2f),
                    navigationContentColor = TextWhite,
                    dateTextFieldColors = TextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        cursorColor = FitNestCyan,
                        focusedContainerColor = Color.Black.copy(alpha = 0.2f),
                        unfocusedContainerColor = Color.Black.copy(alpha = 0.2f),
                        focusedIndicatorColor = FitNestCyan,
                        unfocusedIndicatorColor = TextWhite.copy(alpha = 0.5f),
                        focusedLabelColor = FitNestCyan,
                        unfocusedLabelColor = TextWhite.copy(alpha = 0.7f)
                    )
                )
            )
        }
    }

    // Exit Confirmation Dialog
    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = {
                Text(
                    "Cancel Registration?",
                    color = TextWhite,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
            },
            text = {
                Text(
                    "You have unsaved information. Are you sure you want to cancel registration?",
                    color = TextWhite.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitDialog = false
                        navController.popBackStack()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        "Cancel Registration",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showExitDialog = false },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = FitNestCyan
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        FitNestCyan
                    ),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        "Keep Editing",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                    )
                }
            },
            containerColor = com.example.mad_assignment.ui.theme.FitNestDarkBlue,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
            tonalElevation = 8.dp
        )
    }
}