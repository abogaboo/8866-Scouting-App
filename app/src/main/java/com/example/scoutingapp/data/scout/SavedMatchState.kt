package com.example.scoutingapp.data.scout

import kotlinx.serialization.Serializable

/**
 * Fully serializable snapshot of an in-progress scouting session.
 * Persisted to DataStore so it survives process death.
 *
 * [exitEpochMs] = System.currentTimeMillis() at the moment of last save.
 * On resume the timer fast-forwards by (now - exitEpochMs) / 1000 seconds.
 */
@Serializable
data class SavedMatchState(
    val competition: String,
    val matchId: Int,
    val teamNumber: Int,
    val positionLabel: String,
    val scouterName: String,

// Timer
    val elapsedSec: Int,
    val exitEpochMs: Long,
    val clockWasRunning: Boolean,

// Stage — stored as simple class name
    val stageName: String,

// Auto winner
    val autoWinnerName: String?, // "RED" | "BLUE" | null
    val activeShifts: List<Int>,

// Time accumulators
    val timeTotals: Map<String, Long>,
    val timeCounts: Map<String, Int>,

// data map — serialised as strings to avoid Any serialisation issues
    val dataFields: Map<String, String?>,
    val dataTypes: Map<String, String> // "bool" | "int" | "double" | "string" | "null"
)