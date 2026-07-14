package com.taskmaster.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.taskmaster.app.ui.analytics.AnalyticsScreen
import com.taskmaster.app.ui.auth.LoginScreen
import com.taskmaster.app.ui.auth.RegisterScreen
import com.taskmaster.app.ui.calendar.CalendarScreen
import com.taskmaster.app.ui.tasks.AddTaskScreen
import com.taskmaster.app.ui.tasks.TaskScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Dashboard : Screen("dashboard")
    object Tasks : Screen("tasks")
    object Calendar : Screen("calendar")
    object Analytics : Screen("analytics")
    object AddTask : Screen("add_task")
}

@Composable
fun TaskMasterNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Login.route,
    userId: Int = -1,
    username: String = "",
    onLoginSuccess: (Int, String) -> Unit = { _: Int, _: String -> },
    onLogout: () -> Unit = {}
) {
    // Keep local mutable copies so screens always see latest values
    var currentUserId by remember { mutableIntStateOf(userId) }
    var currentUsername by remember { mutableStateOf(username) }

    val navigateToTab = remember(navController) {
        { route: String ->
            navController.navigate(route) {
                popUpTo(Screen.Dashboard.route) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = { id: Int, name: String ->
                    currentUserId = id
                    currentUsername = name
                    onLoginSuccess(id, name)
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = { id: Int, name: String ->
                    currentUserId = id
                    currentUsername = name
                    onLoginSuccess(id, name)
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                userId = userId,
                username = username,
                onNavigateToTasks = { navigateToTab(Screen.Tasks.route) },
                onNavigateToCalendar = { navigateToTab(Screen.Calendar.route) },
                onNavigateToAnalytics = { navigateToTab(Screen.Analytics.route) },
                onAddTask = { navController.navigate(Screen.AddTask.route) },
                onLogout = {
                    onLogout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Tasks.route) {
            TaskScreen(
                userId = currentUserId,
                username = currentUsername,
                onNavigateToCalendar = { navigateToTab(Screen.Calendar.route) },
                onNavigateToAnalytics = { navigateToTab(Screen.Analytics.route) },
                onNavigateToDashboard = { navigateToTab(Screen.Dashboard.route) },
                onLogout = {
                    onLogout()
                    currentUserId = -1
                    currentUsername = ""
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Calendar.route) {
            CalendarScreen(
                userId = currentUserId,
                onNavigateToDashboard = { navigateToTab(Screen.Dashboard.route) },
                onNavigateToTasks = { navigateToTab(Screen.Tasks.route) },
                onNavigateToAnalytics = { navigateToTab(Screen.Analytics.route) }
            )
        }

        composable(Screen.Analytics.route) {
            AnalyticsScreen(
                userId = currentUserId,
                onNavigateToDashboard = { navigateToTab(Screen.Dashboard.route) },
                onNavigateToTasks = { navigateToTab(Screen.Tasks.route) },
                onNavigateToCalendar = { navigateToTab(Screen.Calendar.route) }
            )
        }

        composable(Screen.AddTask.route) {
            AddTaskScreen(
                userId = currentUserId,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}