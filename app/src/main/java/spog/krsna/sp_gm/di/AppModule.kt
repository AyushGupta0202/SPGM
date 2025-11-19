package spog.krsna.sp_gm.di

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.androidx.viewmodel.dsl.viewModelOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import spog.krsna.sp_gm.data.local.GitaDatabase
import spog.krsna.sp_gm.data.local.GitaDailyDao
import spog.krsna.sp_gm.data.local.PledgePreferences
import spog.krsna.sp_gm.data.local.UserProfilePreferences
import spog.krsna.sp_gm.data.remote.FirebaseGitaRepository
import spog.krsna.sp_gm.data.repository.AuthRepository
import spog.krsna.sp_gm.data.repository.GitaRepository
import spog.krsna.sp_gm.data.repository.PledgeRepository
import spog.krsna.sp_gm.presentation.edit.EditViewModel
import spog.krsna.sp_gm.presentation.history.HistoryViewModel
import spog.krsna.sp_gm.presentation.home.HomeViewModel
import spog.krsna.sp_gm.presentation.login.LoginViewModel
import spog.krsna.sp_gm.presentation.pledge.PledgeViewModel
import spog.krsna.sp_gm.presentation.profile.ProfileViewModel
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
    
    // Singleton: UserProfilePreferences
    single<UserProfilePreferences> {
        UserProfilePreferences(androidContext())
    }
    
    // Singleton: PledgePreferences
    single<PledgePreferences> {
        PledgePreferences(androidContext())
    }
    
    // Singleton: AuthRepository
    single<AuthRepository> {
        AuthRepository(
            context = androidContext(),
            profilePreferences = get<UserProfilePreferences>()
        )
    }
    
    // Singleton: PledgeRepository
    single<PledgeRepository> {
        PledgeRepository(
            pledgePreferences = get<PledgePreferences>(),
            auth = get<FirebaseAuth>(),
            firestore = get<FirebaseFirestore>()
        )
    }

    // CoroutineScope for repositories
    single<CoroutineScope> {
        CoroutineScope(SupervisorJob())
    }
    
    // Room Database
    single<GitaDatabase> {
        GitaDatabase.getDatabase(androidContext())
    }
    
    // GitaDailyDao
    single<GitaDailyDao> {
        get<GitaDatabase>().gitaDailyDao()
    }
    
    // Singleton: FirebaseGitaRepository
    singleOf(::FirebaseGitaRepository)
    
    // Singleton: GitaRepository
    single {
        GitaRepository(
            gitaDailyDao = get<GitaDailyDao>(),
            remoteRepository = get<FirebaseGitaRepository>(),
            authRepository = get<AuthRepository>(),
            coroutineScope = get<CoroutineScope>()
        )
    }
    
    // ViewModels
    viewModelOf(::MainViewModel)
    viewModel {
        HomeViewModel(
            application = androidContext() as android.app.Application,
            gitaRepository = get(),
            authRepository = get(),
            pledgeRepository = get()
        )
    }
    viewModel {
        HistoryViewModel(
            application = androidContext() as android.app.Application,
            gitaRepository = get()
        )
    }
    viewModel {
        PledgeViewModel(
            application = androidContext() as android.app.Application,
            pledgeRepository = get(),
            authRepository = get()
        )
    }
    viewModel {
        ProfileViewModel(
            application = androidContext() as android.app.Application,
            authRepository = get()
        )
    }
    viewModel { params ->
        val dateKey: Long = params.get<Long>()
        EditViewModel(
            application = androidContext() as android.app.Application,
            gitaRepository = get(),
            dateKey = dateKey
        )
    }
    viewModel {
        LoginViewModel(
            application = androidContext() as android.app.Application,
            authRepository = get(),
            gitaRepository = get()
        )
    }
    viewModel {
        SignupViewModel(
            application = androidContext() as android.app.Application,
            authRepository = get(),
            gitaRepository = get(),
            pledgeRepository = get()
        )
    }
}

