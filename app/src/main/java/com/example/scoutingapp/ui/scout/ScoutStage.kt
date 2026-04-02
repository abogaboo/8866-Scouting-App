package com.example.scoutingapp.ui.scout

sealed class ScoutStage {
    object Start             : ScoutStage()
    object Auto              : ScoutStage()
    object AutoWinnerScreen  : ScoutStage()
    object Transition        : ScoutStage()
    object Shift1            : ScoutStage()
    object Shift2            : ScoutStage()
    object Shift3            : ScoutStage()
    object Shift4            : ScoutStage()
    object Endgame           : ScoutStage()
    object Capabilities      : ScoutStage()  // post-match screen 1
    object Debrief           : ScoutStage()  // post-match screen 2
}