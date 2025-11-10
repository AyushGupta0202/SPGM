package spog.krsna.sp_gm.presentation.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import spog.krsna.sp_gm.data.model.GeetaCount
import spog.krsna.sp_gm.data.repository.GeetaRepository

class EditViewModel(
    private val geetaRepository: GeetaRepository,
    initialCounts: GeetaCount
) : ViewModel() {

    private val _state = MutableStateFlow(
        EditState(
            hindiCount = initialCounts.hindi.toString(),
            englishCount = initialCounts.english.toString()
        )
    )
    val state: StateFlow<EditState> = _state.asStateFlow()

    fun handleIntent(intent: EditIntent) {
        when (intent) {
            is EditIntent.UpdateHindiCount -> updateHindiCount(intent.count)
            is EditIntent.UpdateEnglishCount -> updateEnglishCount(intent.count)
            is EditIntent.ConfirmHindiUpdate -> confirmHindiUpdate()
            is EditIntent.ConfirmEnglishUpdate -> confirmEnglishUpdate()
            is EditIntent.ClearHindiCount -> clearHindiCount()
            is EditIntent.ClearEnglishCount -> clearEnglishCount()
            is EditIntent.NavigateBack -> navigateBack()
        }
    }

    private fun updateHindiCount(count: String) {
        val isValid = count.toLongOrNull()?.let { it >= 0 } ?: false
        _state.value = _state.value.copy(
            hindiCount = count,
            isHindiValid = isValid
        )
    }

    private fun updateEnglishCount(count: String) {
        val isValid = count.toLongOrNull()?.let { it >= 0 } ?: false
        _state.value = _state.value.copy(
            englishCount = count,
            isEnglishValid = isValid
        )
    }

    private fun confirmHindiUpdate() {
        val count = _state.value.hindiCount.toLongOrNull()
        if (count != null && count >= 0) {
            _state.value = _state.value.copy(showHindiConfirmation = true)
        }
    }

    private fun confirmEnglishUpdate() {
        val count = _state.value.englishCount.toLongOrNull()
        if (count != null && count >= 0) {
            _state.value = _state.value.copy(showEnglishConfirmation = true)
        }
    }

    fun updateHindiCountConfirmed() {
        val count = _state.value.hindiCount.toLongOrNull() ?: return
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null,
                showHindiConfirmation = false
            )
            try {
                // Only update Hindi count, keep English unchanged
                geetaRepository.updateHindiCount(count)
                _state.value = _state.value.copy(isLoading = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Update failed"
                )
            }
        }
    }

    fun updateEnglishCountConfirmed() {
        val count = _state.value.englishCount.toLongOrNull() ?: return
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null,
                showEnglishConfirmation = false
            )
            try {
                // Only update English count, keep Hindi unchanged
                geetaRepository.updateEnglishCount(count)
                _state.value = _state.value.copy(isLoading = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Update failed"
                )
            }
        }
    }

    private fun clearHindiCount() {
        _state.value = _state.value.copy(
            hindiCount = "0",
            isHindiValid = true
        )
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                geetaRepository.updateHindiCount(0L)
                _state.value = _state.value.copy(isLoading = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Clear failed"
                )
            }
        }
    }

    private fun clearEnglishCount() {
        _state.value = _state.value.copy(
            englishCount = "0",
            isEnglishValid = true
        )
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                geetaRepository.updateEnglishCount(0L)
                _state.value = _state.value.copy(isLoading = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Clear failed"
                )
            }
        }
    }

    fun dismissConfirmation() {
        _state.value = _state.value.copy(
            showHindiConfirmation = false,
            showEnglishConfirmation = false
        )
    }

    private fun navigateBack() {
        _state.value = _state.value.copy(navigateBack = true)
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun clearNavigation() {
        _state.value = _state.value.copy(navigateBack = false)
    }
}

