package spog.krsna.sp_gm.presentation.history

import spog.krsna.sp_gm.data.model.GitaDailyEntry

data class HistoryState(
    val entries: List<GitaDailyEntry> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val navigateToEdit: Long? = null // dateKey to edit
)

