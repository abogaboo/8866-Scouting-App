package com.example.scoutingapp.domain

import com.example.scoutingapp.data.config.Competition
import com.example.scoutingapp.data.config.ScoutPosition

object TableResolver {
    fun quals(competition: Competition): String =
        "${competition.key}_quals"

    fun data(competition: Competition): String =
        "${competition.key}_data"

    fun positionString(position: ScoutPosition): String =
        when (position) {
            ScoutPosition.RED_1  -> "red1"
            ScoutPosition.RED_2  -> "red2"
            ScoutPosition.RED_3  -> "red3"
            ScoutPosition.BLUE_1 -> "blue1"
            ScoutPosition.BLUE_2 -> "blue2"
            ScoutPosition.BLUE_3 -> "blue3"
        }
}