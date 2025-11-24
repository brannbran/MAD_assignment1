package com.example.mad_assignment.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Using the theme's broken behavior to our advantage.
private val AppColorScheme = darkColorScheme(
    primary = FitNestCyan,
    secondary = FitNestDarkBlue,  // <-- Forcing the background color by putting it in the secondary slot.
    background = FitNestDarkBlue,    // <-- Set to dark blue for consistency.
    surface = FitNestDarkBlue,    // Surfaces should also be dark blue.
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = TextWhite,
    onSurface = TextWhite
)

@Composable
fun MAD_AssignmentTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = Typography,
        content = content
    )
}
