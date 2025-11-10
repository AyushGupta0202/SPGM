package spog.krsna.sp_gm.presentation.edit

sealed class EditIntent {
    data class UpdateHindiCount(val count: String) : EditIntent()
    data class UpdateEnglishCount(val count: String) : EditIntent()
    object ConfirmHindiUpdate : EditIntent()
    object ConfirmEnglishUpdate : EditIntent()
    object ClearHindiCount : EditIntent()
    object ClearEnglishCount : EditIntent()
    object NavigateBack : EditIntent()
}

