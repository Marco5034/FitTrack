package com.example.fittrack.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

sealed interface Screen {
    @Serializable
    object Routines : Screen

    @Serializable
    object Exercises : Screen

    @Serializable
    object Planning : Screen

    @Serializable
    object ActiveWorkout : Screen

    @Serializable
    object History : Screen

    @Serializable
    object Analytics : Screen

    @Serializable
    object Coach : Screen
}

enum class BottomNavItem(
    val title: String,
    val icon: ImageVector,
    val route: Screen
) {
    ROUTINES("Rutinas", Icons.AutoMirrored.Filled.List, Screen.Routines),
    PLANNING("Plan", Icons.Default.CalendarMonth, Screen.Planning),
    ACTIVE_WORKOUT("Entreno", Icons.Default.PlayArrow, Screen.ActiveWorkout),
    ANALYTICS("Stats", Icons.Default.BarChart, Screen.Analytics),
    COACH("Coach IA", Icons.Default.AutoAwesome, Screen.Coach)
}
