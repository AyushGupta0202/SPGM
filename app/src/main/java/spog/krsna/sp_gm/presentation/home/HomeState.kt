package spog.krsna.sp_gm.presentation.home

import spog.krsna.sp_gm.data.model.GitaCount

data class HomeState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val gitaCount: GitaCount = GitaCount(),
    val navigateToHistory: Boolean = false
)

