package spog.krsna.sp_gm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import spog.krsna.sp_gm.data.repository.AuthRepository
import spog.krsna.sp_gm.data.repository.PledgeRepository
import spog.krsna.sp_gm.presentation.navigation.Screen

class MainViewModel(
    private val authRepository: AuthRepository,
    private val pledgeRepository: PledgeRepository
) : ViewModel() {

    private val _startDestination = MutableStateFlow<String?>(null)
    val startDestination: StateFlow<String?> = _startDestination.asStateFlow()

    init {
        determineStartDestination()
    }

    private fun determineStartDestination() {
        viewModelScope.launch {
            val destination = when {
                authRepository.isUserLoggedIn() || authRepository.shouldSkipAuth() -> {
                    if (pledgeRepository.getPledge() == 0) Screen.Pledge.route
                    else Screen.Home.route
                }
                else -> Screen.Signup.route
            }
            _startDestination.value = destination
        }
    }
}