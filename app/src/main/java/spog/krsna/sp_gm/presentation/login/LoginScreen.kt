package spog.krsna.sp_gm.presentation.login

import android.app.Activity
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import spog.krsna.sp_gm.data.repository.AuthRepository

@Composable
fun LoginScreen(
    onNavigateToHome: () -> Unit,
    viewModel: LoginViewModel = viewModel(
        factory = LoginViewModelFactory(AuthRepository(LocalContext.current))
    )
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val activity = context as? Activity

    LaunchedEffect(state.navigateToHome) {
        if (state.navigateToHome) {
            viewModel.clearNavigation()
            onNavigateToHome()
        }
    }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            if (account != null) {
                viewModel.handleGoogleSignIn(account)
            }
        } catch (e: ApiException) {
            // Handle error
        }
    }

    LaunchedEffect(state.isGoogleLogin) {
        if (state.isGoogleLogin && activity != null) {
            val authRepository = AuthRepository(context)
            val signInIntent = authRepository.getGoogleSignInIntent()
            googleSignInLauncher.launch(signInIntent)
            viewModel.clearGoogleLoginState()
        }
    }

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Login") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (state.verificationId != null) {
                PhoneVerificationScreen(
                    onVerify = { code ->
                        viewModel.handleIntent(LoginIntent.VerifyPhoneCode(code))
                    }
                )
            } else {
                LoginOptionsScreen(
                    isLoading = state.isLoading,
                    error = state.error,
                    onEmailLogin = { email, password ->
                        viewModel.handleIntent(LoginIntent.LoginWithEmail(email, password))
                    },
                    onPhoneLogin = { phoneNumber ->
                        viewModel.handleIntent(LoginIntent.LoginWithPhone(phoneNumber))
                        if (activity != null) {
                            viewModel.sendPhoneVerificationCode(phoneNumber, activity)
                        }
                    },
                    onGoogleLogin = {
                        viewModel.handleIntent(LoginIntent.LoginWithGoogle)
                    },
                    onErrorDismiss = { viewModel.clearError() }
                )
            }

            state.error?.let { error ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun LoginOptionsScreen(
    isLoading: Boolean,
    error: String?,
    onEmailLogin: (String, String) -> Unit,
    onPhoneLogin: (String) -> Unit,
    onGoogleLogin: () -> Unit,
    onErrorDismiss: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var showEmailForm by remember { mutableStateOf(false) }
    var showPhoneForm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!showEmailForm && !showPhoneForm) {
            Button(
                onClick = { showEmailForm = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Login with Email")
            }

            Button(
                onClick = { showPhoneForm = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Login with Phone")
            }

            Button(
                onClick = onGoogleLogin,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Login with Google")
            }
        } else if (showEmailForm) {
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
            )

            Button(
                onClick = { onEmailLogin(email, password) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && email.isNotBlank() && password.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Login")
                }
            }

            TextButton(onClick = { showEmailForm = false }) {
                Text("Back")
            }
        } else if (showPhoneForm) {
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("Phone Number") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("+1234567890") }
            )

            Button(
                onClick = { onPhoneLogin(phoneNumber) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && phoneNumber.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Send OTP")
                }
            }

            TextButton(onClick = { showPhoneForm = false }) {
                Text("Back")
            }
        }
    }
}

@Composable
fun PhoneVerificationScreen(
    onVerify: (String) -> Unit
) {
    var code by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Enter OTP", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = code,
            onValueChange = { code = it },
            label = { Text("OTP Code") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { onVerify(code) },
            modifier = Modifier.fillMaxWidth(),
            enabled = code.isNotBlank()
        ) {
            Text("Verify")
        }
    }
}

class LoginViewModelFactory(
    private val authRepository: AuthRepository
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(authRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

