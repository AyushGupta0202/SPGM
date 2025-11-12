package spog.krsna.sp_gm.presentation.history

sealed class HistoryIntent {
    data class NavigateToEdit(val dateKey: Long) : HistoryIntent()
    data class DeleteEntry(val dateKey: Long) : HistoryIntent()
    object ClearError : HistoryIntent()
    object ClearNavigation : HistoryIntent()
}

