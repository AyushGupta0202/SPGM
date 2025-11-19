package spog.krsna.sp_gm.presentation.home

sealed class HomeIntent {
    object IncrementHindi : HomeIntent()
    object IncrementEnglish : HomeIntent()
    object Sync : HomeIntent()
    object NavigateToHistory : HomeIntent()
    object NavigateToProfile : HomeIntent()
    object ShowBulkDialog : HomeIntent()
    object DismissBulkDialog : HomeIntent()
    data class UpdateBulkHindi(val amount: String) : HomeIntent()
    data class UpdateBulkEnglish(val amount: String) : HomeIntent()
    object ConfirmBulkDistribution : HomeIntent()
}

