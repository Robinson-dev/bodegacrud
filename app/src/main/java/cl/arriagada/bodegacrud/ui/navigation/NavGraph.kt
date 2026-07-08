package cl.arriagada.bodegacrud.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cl.arriagada.bodegacrud.ui.screens.main.MainViewModel
import cl.arriagada.bodegacrud.ui.screens.splash.SplashScreen

@Composable
fun NavGraph(
    mainViewModel: MainViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    // Get the initial state. This will be updated reactively.
    val mainState by mainViewModel.state

    NavHost(
        navController = navController,
        // The start destination is now a router, not a specific screen.
        startDestination = if (mainState.isAuthenticated) "app" else "auth"
    ) {
        // The auth graph is shown when the user is not authenticated.
        authNavGraph(navController)

        // The app graph is shown when the user is authenticated.
        appNavGraph(navController)

        // The splash screen is only shown on the very first launch.
        composable(Screen.Splash.route) {
            SplashScreen()
        }
    }
}