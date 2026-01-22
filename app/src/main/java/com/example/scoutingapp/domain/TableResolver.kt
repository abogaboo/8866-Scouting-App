package com.example.scoutingapp.domain

import com.example.scoutingapp.data.config.Competition
import com.example.scoutingapp.data.config.ScoutPosition

object TableResolver {

    fun quals(competition: Competition): String =
        "${competition.key}_quals"

    fun data(competition: Competition, position: ScoutPosition): String =
        when (position) {
            ScoutPosition.RED_1 -> "${competition.key}_red1_data"
            ScoutPosition.RED_2 -> "${competition.key}_red2_data"
            ScoutPosition.RED_3 -> "${competition.key}_red3_data"
            ScoutPosition.BLUE_1 -> "${competition.key}_blue1_data"
            ScoutPosition.BLUE_2 -> "${competition.key}_blue2_data"
            ScoutPosition.BLUE_3 -> "${competition.key}_blue3_data"
        }

    fun roster(competition: Competition): String =
        "${competition.key}_roster"

}