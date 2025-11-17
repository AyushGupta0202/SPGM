package spog.krsna.sp_gm.presentation.profile

import spog.krsna.sp_gm.data.model.UserProfile

data class ProfileState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val profile: UserProfile? = null,
    val isEditingName: Boolean = false,
    val editedName: String = "",
    val showLogoutConfirmation: Boolean = false,
    val navigateToSignup: Boolean = false
)

