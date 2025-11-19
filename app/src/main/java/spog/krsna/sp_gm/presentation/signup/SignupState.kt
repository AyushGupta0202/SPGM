package spog.krsna.sp_gm.presentation.signup

enum class SignupOption {
    PHONE, EMAIL, GOOGLE
}

data class SignupState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedOption: SignupOption = SignupOption.PHONE, // Default to phone
    val phoneNumber: String = "",
    val email: String = "",
    val password: String = "",
    val verificationId: String? = null,
    val otpCode: String = "", // For OTP entry
    val showPhoneConfirmationDialog: Boolean = false,
    val showOtpScreen: Boolean = false,
    val otpError: Boolean = false, // Visual error state for OTP
    val needsName: Boolean = false,
    val name: String = "",
    val isNameValid: Boolean = false,
    val navigateToHome: Boolean = false,
    val navigateToPledge: Boolean = false,
    val showSkipConsentDialog: Boolean = false
)

