package spog.krsna.sp_gm.presentation.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import spog.krsna.sp_gm.R
import spog.krsna.sp_gm.ui.theme.*

@Composable
private fun UpdateConfirmationDialog(
    language: String,
    count: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                stringResource(R.string.confirm_update),
                fontWeight = FontWeight.Bold
            ) 
        },
        text = { 
            Text(stringResource(R.string.update_bhagavad_gita_count, language, count)) 
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(stringResource(R.string.confirm), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
private fun ClearConfirmationDialog(
    language: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                stringResource(R.string.clear_count),
                fontWeight = FontWeight.Bold
            ) 
        },
        text = { 
            Text(stringResource(R.string.clear_bhagavad_gita_count, language)) 
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(stringResource(R.string.confirm), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
private fun UpdateCard(
    language: String,
    count: String,
    isValid: Boolean,
    onCountChange: (String) -> Unit,
    onUpdateClick: () -> Unit,
    onClearClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.bhagavad_gita_prefix, language),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                thickness = 2.dp
            )

            OutlinedTextField(
                value = count,
                onValueChange = onCountChange,
                label = { Text(stringResource(R.string.count)) },
                modifier = Modifier.fillMaxWidth(),
                isError = count.isNotBlank() && !isValid,
                shape = RoundedCornerShape(8.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onUpdateClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    enabled = isValid,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        stringResource(R.string.update),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                OutlinedButton(
                    onClick = onClearClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                        brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
                        width = 2.dp
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        stringResource(R.string.clear),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun EditScreen(
    dateKey: Long,
    onNavigateBack: () -> Unit,
    viewModel: EditViewModel = koinViewModel(parameters = { org.koin.core.parameter.parametersOf(dateKey) })
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.navigateBack) {
        if (state.navigateBack) {
            viewModel.clearNavigation()
            onNavigateBack()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0.dp)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Custom back button for edge-to-edge
            IconButton(
                onClick = { viewModel.handleIntent(EditIntent.NavigateBack) },
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(16.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }

            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .padding(top = 36.dp), // Space for back button
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Hindi Card
                UpdateCard(
                    language = stringResource(R.string.hindi_language),
                    count = state.hindiCount,
                    isValid = state.isHindiValid,
                    onCountChange = { viewModel.handleIntent(EditIntent.UpdateHindiCount(it)) },
                    onUpdateClick = { viewModel.handleIntent(EditIntent.ConfirmHindiUpdate) },
                    onClearClick = { viewModel.handleIntent(EditIntent.ClearHindiCount) }
                )

                // English Card
                UpdateCard(
                    language = stringResource(R.string.english_language),
                    count = state.englishCount,
                    isValid = state.isEnglishValid,
                    onCountChange = { viewModel.handleIntent(EditIntent.UpdateEnglishCount(it)) },
                    onUpdateClick = { viewModel.handleIntent(EditIntent.ConfirmEnglishUpdate) },
                    onClearClick = { viewModel.handleIntent(EditIntent.ClearEnglishCount) }
                )

                if (state.isLoading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary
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
        }
    }

    // Confirmation Dialogs
    if (state.showHindiConfirmation) {
        UpdateConfirmationDialog(
            language = stringResource(R.string.hindi_language),
            count = state.hindiCount,
            onConfirm = { viewModel.updateHindiCountConfirmed() },
            onDismiss = { viewModel.dismissConfirmation() }
        )
    }

    if (state.showEnglishConfirmation) {
        UpdateConfirmationDialog(
            language = stringResource(R.string.english_language),
            count = state.englishCount,
            onConfirm = { viewModel.updateEnglishCountConfirmed() },
            onDismiss = { viewModel.dismissConfirmation() }
        )
    }

    // Clear Confirmation Dialogs
    if (state.showHindiClearConfirmation) {
        ClearConfirmationDialog(
            language = stringResource(R.string.hindi_language),
            onConfirm = { viewModel.confirmHindiClear() },
            onDismiss = { viewModel.dismissConfirmation() }
        )
    }

    if (state.showEnglishClearConfirmation) {
        ClearConfirmationDialog(
            language = stringResource(R.string.english_language),
            onConfirm = { viewModel.confirmEnglishClear() },
            onDismiss = { viewModel.dismissConfirmation() }
        )
    }
}
