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
import androidx.navigation.NavType
import androidx.navigation.navArgument
import spog.krsna.sp_gm.presentation.edit.EditScreen
import spog.krsna.sp_gm.presentation.history.HistoryScreen
import spog.krsna.sp_gm.presentation.home.HomeScreen
import spog.krsna.sp_gm.presentation.login.LoginScreen
import spog.krsna.sp_gm.presentation.pledge.PledgeScreen
import spog.krsna.sp_gm.presentation.profile.ProfileScreen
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
                        popUpTo(Screen.Signup.route) { inclusive = true }
                    }
                },
                onNavigateToPledge = {
                    navController.navigate(Screen.Pledge.route) {
                        popUpTo(Screen.Signup.route) { inclusive = true }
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
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Pledge.route) {
            PledgeScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Pledge.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToHistory = {
                    navController.navigate(Screen.History.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                },
                onNavigateToSignup = {
                    navController.navigate(Screen.Signup.route)
                }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToSignup = {
                    navController.navigate(Screen.Signup.route) {
                        popUpTo(Screen.Home.route) {
                            inclusive = false
                        }
                    }
                }
            )
        }

        composable(Screen.History.route) {
            HistoryScreen(
                onNavigateToEdit = { dateKey ->
                    navController.navigate(Screen.Edit.createRoute(dateKey))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.Edit.ROUTE,
            arguments = listOf(navArgument("dateKey") { type = NavType.LongType })
        ) { backStackEntry ->
            val dateKey = backStackEntry.arguments?.getLong("dateKey") ?: 0L
            EditScreen(
                dateKey = dateKey,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}