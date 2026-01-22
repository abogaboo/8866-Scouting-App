
package com.example.scoutingapp.data.config

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("device_config")

class DeviceConfigStore(private val context: Context) {

    private object Keys {
        val COMPETITION = stringPreferencesKey("competition")
        val POSITION = stringPreferencesKey("scout_position")
        val SCOUT_NAME = stringPreferencesKey("scout_name")
    }

    val configFlow: Flow<DeviceConfig> =
        context.dataStore.data.map { prefs ->
            DeviceConfig(
                competition = Competition.valueOf(
                    prefs[Keys.COMPETITION] ?: Competition.DALTON.name
                ),
                scoutPosition = ScoutPosition.valueOf(
                    prefs[Keys.POSITION] ?: ScoutPosition.RED_1.name
                ),
                scoutName = prefs[Keys.SCOUT_NAME] ?: ""
            )
        }

    suspend fun updateCompetition(comp: Competition) {
        context.dataStore.edit { prefs ->
            prefs[Keys.COMPETITION] = comp.name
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
