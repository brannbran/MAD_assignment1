package com.example.mad_assignment.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mad_assignment.R
import com.example.mad_assignment.WorkoutApplication
import com.example.mad_assignment.data.UserViewModel
import com.example.mad_assignment.data.UserViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun isPasswordValid(password: String): Boolean {
    val hasUppercase = password.any { it.isUpperCase() }
    val hasLowercase = password.any { it.isLowerCase() }
    val hasDigit = password.any { it.isDigit() }
    val hasSpecialChar = password.any { !it.isLetterOrDigit() }
    return hasUppercase && hasLowercase && hasDigit && hasSpecialChar
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(navController: NavController) {
    val context = LocalContext.current
    val currentUserId = com.example.mad_assignment.auth.AuthManager.getCurrentUserId(context)
    val userViewModel: UserViewModel = viewModel(
        factory = UserViewModelFactory(
            (context.applicationContext as WorkoutApplication).userRepository,
            currentUserId
        )
    )
    val coroutineScope = rememberCoroutineScope()

    var user by remember { mutableStateOf<com.example.mad_assignment.data.User?>(null) }

    LaunchedEffect(currentUserId) {
        if (currentUserId > 0) {
            withContext(Dispatchers.IO) {
                user = (context.applicationContext as WorkoutApplication).userRepository.getUserById(currentUserId)
            }
        }
    }

    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var receiveUpdates by remember { mutableStateOf(false) }

    var mobileNumberError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    var originalMobileNumber by remember { mutableStateOf("") }
    var originalReceiveUpdates by remember { mutableStateOf(false) }

    LaunchedEffect(user) {
        user?.let {
            mobileNumber = it.mobileNumber
            receiveUpdates = it.receiveUpdates
            originalMobileNumber = it.mobileNumber
            originalReceiveUpdates = it.receiveUpdates
        }
    }

    LaunchedEffect(mobileNumber) {
        mobileNumberError = when {
            mobileNumber.isEmpty() -> null
            mobileNumber.length != 8 -> "Mobile number must be exactly 8 digits"
            else -> null
        }
    }

    LaunchedEffect(password, confirmPassword) {
        passwordError = when {
            password.isEmpty() && confirmPassword.isEmpty() -> null
            password.isNotEmpty() && !isPasswordValid(password) -> "Password must contain uppercase, lowercase, a number, and a special character"
            password != confirmPassword -> "Passwords do not match"
            else -> null
        }
    }

    val isFormValid = mobileNumberError == null &&
            mobileNumber.length == 8 &&
            (password.isEmpty() || (password == confirmPassword && isPasswordValid(password)))

    val hasChanges = password.isNotEmpty() ||
            confirmPassword.isNotEmpty() ||
            mobileNumber != originalMobileNumber ||
            receiveUpdates != originalReceiveUpdates

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Edit Profile",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (hasChanges) {
                            showExitDialog = true
                        } else {
                            navController.popBackStack()
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (isFormValid) {
                                user?.let {
                                    val updatedUser = it.copy(
                                        password = if (password.isNotEmpty()) password else it.password,
                                        mobileNumber = mobileNumber,
                                        receiveUpdates = receiveUpdates
                                    )
                                    coroutineScope.launch {
                                        userViewModel.updateUser(updatedUser)
                                        showSuccessDialog = true
                                    }
                                }
                            }
                        },
                        enabled = isFormValid
                    ) {
                        Icon(
                            Icons.Default.Done,
                            contentDescription = "Save",
                            tint = if (isFormValid) Color.White else Color.White.copy(alpha = 0.5f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { paddingValues ->
        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = { },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Success",
                            tint = com.example.mad_assignment.ui.theme.FitNestCyan,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Profile Updated",
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                text = {
                    Text(
                        "Your profile has been successfully updated!",
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodyLarge
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showSuccessDialog = false
                            navController.popBackStack()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = com.example.mad_assignment.ui.theme.FitNestCyan
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            "OK",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                containerColor = com.example.mad_assignment.ui.theme.FitNestDarkBlue,
                shape = RoundedCornerShape(16.dp),
                tonalElevation = 8.dp
            )
        }

        if (showExitDialog) {
            AlertDialog(
                onDismissRequest = { showExitDialog = false },
                title = {
                    Text(
                        "Discard Changes?",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        "You have unsaved changes. Are you sure you want to leave without saving?",
                        color = Color.White.copy(alpha = 0.9f),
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
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            "Discard",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { showExitDialog = false },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = com.example.mad_assignment.ui.theme.FitNestCyan
                        ),
                        border = BorderStroke(
                            1.dp,
                            com.example.mad_assignment.ui.theme.FitNestCyan
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            "Keep Editing",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                containerColor = com.example.mad_assignment.ui.theme.FitNestDarkBlue,
                shape = RoundedCornerShape(16.dp),
                tonalElevation = 8.dp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            Image(
                painter = painterResource(id = R.drawable.user_img),
                contentDescription = "User Avatar",
                modifier = Modifier
                    .size(150.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("New Password") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                isError = password.isNotEmpty() && !isPasswordValid(password),
                supportingText = if (password.isNotEmpty() && !isPasswordValid(password)) {
                    { Text("Password must contain uppercase, lowercase, a number, and a special character", color = MaterialTheme.colorScheme.error) }
                } else null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = com.example.mad_assignment.ui.theme.FitNestCyan,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = com.example.mad_assignment.ui.theme.FitNestCyan,
                    errorBorderColor = MaterialTheme.colorScheme.error
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Confirm New Password") },
                placeholder = { Text("Required if changing password") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                isError = passwordError != null,
                supportingText = if (passwordError != null) {
                    { Text(passwordError!!, color = MaterialTheme.colorScheme.error) }
                } else null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = com.example.mad_assignment.ui.theme.FitNestCyan,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = com.example.mad_assignment.ui.theme.FitNestCyan,
                    errorBorderColor = MaterialTheme.colorScheme.error
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = mobileNumber,
                onValueChange = {
                    if (it.all { char -> char.isDigit() } && it.length <= 8) {
                        mobileNumber = it
                    }
                },
                label = { Text("Mobile Number") },
                placeholder = { Text("8 digits required") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = mobileNumberError != null && mobileNumber.isNotEmpty(),
                supportingText = {
                    if (mobileNumberError != null && mobileNumber.isNotEmpty()) {
                        Text(mobileNumberError!!, color = MaterialTheme.colorScheme.error)
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (mobileNumber.length == 8) com.example.mad_assignment.ui.theme.FitNestCyan else Color.Gray,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = com.example.mad_assignment.ui.theme.FitNestCyan,
                    errorBorderColor = MaterialTheme.colorScheme.error
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(checked = receiveUpdates, onCheckedChange = { receiveUpdates = it })
                Text("Receive updates via email", color = Color.White)
            }
        }
    }
}
