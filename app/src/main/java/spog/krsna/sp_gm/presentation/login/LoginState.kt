package spog.krsna.sp_gm.presentation.login

data class LoginState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isEmailLogin: Boolean = false,
    val isPhoneLogin: Boolean = false,
    val isGoogleLogin: Boolean = false,
    val phoneNumber: String = "",
    val verificationId: String? = null,
    val navigateToHome: Boolean = false
)

