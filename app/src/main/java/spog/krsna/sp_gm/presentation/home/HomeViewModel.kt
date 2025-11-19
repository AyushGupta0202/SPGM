package spog.krsna.sp_gm.presentation.home

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import spog.krsna.sp_gm.R
import spog.krsna.sp_gm.data.repository.AuthRepository
import spog.krsna.sp_gm.data.repository.GitaRepository
import spog.krsna.sp_gm.data.repository.PledgeRepository

class HomeViewModel(
    private val application: Application,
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
            is HomeIntent.ShowBulkDialog -> showBulkDialog()
            is HomeIntent.DismissBulkDialog -> dismissBulkDialog()
            is HomeIntent.UpdateBulkHindi -> updateBulkHindi(intent.amount)
            is HomeIntent.UpdateBulkEnglish -> updateBulkEnglish(intent.amount)
            is HomeIntent.ConfirmBulkDistribution -> confirmBulkDistribution()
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
                    error = e.message ?: application.getString(R.string.sync_failed)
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
    
    private fun showBulkDialog() {
        _state.value = _state.value.copy(
            showBulkDialog = true,
            bulkHindiAmount = "",
            bulkEnglishAmount = "",
            isBulkValid = false,
            bulkValidationError = null,
            error = null
        )
    }
    
    private fun dismissBulkDialog() {
        _state.value = _state.value.copy(
            showBulkDialog = false,
            bulkHindiAmount = "",
            bulkEnglishAmount = "",
            isBulkValid = false,
            bulkValidationError = null
        )
    }
    
    private fun updateBulkHindi(amount: String) {
        val filteredAmount = amount.filter { it.isDigit() }.take(6) // Max 999,999
        _state.value = _state.value.copy(
            bulkHindiAmount = filteredAmount
        )
        validateBulkInput()
    }
    
    private fun updateBulkEnglish(amount: String) {
        val filteredAmount = amount.filter { it.isDigit() }.take(6) // Max 999,999
        _state.value = _state.value.copy(
            bulkEnglishAmount = filteredAmount
        )
        validateBulkInput()
    }
    
    private fun validateBulkInput() {
        val hindi = _state.value.bulkHindiAmount
        val english = _state.value.bulkEnglishAmount
        
        // Edge case: Both empty
        if (hindi.isBlank() && english.isBlank()) {
            _state.value = _state.value.copy(
                isBulkValid = false,
                bulkValidationError = null
            )
            return
        }
        
        val hindiNum = hindi.toIntOrNull() ?: 0
        val englishNum = english.toIntOrNull() ?: 0
        
        // Edge case: Both zero
        if (hindiNum == 0 && englishNum == 0) {
            _state.value = _state.value.copy(
                isBulkValid = false,
                bulkValidationError = application.getString(R.string.at_least_one_quantity_greater_than_zero)
            )
            return
        }
        
        // Edge case: One field has invalid value
        if ((hindi.isNotBlank() && hindiNum <= 0) || (english.isNotBlank() && englishNum <= 0)) {
            _state.value = _state.value.copy(
                isBulkValid = false,
                bulkValidationError = application.getString(R.string.quantities_must_be_positive)
            )
            return
        }
        
        // Valid: At least one positive number
        _state.value = _state.value.copy(
            isBulkValid = true,
            bulkValidationError = null
        )
    }
    
    private fun confirmBulkDistribution() {
        if (!_state.value.isBulkValid) {
            _state.value = _state.value.copy(
                bulkValidationError = application.getString(R.string.please_enter_at_least_one_valid_quantity)
            )
            return
        }
        
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true, 
                error = null,
                bulkValidationError = null
            )
            try {
                val hindiAmount = _state.value.bulkHindiAmount.toIntOrNull() ?: 0
                val englishAmount = _state.value.bulkEnglishAmount.toIntOrNull() ?: 0
                
                // Final validation before repository call
                if (hindiAmount == 0 && englishAmount == 0) {
                    throw IllegalArgumentException(application.getString(R.string.at_least_one_quantity_greater_than_zero))
                }
                
                if (hindiAmount < 0 || englishAmount < 0) {
                    throw IllegalArgumentException(application.getString(R.string.quantities_cannot_be_negative))
                }
                
                gitaRepository.bulkIncrementCount(hindiAmount, englishAmount)
                
                _state.value = _state.value.copy(
                    isLoading = false,
                    showBulkDialog = false,
                    bulkHindiAmount = "",
                    bulkEnglishAmount = "",
                    isBulkValid = false,
                    bulkValidationError = null
                )
            } catch (e: IllegalArgumentException) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    bulkValidationError = e.message ?: application.getString(R.string.invalid_input)
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: application.getString(R.string.bulk_distribution_failed)
                )
            }
        }
    }
}

