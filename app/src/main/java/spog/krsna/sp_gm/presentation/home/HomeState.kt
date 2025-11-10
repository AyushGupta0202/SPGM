package spog.krsna.sp_gm.presentation.home

import spog.krsna.sp_gm.data.model.GeetaCount

data class HomeState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val geetaCount: GeetaCount = GeetaCount(),
    val navigateToEdit: Boolean = false
)

