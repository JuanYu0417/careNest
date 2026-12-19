package com.example.carenest.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.carenest.R
import com.example.carenest.ui.screens.AboutScreen
import com.example.carenest.ui.screens.HealthInfoScreen
import com.example.carenest.ui.screens.HomeScreen

/** The app's navigation: three screens, Home is the start screen. */
@Composable
fun CareNestApp() {
    val navController = rememberNavController()

    Surface(color = MaterialTheme.colorScheme.background) {
        NavHost(navController = navController, startDestination = "home") {
            composable("home") {
                HomeScreen(
                    onOpenHealthInfo = { navController.navigate("health_info") },
                    onOpenAbout = { navController.navigate("about") },
                )
            }
            composable("health_info") {
                HealthInfoScreen(onBack = { navController.navigateUp() })
            }
            composable("about") {
                AboutScreen(onBack = { navController.navigateUp() })
            }
        }
    }
}

/** Layout shared by every screen: optional back button, a title, and scrolling content. */
@Composable
fun ScreenColumn(
    title: String,
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (onBack != null) {
            TextButton(onClick = onBack) {
                Text(stringResource(R.string.back))
            }
        }
        Text(title, style = MaterialTheme.typography.headlineMedium)
        content()
    }
}
