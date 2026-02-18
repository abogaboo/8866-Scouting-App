package com.example.scoutingapp.data.config

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("device_config")

class DeviceConfigStore(private val context: Context) {

    private object Keys {
        val COMPETITION_KEY = stringPreferencesKey("competition_key")
        val COMPETITION_NAME = stringPreferencesKey("competition_name")
        val POSITION = stringPreferencesKey("scout_position")
        val SCOUT_NAME = stringPreferencesKey("scout_name")
        val SETUP_COMPLETE = booleanPreferencesKey("setup_complete")
    }

    val configFlow: Flow<DeviceConfig> =
        context.dataStore.data.map { prefs ->
            DeviceConfig(
                competition = Competition(
                    key = prefs[Keys.COMPETITION_KEY] ?: "dalton",
                    displayName = prefs[Keys.COMPETITION_NAME] ?: "Dalton"
                ),
                scoutPosition = ScoutPosition.valueOf(
                    prefs[Keys.POSITION] ?: ScoutPosition.RED_1.name
                ),
                scoutName = prefs[Keys.SCOUT_NAME] ?: "",
                setupComplete = prefs[Keys.SETUP_COMPLETE] ?: false
            )
        }

    val setupCompleteFlow: Flow<Boolean> =
        context.dataStore.data.map { prefs ->
            prefs[Keys.SETUP_COMPLETE] ?: false
        }

    suspend fun completeSetup(position: ScoutPosition) {
        context.dataStore.edit { prefs ->
            prefs[Keys.POSITION] = position.name
            prefs[Keys.SETUP_COMPLETE] = true
        }
    }

    suspend fun updateCompetition(comp: Competition) {
        context.dataStore.edit { prefs ->
            prefs[Keys.COMPETITION_KEY] = comp.key
            prefs[Keys.COMPETITION_NAME] = comp.displayName
        }
    }

    suspend fun updateScoutName(name: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SCOUT_NAME] = name
        }
    }

    suspend fun updateScoutPosition(position: ScoutPosition) {
        context.dataStore.edit { prefs ->
            prefs[Keys.POSITION] = position.name
        }
    }
}
