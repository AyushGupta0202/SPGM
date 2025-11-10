package spog.krsna.sp_gm.presentation.signup

data class SignupState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isEmailSignup: Boolean = false,
    val isPhoneSignup: Boolean = false,
    val isGoogleSignup: Boolean = false,
    val phoneNumber: String = "",
    val verificationId: String? = null,
    val needsName: Boolean = false,
    val name: String = "",
    val isNameValid: Boolean = false,
    val navigateToHome: Boolean = false,
    val showSkipConsentDialog: Boolean = false
)

