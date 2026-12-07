package dev.hostapp.mobile.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.hostapp.mobile.feature.placeholder.PlaceholderScreen

object Routes {
    const val PLACEHOLDER = "placeholder"
}

@Composable
fun HostAppNavHost(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Routes.PLACEHOLDER,
    ) {
        composable(Routes.PLACEHOLDER) {
            PlaceholderScreen()
        }
    }
}
