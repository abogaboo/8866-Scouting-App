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
        val SETUP_COMPLETE = booleanPreferencesKey("setup_complete")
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
                setupComplete = prefs[Keys.SETUP_COMPLETE] ?: false
            )
        }

    suspend fun updateCompetition(comp: Competition) {
        context.dataStore.edit { prefs ->
            prefs[Keys.COMPETITION] = comp.name
        }
    }

    suspend fun updateScoutPosition(position: ScoutPosition) {
        context.dataStore.edit { prefs ->
            prefs[Keys.POSITION] = position.name
        }
    }

    suspend fun completeSetup(position: ScoutPosition, competition: Competition = Competition.DALTON) {
        context.dataStore.edit { prefs ->
            prefs[Keys.POSITION] = position.name
            prefs[Keys.COMPETITION] = competition.name
            prefs[Keys.SETUP_COMPLETE] = true
        }
    }
}