package com.example.mad_assignment

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mad_assignment.screens.AddWorkoutScreen
import com.example.mad_assignment.screens.EditProfileScreen
import com.example.mad_assignment.screens.LandingScreen
import com.example.mad_assignment.screens.LoginScreen
import com.example.mad_assignment.screens.RegisterScreen
import com.example.mad_assignment.screens.ViewProfileScreen
import com.example.mad_assignment.screens.WorkoutItemDetailScreen
import com.example.mad_assignment.ui.theme.MAD_AssignmentTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MAD_AssignmentTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = "login",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("login") { LoginScreen(navController = navController) }
                        composable("register") { RegisterScreen(navController = navController) }
                        composable("landing") { LandingScreen(navController = navController) }
                        composable("view_profile") { ViewProfileScreen(navController = navController) }
                        composable("add_workout") { AddWorkoutScreen(navController = navController) }
                        composable("edit_profile") { EditProfileScreen(navController = navController) }
                        composable(
                            "workout_detail/{workoutId}/{name}/{category}/{duration}/{date}/{time}/{enjoymentRating}/{comments}",
                            arguments = listOf(
                                navArgument("workoutId") { type = NavType.IntType },
                                navArgument("name") { type = NavType.StringType },
                                navArgument("category") { type = NavType.StringType },
                                navArgument("duration") { type = NavType.StringType; nullable = true },
                                navArgument("date") { type = NavType.StringType; nullable = true },
                                navArgument("time") { type = NavType.StringType; nullable = true },
                                navArgument("enjoymentRating") { type = NavType.StringType },
                                navArgument("comments") { type = NavType.StringType; nullable = true },
                            )
                        ) { backStackEntry ->
                            WorkoutItemDetailScreen(
                                navController = navController,
                                workoutId = backStackEntry.arguments?.getInt("workoutId") ?: 0,
                                name = backStackEntry.arguments?.getString("name") ?: "",
                                category = backStackEntry.arguments?.getString("category") ?: "",
                                duration = backStackEntry.arguments?.getString("duration"),
                                date = backStackEntry.arguments?.getString("date"),
                                time = backStackEntry.arguments?.getString("time"),
                                enjoymentRating = backStackEntry.arguments?.getString("enjoymentRating") ?: "",
                                comments = backStackEntry.arguments?.getString("comments")
                            )
                        }
                    }
                }
            }
        }
    }
}