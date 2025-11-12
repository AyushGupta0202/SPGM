package spog.krsna.sp_gm.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import spog.krsna.sp_gm.data.model.GitaDailyEntry
import spog.krsna.sp_gm.data.repository.GitaRepository

class HistoryViewModel(
    private val gitaRepository: GitaRepository
) : ViewModel() {
    private val _state = MutableStateFlow(HistoryState())
    val state: StateFlow<HistoryState> = _state.asStateFlow()
    
    init {
        viewModelScope.launch {
            gitaRepository.allEntries
                .catch { e ->
                    _state.value = _state.value.copy(
                        error = e.message ?: "Error loading entries",
                        isLoading = false
                    )
                }
                .collect { entries ->
                    _state.value = _state.value.copy(
                        entries = entries,
                        isLoading = false,
                        error = null
                    )
                }
        }
    }
    
    fun handleIntent(intent: HistoryIntent) {
        when (intent) {
            is HistoryIntent.NavigateToEdit -> {
                _state.value = _state.value.copy(navigateToEdit = intent.dateKey)
            }
            is HistoryIntent.DeleteEntry -> {
                viewModelScope.launch {
                    try {
                        _state.value = _state.value.copy(isLoading = true, error = null)
                        gitaRepository.deleteEntry(intent.dateKey)
                        _state.value = _state.value.copy(isLoading = false)
                    } catch (e: Exception) {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = e.message ?: "Failed to delete entry"
                        )
                    }
                }
            }
            is HistoryIntent.ClearError -> {
                _state.value = _state.value.copy(error = null)
            }
            is HistoryIntent.ClearNavigation -> {
                _state.value = _state.value.copy(navigateToEdit = null)
            }
        }
    }
}

