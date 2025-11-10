package spog.krsna.sp_gm.presentation.signup

import android.app.Activity
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import spog.krsna.sp_gm.R
import spog.krsna.sp_gm.data.repository.AuthRepository
import spog.krsna.sp_gm.data.repository.GeetaRepository
import spog.krsna.sp_gm.ui.theme.*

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
                title = { 
                    Text(
                        "Sign Up",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    TextButton(onClick = { viewModel.handleIntent(SignupIntent.Skip) }) {
                        Text(
                            "Skip",
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0.dp)
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                
                // Cover Image
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.bhagavad_geeta_cover),
                            contentDescription = "Bhagavad Gita As It Is",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                
                // Devotional Greeting
                Text(
                    text = "All glories to Srila Prabhupada!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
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
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Skip Consent Dialog
            if (state.showSkipConsentDialog) {
                AlertDialog(
                    onDismissRequest = { viewModel.dismissSkipConsent() },
                    title = { 
                        Text(
                            "Skip Sign Up",
                            fontWeight = FontWeight.Bold
                        ) 
                    },
                    text = { 
                        Text("Are you sure you want to skip signing up? You can sign up later from the profile icon.") 
                    },
                    confirmButton = {
                        Button(
                            onClick = { viewModel.confirmSkip() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text("Yes, Skip", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.dismissSkipConsent() }) {
                            Text("Cancel")
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp)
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
            // Email Signup Button
            Button(
                onClick = { showEmailForm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "📧 Sign up with Email",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Phone Signup Button
            Button(
                onClick = { showPhoneForm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "📱 Sign up with Phone",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Google Signup Button
            Button(
                onClick = onGoogleSignup,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "🔵 Sign up with Google",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else if (showEmailForm) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "Email Sign Up",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        modifier = Modifier.fillMaxWidth(),
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Button(
                        onClick = { onEmailSignup(email, password) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        enabled = !isLoading && email.isNotBlank() && password.isNotBlank(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text("Sign Up", fontWeight = FontWeight.Bold)
                        }
                    }

                    TextButton(onClick = { showEmailForm = false }) {
                        Text("Back")
                    }
                }
            }
        } else if (showPhoneForm) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "Phone Sign Up",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        label = { Text("Phone Number") },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("+1234567890") },
                        shape = RoundedCornerShape(8.dp)
                    )

                    Button(
                        onClick = { onPhoneSignup(phoneNumber) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        enabled = !isLoading && phoneNumber.isNotBlank(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text("Send OTP", fontWeight = FontWeight.Bold)
                        }
                    }

                    TextButton(onClick = { showPhoneForm = false }) {
                        Text("Back")
                    }
                }
            }
        }
    }
}

@Composable
fun PhoneVerificationScreen(
    onVerify: (String) -> Unit
) {
    var code by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Enter OTP",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = code,
                onValueChange = { code = it },
                label = { Text("OTP Code") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )

            Button(
                onClick = { onVerify(code) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = code.isNotBlank(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Verify", fontWeight = FontWeight.Bold)
            }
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

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Enter Your Name",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            OutlinedTextField(
                value = localName,
                onValueChange = {
                    localName = it
                    onNameChange(it)
                },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth(),
                isError = localName.isNotBlank() && !isNameValid,
                shape = RoundedCornerShape(8.dp)
            )

            Button(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = isNameValid,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Continue", fontWeight = FontWeight.Bold)
            }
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
