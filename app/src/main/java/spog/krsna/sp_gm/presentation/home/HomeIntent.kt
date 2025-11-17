package spog.krsna.sp_gm.presentation.home

sealed class HomeIntent {
    object IncrementHindi : HomeIntent()
    object IncrementEnglish : HomeIntent()
    object Sync : HomeIntent()
    object NavigateToHistory : HomeIntent()
    object NavigateToProfile : HomeIntent()
}

