package spog.krsna.sp_gm.presentation.signup

sealed class SignupIntent {
    data class SelectOption(val option: SignupOption) : SignupIntent()
    data class UpdatePhoneNumber(val phoneNumber: String) : SignupIntent()
    data class UpdateEmail(val email: String) : SignupIntent()
    data class UpdatePassword(val password: String) : SignupIntent()
    data class UpdateOtpCode(val code: String) : SignupIntent()
    object RequestPhoneOtp : SignupIntent() // Shows confirmation dialog
    object ConfirmPhoneOtp : SignupIntent() // Confirms and sends OTP
    object CancelPhoneConfirmation : SignupIntent()
    data class SignUpWithEmail(val email: String, val password: String) : SignupIntent()
    data class VerifyPhoneCode(val code: String) : SignupIntent()
    object SignUpWithGoogle : SignupIntent()
    object ResendOtp : SignupIntent()
    data class SaveName(val name: String) : SignupIntent()
    object Skip : SignupIntent()
    object NavigateToHome : SignupIntent()
}

