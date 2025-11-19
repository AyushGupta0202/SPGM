package spog.krsna.sp_gm.presentation.signup

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import spog.krsna.sp_gm.R
import spog.krsna.sp_gm.data.repository.AuthRepository
import spog.krsna.sp_gm.data.repository.GitaRepository
import spog.krsna.sp_gm.data.repository.PledgeRepository

class SignupViewModel(
    private val application: Application,
    private val authRepository: AuthRepository,
    private val gitaRepository: GitaRepository,
    private val pledgeRepository: PledgeRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SignupState())
    val state: StateFlow<SignupState> = _state.asStateFlow()

    private var verificationId: String? = null
    private var phoneAuthProvider: PhoneAuthProvider.ForceResendingToken? = null

    fun handleIntent(intent: SignupIntent) {
        when (intent) {
            is SignupIntent.SelectOption -> selectOption(intent.option)
            is SignupIntent.UpdatePhoneNumber -> updatePhoneNumber(intent.phoneNumber)
            is SignupIntent.UpdateEmail -> updateEmail(intent.email)
            is SignupIntent.UpdatePassword -> updatePassword(intent.password)
            is SignupIntent.UpdateOtpCode -> updateOtpCode(intent.code)
            is SignupIntent.RequestPhoneOtp -> requestPhoneOtp()
            is SignupIntent.ConfirmPhoneOtp -> confirmPhoneOtp()
            is SignupIntent.CancelPhoneConfirmation -> cancelPhoneConfirmation()
            is SignupIntent.SignUpWithEmail -> signUpWithEmail(intent.email, intent.password)
            is SignupIntent.VerifyPhoneCode -> verifyPhoneCode(intent.code)
            is SignupIntent.SignUpWithGoogle -> {
                _state.value = _state.value.copy(selectedOption = SignupOption.GOOGLE)
            }
            is SignupIntent.ResendOtp -> resendOtp()
            is SignupIntent.SaveName -> saveName(intent.name)
            is SignupIntent.Skip -> skip()
            is SignupIntent.NavigateToHome -> navigateToHome()
        }
    }

    private fun selectOption(option: SignupOption) {
        _state.value = _state.value.copy(
            selectedOption = option,
            error = null,
            otpError = false
        )
        if (option == SignupOption.GOOGLE) {
            // Google sign-in will be handled in the UI
        }
    }

    private fun updatePhoneNumber(phoneNumber: String) {
        // Store only digits - don't add +91 prefix to the input value
        // +91 will be added only when sending OTP
        val digitsOnly = phoneNumber.filter { it.isDigit() }
        _state.value = _state.value.copy(
            phoneNumber = digitsOnly, // Store only digits, no prefix
            error = null
        )
    }

    /**
     * Format phone number with +91 prefix for Firebase
     * This is called when sending OTP, not when updating the input
     */
    fun formatPhoneNumberForFirebase(phone: String): String {
        // Remove all non-digits
        val digits = phone.filter { it.isDigit() }
        
        // If starts with 91, add +
        if (digits.startsWith("91") && digits.length >= 12) {
            return "+$digits"
        }
        
        // If 10 digits, assume Indian number and add +91
        if (digits.length == 10) {
            return "+91$digits"
        }
        
        // If already has +91, return as is
        if (phone.startsWith("+91")) {
            return phone
        }
        
        // Otherwise, add +91 prefix
        if (digits.isNotEmpty() && !phone.startsWith("+")) {
            return "+91$digits"
        }
        
        return phone
    }

    private fun updateEmail(email: String) {
        _state.value = _state.value.copy(
            email = email,
            error = null
        )
    }

    private fun updatePassword(password: String) {
        _state.value = _state.value.copy(
            password = password,
            error = null
        )
    }

    private fun updateOtpCode(code: String) {
        // Limit to 6 digits
        val digitsOnly = code.filter { it.isDigit() }.take(6)
        _state.value = _state.value.copy(
            otpCode = digitsOnly,
            otpError = false,
            error = null
        )
        
        // Auto-verify when 6 digits are entered
        if (digitsOnly.length == 6) {
            verifyPhoneCode(digitsOnly)
        }
    }

    private fun requestPhoneOtp() {
        val phone = _state.value.phoneNumber
        if (phone.isBlank() || phone.length < 10) {
            _state.value = _state.value.copy(
                error = application.getString(R.string.please_enter_valid_phone_number)
            )
            return
        }
        // Show confirmation dialog
        _state.value = _state.value.copy(
            showPhoneConfirmationDialog = true
        )
    }

    private fun confirmPhoneOtp() {
        _state.value = _state.value.copy(
            showPhoneConfirmationDialog = false,
            isLoading = true
        )
        // OTP sending will be handled in the UI with activity reference
    }

    fun sendPhoneVerificationCode(phoneNumber: String, activity: android.app.Activity) {
        // Format phone number with +91 prefix before sending
        val formattedPhone = formatPhoneNumberForFirebase(phoneNumber)
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                viewModelScope.launch {
                    val result = authRepository.signInWithPhoneCredential(credential)
                    result.onSuccess {
                        // Sync remote data on successful signup
                        gitaRepository.syncOnLogin()
                        _state.value = _state.value.copy(
                            isLoading = false,
                            needsName = true,
                            showOtpScreen = false
                        )
                    }.onFailure { exception ->
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = exception.message ?: application.getString(R.string.phone_verification_failed),
                            showOtpScreen = false
                        )
                    }
                }
            }

            override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: application.getString(R.string.phone_verification_failed),
                    showOtpScreen = false
                )
            }

            override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                this@SignupViewModel.verificationId = verificationId
                this@SignupViewModel.phoneAuthProvider = token
                _state.value = _state.value.copy(
                    isLoading = false,
                    verificationId = verificationId,
                    showOtpScreen = true,
                    otpCode = "",
                    otpError = false
                )
            }
        }
        authRepository.sendPhoneVerificationCode(formattedPhone, activity, callbacks)
    }

    private fun cancelPhoneConfirmation() {
        _state.value = _state.value.copy(
            showPhoneConfirmationDialog = false
        )
    }

    private fun verifyPhoneCode(code: String) {
        verificationId?.let { id ->
            val credential = PhoneAuthProvider.getCredential(id, code)
            viewModelScope.launch {
                _state.value = _state.value.copy(
                    isLoading = true,
                    error = null,
                    otpError = false
                )
                val result = authRepository.signInWithPhoneCredential(credential)
                result.onSuccess {
                    // Sync remote data on successful signup
                    gitaRepository.syncOnLogin()
                    _state.value = _state.value.copy(
                        isLoading = false,
                        needsName = true,
                        showOtpScreen = false
                    )
                }.onFailure { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        otpError = true,
                        error = exception.message ?: application.getString(R.string.invalid_otp),
                        otpCode = "" // Clear OTP on error
                    )
                }
            }
        } ?: run {
            _state.value = _state.value.copy(
                otpError = true,
                error = application.getString(R.string.verification_id_not_found)
            )
        }
    }

    private fun resendOtp() {
        val phone = _state.value.phoneNumber
        if (phone.isNotBlank() && verificationId != null) {
            // Resend logic would go here if we had the activity reference
            // For now, just clear error and show message
            _state.value = _state.value.copy(
                error = application.getString(R.string.please_use_resend_functionality),
                otpError = false
            )
        }
    }

    fun resendOtpWithActivity(activity: android.app.Activity) {
        val phone = _state.value.phoneNumber
        if (phone.isNotBlank()) {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null,
                otpError = false,
                otpCode = ""
            )
            // Format phone with +91 before sending
            val formattedPhone = formatPhoneNumberForFirebase(phone)
            sendPhoneVerificationCode(formattedPhone, activity)
        }
    }

    private fun signUpWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val result = authRepository.signUpWithEmail(email, password)
            result.onSuccess {
                // Sync remote data on successful signup (first time user)
                gitaRepository.syncOnLogin()
                _state.value = _state.value.copy(
                    isLoading = false,
                    needsName = true
                )
            }.onFailure { exception ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = exception.message ?: application.getString(R.string.sign_up_failed)
                )
            }
        }
    }

    private fun saveName(name: String) {
        val trimmedName = name.trim()
        val isValid = trimmedName.isNotBlank()
        _state.value = _state.value.copy(
            name = trimmedName,
            isNameValid = isValid
        )
        if (isValid) {
            navigateToHome()
        }
    }

    private fun skip() {
        _state.value = _state.value.copy(showSkipConsentDialog = true)
    }

    fun confirmSkip() {
        authRepository.setSkipAuth(true)
        
        // Check if pledge has already been saved
        val existingPledge = pledgeRepository.getPledge()
        val shouldNavigateToPledge = existingPledge == 0
        
        _state.value = _state.value.copy(
            showSkipConsentDialog = false,
            navigateToPledge = shouldNavigateToPledge,
            navigateToHome = !shouldNavigateToPledge
        )
    }

    fun dismissSkipConsent() {
        _state.value = _state.value.copy(showSkipConsentDialog = false)
    }

    private fun navigateToHome() {
        _state.value = _state.value.copy(navigateToHome = true)
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null, otpError = false)
    }

    fun clearNavigation() {
        _state.value = _state.value.copy(navigateToHome = false, navigateToPledge = false)
    }

    fun clearGoogleSignupState() {
        // Google signup handled in UI
    }

    fun getGoogleSignInIntent(): android.content.Intent {
        return authRepository.getGoogleSignInIntent()
    }

    fun handleGoogleSignIn(account: com.google.android.gms.auth.api.signin.GoogleSignInAccount) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val result = authRepository.signInWithGoogle(account)
            result.onSuccess {
                // Sync remote data on successful signup/login
                gitaRepository.syncOnLogin()
                _state.value = _state.value.copy(
                    isLoading = false,
                    needsName = false, // Google provides name
                    navigateToHome = true
                )
            }.onFailure { exception ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = exception.message ?: application.getString(R.string.google_sign_in_failed)
                )
            }
        }
    }
}
