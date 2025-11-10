package spog.krsna.sp_gm.presentation.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import spog.krsna.sp_gm.data.repository.GeetaRepository

class EditViewModel(
    private val geetaRepository: GeetaRepository
) : ViewModel() {

    private val _state = MutableStateFlow(EditState())
    val state: StateFlow<EditState> = _state.asStateFlow()

    init {
        // Fetch initial counts from repository
        viewModelScope.launch {
            geetaRepository
                .geetaCount
                .onEach { updatedGeetaCount ->
                    _state.update {
                        _state.value.copy(
                            hindiCount = updatedGeetaCount.hindi.toString(),
                            englishCount = updatedGeetaCount.english.toString()

                        )
                    }
                }
                .launchIn(viewModelScope)
        }
    }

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
        val isValid = count.toLongOrNull()?.let { it >= 1 && it <= 10000 } ?: false
        _state.value = _state.value.copy(
            hindiCount = count,
            isHindiValid = isValid
        )
    }

    private fun updateEnglishCount(count: String) {
        val isValid = count.toLongOrNull()?.let { it >= 1 && it <= 10000 } ?: false
        _state.value = _state.value.copy(
            englishCount = count,
            isEnglishValid = isValid
        )
    }

    private fun confirmHindiUpdate() {
        val count = _state.value.hindiCount.toLongOrNull()
        if (count != null && count >= 1) {
            _state.value = _state.value.copy(showHindiConfirmation = true)
        }
    }

    private fun confirmEnglishUpdate() {
        val count = _state.value.englishCount.toLongOrNull()
        if (count != null && count >= 1) {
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
        _state.value = _state.value.copy(showHindiClearConfirmation = true)
    }

    private fun clearEnglishCount() {
        _state.value = _state.value.copy(showEnglishClearConfirmation = true)
    }

    fun confirmHindiClear() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null,
                showHindiClearConfirmation = false
            )
            try {
                // Clear Hindi count (set to 0) in both local and remote storage
                geetaRepository.updateHindiCount(0L)
                _state.value = _state.value.copy(
                    isLoading = false,
                    hindiCount = "0",
                    isHindiValid = false // Disabled because value is 0 (< 1)
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Clear failed"
                )
            }
        }
    }

    fun confirmEnglishClear() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null,
                showEnglishClearConfirmation = false
            )
            try {
                // Clear English count (set to 0) in both local and remote storage
                geetaRepository.updateEnglishCount(0L)
                _state.value = _state.value.copy(
                    isLoading = false,
                    englishCount = "0",
                    isEnglishValid = false // Disabled because value is 0 (< 1)
                )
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
            showEnglishConfirmation = false,
            showHindiClearConfirmation = false,
            showEnglishClearConfirmation = false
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

