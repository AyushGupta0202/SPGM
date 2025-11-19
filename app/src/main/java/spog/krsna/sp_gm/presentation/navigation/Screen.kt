package spog.krsna.sp_gm.presentation.navigation

sealed class Screen(val route: String) {
    object Signup : Screen("signup")
    object Login : Screen("login")
    object Pledge : Screen("pledge")
    object Home : Screen("home")
    object Profile : Screen("profile")
    object History : Screen("history")
    data class Edit(val dateKey: Long = 0L) : Screen("edit/{dateKey}") {
        companion object {
            const val ROUTE = "edit/{dateKey}"
            fun createRoute(dateKey: Long) = "edit/$dateKey"
        }
    }
}