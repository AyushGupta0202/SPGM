package spog.krsna.sp_gm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.koin.androidx.compose.koinViewModel
import spog.krsna.sp_gm.presentation.edit.EditScreen
import spog.krsna.sp_gm.presentation.home.HomeScreen
import spog.krsna.sp_gm.presentation.login.LoginScreen
import spog.krsna.sp_gm.MainViewModel
import spog.krsna.sp_gm.presentation.navigation.Screen
import spog.krsna.sp_gm.presentation.signup.SignupScreen
import spog.krsna.sp_gm.ui.theme.SPGMTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SPGMTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val mainViewModel: MainViewModel = koinViewModel()
    val startDestination by mainViewModel.startDestination.collectAsStateWithLifecycle()

    // Wait for start destination to be determined
    val destination = startDestination ?: Screen.Signup.route

    NavHost(
        navController = navController,
        startDestination = destination
    ) {
        composable(Screen.Signup.route) {
            SignupScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Signup.route)
                    }
                },
                onNavigateToName = { name ->
                    // Name input is handled within SignupScreen
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route)
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToEdit = {
                    navController.navigate(Screen.Edit.route)
                },
                onNavigateToSignup = {
                    navController.navigate(Screen.Signup.route)
                }
            )
        }

        composable(Screen.Edit.route) {
            EditScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}