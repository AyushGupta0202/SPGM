package spog.krsna.sp_gm.presentation.login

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

class LoginViewModel(
    private val application: Application,
    private val authRepository: AuthRepository,
    private val gitaRepository: GitaRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    private var verificationId: String? = null
    private var phoneAuthProvider: PhoneAuthProvider.ForceResendingToken? = null

    fun handleIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.LoginWithEmail -> loginWithEmail(intent.email, intent.password)
            is LoginIntent.LoginWithPhone -> loginWithPhone(intent.phoneNumber)
            is LoginIntent.VerifyPhoneCode -> verifyPhoneCode(intent.code)
            is LoginIntent.LoginWithGoogle -> {
                _state.value = _state.value.copy(isGoogleLogin = true)
            }
            is LoginIntent.NavigateToHome -> navigateToHome()
        }
    }

    private fun loginWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, isEmailLogin = true)
            val result = authRepository.signInWithEmail(email, password)
            result.onSuccess {
                // Sync remote data on successful login
                gitaRepository.syncOnLogin()
                _state.value = _state.value.copy(
                    isLoading = false,
                    navigateToHome = true,
                    isEmailLogin = false
                )
            }.onFailure { exception ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = exception.message ?: application.getString(R.string.login_failed),
                    isEmailLogin = false
                )
            }
        }
    }

    private fun loginWithPhone(phoneNumber: String) {
        _state.value = _state.value.copy(isLoading = true, error = null, phoneNumber = phoneNumber, isPhoneLogin = true)
        // Phone verification will be handled in the UI with activity reference
    }
    
    fun sendPhoneVerificationCode(phoneNumber: String, activity: android.app.Activity) {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                viewModelScope.launch {
                    val result = authRepository.signInWithPhoneCredential(credential)
                    result.onSuccess {
                        // Sync remote data on successful login
                        gitaRepository.syncOnLogin()
                        _state.value = _state.value.copy(
                            isLoading = false,
                            navigateToHome = true,
                            isPhoneLogin = false
                        )
                    }.onFailure { exception ->
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = exception.message ?: application.getString(R.string.phone_verification_failed),
                            isPhoneLogin = false
                        )
                    }
                }
            }

            override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: application.getString(R.string.phone_verification_failed),
                    isPhoneLogin = false
                )
            }

            override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                this@LoginViewModel.verificationId = verificationId
                this@LoginViewModel.phoneAuthProvider = token
                _state.value = _state.value.copy(
                    isLoading = false,
                    verificationId = verificationId,
                    isPhoneLogin = false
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
                    // Sync remote data on successful login
                    gitaRepository.syncOnLogin()
                    _state.value = _state.value.copy(
                        isLoading = false,
                        navigateToHome = true
                    )
                }.onFailure { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: application.getString(R.string.code_verification_failed)
                    )
                }
            }
        }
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

    fun clearGoogleLoginState() {
        _state.value = _state.value.copy(isGoogleLogin = false)
    }

    fun getGoogleSignInIntent(): android.content.Intent {
        return authRepository.getGoogleSignInIntent()
    }

    fun handleGoogleSignIn(account: com.google.android.gms.auth.api.signin.GoogleSignInAccount) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val result = authRepository.signInWithGoogle(account)
            result.onSuccess {
                // Sync remote data on successful login
                gitaRepository.syncOnLogin()
                _state.value = _state.value.copy(
                    isLoading = false,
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

