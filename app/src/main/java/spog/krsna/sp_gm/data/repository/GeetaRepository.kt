package spog.krsna.sp_gm.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import spog.krsna.sp_gm.data.local.GeetaCountPreferences
import spog.krsna.sp_gm.data.model.GeetaCount
import spog.krsna.sp_gm.data.remote.FirebaseGeetaRepository

class GeetaRepository(
    private val localPreferences: GeetaCountPreferences,
    private val remoteRepository: FirebaseGeetaRepository
) {
    val geetaCount: Flow<GeetaCount> = localPreferences.geetaCount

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

