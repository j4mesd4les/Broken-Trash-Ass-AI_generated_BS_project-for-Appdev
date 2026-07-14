package com.taskmaster.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.taskmaster.app.ui.Screen
import com.taskmaster.app.ui.TaskMasterNavHost
import com.taskmaster.app.ui.theme.TaskMasterTheme
import com.taskmaster.app.utils.SessionManager
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sessionManager = SessionManager(this)

        setContent {
            TaskMasterTheme {
                var userId by remember { mutableIntStateOf(-1) }
                var username by remember { mutableStateOf("") }
                var fullName by remember { mutableStateOf("") }
                var isLoading by remember { mutableStateOf(true) }
                val scope = rememberCoroutineScope()

                LaunchedEffect(Unit) {
                    sessionManager.userId.collect { id -> userId = id }
                }
                LaunchedEffect(Unit) {
                    sessionManager.username.collect { name -> username = name }
                }
                LaunchedEffect(Unit) {
                    sessionManager.fullName.collect { name ->
                        fullName = name
                        isLoading = false
                    }
                }

                if (!isLoading) {
                    val startDestination = if (userId != -1) Screen.Dashboard.route
                    else Screen.Login.route

                    key(startDestination) {
                        TaskMasterNavHost(
                            startDestination = startDestination,
                            userId = userId,
                            username = fullName.ifEmpty { username },
                            onLoginSuccess = { id: Int, name: String ->
                                scope.launch {
                                    sessionManager.saveSession(id, name)
                                }
                                userId = id
                                username = name
                            },
                            onLogout = {
                                scope.launch {
                                    sessionManager.clearSession()
                                }
                                userId = -1
                                username = ""
                                fullName = ""
                            }
                        )
                    }
                }
            }
        }
    }
}