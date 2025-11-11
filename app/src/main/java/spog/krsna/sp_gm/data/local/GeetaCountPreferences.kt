package spog.krsna.sp_gm.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import spog.krsna.sp_gm.data.model.GeetaCount
import spog.krsna.sp_gm.data.model.GeetaCountWithTimestamps

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "geeta_count_prefs")

class GeetaCountPreferences(private val context: Context) {
    companion object {
        private val HINDI_COUNT_KEY = longPreferencesKey("hindi_count")
        private val ENGLISH_COUNT_KEY = longPreferencesKey("english_count")
        private val HINDI_LOCAL_TIMESTAMP_KEY = longPreferencesKey("hindi_local_timestamp")
        private val ENGLISH_LOCAL_TIMESTAMP_KEY = longPreferencesKey("english_local_timestamp")
    }

    val geetaCount: Flow<GeetaCount> = context.dataStore.data.map { preferences ->
        GeetaCount(
            hindi = preferences[HINDI_COUNT_KEY] ?: 0L,
            english = preferences[ENGLISH_COUNT_KEY] ?: 0L
        )
    }

    suspend fun updateHindiCount(count: Long) {
        context.dataStore.edit { preferences ->
            preferences[HINDI_COUNT_KEY] = count
        }
    }

    suspend fun updateEnglishCount(count: Long) {
        context.dataStore.edit { preferences ->
            preferences[ENGLISH_COUNT_KEY] = count
        }
    }

    suspend fun incrementHindiCount() {
        context.dataStore.edit { preferences ->
            val current = preferences[HINDI_COUNT_KEY] ?: 0L
            preferences[HINDI_COUNT_KEY] = current + 1
        }
    }

    suspend fun incrementEnglishCount() {
        context.dataStore.edit { preferences ->
            val current = preferences[ENGLISH_COUNT_KEY] ?: 0L
            preferences[ENGLISH_COUNT_KEY] = current + 1
        }
    }

    suspend fun setCounts(hindi: Long, english: Long) {
        context.dataStore.edit { preferences ->
            preferences[HINDI_COUNT_KEY] = hindi
            preferences[ENGLISH_COUNT_KEY] = english
        }
    }

    // Timestamp getters
    suspend fun getHindiLocalTimestamp(): Long {
        return context.dataStore.data.map { preferences ->
            preferences[HINDI_LOCAL_TIMESTAMP_KEY] ?: 0L
        }.first()
    }

    suspend fun getEnglishLocalTimestamp(): Long {
        return context.dataStore.data.map { preferences ->
            preferences[ENGLISH_LOCAL_TIMESTAMP_KEY] ?: 0L
        }.first()
    }

    suspend fun getGeetaCountWithTimestamps(): GeetaCountWithTimestamps {
        return context.dataStore.data.map { preferences ->
            GeetaCountWithTimestamps(
                hindi = preferences[HINDI_COUNT_KEY] ?: 0L,
                english = preferences[ENGLISH_COUNT_KEY] ?: 0L,
                hindiLocalTimestamp = preferences[HINDI_LOCAL_TIMESTAMP_KEY] ?: 0L,
                englishLocalTimestamp = preferences[ENGLISH_LOCAL_TIMESTAMP_KEY] ?: 0L
            )
        }.first()
    }

    // Timestamp setters
    suspend fun updateHindiLocalTimestamp(timestamp: Long) {
        context.dataStore.edit { preferences ->
            preferences[HINDI_LOCAL_TIMESTAMP_KEY] = timestamp
        }
    }

    suspend fun updateEnglishLocalTimestamp(timestamp: Long) {
        context.dataStore.edit { preferences ->
            preferences[ENGLISH_LOCAL_TIMESTAMP_KEY] = timestamp
        }
    }

    suspend fun updateHindiCountWithTimestamp(count: Long, timestamp: Long) {
        context.dataStore.edit { preferences ->
            preferences[HINDI_COUNT_KEY] = count
            preferences[HINDI_LOCAL_TIMESTAMP_KEY] = timestamp
        }
    }

    suspend fun updateEnglishCountWithTimestamp(count: Long, timestamp: Long) {
        context.dataStore.edit { preferences ->
            preferences[ENGLISH_COUNT_KEY] = count
            preferences[ENGLISH_LOCAL_TIMESTAMP_KEY] = timestamp
        }
    }

    suspend fun incrementHindiCountWithTimestamp() {
        val currentTime = System.currentTimeMillis()
        context.dataStore.edit { preferences ->
            val current = preferences[HINDI_COUNT_KEY] ?: 0L
            preferences[HINDI_COUNT_KEY] = current + 1
            preferences[HINDI_LOCAL_TIMESTAMP_KEY] = currentTime
        }
    }

    suspend fun incrementEnglishCountWithTimestamp() {
        val currentTime = System.currentTimeMillis()
        context.dataStore.edit { preferences ->
            val current = preferences[ENGLISH_COUNT_KEY] ?: 0L
            preferences[ENGLISH_COUNT_KEY] = current + 1
            preferences[ENGLISH_LOCAL_TIMESTAMP_KEY] = currentTime
        }
    }

    suspend fun setCountsWithTimestamps(
        hindi: Long,
        english: Long,
        hindiTimestamp: Long,
        englishTimestamp: Long
    ) {
        context.dataStore.edit { preferences ->
            preferences[HINDI_COUNT_KEY] = hindi
            preferences[ENGLISH_COUNT_KEY] = english
            preferences[HINDI_LOCAL_TIMESTAMP_KEY] = hindiTimestamp
            preferences[ENGLISH_LOCAL_TIMESTAMP_KEY] = englishTimestamp
        }
    }

    suspend fun clear() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}

