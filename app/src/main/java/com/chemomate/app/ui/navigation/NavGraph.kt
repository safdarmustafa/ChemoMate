package com.chemomate.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.chemomate.app.ui.screens.auth.LoginScreen
import com.chemomate.app.ui.screens.auth.SignUpScreen
import com.chemomate.app.ui.screens.expense.CostTrackerScreen
import com.chemomate.app.ui.screens.journal.JournalScreen
import com.chemomate.app.ui.screens.onboarding.OnboardingScreen
import com.chemomate.app.ui.screens.report.ReportScanScreen
import com.chemomate.app.ui.screens.report.ReportResultScreen
import com.chemomate.app.ui.screens.symptom.SymptomLogScreen
import com.chemomate.app.ui.screens.symptom.SymptomHistoryScreen
import com.chemomate.app.ui.screens.timeline.TimelineScreen

object Routes {
    const val LOGIN = "login"
    const val SIGN_UP = "sign_up"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val MAIN = "main"
    const val SYMPTOM_LOG = "symptom_log"
    const val SYMPTOM_HISTORY = "symptom_history"
    const val TIMELINE = "timeline"
    const val REPORT_SCAN = "report_scan"
    const val REPORT_RESULT = "report_result/{reportId}"
    const val COST_TRACKER = "cost_tracker"
    const val JOURNAL = "journal"

    fun reportResult(reportId: String) = "report_result/$reportId"
}

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onNavigateToSignUp = { navController.navigate(Routes.SIGN_UP) },
                onLoginSuccess = { isNewUser ->
                    val dest = if (isNewUser) Routes.ONBOARDING else Routes.MAIN
                    navController.navigate(dest) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.SIGN_UP) {
            SignUpScreen(
                onNavigateBack = { navController.popBackStack() },
                onSignUpSuccess = {
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onComplete = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.MAIN) {
            MainScaffold(
                rootNavController = navController,
                onNavigateToSymptomLog = { navController.navigate(Routes.SYMPTOM_LOG) },
                onNavigateToSymptomHistory = { navController.navigate(Routes.SYMPTOM_HISTORY) },
                onNavigateToTimeline = { navController.navigate(Routes.TIMELINE) },
                onNavigateToReportScan = { navController.navigate(Routes.REPORT_SCAN) },
                onNavigateToExpenses = { navController.navigate(Routes.COST_TRACKER) },
                onNavigateToJournal = { navController.navigate(Routes.JOURNAL) },
                onSignOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.SYMPTOM_LOG) {
            SymptomLogScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SYMPTOM_HISTORY) {
            SymptomHistoryScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.TIMELINE) {
            TimelineScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.REPORT_SCAN) {
            ReportScanScreen(
                onNavigateBack = { navController.popBackStack() },
                onReportSaved = { reportId ->
                    navController.navigate(Routes.reportResult(reportId)) {
                        popUpTo(Routes.REPORT_SCAN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.REPORT_RESULT) { backStackEntry ->
            val reportId = backStackEntry.arguments?.getString("reportId") ?: ""
            ReportResultScreen(
                reportId = reportId,
                onNavigateBack = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.MAIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.COST_TRACKER) {
            CostTrackerScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.JOURNAL) {
            JournalScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
