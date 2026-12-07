package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.shinobiDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "shinobi_academy_prefs"
)

class ShinobiProgressRepository(private val context: Context) {

    private object Keys {
        val MASTERED_JUTSU = stringSetPreferencesKey("mastered_jutsu_ids")
        val COMPLETED_DRAWINGS = stringSetPreferencesKey("completed_drawing_ids")
    }

    val masteredJutsuIds: Flow<Set<String>> = context.shinobiDataStore.data.map { prefs ->
        prefs[Keys.MASTERED_JUTSU] ?: emptySet()
    }

    val completedDrawingIds: Flow<Set<String>> = context.shinobiDataStore.data.map { prefs ->
        prefs[Keys.COMPLETED_DRAWINGS] ?: emptySet()
    }

    suspend fun markJutsuMastered(jutsuId: String) {
        context.shinobiDataStore.edit { prefs ->
            val current = prefs[Keys.MASTERED_JUTSU] ?: emptySet()
            prefs[Keys.MASTERED_JUTSU] = current + jutsuId
        }
    }

    suspend fun toggleDrawingCompleted(characterId: String) {
        context.shinobiDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_DRAWINGS] ?: emptySet()
            prefs[Keys.COMPLETED_DRAWINGS] = if (characterId in current) {
                current - characterId
            } else {
                current + characterId
            }
        }
    }
}
