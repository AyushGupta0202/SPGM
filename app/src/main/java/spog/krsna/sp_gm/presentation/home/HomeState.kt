package spog.krsna.sp_gm.presentation.home

import spog.krsna.sp_gm.data.model.GitaCount
import spog.krsna.sp_gm.data.model.UserProfile

data class HomeState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val gitaCount: GitaCount = GitaCount(),
    val pledgeAmount: Int = 0,
    val userProfile: UserProfile? = null,
    val isUserLoggedIn: Boolean = false,
    val navigateToHistory: Boolean = false,
    val navigateToProfile: Boolean = false,
    val showBulkDialog: Boolean = false,
    val bulkHindiAmount: String = "",
    val bulkEnglishAmount: String = "",
    val isBulkValid: Boolean = false,
    val bulkValidationError: String? = null
)

