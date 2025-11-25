package com.example.closetai.ui

import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.closetai.ui.theme.ClosetAITheme

@Composable
fun ClosetAIApp() {
    var isDarkMode by remember { mutableStateOf(false) }
    
    ClosetAITheme(darkTheme = isDarkMode) {
        val navController = rememberNavController()

        Scaffold(
            bottomBar = {
                BottomBar(navController)
            }
        ) { padding ->
            AppNavGraph(
                navController = navController,
                paddingValues = padding,
                isDarkMode = isDarkMode,
                onThemeToggle = { isDarkMode = !isDarkMode }
            )
        }
    }
}