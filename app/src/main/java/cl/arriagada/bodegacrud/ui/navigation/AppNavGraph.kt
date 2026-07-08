package cl.arriagada.bodegacrud.ui.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import cl.arriagada.bodegacrud.ui.screens.dashboard.DashboardScreen

fun NavGraphBuilder.appNavGraph(navController: NavController) {
    navigation(
        startDestination = Screen.Dashboard.route,
        route = "app"
    ) {
        composable(Screen.Dashboard.route) {
            // The DashboardViewModel will handle the logout event and the NavGraph will react to the auth state change.
            DashboardScreen()
        }
        // Other authenticated screens will go here
    }
}