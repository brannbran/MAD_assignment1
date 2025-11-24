package com.example.mad_assignment.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mad_assignment.R
import com.example.mad_assignment.WorkoutApplication
import com.example.mad_assignment.data.Workout
import com.example.mad_assignment.data.WorkoutViewModel
import com.example.mad_assignment.data.WorkoutViewModelFactory
import com.example.mad_assignment.ui.theme.FitNestCyan
import com.example.mad_assignment.ui.theme.FitNestDarkBlue
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWorkoutScreen(navController: NavController) {
    val context = LocalContext.current
    val currentUserId = com.example.mad_assignment.auth.AuthManager.getCurrentUserId(context)
    val workoutViewModel: WorkoutViewModel = viewModel(
        factory = WorkoutViewModelFactory(
            (context.applicationContext as WorkoutApplication).workoutRepository,
            currentUserId
        )
    )
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Cardio") }
    var duration by remember { mutableStateOf<String?>(null) }
    var date by remember { mutableStateOf<String?>(null) }
    var time by remember { mutableStateOf<String?>(null) }
    val enjoymentRatings = listOf("Frustrating", "Exhausting", "Stress-relieving", "Calming", "Motivating", "Energizing")
    var enjoymentRating by remember { mutableStateOf("Energizing") }
    var comments by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var showCancelDialog by remember { mutableStateOf(false) }
    var showCategoryPicker by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var timePickerError by remember { mutableStateOf<String?>(null) }

    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis <= System.currentTimeMillis()
            }
        }
    )
    val timePickerState = rememberTimePickerState()

    val workoutCategories = listOf("Cardio", "Strength", "Flexibility & Mobility", "Mind-Body recovery")

    LaunchedEffect(name, category, enjoymentRating) {
        errorMessage = null
    }

    fun validateAndSubmit() {
        val error = when {
            name.isBlank() -> "Workout name cannot be empty"
            category.isBlank() -> "Please select a workout category"
            else -> null
        }

        if (error != null) {
            errorMessage = error
        } else {
            val newWorkout = Workout(
                userId = currentUserId,
                name = name,
                category = category,
                duration = duration,
                date = date,
                time = time,
                enjoymentRating = enjoymentRating,
                comments = comments
            )
            workoutViewModel.insert(newWorkout)
            navController.popBackStack()
        }
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Warning",
                        tint = Color(0xFFFFB74D),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Discard Changes?",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Are you sure you want to cancel? Any unsaved data will be lost.",
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "This action cannot be undone.",
                        color = Color(0xFFFFB74D),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCancelDialog = false
                        navController.popBackStack()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE53935)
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
                    onClick = { showCancelDialog = false },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = FitNestCyan
                    ),
                    border = BorderStroke(
                        width = 1.5.dp,
                        color = FitNestCyan
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        "Keep Editing",
                        color = FitNestCyan,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            containerColor = FitNestDarkBlue,
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 8.dp
        )
    }
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                Button(
                    onClick = {
                        showDatePicker = false
                        datePickerState.selectedDateMillis?.let {
                            date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(it)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FitNestCyan
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(40.dp)
                ) {
                    Text(
                        "OK",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker = false },
                    modifier = Modifier.height(40.dp)
                ) {
                    Text(
                        "Cancel",
                        color = FitNestCyan,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            colors = DatePickerDefaults.colors(
                containerColor = FitNestDarkBlue,
                titleContentColor = Color.White,
                headlineContentColor = Color.White,
                weekdayContentColor = FitNestCyan,
                subheadContentColor = Color.White,
                yearContentColor = Color.White,
                currentYearContentColor = FitNestCyan,
                selectedYearContentColor = Color.White,
                selectedYearContainerColor = FitNestCyan,
                dayContentColor = Color.White,
                selectedDayContentColor = FitNestDarkBlue,
                selectedDayContainerColor = FitNestCyan,
                todayContentColor = FitNestCyan,
                todayDateBorderColor = FitNestCyan,
                dayInSelectionRangeContentColor = Color.White,
                dayInSelectionRangeContainerColor = FitNestCyan.copy(alpha = 0.3f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = FitNestDarkBlue,
                    titleContentColor = Color.White,
                    headlineContentColor = Color.White,
                    weekdayContentColor = FitNestCyan,
                    subheadContentColor = Color.White,
                    yearContentColor = Color.White,
                    currentYearContentColor = FitNestCyan,
                    selectedYearContentColor = Color.White,
                    selectedYearContainerColor = FitNestCyan,
                    dayContentColor = Color.White,
                    selectedDayContentColor = FitNestDarkBlue,
                    selectedDayContainerColor = FitNestCyan,
                    todayContentColor = FitNestCyan,
                    todayDateBorderColor = FitNestCyan,
                    dayInSelectionRangeContentColor = Color.White,
                    dayInSelectionRangeContainerColor = FitNestCyan.copy(alpha = 0.3f)
                )
            )
        }
    }
    if (showTimePicker) {
        LaunchedEffect(Unit) {
            timePickerError = null
        }

        TimePickerDialog(
            onDismissRequest = {
                showTimePicker = false
                timePickerError = null
            },
            onConfirm = {
                val now = Calendar.getInstance()
                val todayStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(now.time)
                val isToday = date == todayStr

                val selectedHour = timePickerState.hour
                val selectedMinute = timePickerState.minute
                val currentHour = now.get(Calendar.HOUR_OF_DAY)
                val currentMinute = now.get(Calendar.MINUTE)

                if (isToday && (selectedHour > currentHour || (selectedHour == currentHour && selectedMinute > currentMinute))) {
                    timePickerError = "Cannot select a future time"
                } else {
                    val cal = Calendar.getInstance()
                    cal.set(Calendar.HOUR_OF_DAY, selectedHour)
                    cal.set(Calendar.MINUTE, selectedMinute)
                    time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(cal.time)
                    showTimePicker = false
                    timePickerError = null
                }
            },
            errorMessage = timePickerError
        ) {
            TimePicker(state = timePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Workout", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = Color.White) },
                navigationIcon = { IconButton(onClick = { showCancelDialog = true }) { Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                // Select icon based on workout category
                val iconRes = when (category) {
                    "Cardio" -> R.drawable.cardio
                    "Strength" -> R.drawable.workout_icon
                    "Flexibility & Mobility" -> R.drawable.stretching
                    "Mind-Body recovery" -> R.drawable.mind_body
                    else -> R.drawable.workout_icon
                }
                Image(painter = painterResource(id = iconRes), contentDescription = "Workout Icon", modifier = Modifier.size(120.dp))
                Spacer(modifier = Modifier.height(24.dp))
            }
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Add workout", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(16.dp))
                    Box {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            label = { Text("Workout Category") },
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            trailingIcon = {
                                Icon(
                                    Icons.Default.ArrowDropDown,
                                    contentDescription = "Select Category",
                                    tint = FitNestCyan
                                )
                            }
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { showCategoryPicker = true })

                        DropdownMenu(
                            expanded = showCategoryPicker,
                            onDismissRequest = { showCategoryPicker = false },
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .padding(4.dp),
                            shape = RoundedCornerShape(12.dp),
                            containerColor = FitNestDarkBlue
                        ) {
                                workoutCategories.forEach { cat ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                cat,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = Color.White,
                                                fontWeight = if (cat == category) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            category = cat
                                            showCategoryPicker = false
                                        },
                                        modifier = Modifier
                                            .padding(vertical = 4.dp)
                                            .padding(start = 8.dp),
                                        colors = MenuDefaults.itemColors(
                                            textColor = Color.White
                                        )
                                    )
                                }
                            }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = duration ?: "", 
                        onValueChange = { newValue ->
                            duration = newValue.filter { it.isDigit() }
                        }, 
                        label = { Text("Duration (Optional)") }, 
                        modifier = Modifier.fillMaxWidth(), 
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Box {
                        OutlinedTextField(
                            value = date ?: "",
                            onValueChange = {},
                            label = { Text("Date (Optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Date") }
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { showDatePicker = true })
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Box {
                        OutlinedTextField(
                            value = time ?: "",
                            onValueChange = {},
                            label = { Text("Time (Optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Time") }
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { showTimePicker = true })
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(value = comments ?: "", onValueChange = { comments = it }, label = { Text("Comments (Optional)") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(24.dp))

                    Text("Enjoyment Rating: $enjoymentRating", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Slider(
                        value = enjoymentRatings.indexOf(enjoymentRating).toFloat(),
                        onValueChange = { enjoymentRating = enjoymentRatings[it.toInt()] },
                        valueRange = 0f..enjoymentRatings.size.toFloat() - 1,
                        steps = enjoymentRatings.size - 2
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    if (errorMessage != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFE53935).copy(alpha = 0.15f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFE53935).copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Error",
                                    tint = Color(0xFFE53935),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = errorMessage!!,
                                    color = Color(0xFFFFCDD2),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Button(
                        onClick = { validateAndSubmit() },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Submit", style = MaterialTheme.typography.titleMedium) }
                }
            }
        }
    }
}

@Composable
private fun TimePickerDialog(
    title: String = "Select Time", 
    onDismissRequest: () -> Unit, 
    onConfirm: () -> Unit,
    errorMessage: String? = null,
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismissRequest) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
            color = FitNestDarkBlue
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White
                )
                content()

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE53935).copy(alpha = 0.2f)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.5.dp, Color(0xFFE53935))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Error",
                                tint = Color(0xFFE53935),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = errorMessage,
                                color = Color.White,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.height(40.dp).fillMaxWidth().padding(top = 8.dp)
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismissRequest) { Text("Cancel", color = FitNestCyan) }
                    TextButton(onClick = onConfirm) { Text("OK", color = FitNestCyan) }
                }
            }
        }
    }
}