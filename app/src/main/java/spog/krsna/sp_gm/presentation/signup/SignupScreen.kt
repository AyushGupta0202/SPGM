package spog.krsna.sp_gm.presentation.signup

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.activity.compose.BackHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import org.koin.androidx.compose.koinViewModel
import spog.krsna.sp_gm.R

@Composable
fun SignupScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToPledge: () -> Unit,
    onNavigateToName: (String?) -> Unit,
    viewModel: SignupViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity

    // Handle back press to exit application
    BackHandler {
        activity?.finish()
    }

    // Handle navigation to home or name input
    LaunchedEffect(state.navigateToHome) {
        if (state.navigateToHome) {
            viewModel.clearNavigation()
            if (state.needsName) {
                onNavigateToName(null)
            } else {
                // Direct navigation to home (for Google sign-in or after name input)
                onNavigateToHome()
            }
        }
    }
    
    // Handle navigation to pledge on skip
    LaunchedEffect(state.navigateToPledge) {
        if (state.navigateToPledge) {
            viewModel.clearNavigation()
            onNavigateToPledge()
        }
    }

    // Google Sign-In launcher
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
            viewModel.clearError()
            // Error will be shown in state
        }
    }

    // Handle Google sign-in trigger
    LaunchedEffect(state.selectedOption) {
        if (state.selectedOption == SignupOption.GOOGLE && activity != null && !state.isLoading) {
            // Small delay to show the UI before launching
            kotlinx.coroutines.delay(300)
            val signInIntent = viewModel.getGoogleSignInIntent()
            googleSignInLauncher.launch(signInIntent)
        }
    }

    // Handle phone OTP sending after confirmation
    LaunchedEffect(state.showPhoneConfirmationDialog, state.isLoading) {
        if (!state.showPhoneConfirmationDialog && state.isLoading && 
            state.selectedOption == SignupOption.PHONE && 
            state.verificationId == null && activity != null) {
            // Confirmation was accepted, send OTP
            // Phone number will be formatted with +91 in ViewModel
            viewModel.sendPhoneVerificationCode(state.phoneNumber, activity)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0.dp)
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp)
                    .padding(top = 16.dp, bottom = 24.dp)
                    .verticalScroll(rememberScrollState()), // Enable scrolling to prevent UI trim
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.signup),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    TextButton(onClick = { viewModel.handleIntent(SignupIntent.Skip) }) {
                        Text(
                            stringResource(R.string.skip),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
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
                            painter = painterResource(id = R.drawable.bhagavad_gita_cover),
                            contentDescription = stringResource(R.string.bhagavad_gita_as_it_is),
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                
                // Devotional Greeting
                Text(
                    text = stringResource(R.string.all_glories_to_srila_prabhupada),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Main Content
                when {
                    state.needsName -> {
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
                    }
                    state.showOtpScreen -> {
                        OtpEntryScreen(
                            otpCode = state.otpCode,
                            otpError = state.otpError,
                            phoneNumber = state.phoneNumber,
                        isLoading = state.isLoading,
                            onOtpChange = { code ->
                                viewModel.handleIntent(SignupIntent.UpdateOtpCode(code))
                        },
                            onResendOtp = {
                            if (activity != null) {
                                    viewModel.resendOtpWithActivity(activity)
                                }
                            }
                        )
                    }
                    else -> {
                        SignupOptionsScreen(
                            selectedOption = state.selectedOption,
                            phoneNumber = state.phoneNumber,
                            email = state.email,
                            password = state.password,
                            isLoading = state.isLoading,
                            error = state.error,
                            onOptionSelected = { option ->
                                viewModel.handleIntent(SignupIntent.SelectOption(option))
                            },
                            onPhoneNumberChange = { phone ->
                                viewModel.handleIntent(SignupIntent.UpdatePhoneNumber(phone))
                            },
                            onEmailChange = { email ->
                                viewModel.handleIntent(SignupIntent.UpdateEmail(email))
                            },
                            onPasswordChange = { password ->
                                viewModel.handleIntent(SignupIntent.UpdatePassword(password))
                            },
                            onPhoneOtpRequest = {
                                viewModel.handleIntent(SignupIntent.RequestPhoneOtp)
                            },
                            onEmailSignup = {
                                viewModel.handleIntent(
                                    SignupIntent.SignUpWithEmail(state.email, state.password)
                                )
                        },
                        onErrorDismiss = { viewModel.clearError() }
                    )
                    }
                }

                // Error message
                state.error?.let { error ->
                    if (!state.showOtpScreen) {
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
            }

            // Phone Confirmation Dialog
            if (state.showPhoneConfirmationDialog) {
                AlertDialog(
                    onDismissRequest = { 
                        viewModel.handleIntent(SignupIntent.CancelPhoneConfirmation)
                    },
                    title = { 
                        Text(
                            stringResource(R.string.confirm_number),
                            fontWeight = FontWeight.Bold
                        ) 
                    },
                    text = { 
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(stringResource(R.string.we_ll_send_otp_to))
                            Text(
                                "${stringResource(R.string.country_code_plus_91)}${state.phoneNumber}", // Show formatted number in dialog
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { 
                                viewModel.handleIntent(SignupIntent.ConfirmPhoneOtp)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(stringResource(R.string.confirm), fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { 
                                viewModel.handleIntent(SignupIntent.CancelPhoneConfirmation)
                            }
                        ) {
                            Text(stringResource(R.string.cancel))
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp)
                )
            }

            // Skip Consent Dialog
            if (state.showSkipConsentDialog) {
                AlertDialog(
                    onDismissRequest = { viewModel.dismissSkipConsent() },
                    title = { 
                        Text(
                            stringResource(R.string.skip_sign_up),
                            fontWeight = FontWeight.Bold
                        ) 
                    },
                    text = { 
                        Text(stringResource(R.string.skip_sign_up_message)) 
                    },
                    confirmButton = {
                        Button(
                            onClick = { viewModel.confirmSkip() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(stringResource(R.string.yes_skip), fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.dismissSkipConsent() }) {
                            Text(stringResource(R.string.cancel))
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
    selectedOption: SignupOption,
    phoneNumber: String,
    email: String,
    password: String,
    isLoading: Boolean,
    error: String?,
    onOptionSelected: (SignupOption) -> Unit,
    onPhoneNumberChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPhoneOtpRequest: () -> Unit,
    onEmailSignup: () -> Unit,
    onErrorDismiss: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Option Icons Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Phone Icon
            OptionIcon(
                icon = "📱",
                label = stringResource(R.string.phone),
                isSelected = selectedOption == SignupOption.PHONE,
                onClick = { onOptionSelected(SignupOption.PHONE) },
                modifier = Modifier.weight(1f)
            )
            
            // Email Icon
            OptionIcon(
                icon = "📧",
                label = stringResource(R.string.email),
                isSelected = selectedOption == SignupOption.EMAIL,
                onClick = { onOptionSelected(SignupOption.EMAIL) },
                modifier = Modifier.weight(1f)
            )
            
            // Google Icon
            OptionIcon(
                icon = null, // Will use GoogleIcon composable
                label = stringResource(R.string.google),
                isSelected = selectedOption == SignupOption.GOOGLE,
                onClick = { onOptionSelected(SignupOption.GOOGLE) },
                modifier = Modifier.weight(1f),
                isGoogle = true
            )
        }

        // Form based on selected option
        when (selectedOption) {
            SignupOption.PHONE -> {
                PhoneSignupForm(
                    phoneNumber = phoneNumber,
                    isLoading = isLoading,
                    onPhoneNumberChange = onPhoneNumberChange,
                    onSendOtp = onPhoneOtpRequest
                )
            }
            SignupOption.EMAIL -> {
                EmailSignupForm(
                    email = email,
                    password = password,
                    isLoading = isLoading,
                    onEmailChange = onEmailChange,
                    onPasswordChange = onPasswordChange,
                    onSignUp = onEmailSignup
                )
            }
            SignupOption.GOOGLE -> {
                // Google sign-in is handled automatically
                Box(
                modifier = Modifier
                    .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator()
                    } else {
                        Text(
                            stringResource(R.string.opening_google_sign_in),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OptionIcon(
    icon: String?,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isGoogle: Boolean = false
) {
    Card(
        modifier = modifier
            .height(100.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        border = if (isSelected) {
            androidx.compose.foundation.BorderStroke(
                2.dp,
                MaterialTheme.colorScheme.primary
            )
        } else null,
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 8.dp else 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isGoogle) {
                GoogleIcon(
                    modifier = Modifier.size(32.dp)
                )
            } else {
                Text(
                    text = icon ?: "",
                    fontSize = 32.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
fun GoogleIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Google "G" icon using Compose Canvas - simplified Google logo
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasSize = this.size.minDimension
            val centerX = canvasSize / 2
            val centerY = canvasSize / 2
            val radius = canvasSize * 0.35f
            
            // Draw Google Blue circle background
            drawCircle(
                color = Color(0xFF4285F4), // Google Blue
                radius = radius,
                center = Offset(centerX, centerY)
            )
            // White inner circle (creates the "G" shape)
            drawCircle(
                color = Color.White,
                radius = radius * 0.65f,
                center = Offset(centerX, centerY)
            )
            // Blue arc for "G" shape (top and right side)
            drawArc(
                color = Color(0xFF4285F4),
                startAngle = -45f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(centerX - radius, centerY - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = radius * 0.35f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )
            // Horizontal line for "G" (bottom part)
            drawLine(
                color = Color(0xFF4285F4),
                start = Offset(centerX, centerY + radius * 0.65f),
                end = Offset(centerX + radius * 0.5f, centerY + radius * 0.65f),
                strokeWidth = radius * 0.35f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
    }
}

@Composable
fun PhoneSignupForm(
    phoneNumber: String,
    isLoading: Boolean,
    onPhoneNumberChange: (String) -> Unit,
    onSendOtp: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                stringResource(R.string.phone_number),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            OutlinedTextField(
                value = phoneNumber, // Empty by default, no prefilling
                onValueChange = onPhoneNumberChange,
                label = { Text(stringResource(R.string.phone_number)) },
                placeholder = { Text(stringResource(R.string.phone_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(8.dp),
                leadingIcon = {
                    Text(
                        stringResource(R.string.country_code_plus_91),
                        modifier = Modifier.padding(start = 16.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            )

            Button(
                onClick = onSendOtp,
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
                    Text(stringResource(R.string.send_otp), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun EmailSignupForm(
    email: String,
    password: String,
    isLoading: Boolean,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSignUp: () -> Unit
) {
            Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp), // Add bottom padding to prevent UI trim
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
            modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        stringResource(R.string.email_signup),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    OutlinedTextField(
                        value = email,
                onValueChange = onEmailChange,
                        label = { Text(stringResource(R.string.email)) },
                        modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(8.dp)
                    )

                    OutlinedTextField(
                        value = password,
                onValueChange = onPasswordChange,
                        label = { Text(stringResource(R.string.password)) },
                        modifier = Modifier.fillMaxWidth(),
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Button(
                onClick = onSignUp,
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
                            Text(stringResource(R.string.sign_up_button), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun OtpEntryScreen(
    otpCode: String,
    otpError: Boolean,
    phoneNumber: String,
    isLoading: Boolean,
    onOtpChange: (String) -> Unit,
    onResendOtp: () -> Unit
) {
    val focusRequesters = remember { List(6) { FocusRequester() } }
    val keyboardController = LocalSoftwareKeyboardController.current

    // Auto-focus first box when screen appears
    LaunchedEffect(Unit) {
        focusRequesters[0].requestFocus()
    }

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
                stringResource(R.string.enter_otp),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                stringResource(R.string.otp_sent_to, phoneNumber),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // OTP Boxes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(6) { index ->
                    val char = otpCode.getOrNull(index)?.toString() ?: ""
                    OutlinedTextField(
                        value = char,
                        onValueChange = { newValue ->
                            // Only allow single digit
                            val digit = newValue.filter { it.isDigit() }.take(1)
                            if (digit.isNotEmpty() || newValue.isEmpty()) {
                                // Build new OTP code
                                val currentCode = otpCode.padEnd(6, ' ').toCharArray()
                                if (digit.isNotEmpty()) {
                                    currentCode[index] = digit[0]
                                } else {
                                    // Clear from this position onwards
                                    for (i in index until 6) {
                                        currentCode[i] = ' '
                                    }
                                }
                                val newCode = String(currentCode).trimEnd()
                                onOtpChange(newCode)
                                
                                // Auto-focus next box if digit entered
                                if (digit.isNotEmpty() && index < 5) {
                                    focusRequesters[index + 1].requestFocus()
                                }
                            }
                        },
                modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .focusRequester(focusRequesters[index]),
                        textStyle = MaterialTheme.typography.headlineMedium.copy(
                            textAlign = TextAlign.Center
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        keyboardActions = KeyboardActions(
                            onDone = { keyboardController?.hide() }
                        ),
                        singleLine = true,
                        maxLines = 1,
                        shape = RoundedCornerShape(8.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = if (otpError) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            unfocusedContainerColor = if (otpError) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            focusedTextColor = if (otpError) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        ),
                        isError = otpError
                    )
                }
            }

            if (otpError) {
                Text(
                    stringResource(R.string.invalid_otp),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (isLoading) {
                CircularProgressIndicator()
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onResendOtp,
                enabled = !isLoading
            ) {
                Text(stringResource(R.string.resend_otp))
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
                stringResource(R.string.enter_your_name),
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
                label = { Text(stringResource(R.string.name)) },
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
                Text(stringResource(R.string.continue_button), fontWeight = FontWeight.Bold)
            }
        }
    }
}
