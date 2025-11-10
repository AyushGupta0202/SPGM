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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import spog.krsna.sp_gm.data.local.GeetaCountPreferences
import spog.krsna.sp_gm.data.model.GeetaCount
import spog.krsna.sp_gm.data.remote.FirebaseGeetaRepository
import spog.krsna.sp_gm.data.repository.GeetaRepository
import spog.krsna.sp_gm.ui.theme.*

@Composable
fun EditScreen(
    initialCounts: GeetaCount,
    onNavigateBack: () -> Unit,
    viewModel: EditViewModel = viewModel(
        factory = EditViewModelFactory(
            GeetaRepository(
                GeetaCountPreferences(LocalContext.current),
                FirebaseGeetaRepository()
            ),
            initialCounts
        )
    )
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.navigateBack) {
        if (state.navigateBack) {
            viewModel.clearNavigation()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { 
                    Text(
                        "Edit Counts",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                navigationIcon = {
                    IconButton(onClick = { viewModel.handleIntent(EditIntent.NavigateBack) }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack, 
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onPrimary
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
                Spacer(modifier = Modifier.height(8.dp))

                // Hindi Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 2.dp,
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(16.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "📖 Bhagavad Geeta Hindi",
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
                                value = state.hindiCount,
                                onValueChange = { viewModel.handleIntent(EditIntent.UpdateHindiCount(it)) },
                                label = { Text("Count") },
                                modifier = Modifier.fillMaxWidth(),
                                isError = state.hindiCount.isNotBlank() && !state.isHindiValid,
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true
                            )
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.handleIntent(EditIntent.ConfirmHindiUpdate) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(56.dp),
                                    enabled = state.isHindiValid,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        "Update",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }
                                
                                OutlinedButton(
                                    onClick = { viewModel.handleIntent(EditIntent.ClearHindiCount) },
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
                                        "Clear",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // English Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 2.dp,
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(16.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "📖 Bhagavad Geeta English",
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
                                value = state.englishCount,
                                onValueChange = { viewModel.handleIntent(EditIntent.UpdateEnglishCount(it)) },
                                label = { Text("Count") },
                                modifier = Modifier.fillMaxWidth(),
                                isError = state.englishCount.isNotBlank() && !state.isEnglishValid,
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true
                            )
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.handleIntent(EditIntent.ConfirmEnglishUpdate) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(56.dp),
                                    enabled = state.isEnglishValid,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        "Update",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }
                                
                                OutlinedButton(
                                    onClick = { viewModel.handleIntent(EditIntent.ClearEnglishCount) },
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
                                        "Clear",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }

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
        AlertDialog(
            onDismissRequest = { viewModel.dismissConfirmation() },
            title = { 
                Text(
                    "Confirm Update",
                    fontWeight = FontWeight.Bold
                ) 
            },
            text = { 
                Text("Update Bhagavad Geeta Hindi count to ${state.hindiCount}?") 
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.updateHindiCountConfirmed() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Confirm", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissConfirmation() }) {
                    Text("Cancel")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    if (state.showEnglishConfirmation) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissConfirmation() },
            title = { 
                Text(
                    "Confirm Update",
                    fontWeight = FontWeight.Bold
                ) 
            },
            text = { 
                Text("Update Bhagavad Geeta English count to ${state.englishCount}?") 
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.updateEnglishCountConfirmed() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Confirm", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissConfirmation() }) {
                    Text("Cancel")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Clear Confirmation Dialogs
    if (state.showHindiClearConfirmation) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissConfirmation() },
            title = { 
                Text(
                    "Clear Count",
                    fontWeight = FontWeight.Bold
                ) 
            },
            text = { 
                Text("Clear Bhagavad Geeta Hindi count to 0? This will remove the count from both local and remote storage.") 
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmHindiClear() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Confirm", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissConfirmation() }) {
                    Text("Cancel")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    if (state.showEnglishClearConfirmation) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissConfirmation() },
            title = { 
                Text(
                    "Clear Count",
                    fontWeight = FontWeight.Bold
                ) 
            },
            text = { 
                Text("Clear Bhagavad Geeta English count to 0? This will remove the count from both local and remote storage.") 
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmEnglishClear() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Confirm", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissConfirmation() }) {
                    Text("Cancel")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

class EditViewModelFactory(
    private val geetaRepository: GeetaRepository,
    private val initialCounts: GeetaCount
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EditViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EditViewModel(geetaRepository, initialCounts) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
