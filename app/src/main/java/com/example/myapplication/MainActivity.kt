package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private lateinit var authManager: AuthManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        authManager = AuthManager(this)

        setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(authManager)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(authManager: AuthManager) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Login) }

    // Check if user is already logged in
    LaunchedEffect(Unit) {
        if (authManager.isUserLoggedIn()) {
            currentScreen = Screen.Profile
        }
    }

    when (currentScreen) {
        is Screen.Login -> LoginScreen(
            authManager = authManager,
            onLoginSuccess = { currentScreen = Screen.Profile },
            onNavigateToRegister = { currentScreen = Screen.Register }
        )

        is Screen.Register -> RegisterScreen(
            authManager = authManager,
            onRegisterSuccess = { currentScreen = Screen.Profile },
            onNavigateToLogin = { currentScreen = Screen.Login }
        )

        is Screen.Profile -> ProfileScreen(
            authManager = authManager,
            onLogout = { currentScreen = Screen.Login }
        )
    }
}

sealed class Screen {
    data object Login : Screen()
    data object Register : Screen()
    data object Profile : Screen()
}
