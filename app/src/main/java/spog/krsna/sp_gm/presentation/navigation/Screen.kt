package spog.krsna.sp_gm.presentation.navigation

sealed class Screen(val route: String) {
    object Signup : Screen("signup")
    object Login : Screen("login")
    object Home : Screen("home")
    object Edit : Screen("edit")
}