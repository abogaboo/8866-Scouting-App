package com.example.scoutingapp.ui.scout

sealed class ScoutStage {
    object Start : ScoutStage()       // Start menu with preload + on_field + Play
    object Auto : ScoutStage()        // Autonomous (0–20s)
    object AutoWinnerScreen : ScoutStage () // pauses the timer and asks who won auto
    object Transition : ScoutStage()  // 20–30s
    object Shift1 : ScoutStage()      // 30–55s (loser active)
    object Shift2 : ScoutStage()      // 55–80s (winner active)
    object Shift3 : ScoutStage()      // 80–105s (loser active)
    object Shift4 : ScoutStage()      // 105–130s (winner active)
    object Endgame : ScoutStage()     // 130–150s (both active)
    object Summary : ScoutStage()     // End of match
}