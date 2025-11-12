package spog.krsna.sp_gm.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import spog.krsna.sp_gm.data.model.GitaDailyEntry

@Database(
    entities = [GitaDailyEntry::class],
    version = 1,
    exportSchema = false
)
abstract class GitaDatabase : RoomDatabase() {
    abstract fun gitaDailyDao(): GitaDailyDao
    
    companion object {
        @Volatile
        private var INSTANCE: GitaDatabase? = null
        
        fun getDatabase(context: Context): GitaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GitaDatabase::class.java,
                    "gita_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

