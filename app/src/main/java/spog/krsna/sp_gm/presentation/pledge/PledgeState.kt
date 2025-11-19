package spog.krsna.sp_gm.presentation.pledge

data class PledgeState(
    val pledgeAmount: String = "",
    val isPledgeValid: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val showConfirmationDialog: Boolean = false,
    val navigateToHome: Boolean = false
)

