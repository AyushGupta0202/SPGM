package spog.krsna.sp_gm.presentation.edit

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
import spog.krsna.sp_gm.data.repository.GitaRepository

class EditViewModel(
    private val application: Application,
    private val gitaRepository: GitaRepository,
    private val dateKey: Long
) : ViewModel() {

    private val _state = MutableStateFlow(EditState())
    val state: StateFlow<EditState> = _state.asStateFlow()

    init {
        // Load entry for the specific date
        viewModelScope.launch {
            val entry = gitaRepository.getEntryForDate(dateKey)
            _state.value = _state.value.copy(
                hindiCount = entry?.hindi?.toString() ?: "0",
                englishCount = entry?.english?.toString() ?: "0",
                isHindiValid = (entry?.hindi ?: 0) >= 0 && _state.value.hindiCount.toLongOrNull() != entry?.hindi,
                isEnglishValid = (entry?.english ?: 0) >= 0 && _state.value.englishCount.toLongOrNull() != entry?.english
            )
        }
        
        // Observe changes to this entry
        viewModelScope.launch {
            gitaRepository.allEntries
                .onEach { entries ->
                    val entry = entries.find { it.date == dateKey }
                    entry?.let {
                        _state.value = _state.value.copy(
                            hindiCount = it.hindi.toString(),
                            englishCount = it.english.toString(),
                            isHindiValid = it.hindi >= 0 && _state.value.hindiCount.toLongOrNull() != it.hindi,
                            isEnglishValid = it.english >= 0 && _state.value.englishCount.toLongOrNull() != it.english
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
        val isValid = count.toLongOrNull()?.let { it >= 0 && it <= 10000 } ?: false
        _state.value = _state.value.copy(
            hindiCount = count,
            isHindiValid = isValid
        )
    }

    private fun updateEnglishCount(count: String) {
        val isValid = count.toLongOrNull()?.let { it >= 0 && it <= 10000 } ?: false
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
                // Update Hindi count for this specific date
                gitaRepository.updateHindiCountForDate(dateKey, count)
                _state.value = _state.value.copy(isLoading = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: application.getString(R.string.update_failed)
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
                // Update English count for this specific date
                gitaRepository.updateEnglishCountForDate(dateKey, count)
                _state.value = _state.value.copy(isLoading = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: application.getString(R.string.update_failed)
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
                // Clear Hindi count for this date (if total becomes 0, entry will be deleted)
                gitaRepository.clearHindiCountForDate(dateKey)
                _state.value = _state.value.copy(
                    isLoading = false,
                    hindiCount = "0",
                    isHindiValid = true
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: application.getString(R.string.clear_failed)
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
                // Clear English count for this date (if total becomes 0, entry will be deleted)
                gitaRepository.clearEnglishCountForDate(dateKey)
                _state.value = _state.value.copy(
                    isLoading = false,
                    englishCount = "0",
                    isEnglishValid = true
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: application.getString(R.string.clear_failed)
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
