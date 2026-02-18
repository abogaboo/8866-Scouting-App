package com.example.scoutingapp.data.config

fun ScoutPosition.toLabel(): String = when (this) {
    ScoutPosition.RED_1 -> "Red 1"
    ScoutPosition.RED_2 -> "Red 2"
    ScoutPosition.RED_3 -> "Red 3"
    ScoutPosition.BLUE_1 -> "Blue 1"
    ScoutPosition.BLUE_2 -> "Blue 2"
    ScoutPosition.BLUE_3 -> "Blue 3"
}