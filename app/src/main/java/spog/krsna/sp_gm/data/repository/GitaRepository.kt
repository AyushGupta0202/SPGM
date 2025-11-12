package spog.krsna.sp_gm.data.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import spog.krsna.sp_gm.data.local.GitaDailyDao
import spog.krsna.sp_gm.data.model.GitaCount
import spog.krsna.sp_gm.data.model.GitaDailyEntry
import spog.krsna.sp_gm.data.remote.FirebaseGitaRepository

class GitaRepository(
    private val gitaDailyDao: GitaDailyDao,
    private val remoteRepository: FirebaseGitaRepository,
    private val coroutineScope: CoroutineScope
) {
    // Flow of all daily entries
    val allEntries: Flow<List<GitaDailyEntry>> = gitaDailyDao.getAllEntriesFlow()
    
    // Flow of total counts (sum of all days)
    val totalCounts: Flow<GitaCount> = gitaDailyDao.getTotalCountsFlow()
        .map { counts ->
            GitaCount(
                hindi = counts?.hindi ?: 0L,
                english = counts?.english ?: 0L
            )
        }
    
    /**
     * Increment Hindi count for today
     */
    suspend fun incrementHindiCount() {
        val todayKey = GitaDailyEntry.getTodayDateKey()
        val currentTime = System.currentTimeMillis()
        
        val existingEntry = gitaDailyDao.getEntryByDate(todayKey)
        if (existingEntry != null) {
            val updatedEntry = existingEntry.copy(
                hindi = existingEntry.hindi + 1,
                hindiLocalTimestamp = currentTime
            )
            gitaDailyDao.updateEntry(updatedEntry)
            // Sync to remote
            remoteRepository.updateDailyEntry(updatedEntry)
        } else {
            val newEntry = GitaDailyEntry(
                date = todayKey,
                hindi = 1,
                english = 0,
                hindiLocalTimestamp = currentTime,
                englishLocalTimestamp = 0,
                hindiRemoteTimestamp = 0,
                englishRemoteTimestamp = 0
            )
            gitaDailyDao.insertEntry(newEntry)
            // Sync to remote
            remoteRepository.setDailyEntry(newEntry)
        }
    }
    
    /**
     * Increment English count for today
     */
    suspend fun incrementEnglishCount() {
        val todayKey = GitaDailyEntry.getTodayDateKey()
        val currentTime = System.currentTimeMillis()
        
        val existingEntry = gitaDailyDao.getEntryByDate(todayKey)
        if (existingEntry != null) {
            val updatedEntry = existingEntry.copy(
                english = existingEntry.english + 1,
                englishLocalTimestamp = currentTime
            )
            gitaDailyDao.updateEntry(updatedEntry)
            // Sync to remote
            remoteRepository.updateDailyEntry(updatedEntry)
        } else {
            val newEntry = GitaDailyEntry(
                date = todayKey,
                hindi = 0,
                english = 1,
                hindiLocalTimestamp = 0,
                englishLocalTimestamp = currentTime,
                hindiRemoteTimestamp = 0,
                englishRemoteTimestamp = 0
            )
            gitaDailyDao.insertEntry(newEntry)
            // Sync to remote
            remoteRepository.setDailyEntry(newEntry)
        }
    }
    
    /**
     * Update Hindi count for a specific date
     */
    suspend fun updateHindiCountForDate(dateKey: Long, count: Long) {
        val currentTime = System.currentTimeMillis()
        val existingEntry = gitaDailyDao.getEntryByDate(dateKey)
        
        if (existingEntry != null) {
            val updatedEntry = existingEntry.copy(
                hindi = count,
                hindiLocalTimestamp = currentTime
            )
            gitaDailyDao.updateEntry(updatedEntry)
            // Sync to remote
            remoteRepository.updateDailyEntry(updatedEntry)
        } else {
            val newEntry = GitaDailyEntry(
                date = dateKey,
                hindi = count,
                english = 0,
                hindiLocalTimestamp = currentTime,
                englishLocalTimestamp = 0,
                hindiRemoteTimestamp = 0,
                englishRemoteTimestamp = 0
            )
            gitaDailyDao.insertEntry(newEntry)
            // Sync to remote
            remoteRepository.setDailyEntry(newEntry)
        }
    }
    
    /**
     * Update English count for a specific date
     */
    suspend fun updateEnglishCountForDate(dateKey: Long, count: Long) {
        val currentTime = System.currentTimeMillis()
        val existingEntry = gitaDailyDao.getEntryByDate(dateKey)
        
        if (existingEntry != null) {
            val updatedEntry = existingEntry.copy(
                english = count,
                englishLocalTimestamp = currentTime
            )
            gitaDailyDao.updateEntry(updatedEntry)
            // Sync to remote
            remoteRepository.updateDailyEntry(updatedEntry)
        } else {
            val newEntry = GitaDailyEntry(
                date = dateKey,
                hindi = 0,
                english = count,
                hindiLocalTimestamp = 0,
                englishLocalTimestamp = currentTime,
                hindiRemoteTimestamp = 0,
                englishRemoteTimestamp = 0
            )
            gitaDailyDao.insertEntry(newEntry)
            // Sync to remote
            remoteRepository.setDailyEntry(newEntry)
        }
    }
    
    /**
     * Clear (set to 0) Hindi count for a specific date
     * If total becomes 0, delete the entry
     */
    suspend fun clearHindiCountForDate(dateKey: Long) {
        val existingEntry = gitaDailyDao.getEntryByDate(dateKey)
        if (existingEntry != null) {
            val updatedEntry = existingEntry.copy(
                hindi = 0,
                hindiLocalTimestamp = System.currentTimeMillis()
            )
            
            // If total is 0 after clearing, delete the entry
            if (updatedEntry.total == 0L) {
                gitaDailyDao.deleteEntry(updatedEntry)
                // Delete from remote
                remoteRepository.deleteDailyEntry(dateKey)
            } else {
                gitaDailyDao.updateEntry(updatedEntry)
                // Sync to remote
                remoteRepository.updateDailyEntry(updatedEntry)
            }
        }
    }
    
    /**
     * Clear (set to 0) English count for a specific date
     * If total becomes 0, delete the entry
     */
    suspend fun clearEnglishCountForDate(dateKey: Long) {
        val existingEntry = gitaDailyDao.getEntryByDate(dateKey)
        if (existingEntry != null) {
            val updatedEntry = existingEntry.copy(
                english = 0,
                englishLocalTimestamp = System.currentTimeMillis()
            )
            
            // If total is 0 after clearing, delete the entry
            if (updatedEntry.total == 0L) {
                gitaDailyDao.deleteEntry(updatedEntry)
                // Delete from remote
                remoteRepository.deleteDailyEntry(dateKey)
            } else {
                gitaDailyDao.updateEntry(updatedEntry)
                // Sync to remote
                remoteRepository.updateDailyEntry(updatedEntry)
            }
        }
    }
    
    /**
     * Delete an entire daily entry
     */
    suspend fun deleteEntry(dateKey: Long) {
        gitaDailyDao.deleteEntryByDate(dateKey)
        // Delete from remote
        remoteRepository.deleteDailyEntry(dateKey)
    }
    
    /**
     * Get entry for a specific date
     */
    suspend fun getEntryForDate(dateKey: Long): GitaDailyEntry? {
        return gitaDailyDao.getEntryByDate(dateKey)
    }
    
    /**
     * Sync all entries with remote (timestamp-based per entry per field)
     */
    suspend fun sync() {
        try {
            val localEntries = gitaDailyDao.getAllEntries()
            val remoteEntries = remoteRepository.getAllDailyEntries()
            
            // Create maps for easier lookup
            val localMap = localEntries.associateBy { it.date }
            val remoteMap = remoteEntries.associateBy { it.date }
            
            // Get all unique dates
            val allDates = (localMap.keys + remoteMap.keys).toSet()
            
            for (date in allDates) {
                val local = localMap[date]
                val remote = remoteMap[date]
                
                when {
                    local == null && remote != null -> {
                        // Only remote exists - pull it
                        gitaDailyDao.insertEntry(remote)
                    }
                    local != null && remote == null -> {
                        // Only local exists - push it
                        remoteRepository.setDailyEntry(local)
                    }
                    local != null && remote != null -> {
                        // Both exist - sync per field
                        syncEntry(local, remote)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * Sync a single entry based on timestamps per field
     */
    private suspend fun syncEntry(
        local: GitaDailyEntry,
        remote: GitaDailyEntry
    ) {
        var updatedLocal = local
        
        // Sync Hindi field
        when {
            remote.hindiRemoteTimestamp > local.hindiLocalTimestamp -> {
                // Remote is newer - pull hindi
                updatedLocal = updatedLocal.copy(
                    hindi = remote.hindi,
                    hindiLocalTimestamp = remote.hindiRemoteTimestamp
                )
            }
            local.hindiLocalTimestamp > remote.hindiRemoteTimestamp -> {
                // Local is newer - push hindi
                remoteRepository.updateDailyEntry(
                    updatedLocal.copy(hindiRemoteTimestamp = local.hindiLocalTimestamp)
                )
            }
        }
        
        // Sync English field
        when {
            remote.englishRemoteTimestamp > local.englishLocalTimestamp -> {
                // Remote is newer - pull english
                updatedLocal = updatedLocal.copy(
                    english = remote.english,
                    englishLocalTimestamp = remote.englishRemoteTimestamp
                )
            }
            local.englishLocalTimestamp > remote.englishRemoteTimestamp -> {
                // Local is newer - push english
                remoteRepository.updateDailyEntry(
                    updatedLocal.copy(englishRemoteTimestamp = local.englishLocalTimestamp)
                )
            }
        }
        
        // Update local if changed
        if (updatedLocal != local) {
            gitaDailyDao.updateEntry(updatedLocal)
        }
    }
    
    /**
     * Sync on login: Pull all remote entries
     */
    suspend fun syncOnLogin() {
        try {
            val remoteEntries = remoteRepository.getAllDailyEntries()
            // Clear local and replace with remote
            val localEntries = gitaDailyDao.getAllEntries()
            for (entry in localEntries) {
                gitaDailyDao.deleteEntry(entry)
            }
            for (entry in remoteEntries) {
                gitaDailyDao.insertEntry(entry)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * Clear all local data on logout
     */
    suspend fun clearOnLogout() {
        val allEntries = gitaDailyDao.getAllEntries()
        for (entry in allEntries) {
            gitaDailyDao.deleteEntry(entry)
        }
    }
}

