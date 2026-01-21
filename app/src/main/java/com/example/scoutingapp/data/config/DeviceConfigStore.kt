package com.example.scoutingapp.data.config

import kotlin.text.get

class DeviceConfigStore(context: Context) {

    private val dataStore = context.createDataStore("device_config")

    private object Keys {
        val COMP = stringPreferencesKey("competition")
        val POS = stringPreferencesKey("scout_position")
        val NAME = stringPreferencesKey("scout_name")
    }

    suspend fun save(config: DeviceConfig) {
        dataStore.edit {
            it[Keys.COMP] = config.competition.name
            it[Keys.POS] = config.scoutPosition.name
            it[Keys.NAME] = config.scoutName
        }
    }

    val configFlow: Flow<DeviceConfig> = dataStore.data.map {
        DeviceConfig(
            competition = Competition.valueOf(it[Keys.COMP] ?: "DALTON"),
            scoutPosition = ScoutPosition.valueOf(it[Keys.POS] ?: "RED_1"),
            scoutName = it[Keys.NAME] ?: ""
        )
    }
}