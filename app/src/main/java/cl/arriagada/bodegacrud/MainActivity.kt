package cl.arriagada.bodegacrud

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import cl.arriagada.bodegacrud.ui.navigation.appNavGraph
import cl.arriagada.bodegacrud.ui.navigation.authNavGraph
import cl.arriagada.bodegacrud.ui.screens.main.MainViewModel
import cl.arriagada.bodegacrud.ui.theme.BodegacrudSaaSTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install the splash screen
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()

            // Keep the splash screen visible until the loading state is resolved.
            splashScreen.setKeepOnScreenCondition {
                state.isLoading
            }

            BodegacrudSaaSTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Once loading is finished, display the correct navigation graph.
                    if (!state.isLoading) {
                        val navController = rememberNavController()
                        NavHost(
                            navController = navController,
                            startDestination = if (state.isAuthenticated) "app" else "auth"
                        ) {
                            authNavGraph(navController)
                            appNavGraph(navController)
                        }
                    }
                }
            }
        }
    }
}