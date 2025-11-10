package spog.krsna.sp_gm.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import spog.krsna.sp_gm.data.model.GeetaCount
import spog.krsna.sp_gm.presentation.edit.EditScreen
import spog.krsna.sp_gm.presentation.home.HomeScreen
import spog.krsna.sp_gm.presentation.login.LoginScreen
import spog.krsna.sp_gm.presentation.signup.SignupScreen

sealed class Screen(val route: String) {
    object Signup : Screen("signup")
    object Login : Screen("login")
    object Home : Screen("home")
    object Edit : Screen("edit")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Signup.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Signup.route) {
            SignupScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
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

        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToEdit = {
                    navController.navigate(Screen.Edit.route)
                }
            )
        }

        composable(Screen.Edit.route) {
            // Get current counts from HomeViewModel or pass as argument
            // For now, using default values
            EditScreen(
                initialCounts = GeetaCount(),
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

