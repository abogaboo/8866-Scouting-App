package com.example.scoutingapp.data.config

data class DeviceConfig(
    val competition: Competition,
    val scoutPosition: ScoutPosition,
    val setupComplete: Boolean = false,
    val scoutName: String
)