package spog.krsna.sp_gm.presentation.signup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import spog.krsna.sp_gm.data.repository.AuthRepository
import spog.krsna.sp_gm.data.repository.GeetaRepository

class SignupViewModel(
    private val authRepository: AuthRepository,
    private val geetaRepository: GeetaRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SignupState())
    val state: StateFlow<SignupState> = _state.asStateFlow()

    private var verificationId: String? = null
    private var phoneAuthProvider: PhoneAuthProvider.ForceResendingToken? = null

    fun handleIntent(intent: SignupIntent) {
        when (intent) {
            is SignupIntent.SignUpWithEmail -> signUpWithEmail(intent.email, intent.password)
            is SignupIntent.SignUpWithPhone -> signUpWithPhone(intent.phoneNumber)
            is SignupIntent.VerifyPhoneCode -> verifyPhoneCode(intent.code)
            is SignupIntent.SignUpWithGoogle -> {
                _state.value = _state.value.copy(isGoogleSignup = true)
            }
            is SignupIntent.SaveName -> saveName(intent.name)
            is SignupIntent.Skip -> skip()
            is SignupIntent.NavigateToHome -> navigateToHome()
        }
    }

    private fun signUpWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, isEmailSignup = true)
            val result = authRepository.signUpWithEmail(email, password)
            result.onSuccess {
                // Sync remote data on successful signup (first time user)
                geetaRepository.syncOnLogin()
                _state.value = _state.value.copy(
                    isLoading = false,
                    needsName = true,
                    isEmailSignup = false
                )
            }.onFailure { exception ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = exception.message ?: "Sign up failed",
                    isEmailSignup = false
                )
            }
        }
    }

    private fun signUpWithPhone(phoneNumber: String) {
        _state.value = _state.value.copy(isLoading = true, error = null, phoneNumber = phoneNumber, isPhoneSignup = true)
        // Phone verification will be handled in the UI with activity reference
    }
    
    fun sendPhoneVerificationCode(phoneNumber: String, activity: android.app.Activity) {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                viewModelScope.launch {
                    val result = authRepository.signInWithPhoneCredential(credential)
                    result.onSuccess {
                        // Sync remote data on successful signup
                        geetaRepository.syncOnLogin()
                        _state.value = _state.value.copy(
                            isLoading = false,
                            needsName = true,
                            isPhoneSignup = false
                        )
                    }.onFailure { exception ->
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = exception.message ?: "Phone verification failed",
                            isPhoneSignup = false
                        )
                    }
                }
            }

            override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Phone verification failed",
                    isPhoneSignup = false
                )
            }

            override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                this@SignupViewModel.verificationId = verificationId
                this@SignupViewModel.phoneAuthProvider = token
                _state.value = _state.value.copy(
                    isLoading = false,
                    verificationId = verificationId,
                    isPhoneSignup = false
                )
            }
        }
        authRepository.sendPhoneVerificationCode(phoneNumber, activity, callbacks)
    }

    private fun verifyPhoneCode(code: String) {
        verificationId?.let { id ->
            val credential = PhoneAuthProvider.getCredential(id, code)
            viewModelScope.launch {
                _state.value = _state.value.copy(isLoading = true, error = null)
                val result = authRepository.signInWithPhoneCredential(credential)
                result.onSuccess {
                    // Sync remote data on successful signup
                    geetaRepository.syncOnLogin()
                    _state.value = _state.value.copy(
                        isLoading = false,
                        needsName = true
                    )
                }.onFailure { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Code verification failed"
                    )
                }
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
        navigateToHome()
    }

    fun dismissSkipConsent() {
        _state.value = _state.value.copy(showSkipConsentDialog = false)
    }

    private fun navigateToHome() {
        _state.value = _state.value.copy(navigateToHome = true)
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun clearNavigation() {
        _state.value = _state.value.copy(navigateToHome = false)
    }

    fun clearGoogleSignupState() {
        _state.value = _state.value.copy(isGoogleSignup = false)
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
                geetaRepository.syncOnLogin()
                _state.value = _state.value.copy(
                    isLoading = false,
                    needsName = false, // Google provides name
                    navigateToHome = true
                )
            }.onFailure { exception ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = exception.message ?: "Google sign in failed"
                )
            }
        }
    }
}

