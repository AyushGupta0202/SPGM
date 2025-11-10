package spog.krsna.sp_gm.presentation.login

sealed class LoginIntent {
    data class LoginWithEmail(val email: String, val password: String) : LoginIntent()
    data class LoginWithPhone(val phoneNumber: String) : LoginIntent()
    data class VerifyPhoneCode(val code: String) : LoginIntent()
    object LoginWithGoogle : LoginIntent()
    object NavigateToHome : LoginIntent()
}

