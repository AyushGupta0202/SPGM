package spog.krsna.sp_gm.presentation.profile

sealed class ProfileIntent {
    object StartEditingName : ProfileIntent()
    data class UpdateEditedName(val name: String) : ProfileIntent()
    object SaveName : ProfileIntent()
    object CancelEditingName : ProfileIntent()
    object RequestLogout : ProfileIntent()
    object ConfirmLogout : ProfileIntent()
    object DismissLogoutConfirmation : ProfileIntent()
    object ClearNavigation : ProfileIntent()
}

