package spog.krsna.sp_gm.data.repository

import android.util.Log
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
    private val authRepository: AuthRepository,
    private val coroutineScope: CoroutineScope
) {
    
    /**
     * Check if user is logged in before ANY Firebase operation
     */
    private fun isUserLoggedIn(): Boolean {
        return authRepository.isUserLoggedIn()
    }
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
            
            // ONLY sync to remote if user is logged in
            if (isUserLoggedIn()) {
                try {
                    remoteRepository.updateDailyEntry(updatedEntry)
                } catch (e: Exception) {
                    Log.e("GitaRepository", "Failed to sync hindi increment", e)
                }
            }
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
            
            // ONLY sync to remote if user is logged in
            if (isUserLoggedIn()) {
                try {
                    remoteRepository.setDailyEntry(newEntry)
                } catch (e: Exception) {
                    Log.e("GitaRepository", "Failed to sync new hindi entry", e)
                }
            }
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
            
            // ONLY sync to remote if user is logged in
            if (isUserLoggedIn()) {
                try {
                    remoteRepository.updateDailyEntry(updatedEntry)
                } catch (e: Exception) {
                    Log.e("GitaRepository", "Failed to sync english increment", e)
                }
            }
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
            
            // ONLY sync to remote if user is logged in
            if (isUserLoggedIn()) {
                try {
                    remoteRepository.setDailyEntry(newEntry)
                } catch (e: Exception) {
                    Log.e("GitaRepository", "Failed to sync new english entry", e)
                }
            }
        }
    }
    
    /**
     * Bulk increment - adds separate counts for Hindi and English for today
     */
    suspend fun bulkIncrementCount(hindiAmount: Int, englishAmount: Int) {
        if (hindiAmount < 0 || englishAmount < 0) {
            throw IllegalArgumentException("Amounts cannot be negative")
        }
        
        if (hindiAmount == 0 && englishAmount == 0) {
            throw IllegalArgumentException("At least one amount must be greater than 0")
        }
        
        val todayKey = GitaDailyEntry.getTodayDateKey()
        val currentTime = System.currentTimeMillis()
        
        val existingEntry = gitaDailyDao.getEntryByDate(todayKey)
        if (existingEntry != null) {
            val updatedEntry = existingEntry.copy(
                hindi = existingEntry.hindi + hindiAmount,
                english = existingEntry.english + englishAmount,
                hindiLocalTimestamp = if (hindiAmount > 0) currentTime else existingEntry.hindiLocalTimestamp,
                englishLocalTimestamp = if (englishAmount > 0) currentTime else existingEntry.englishLocalTimestamp
            )
            gitaDailyDao.updateEntry(updatedEntry)
            
            // ONLY sync to remote if user is logged in
            if (isUserLoggedIn()) {
                try {
                    remoteRepository.updateDailyEntry(updatedEntry)
                } catch (e: Exception) {
                    Log.e("GitaRepository", "Failed to sync bulk increment", e)
                }
            }
        } else {
            val newEntry = GitaDailyEntry(
                date = todayKey,
                hindi = hindiAmount.toLong(),
                english = englishAmount.toLong(),
                hindiLocalTimestamp = if (hindiAmount > 0) currentTime else 0,
                englishLocalTimestamp = if (englishAmount > 0) currentTime else 0,
                hindiRemoteTimestamp = 0,
                englishRemoteTimestamp = 0
            )
            gitaDailyDao.insertEntry(newEntry)
            
            // ONLY sync to remote if user is logged in
            if (isUserLoggedIn()) {
                try {
                    remoteRepository.setDailyEntry(newEntry)
                } catch (e: Exception) {
                    Log.e("GitaRepository", "Failed to sync new bulk entry", e)
                }
            }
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
            
            // ONLY sync to remote if user is logged in
            if (isUserLoggedIn()) {
                try {
                    remoteRepository.updateDailyEntry(updatedEntry)
                } catch (e: Exception) {
                    Log.e("GitaRepository", "Failed to sync hindi update", e)
                }
            }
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
            
            // ONLY sync to remote if user is logged in
            if (isUserLoggedIn()) {
                try {
                    remoteRepository.setDailyEntry(newEntry)
                } catch (e: Exception) {
                    Log.e("GitaRepository", "Failed to sync new hindi entry", e)
                }
            }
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
            
            // ONLY sync to remote if user is logged in
            if (isUserLoggedIn()) {
                try {
                    remoteRepository.updateDailyEntry(updatedEntry)
                } catch (e: Exception) {
                    Log.e("GitaRepository", "Failed to sync english update", e)
                }
            }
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
            
            // ONLY sync to remote if user is logged in
            if (isUserLoggedIn()) {
                try {
                    remoteRepository.setDailyEntry(newEntry)
                } catch (e: Exception) {
                    Log.e("GitaRepository", "Failed to sync new english entry", e)
                }
            }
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
                
                // ONLY delete from remote if user is logged in
                if (isUserLoggedIn()) {
                    try {
                        remoteRepository.deleteDailyEntry(dateKey)
                    } catch (e: Exception) {
                        Log.e("GitaRepository", "Failed to delete from remote", e)
                    }
                }
            } else {
                gitaDailyDao.updateEntry(updatedEntry)
                
                // ONLY sync to remote if user is logged in
                if (isUserLoggedIn()) {
                    try {
                        remoteRepository.updateDailyEntry(updatedEntry)
                    } catch (e: Exception) {
                        Log.e("GitaRepository", "Failed to sync hindi clear", e)
                    }
                }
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
                
                // ONLY delete from remote if user is logged in
                if (isUserLoggedIn()) {
                    try {
                        remoteRepository.deleteDailyEntry(dateKey)
                    } catch (e: Exception) {
                        Log.e("GitaRepository", "Failed to delete from remote", e)
                    }
                }
            } else {
                gitaDailyDao.updateEntry(updatedEntry)
                
                // ONLY sync to remote if user is logged in
                if (isUserLoggedIn()) {
                    try {
                        remoteRepository.updateDailyEntry(updatedEntry)
                    } catch (e: Exception) {
                        Log.e("GitaRepository", "Failed to sync english clear", e)
                    }
                }
            }
        }
    }
    
    /**
     * Delete an entire daily entry
     */
    suspend fun deleteEntry(dateKey: Long) {
        gitaDailyDao.deleteEntryByDate(dateKey)
        
        // ONLY delete from remote if user is logged in
        if (isUserLoggedIn()) {
            try {
                remoteRepository.deleteDailyEntry(dateKey)
            } catch (e: Exception) {
                Log.e("GitaRepository", "Failed to delete from remote", e)
            }
        }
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
     * Sync on login: Push ALL local data to Firebase first, then merge with remote
     * This is called ONLY when user logs in or signs up
     */
    suspend fun syncOnLogin() {
        if (!isUserLoggedIn()) {
            Log.w("GitaRepository", "syncOnLogin called but user is not logged in")
            return
        }
        
        try {
            // 1. Get all local entries (created while logged out)
            val localEntries = gitaDailyDao.getAllEntries()
            
            // 2. Push ALL local entries to Firebase
            if (localEntries.isNotEmpty()) {
                Log.d("GitaRepository", "Pushing ${localEntries.size} local entries to Firebase")
                localEntries.forEach { entry ->
                    try {
                        remoteRepository.setDailyEntry(entry)
                    } catch (e: Exception) {
                        Log.e("GitaRepository", "Failed to push entry: ${entry.date}", e)
                    }
                }
            }
            
            // 3. Get remote entries (might have data from previous sessions)
            val remoteEntries = remoteRepository.getAllDailyEntries()
            
            // 4. If remote has data, merge with local
            if (remoteEntries.isNotEmpty()) {
                Log.d("GitaRepository", "Merging with ${remoteEntries.size} remote entries")
                mergeLocalAndRemote(localEntries, remoteEntries)
            }
            
            // 5. Final sync to ensure consistency
            syncOnAppLaunch()
        } catch (e: Exception) {
            Log.e("GitaRepository", "syncOnLogin failed", e)
        }
    }
    
    /**
     * Sync on app launch: Only for logged in users
     * This is called on every app launch
     */
    suspend fun syncOnAppLaunch() {
        // ONLY proceed if user is logged in
        if (!isUserLoggedIn()) {
            Log.d("GitaRepository", "Skipping sync - user is logged out")
            return
        }
        
        try {
            Log.d("GitaRepository", "Starting app launch sync")
            // Get both local and remote
            val localEntries = gitaDailyDao.getAllEntries()
            val remoteEntries = remoteRepository.getAllDailyEntries()
            
            // Merge and update both sides
            mergeLocalAndRemote(localEntries, remoteEntries)
            Log.d("GitaRepository", "App launch sync completed")
        } catch (e: Exception) {
            Log.e("GitaRepository", "syncOnAppLaunch failed", e)
        }
    }
    
    /**
     * Merge local and remote entries using timestamp-based per-field comparison
     */
    private suspend fun mergeLocalAndRemote(
        localEntries: List<GitaDailyEntry>,
        remoteEntries: List<GitaDailyEntry>
    ) {
        // Create maps for easier lookup
        val localMap = localEntries.associateBy { it.date }
        val remoteMap = remoteEntries.associateBy { it.date }
        
        // Get all unique dates
        val allDates = (localMap.keys + remoteMap.keys).toSet()
        
        Log.d("GitaRepository", "Merging ${allDates.size} unique dates")
        
        for (date in allDates) {
            val local = localMap[date]
            val remote = remoteMap[date]
            
            when {
                // Case 1: Only local exists → Push to remote
                local != null && remote == null -> {
                    try {
                        remoteRepository.setDailyEntry(local)
                        Log.d("GitaRepository", "Pushed local entry for date: $date")
                    } catch (e: Exception) {
                        Log.e("GitaRepository", "Failed to push entry for date: $date", e)
                    }
                }
                
                // Case 2: Only remote exists → Pull to local
                local == null && remote != null -> {
                    try {
                        gitaDailyDao.insertEntry(remote)
                        Log.d("GitaRepository", "Pulled remote entry for date: $date")
                    } catch (e: Exception) {
                        Log.e("GitaRepository", "Failed to pull entry for date: $date", e)
                    }
                }
                
                // Case 3: Both exist → Merge per field
                local != null && remote != null -> {
                    val merged = mergeEntries(local, remote)
                    
                    // Update both if changed
                    if (merged != local) {
                        try {
                            gitaDailyDao.updateEntry(merged)
                            Log.d("GitaRepository", "Updated local entry for date: $date")
                        } catch (e: Exception) {
                            Log.e("GitaRepository", "Failed to update local for date: $date", e)
                        }
                    }
                    if (merged != remote) {
                        try {
                            remoteRepository.updateDailyEntry(merged)
                            Log.d("GitaRepository", "Updated remote entry for date: $date")
                        } catch (e: Exception) {
                            Log.e("GitaRepository", "Failed to update remote for date: $date", e)
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Merge two entries based on timestamps per field
     */
    private fun mergeEntries(local: GitaDailyEntry, remote: GitaDailyEntry): GitaDailyEntry {
        // For Hindi field
        val hindi = when {
            remote.hindiRemoteTimestamp > local.hindiLocalTimestamp -> remote.hindi
            local.hindiLocalTimestamp > remote.hindiRemoteTimestamp -> local.hindi
            else -> maxOf(local.hindi, remote.hindi) // If equal, take max (safety)
        }
        
        // For English field
        val english = when {
            remote.englishRemoteTimestamp > local.englishLocalTimestamp -> remote.english
            local.englishLocalTimestamp > remote.englishRemoteTimestamp -> local.english
            else -> maxOf(local.english, remote.english) // If equal, take max (safety)
        }
        
        // Update timestamps to max of both
        val hindiTs = maxOf(local.hindiLocalTimestamp, remote.hindiRemoteTimestamp)
        val englishTs = maxOf(local.englishLocalTimestamp, remote.englishRemoteTimestamp)
        
        return local.copy(
            hindi = hindi,
            english = english,
            hindiLocalTimestamp = hindiTs,
            englishLocalTimestamp = englishTs,
            hindiRemoteTimestamp = hindiTs,
            englishRemoteTimestamp = englishTs
        )
    }
    
    /**
     * Clear all local data on logout
     * IMPORTANT: According to new requirements, we DON'T clear local data
     * User can continue using the app in guest mode with their data
     */
    suspend fun clearOnLogout() {
        // DO NOT clear local data - user keeps their data
        // Only the profile is cleared by AuthRepository
        Log.d("GitaRepository", "clearOnLogout called - keeping local data")
    }
}

