package spog.krsna.sp_gm.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import spog.krsna.sp_gm.data.model.GeetaCount

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "geeta_count_prefs")

class GeetaCountPreferences(private val context: Context) {
    companion object {
        private val HINDI_COUNT_KEY = longPreferencesKey("hindi_count")
        private val ENGLISH_COUNT_KEY = longPreferencesKey("english_count")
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
}

