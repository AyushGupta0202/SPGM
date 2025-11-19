package spog.krsna.sp_gm.presentation.profile

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import spog.krsna.sp_gm.R
import spog.krsna.sp_gm.data.repository.AuthRepository

class ProfileViewModel(
    private val application: Application,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    init {
        loadProfile()
    }

    fun handleIntent(intent: ProfileIntent) {
        when (intent) {
            is ProfileIntent.StartEditingName -> startEditingName()
            is ProfileIntent.UpdateEditedName -> updateEditedName(intent.name)
            is ProfileIntent.SaveName -> saveName()
            is ProfileIntent.CancelEditingName -> cancelEditingName()
            is ProfileIntent.RequestLogout -> requestLogout()
            is ProfileIntent.ConfirmLogout -> confirmLogout()
            is ProfileIntent.DismissLogoutConfirmation -> dismissLogoutConfirmation()
            is ProfileIntent.ClearNavigation -> clearNavigation()
        }
    }

    private fun loadProfile() {
        val profile = authRepository.getCurrentUserProfile()
        _state.value = _state.value.copy(profile = profile)
    }

    private fun startEditingName() {
        val currentName = _state.value.profile?.name ?: ""
        _state.value = _state.value.copy(
            isEditingName = true,
            editedName = currentName
        )
    }

    private fun updateEditedName(name: String) {
        _state.value = _state.value.copy(editedName = name)
    }

    private fun saveName() {
        val newName = _state.value.editedName.trim()
        
        // Validate name
        if (newName.length < 2) {
            _state.value = _state.value.copy(error = application.getString(R.string.name_must_be_at_least_2_characters))
            return
        }
        
        if (newName.length > 50) {
            _state.value = _state.value.copy(error = application.getString(R.string.name_must_be_less_than_50_characters))
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val result = authRepository.updateUserName(newName)
            
            result.onSuccess {
                val updatedProfile = authRepository.getCurrentUserProfile()
                _state.value = _state.value.copy(
                    isLoading = false,
                    profile = updatedProfile,
                    isEditingName = false,
                    editedName = ""
                )
            }.onFailure { exception ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = exception.message ?: application.getString(R.string.failed_to_update_name)
                )
            }
        }
    }

    private fun cancelEditingName() {
        _state.value = _state.value.copy(
            isEditingName = false,
            editedName = "",
            error = null
        )
    }

    private fun requestLogout() {
        _state.value = _state.value.copy(showLogoutConfirmation = true)
    }

    private fun confirmLogout() {
        authRepository.signOut()
        _state.value = _state.value.copy(
            showLogoutConfirmation = false,
            navigateToSignup = true
        )
    }

    private fun dismissLogoutConfirmation() {
        _state.value = _state.value.copy(showLogoutConfirmation = false)
    }

    private fun clearNavigation() {
        _state.value = _state.value.copy(navigateToSignup = false)
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}

