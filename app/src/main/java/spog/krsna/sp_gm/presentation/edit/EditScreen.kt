package spog.krsna.sp_gm.presentation.edit

import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import spog.krsna.sp_gm.data.local.GeetaCountPreferences
import spog.krsna.sp_gm.data.model.GeetaCount
import spog.krsna.sp_gm.data.remote.FirebaseGeetaRepository
import spog.krsna.sp_gm.data.repository.GeetaRepository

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
                title = { Text("Edit Counts") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.handleIntent(EditIntent.NavigateBack) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hindi Card
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Bhagavad Geeta Hindi",
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedTextField(
                        value = state.hindiCount,
                        onValueChange = { viewModel.handleIntent(EditIntent.UpdateHindiCount(it)) },
                        label = { Text("Count") },
                        modifier = Modifier.fillMaxWidth(),
                        isError = state.hindiCount.isNotBlank() && !state.isHindiValid
                    )
                    Button(
                        onClick = { viewModel.handleIntent(EditIntent.ConfirmHindiUpdate) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = state.isHindiValid
                    ) {
                        Text("Update")
                    }
                }
            }

            // English Card
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Bhagavad Geeta English",
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedTextField(
                        value = state.englishCount,
                        onValueChange = { viewModel.handleIntent(EditIntent.UpdateEnglishCount(it)) },
                        label = { Text("Count") },
                        modifier = Modifier.fillMaxWidth(),
                        isError = state.englishCount.isNotBlank() && !state.isEnglishValid
                    )
                    Button(
                        onClick = { viewModel.handleIntent(EditIntent.ConfirmEnglishUpdate) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = state.isEnglishValid
                    ) {
                        Text("Update")
                    }
                }
            }

            if (state.isLoading) {
                CircularProgressIndicator()
            }

            state.error?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }

    // Confirmation Dialogs
    if (state.showHindiConfirmation) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissConfirmation() },
            title = { Text("Confirm Update") },
            text = { Text("Update Bhagavad Geeta Hindi count to ${state.hindiCount}?") },
            confirmButton = {
                TextButton(onClick = { viewModel.updateHindiCountConfirmed() }) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissConfirmation() }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (state.showEnglishConfirmation) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissConfirmation() },
            title = { Text("Confirm Update") },
            text = { Text("Update Bhagavad Geeta English count to ${state.englishCount}?") },
            confirmButton = {
                TextButton(onClick = { viewModel.updateEnglishCountConfirmed() }) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissConfirmation() }) {
                    Text("Cancel")
                }
            }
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

