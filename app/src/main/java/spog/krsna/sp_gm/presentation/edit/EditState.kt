package spog.krsna.sp_gm.presentation.edit

data class EditState(
    val hindiCount: String = "",
    val englishCount: String = "",
    val isHindiValid: Boolean = false,
    val isEnglishValid: Boolean = false,
    val showHindiConfirmation: Boolean = false,
    val showEnglishConfirmation: Boolean = false,
    val showHindiClearConfirmation: Boolean = false,
    val showEnglishClearConfirmation: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val navigateBack: Boolean = false
)

