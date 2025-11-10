package spog.krsna.sp_gm.presentation.signup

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
import spog.krsna.sp_gm.data.repository.GeetaRepository

@Composable
fun SignupScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToName: (String?) -> Unit,
    viewModel: SignupViewModel = viewModel(
        factory = SignupViewModelFactory(
            AuthRepository(LocalContext.current),
            GeetaRepository(
                spog.krsna.sp_gm.data.local.GeetaCountPreferences(LocalContext.current),
                spog.krsna.sp_gm.data.remote.FirebaseGeetaRepository()
            )
        )
    )
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val activity = context as? Activity

    LaunchedEffect(state.navigateToHome) {
        if (state.navigateToHome) {
            viewModel.clearNavigation()
            if (state.needsName) {
                onNavigateToName(null)
            } else {
                onNavigateToHome()
            }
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

    LaunchedEffect(state.isGoogleSignup) {
        if (state.isGoogleSignup && activity != null) {
            val authRepository = AuthRepository(context)
            val signInIntent = authRepository.getGoogleSignInIntent()
            googleSignInLauncher.launch(signInIntent)
            viewModel.clearGoogleSignupState()
        }
    }

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Sign Up") },
                actions = {
                    TextButton(onClick = { viewModel.handleIntent(SignupIntent.Skip) }) {
                        Text("Skip")
                    }
                }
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
            if (state.needsName) {
                NameInputScreen(
                    name = state.name,
                    isNameValid = state.isNameValid,
                    onNameChange = { name ->
                        viewModel.handleIntent(SignupIntent.SaveName(name))
                    },
                    onContinue = {
                        if (state.isNameValid) {
                            viewModel.handleIntent(SignupIntent.NavigateToHome)
                        }
                    }
                )
            } else if (state.verificationId != null) {
                PhoneVerificationScreen(
                    onVerify = { code ->
                        viewModel.handleIntent(SignupIntent.VerifyPhoneCode(code))
                    }
                )
            } else {
                SignupOptionsScreen(
                    isLoading = state.isLoading,
                    error = state.error,
                    onEmailSignup = { email, password ->
                        viewModel.handleIntent(SignupIntent.SignUpWithEmail(email, password))
                    },
                    onPhoneSignup = { phoneNumber ->
                        viewModel.handleIntent(SignupIntent.SignUpWithPhone(phoneNumber))
                        if (activity != null) {
                            viewModel.sendPhoneVerificationCode(phoneNumber, activity)
                        }
                    },
                    onGoogleSignup = {
                        viewModel.handleIntent(SignupIntent.SignUpWithGoogle)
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
fun SignupOptionsScreen(
    isLoading: Boolean,
    error: String?,
    onEmailSignup: (String, String) -> Unit,
    onPhoneSignup: (String) -> Unit,
    onGoogleSignup: () -> Unit,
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
                Text("Sign up with Email")
            }

            Button(
                onClick = { showPhoneForm = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Sign up with Phone")
            }

            Button(
                onClick = onGoogleSignup,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Sign up with Google")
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
                onClick = { onEmailSignup(email, password) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && email.isNotBlank() && password.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Sign Up")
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
                onClick = { onPhoneSignup(phoneNumber) },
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

@Composable
fun NameInputScreen(
    name: String,
    isNameValid: Boolean,
    onNameChange: (String) -> Unit,
    onContinue: () -> Unit
) {
    var localName by remember { mutableStateOf(name) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Enter Your Name", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = localName,
            onValueChange = {
                localName = it
                onNameChange(it)
            },
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth(),
            isError = localName.isNotBlank() && !isNameValid
        )

        Button(
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth(),
            enabled = isNameValid
        ) {
            Text("Continue")
        }
    }
}

class SignupViewModelFactory(
    private val authRepository: AuthRepository,
    private val geetaRepository: GeetaRepository
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SignupViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SignupViewModel(authRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

