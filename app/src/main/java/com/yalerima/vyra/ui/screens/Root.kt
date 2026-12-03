package com.yalerima.vyra.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.yalerima.vyra.YVApp
import com.yalerima.vyra.ui.theme.YVTheme

@Composable
fun YVRoot(app: YVApp) {
    var mode by remember { mutableStateOf(app.prefs.themeMode) }
    YVTheme(mode) {
        Surface(Modifier.fillMaxSize(), color = Color.Transparent, contentColor = MaterialTheme.colorScheme.onBackground) {
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.surface))
                )
            ) {
                val nav = rememberNavController()
                NavHost(nav, startDestination = if (app.prefs.onboarded) "home" else "onboarding") {
                    composable("onboarding") {
                        OnboardingScreen {
                            app.prefs.onboarded = true
                            nav.navigate("home") { popUpTo("onboarding") { inclusive = true } }
                        }
                    }
                    composable("home") {
                        HomeShell(app, mode, { mode = it; app.prefs.themeMode = it }, { id -> nav.navigate("editor/$id") })
                    }
                    composable("editor/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
                        EditorScreen(app, e.arguments?.getLong("id") ?: 0L) { nav.popBackStack() }
                    }
                }
            }
        }
    }
}
