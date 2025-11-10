package spog.krsna.sp_gm.di

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidApplication
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import spog.krsna.sp_gm.data.local.GeetaCountPreferences
import spog.krsna.sp_gm.data.remote.FirebaseGeetaRepository
import spog.krsna.sp_gm.data.repository.AuthRepository
import spog.krsna.sp_gm.data.repository.GeetaRepository
import spog.krsna.sp_gm.presentation.edit.EditViewModel
import spog.krsna.sp_gm.presentation.home.HomeViewModel
import spog.krsna.sp_gm.presentation.login.LoginViewModel
import spog.krsna.sp_gm.presentation.signup.SignupViewModel

val appModule = module {
    // Singleton: GeetaCountPreferences
    single {
        GeetaCountPreferences(androidApplication())
    }
    
    // Singleton: FirebaseGeetaRepository
    singleOf(::FirebaseGeetaRepository)
    
    // Singleton: AuthRepository
    single {
        AuthRepository(androidContext())
    }
    
    // CoroutineScope for GeetaRepository
    single<CoroutineScope> {
        CoroutineScope(SupervisorJob())
    }
    
    // Singleton: GeetaRepository
    single {
        GeetaRepository(
            localPreferences = get<GeetaCountPreferences>(),
            remoteRepository = get<FirebaseGeetaRepository>(),
            coroutineScope = get<CoroutineScope>()
        )
    }
    
    // ViewModels
    viewModel { HomeViewModel(get<GeetaRepository>()) }
    viewModel { params ->
        EditViewModel(
            geetaRepository = get<GeetaRepository>(),
            initialCounts = params.get<spog.krsna.sp_gm.data.model.GeetaCount>()
        )
    }
    viewModel { LoginViewModel(get<AuthRepository>()) }
    viewModel { SignupViewModel(get<AuthRepository>()) }
}

