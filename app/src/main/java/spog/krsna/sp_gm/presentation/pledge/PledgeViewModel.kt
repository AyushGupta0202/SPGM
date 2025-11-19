package spog.krsna.sp_gm.presentation.pledge

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import spog.krsna.sp_gm.R
import spog.krsna.sp_gm.data.repository.AuthRepository
import spog.krsna.sp_gm.data.repository.PledgeRepository

class PledgeViewModel(
    private val application: Application,
    private val pledgeRepository: PledgeRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PledgeState())
    val state: StateFlow<PledgeState> = _state.asStateFlow()

    fun handleIntent(intent: PledgeIntent) {
        when (intent) {
            is PledgeIntent.UpdatePledgeAmount -> updatePledgeAmount(intent.amount)
            is PledgeIntent.SubmitPledge -> showConfirmation()
            is PledgeIntent.ConfirmPledge -> confirmPledge()
            is PledgeIntent.DismissConfirmation -> dismissConfirmation()
            is PledgeIntent.ClearNavigation -> clearNavigation()
        }
    }

    private fun updatePledgeAmount(amount: String) {
        val filteredAmount = amount.filter { it.isDigit() }
        val isValid = filteredAmount.isNotBlank() && filteredAmount.toIntOrNull()?.let { it > 0 } == true
        _state.value = _state.value.copy(
            pledgeAmount = filteredAmount,
            isPledgeValid = isValid
        )
    }

    private fun showConfirmation() {
        if (_state.value.isPledgeValid) {
            _state.value = _state.value.copy(showConfirmationDialog = true)
        }
    }

    private fun dismissConfirmation() {
        _state.value = _state.value.copy(showConfirmationDialog = false)
    }

    private fun confirmPledge() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null,
                showConfirmationDialog = false
            )
            
            try {
                val amount = _state.value.pledgeAmount.toInt()
                pledgeRepository.savePledge(amount)
                
                // Save to remote if user is logged in
                if (authRepository.isUserLoggedIn()) {
                    pledgeRepository.savePledgeToRemote(amount)
                }
                
                _state.value = _state.value.copy(
                    isLoading = false,
                    navigateToHome = true
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: application.getString(R.string.failed_to_save_pledge)
                )
            }
        }
    }

    private fun clearNavigation() {
        _state.value = _state.value.copy(navigateToHome = false)
    }
}

