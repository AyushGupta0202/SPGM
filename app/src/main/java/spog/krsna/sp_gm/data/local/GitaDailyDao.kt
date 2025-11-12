package spog.krsna.sp_gm.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import spog.krsna.sp_gm.data.model.GitaDailyEntry

@Dao
interface GitaDailyDao {
    @Query("SELECT * FROM gita_daily_entries ORDER BY date DESC")
    fun getAllEntriesFlow(): Flow<List<GitaDailyEntry>>
    
    @Query("SELECT * FROM gita_daily_entries ORDER BY date DESC")
    suspend fun getAllEntries(): List<GitaDailyEntry>
    
    @Query("SELECT * FROM gita_daily_entries WHERE date = :dateKey LIMIT 1")
    suspend fun getEntryByDate(dateKey: Long): GitaDailyEntry?
    
    @Query("SELECT * FROM gita_daily_entries WHERE date = :dateKey LIMIT 1")
    fun getEntryByDateFlow(dateKey: Long): Flow<GitaDailyEntry?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: GitaDailyEntry)
    
    @Update
    suspend fun updateEntry(entry: GitaDailyEntry)
    
    @Delete
    suspend fun deleteEntry(entry: GitaDailyEntry)
    
    @Query("DELETE FROM gita_daily_entries WHERE date = :dateKey")
    suspend fun deleteEntryByDate(dateKey: Long)
    
    @Query("SELECT SUM(hindi) as hindi, SUM(english) as english FROM gita_daily_entries")
    suspend fun getTotalCounts(): TotalCounts?
    
    @Query("SELECT SUM(hindi) as hindi, SUM(english) as english FROM gita_daily_entries")
    fun getTotalCountsFlow(): Flow<TotalCounts?>
    
    data class TotalCounts(
        val hindi: Long?,
        val english: Long?
    ) {
        val total: Long
            get() = (hindi ?: 0L) + (english ?: 0L)
    }
}

