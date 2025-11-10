package spog.krsna.sp_gm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import spog.krsna.sp_gm.data.local.GeetaCountPreferences
import spog.krsna.sp_gm.data.remote.FirebaseGeetaRepository
import spog.krsna.sp_gm.data.repository.AuthRepository
import spog.krsna.sp_gm.data.repository.GeetaRepository
import spog.krsna.sp_gm.presentation.edit.EditScreen
import spog.krsna.sp_gm.presentation.home.HomeScreen
import spog.krsna.sp_gm.presentation.login.LoginScreen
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
    val context = androidx.compose.ui.platform.LocalContext.current
    val authRepository = AuthRepository(context)
    var startDestination by remember { mutableStateOf(Screen.Signup.route) }

    LaunchedEffect(Unit) {
        // For unsigned/logged out users, signup screen is mandatory
        // Only skip if user is logged in or has explicitly skipped auth
        if (authRepository.isUserLoggedIn() || authRepository.shouldSkipAuth()) {
            startDestination = Screen.Home.route
        } else {
            startDestination = Screen.Signup.route
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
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
            // Get current counts from HomeViewModel or pass as argument
            // For now, using default values - this should be improved to pass actual counts
            // The EditViewModel will initialize with these counts and prefill the text fields
            val context = LocalContext.current
            val geetaRepository = GeetaRepository(
                GeetaCountPreferences(context),
                FirebaseGeetaRepository(),
                rememberCoroutineScope()
            )
            val currentCounts by geetaRepository.geetaCount.collectAsState()
            
            EditScreen(
                initialCounts = currentCounts,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}