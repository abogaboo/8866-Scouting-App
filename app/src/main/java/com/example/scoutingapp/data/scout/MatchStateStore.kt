package com.example.scoutingapp.data.scout

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.matchStateDataStore by preferencesDataStore("pending_match_state")

class MatchStateStore(private val context: Context) {

    private val KEY = stringPreferencesKey("saved_match_state")
    private val json = Json { ignoreUnknownKeys = true }

    val savedStateFlow: Flow<SavedMatchState?> =
        context.matchStateDataStore.data.map { prefs ->
            prefs[KEY]?.let {
                runCatching { json.decodeFromString<SavedMatchState>(it) }.getOrNull()
            }
        }

    suspend fun save(state: SavedMatchState) {
        context.matchStateDataStore.edit { prefs ->
            prefs[KEY] = json.encodeToString(state)
        }
    }

    suspend fun clear() {
        context.matchStateDataStore.edit { prefs ->
            prefs.remove(KEY)
        }
    }
}

