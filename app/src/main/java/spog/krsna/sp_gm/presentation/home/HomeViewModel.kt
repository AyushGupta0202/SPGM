package spog.krsna.sp_gm.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import spog.krsna.sp_gm.data.repository.GeetaRepository

class HomeViewModel(
    private val geetaRepository: GeetaRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        geetaRepository.geetaCount
            .onEach { count ->
                _state.value = _state.value.copy(geetaCount = count)
            }
            .launchIn(viewModelScope)

        sync()
    }

    fun handleIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.IncrementHindi -> incrementHindi()
            is HomeIntent.IncrementEnglish -> incrementEnglish()
            is HomeIntent.Sync -> sync()
            is HomeIntent.NavigateToEdit -> navigateToEdit()
        }
    }

    private fun incrementHindi() {
        viewModelScope.launch {
            try {
                geetaRepository.incrementHindiCount()
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }

    private fun incrementEnglish() {
        viewModelScope.launch {
            try {
                geetaRepository.incrementEnglishCount()
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }

    private fun sync() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                geetaRepository.sync()
                _state.value = _state.value.copy(isLoading = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Sync failed"
                )
            }
        }
    }

    private fun navigateToEdit() {
        _state.value = _state.value.copy(navigateToEdit = true)
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun clearNavigation() {
        _state.value = _state.value.copy(navigateToEdit = false)
    }
}

