package com.chemomate.app.ui.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.chemomate.app.ui.screens.care.CareScreen
import com.chemomate.app.ui.screens.chat.AiChatScreen
import com.chemomate.app.ui.screens.home.HomeScreen
import com.chemomate.app.ui.screens.profile.ProfileScreen
import com.chemomate.app.ui.screens.report.ReportHistoryScreen
import com.chemomate.app.ui.theme.Rose50

@Composable
fun MainScaffold(
    rootNavController: NavHostController,
    onNavigateToSymptomLog: () -> Unit,
    onNavigateToSymptomHistory: () -> Unit,
    onNavigateToTimeline: () -> Unit,
    onNavigateToReportScan: () -> Unit,
    onNavigateToExpenses: () -> Unit,
    onNavigateToJournal: () -> Unit,
    onSignOut: () -> Unit
) {
    val tabNavController = rememberNavController()
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar(
                tonalElevation = 0.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.shadow(16.dp)
            ) {
                BottomNavItem.items.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                    val iconScale by animateFloatAsState(
                        if (selected) 1.1f else 1f,
                        animationSpec = tween(200),
                        label = "iconScale"
                    )

                    NavigationBarItem(
                        icon = {
                            Icon(
                                if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                modifier = Modifier
                                    .size(if (item == BottomNavItem.AiChat) 26.dp else 24.dp)
                                    .graphicsLayer(scaleX = iconScale, scaleY = iconScale)
                            )
                        },
                        label = {
                            Text(
                                item.label,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                letterSpacing = 0.sp
                            )
                        },
                        selected = selected,
                        onClick = {
                            tabNavController.navigate(item.route) {
                                popUpTo(tabNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Rose50,
                            selectedTextColor = Rose50,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = Rose50.copy(alpha = 0.1f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = BottomNavItem.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomNavItem.Home.route) {
                HomeScreen(
                    onNavigateToSymptomLog = onNavigateToSymptomLog,
                    onNavigateToSymptomHistory = onNavigateToSymptomHistory,
                    onNavigateToTimeline = onNavigateToTimeline,
                    onNavigateToReportScan = onNavigateToReportScan
                )
            }
            composable(BottomNavItem.Reports.route) {
                ReportHistoryScreen(
                    onNavigateToScan = onNavigateToReportScan
                )
            }
            composable(BottomNavItem.AiChat.route) {
                AiChatScreen()
            }
            composable(BottomNavItem.Care.route) {
                CareScreen(
                    onNavigateToSymptomLog = onNavigateToSymptomLog,
                    onNavigateToSymptomHistory = onNavigateToSymptomHistory,
                    onNavigateToTimeline = onNavigateToTimeline,
                    onNavigateToExpenses = onNavigateToExpenses,
                    onNavigateToJournal = onNavigateToJournal
                )
            }
            composable(BottomNavItem.Profile.route) {
                ProfileScreen(
                    onSignOut = onSignOut,
                    onNavigateToExpenses = onNavigateToExpenses,
                    onNavigateToJournal = onNavigateToJournal
                )
            }
        }
    }
}
