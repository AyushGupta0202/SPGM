package spog.krsna.sp_gm.data.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import spog.krsna.sp_gm.data.local.GeetaCountPreferences
import spog.krsna.sp_gm.data.model.GeetaCount
import spog.krsna.sp_gm.data.remote.FirebaseGeetaRepository

class GeetaRepository(
    private val localPreferences: GeetaCountPreferences,
    private val remoteRepository: FirebaseGeetaRepository,
    private val coroutineScope: CoroutineScope
) {
    private val _geetaCount = MutableStateFlow(GeetaCount())
    val geetaCount: StateFlow<GeetaCount> = _geetaCount.asStateFlow()

    init {
        coroutineScope.launch {
            localPreferences
                .geetaCount
                .distinctUntilChanged()
                .onEach { updatedGeetaCount ->
                    _geetaCount.update {
                        updatedGeetaCount
                    }
                }
                .launchIn(coroutineScope)
        }
    }

    suspend fun incrementHindiCount() {
        localPreferences.incrementHindiCount()
        remoteRepository.incrementHindiCount()
    }

    suspend fun incrementEnglishCount() {
        localPreferences.incrementEnglishCount()
        remoteRepository.incrementEnglishCount()
    }

    suspend fun setCounts(hindi: Long, english: Long) {
        localPreferences.setCounts(hindi, english)
        remoteRepository.setCounts(hindi, english)
    }

    suspend fun updateHindiCount(count: Long) {
        localPreferences.updateHindiCount(count)
        remoteRepository.updateHindiCount(count)
    }

    suspend fun updateEnglishCount(count: Long) {
        localPreferences.updateEnglishCount(count)
        remoteRepository.updateEnglishCount(count)
    }

    suspend fun sync() {
        val localCounts = geetaCount.first()
        val syncedCounts = remoteRepository.syncFromRemote(localCounts)
        localPreferences.setCounts(syncedCounts.hindi, syncedCounts.english)
        remoteRepository.setCounts(syncedCounts.hindi, syncedCounts.english)
    }
}

