package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.nesteggDataStore: DataStore<Preferences> by preferencesDataStore(name = "nestegg_dual_prefs")

data class PersistedProgress(
    val nesteggsFound: Set<Int> = emptySet(),
    val archiveUnlocked: Boolean = false,
    val soundEnabled: Boolean = true
)

class NesteggPreferences(private val context: Context) {

    private object Keys {
        val NESTEGGS_FOUND = stringSetPreferencesKey("nesteggs_found")
        val ARCHIVE_UNLOCKED = booleanPreferencesKey("archive_unlocked")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    }

    val progressFlow: Flow<PersistedProgress> = context.nesteggDataStore.data.map { prefs ->
        val eggs = prefs[Keys.NESTEGGS_FOUND]
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: emptySet()
        PersistedProgress(
            nesteggsFound = eggs,
            archiveUnlocked = prefs[Keys.ARCHIVE_UNLOCKED] ?: false,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true
        )
    }

    suspend fun saveProgress(nesteggsFound: Set<Int>, archiveUnlocked: Boolean) {
        context.nesteggDataStore.edit { prefs ->
            prefs[Keys.NESTEGGS_FOUND] = nesteggsFound.map { it.toString() }.toSet()
            prefs[Keys.ARCHIVE_UNLOCKED] = archiveUnlocked
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.nesteggDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun resetProgress() {
        context.nesteggDataStore.edit { prefs ->
            prefs[Keys.NESTEGGS_FOUND] = emptySet()
            prefs[Keys.ARCHIVE_UNLOCKED] = false
        }
    }
}
