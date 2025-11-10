package spog.krsna.sp_gm.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.koin.androidx.viewmodel.dsl.viewModelOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import spog.krsna.sp_gm.data.local.GeetaCountPreferences
import spog.krsna.sp_gm.data.remote.FirebaseGeetaRepository
import spog.krsna.sp_gm.data.repository.AuthRepository
import spog.krsna.sp_gm.data.repository.GeetaRepository
import spog.krsna.sp_gm.presentation.edit.EditViewModel
import spog.krsna.sp_gm.presentation.home.HomeViewModel
import spog.krsna.sp_gm.presentation.login.LoginViewModel
import spog.krsna.sp_gm.MainViewModel
import spog.krsna.sp_gm.presentation.signup.SignupViewModel

val appModule = module {
    // Singleton: FirebaseFirestore
    single<FirebaseFirestore> {
        FirebaseFirestore.getInstance()
    }
    
    // Singleton: FirebaseAuth
    single<FirebaseAuth> {
        FirebaseAuth.getInstance()
    }
    
    // Singleton: GeetaCountPreferences
    singleOf(::GeetaCountPreferences)

    // Singleton: FirebaseGeetaRepository
    singleOf(::FirebaseGeetaRepository)
    
    // Singleton: AuthRepository
    singleOf(::AuthRepository)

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
    viewModelOf(::MainViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::EditViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::SignupViewModel)
}

