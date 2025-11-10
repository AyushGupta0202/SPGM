package spog.krsna.sp_gm.presentation.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import spog.krsna.sp_gm.data.local.GeetaCountPreferences
import spog.krsna.sp_gm.data.remote.FirebaseGeetaRepository
import spog.krsna.sp_gm.data.repository.GeetaRepository

@Composable
fun HomeScreen(
    onNavigateToEdit: () -> Unit,
    viewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(
            GeetaRepository(
                GeetaCountPreferences(LocalContext.current),
                FirebaseGeetaRepository()
            )
        )
    )
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.navigateToEdit) {
        if (state.navigateToEdit) {
            viewModel.clearNavigation()
            onNavigateToEdit()
        }
    }

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("All glories to Srila Prabhupada!") },
                actions = {
                    IconButton(onClick = { viewModel.handleIntent(HomeIntent.NavigateToEdit) }) {
                        Icon(Icons.Default.Settings, contentDescription = "Edit")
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
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.handleIntent(HomeIntent.IncrementHindi) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            ) {
                Text("Bhagavad Geeta Hindi", style = MaterialTheme.typography.titleLarge)
            }

            Button(
                onClick = { viewModel.handleIntent(HomeIntent.IncrementEnglish) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            ) {
                Text("Bhagavad Geeta English", style = MaterialTheme.typography.titleLarge)
            }

            Spacer(modifier = Modifier.weight(1f))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Bhagavad Geeta Hindi: ${state.geetaCount.hindi}",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Bhagavad Geeta English: ${state.geetaCount.english}",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Total Bhagavad Geetas: ${state.geetaCount.total}",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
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
}

class HomeViewModelFactory(
    private val geetaRepository: GeetaRepository
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(geetaRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

