package com.example.grademanager.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {

    data object Dashboard : BottomNavItem(
        route = "dashboard",
        title = "Dashboard",
        icon = Icons.Default.Home
    )

    data object Students : BottomNavItem(
        route = "students",
        title = "Students",
        icon = Icons.Default.People
    )

    data object Grades : BottomNavItem(
        route = "grades",
        title = "Grades",
        icon = Icons.Default.Assessment
    )

    data object More : BottomNavItem(
        route = "more",
        title = "More",
        icon = Icons.Default.Menu
    )
}