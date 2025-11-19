package spog.krsna.sp_gm.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import spog.krsna.sp_gm.data.repository.AuthRepository
import spog.krsna.sp_gm.data.repository.GitaRepository
import spog.krsna.sp_gm.data.repository.PledgeRepository

class HomeViewModel(
    private val gitaRepository: GitaRepository,
    private val authRepository: AuthRepository,
    private val pledgeRepository: PledgeRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        gitaRepository.totalCounts
            .onEach { count ->
                _state.value = _state.value.copy(gitaCount = count)
            }
            .launchIn(viewModelScope)
        
        pledgeRepository.pledgeAmount
            .onEach { pledge ->
                _state.value = _state.value.copy(pledgeAmount = pledge)
            }
            .launchIn(viewModelScope)
        
        loadUserProfile()
        syncOnLaunch()
    }
    
    private fun loadUserProfile() {
        val profile = authRepository.getCurrentUserProfile()
        val isLoggedIn = authRepository.isUserLoggedIn()
        _state.value = _state.value.copy(
            userProfile = profile,
            isUserLoggedIn = isLoggedIn
        )
    }

    fun handleIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.IncrementHindi -> incrementHindi()
            is HomeIntent.IncrementEnglish -> incrementEnglish()
            is HomeIntent.Sync -> syncOnLaunch()
            is HomeIntent.NavigateToHistory -> navigateToHistory()
            is HomeIntent.NavigateToProfile -> navigateToProfile()
        }
    }

    private fun incrementHindi() {
        viewModelScope.launch {
            try {
                gitaRepository.incrementHindiCount()
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }

    private fun incrementEnglish() {
        viewModelScope.launch {
            try {
                gitaRepository.incrementEnglishCount()
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }

    private fun syncOnLaunch() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                gitaRepository.syncOnAppLaunch()
                _state.value = _state.value.copy(isLoading = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Sync failed"
                )
            }
        }
    }

    private fun navigateToHistory() {
        _state.value = _state.value.copy(navigateToHistory = true)
    }
    
    private fun navigateToProfile() {
        _state.value = _state.value.copy(navigateToProfile = true)
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun clearNavigation() {
        _state.value = _state.value.copy(
            navigateToHistory = false,
            navigateToProfile = false
        )
    }
}

