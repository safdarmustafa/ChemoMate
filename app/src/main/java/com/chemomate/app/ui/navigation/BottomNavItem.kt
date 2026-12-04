package com.chemomate.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Home : BottomNavItem("tab_home", "Home", Icons.Filled.Home, Icons.Outlined.Home)
    data object Reports : BottomNavItem("tab_reports", "Reports", Icons.Filled.Description, Icons.Outlined.Description)
    data object AiChat : BottomNavItem("tab_chat", "AI Chat", Icons.Filled.SmartToy, Icons.Outlined.SmartToy)
    data object Care : BottomNavItem("tab_care", "Care", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder)
    data object Profile : BottomNavItem("tab_profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)

    companion object {
        val items = listOf(Home, Reports, AiChat, Care, Profile)
    }
}
