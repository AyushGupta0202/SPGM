package spog.krsna.sp_gm.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Represents daily Bhagavad Gita distribution entry
 * Schema: date, hindi bhagavad gita, english bhagavad gita, total of the day
 */
@Entity(tableName = "gita_daily_entries")
data class GitaDailyEntry(
    @PrimaryKey
    val date: Long, // Date in milliseconds (start of day in UTC)
    val hindi: Long = 0,
    val english: Long = 0,
    val hindiLocalTimestamp: Long = 0, // When local hindi was last modified
    val englishLocalTimestamp: Long = 0, // When local english was last modified
    val hindiRemoteTimestamp: Long = 0, // When remote hindi was last modified
    val englishRemoteTimestamp: Long = 0 // When remote english was last modified
) {
    val total: Long
        get() = hindi + english
    
    companion object {
        /**
         * Get date key for today (start of day in UTC)
         */
        fun getTodayDateKey(): Long {
            val calendar = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
            calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
            calendar.set(java.util.Calendar.MINUTE, 0)
            calendar.set(java.util.Calendar.SECOND, 0)
            calendar.set(java.util.Calendar.MILLISECOND, 0)
            return calendar.timeInMillis
        }
        
        /**
         * Get date key for a specific date
         */
        fun getDateKey(date: Date): Long {
            val calendar = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
            calendar.time = date
            calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
            calendar.set(java.util.Calendar.MINUTE, 0)
            calendar.set(java.util.Calendar.SECOND, 0)
            calendar.set(java.util.Calendar.MILLISECOND, 0)
            return calendar.timeInMillis
        }
        
        /**
         * Format date key to readable string
         */
        fun formatDate(dateKey: Long): String {
            val calendar = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
            calendar.timeInMillis = dateKey
            val day = calendar.get(java.util.Calendar.DAY_OF_MONTH)
            val month = calendar.get(java.util.Calendar.MONTH) + 1
            val year = calendar.get(java.util.Calendar.YEAR)
            return String.format("%02d/%02d/%04d", day, month, year)
        }
    }
}

