package com.example.scoutingapp.ui.scout

enum class Alliance { RED, BLUE }

fun allianceFromLabel(positionLabel: String): Alliance =
    if (positionLabel.startsWith("Red", ignoreCase = true)) Alliance.RED else Alliance.BLUE