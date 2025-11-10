package spog.krsna.sp_gm.presentation.signup

sealed class SignupIntent {
    data class SignUpWithEmail(val email: String, val password: String) : SignupIntent()
    data class SignUpWithPhone(val phoneNumber: String) : SignupIntent()
    data class VerifyPhoneCode(val code: String) : SignupIntent()
    object SignUpWithGoogle : SignupIntent()
    data class SaveName(val name: String) : SignupIntent()
    object Skip : SignupIntent()
    object NavigateToHome : SignupIntent()
}

