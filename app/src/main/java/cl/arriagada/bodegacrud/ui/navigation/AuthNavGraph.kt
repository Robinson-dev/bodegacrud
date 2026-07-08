package cl.arriagada.bodegacrud.ui.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import cl.arriagada.bodegacrud.ui.screens.login.LoginScreen
import cl.arriagada.bodegacrud.ui.screens.signup.SignUpScreen

fun NavGraphBuilder.authNavGraph(navController: NavController) {
    navigation(
        startDestination = Screen.Login.route,
        route = "auth"
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("app") {
                        popUpTo("auth") { inclusive = true }
                    }
                },
                onSignUpClick = {
                    navController.navigate(Screen.SignUp.route)
                }
            )
        }
        composable(Screen.SignUp.route) {
            SignUpScreen(
                onSignUpSuccess = {
                    navController.navigate("app") {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            )
        }
    }
}