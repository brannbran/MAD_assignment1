package com.example.mad_assignment.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mad_assignment.R
import com.example.mad_assignment.WorkoutApplication
import com.example.mad_assignment.data.Workout
import com.example.mad_assignment.data.WorkoutViewModel
import com.example.mad_assignment.data.WorkoutViewModelFactory
import com.example.mad_assignment.ui.theme.TextWhite
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandingScreen(navController: NavController) {
    val context = LocalContext.current
    val currentUserId = com.example.mad_assignment.auth.AuthManager.getCurrentUserId(context)
    val workoutViewModel: WorkoutViewModel = viewModel(
        factory = WorkoutViewModelFactory(
            (context.applicationContext as WorkoutApplication).workoutRepository,
            currentUserId
        )
    )
    val workouts by workoutViewModel.allWorkouts.collectAsState()
    var showMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    Image(
                        painter = painterResource(id = R.drawable.fit_nest_logo_no_bg),
                        contentDescription = "Fit-nest Logo",
                        modifier = Modifier
                            .size(100.dp)
                            .padding(start = 4.dp)
                    )
                },
                title = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Fit-nest",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Main content
            if (workouts.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No workout entries yet. Tap '+' to add one!",
                        color = Color.White
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .padding(bottom = 80.dp), // Add padding to avoid overlap with bottom buttons
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(workouts, key = { it.id }) { workout ->
                        WorkoutItem(workout = workout, onClick = {
                            val name = URLEncoder.encode(workout.name, StandardCharsets.UTF_8.toString())
                            val category = URLEncoder.encode(workout.category, StandardCharsets.UTF_8.toString())
                            val duration = URLEncoder.encode(workout.duration ?: "", StandardCharsets.UTF_8.toString())
                            val date = URLEncoder.encode(workout.date ?: "", StandardCharsets.UTF_8.toString())
                            val time = URLEncoder.encode(workout.time ?: "", StandardCharsets.UTF_8.toString())
                            val enjoymentRating = URLEncoder.encode(workout.enjoymentRating, StandardCharsets.UTF_8.toString())
                            val comments = URLEncoder.encode(workout.comments ?: "", StandardCharsets.UTF_8.toString())

                            navController.navigate(
                                "workout_detail/${workout.id}/$name/$category/$duration/$date/$time/$enjoymentRating/$comments"
                            )
                        })
                    }
                }
            }

            // Bottom circular buttons
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Add workout button (left)
                FloatingActionButton(
                    onClick = { navController.navigate("add_workout") },
                    containerColor = com.example.mad_assignment.ui.theme.FitNestCyan,
                    contentColor = Color.White,
                    modifier = Modifier.size(64.dp)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add Workout",
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Menu button (right)
                FloatingActionButton(
                    onClick = { showMenu = !showMenu },
                    containerColor = com.example.mad_assignment.ui.theme.FitNestCyan,
                    contentColor = Color.White,
                    modifier = Modifier.size(64.dp)
                ) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "More Options",
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // Dropdown menu attached to the menu button
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 32.dp, bottom = 100.dp)
            ) {
                MaterialTheme(
                    shapes = MaterialTheme.shapes.copy(
                        extraSmall = RoundedCornerShape(12.dp)
                    )
                ) {
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier
                            .width(200.dp)
                            .padding(4.dp)
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "View Profile",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            },
                            onClick = {
                                showMenu = false
                                navController.navigate("view_profile")
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = "Profile",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "Logout",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.error
                                )
                            },
                            onClick = {
                                showMenu = false
                                com.example.mad_assignment.auth.AuthManager.logout(context)
                                navController.navigate("login") { popUpTo("landing") { inclusive = true } }
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.ExitToApp,
                                    contentDescription = "Logout",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            },
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WorkoutItem(workout: Workout, onClick: () -> Unit) {
    // Select icon based on workout category
    val iconRes = when (workout.category) {
        "Cardio" -> R.drawable.cardio
        "Strength" -> R.drawable.workout_icon
        "Flexibility & Mobility" -> R.drawable.stretching
        "Mind-Body recovery" -> R.drawable.mind_body
        else -> R.drawable.workout_icon // Default to strength icon
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Black.copy(alpha = 0.2f),
            contentColor = TextWhite
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = workout.category,
                modifier = Modifier.size(60.dp)
            )
            Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
                Text(text = workout.name, style = MaterialTheme.typography.titleLarge)
                Text(text = workout.date ?: "No date", style = MaterialTheme.typography.bodyMedium)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Rating", style = MaterialTheme.typography.bodySmall)
                Text(workout.enjoymentRating, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}