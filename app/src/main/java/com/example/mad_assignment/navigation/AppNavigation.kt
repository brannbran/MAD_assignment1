package com.example.mad_assignment.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mad_assignment.screens.LandingScreen
import com.example.mad_assignment.screens.LoginScreen
import com.example.mad_assignment.screens.RegisterScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "login") {
        composable("login") { LoginScreen(navController) }
        composable("register") { RegisterScreen(navController) }
        composable("landing") { LandingScreen(navController) } // Corrected: Pass NavController
    }
}