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
import spog.krsna.sp_gm.data.model.GeetaCountWithTimestamps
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
        localPreferences.incrementHindiCountWithTimestamp()
        remoteRepository.incrementHindiCountWithTimestamp()
    }

    suspend fun incrementEnglishCount() {
        localPreferences.incrementEnglishCountWithTimestamp()
        remoteRepository.incrementEnglishCountWithTimestamp()
    }

    suspend fun setCounts(hindi: Long, english: Long) {
        val currentTime = System.currentTimeMillis()
        localPreferences.setCountsWithTimestamps(hindi, english, currentTime, currentTime)
        remoteRepository.setCountsWithTimestamps(hindi, english)
    }

    suspend fun updateHindiCount(count: Long) {
        val currentTime = System.currentTimeMillis()
        localPreferences.updateHindiCountWithTimestamp(count, currentTime)
        remoteRepository.updateHindiCountWithTimestamp(count)
    }

    suspend fun updateEnglishCount(count: Long) {
        val currentTime = System.currentTimeMillis()
        localPreferences.updateEnglishCountWithTimestamp(count, currentTime)
        remoteRepository.updateEnglishCountWithTimestamp(count)
    }

    /**
     * Smart sync: Compare timestamps per field and sync accordingly
     * Rules:
     * - remote > local → update local
     * - local > remote → update remote
     * - remote == local → do nothing
     */
    suspend fun sync() {
        try {
            // Get local data with timestamps
            val local = localPreferences.getGeetaCountWithTimestamps()
            
            // Get remote data with timestamps
            val remote = remoteRepository.getCountsWithTimestamps() ?: run {
                // No remote data - push local if it exists
                if (local.hindi > 0 || local.english > 0) {
                    val currentTime = System.currentTimeMillis()
                    remoteRepository.setCountsWithTimestamps(
                        local.hindi,
                        local.english,
                        updateHindiTimestamp = local.hindiLocalTimestamp > 0,
                        updateEnglishTimestamp = local.englishLocalTimestamp > 0
                    )
                }
                return
            }

            // Sync Hindi field
            syncHindiField(local, remote)
            
            // Sync English field
            syncEnglishField(local, remote)
        } catch (e: Exception) {
            // Handle sync errors gracefully
            // Log error for debugging
            e.printStackTrace()
        }
    }

    /**
     * Validate timestamp is reasonable (not negative, not too far in future)
     */
    private fun isValidTimestamp(timestamp: Long): Boolean {
        val now = System.currentTimeMillis()
        // Allow timestamps up to 1 hour in the future (for clock skew tolerance)
        return timestamp > 0 && timestamp <= now + 3600000
    }

    /**
     * Sync hindi field based on timestamp comparison
     */
    private suspend fun syncHindiField(
        local: GeetaCountWithTimestamps,
        remote: FirebaseGeetaRepository.RemoteGeetaCountWithTimestamps
    ) {
        var localTs = local.hindiLocalTimestamp
        var remoteTs = remote.hindiRemoteTimestamp

        // Validate timestamps - reset invalid ones
        if (!isValidTimestamp(localTs)) {
            localTs = System.currentTimeMillis()
        }
        if (!isValidTimestamp(remoteTs)) {
            remoteTs = 0L // Treat as missing
        }

        when {
            // Remote is newer: pull remote
            remoteTs > localTs -> {
                localPreferences.updateHindiCountWithTimestamp(
                    remote.hindi,
                    remoteTs
                )
            }
            // Local is newer: push local
            localTs > remoteTs -> {
                remoteRepository.updateHindiCountWithTimestamp(local.hindi)
                // After pushing, update local timestamp to match remote (will be set on next sync)
                // For now, we keep local timestamp as is
            }
            // Equal: do nothing (already in sync)
            else -> {
                // Timestamps are equal - values should be same, no sync needed
            }
        }
    }

    /**
     * Sync english field based on timestamp comparison
     */
    private suspend fun syncEnglishField(
        local: GeetaCountWithTimestamps,
        remote: FirebaseGeetaRepository.RemoteGeetaCountWithTimestamps
    ) {
        var localTs = local.englishLocalTimestamp
        var remoteTs = remote.englishRemoteTimestamp

        // Validate timestamps - reset invalid ones
        if (!isValidTimestamp(localTs)) {
            localTs = System.currentTimeMillis()
        }
        if (!isValidTimestamp(remoteTs)) {
            remoteTs = 0L // Treat as missing
        }

        when {
            // Remote is newer: pull remote
            remoteTs > localTs -> {
                localPreferences.updateEnglishCountWithTimestamp(
                    remote.english,
                    remoteTs
                )
            }
            // Local is newer: push local
            localTs > remoteTs -> {
                remoteRepository.updateEnglishCountWithTimestamp(local.english)
                // After pushing, update local timestamp to match remote (will be set on next sync)
                // For now, we keep local timestamp as is
            }
            // Equal: do nothing (already in sync)
            else -> {
                // Timestamps are equal - values should be same, no sync needed
            }
        }
    }

    /**
     * Sync on login: Pull remote data and initialize local storage
     */
    suspend fun syncOnLogin() {
        try {
            val remote = remoteRepository.getCountsWithTimestamps()
            
            if (remote != null) {
                // Pull remote data and set local timestamps to match remote
                localPreferences.setCountsWithTimestamps(
                    hindi = remote.hindi,
                    english = remote.english,
                    hindiTimestamp = remote.hindiRemoteTimestamp,
                    englishTimestamp = remote.englishRemoteTimestamp
                )
            } else {
                // No remote data - initialize with zeros
                val currentTime = System.currentTimeMillis()
                localPreferences.setCountsWithTimestamps(0, 0, currentTime, currentTime)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Clear local data on logout
     */
    suspend fun clearOnLogout() {
        localPreferences.clear()
    }

    /**
     * Legacy sync method (kept for backward compatibility)
     * @deprecated Use sync() instead
     */
    @Deprecated("Use sync() instead", ReplaceWith("sync()"))
    suspend fun syncLegacy() {
        val localCounts = geetaCount.first()
        val syncedCounts = remoteRepository.syncFromRemote(localCounts)
        localPreferences.setCounts(syncedCounts.hindi, syncedCounts.english)
        remoteRepository.setCounts(syncedCounts.hindi, syncedCounts.english)
    }
}

