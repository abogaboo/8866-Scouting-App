package com.example.scoutingapp.ui.scout

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min

data class PhaseWindow(val stage: ScoutStage, val startSec: Int, val endSec: Int)

data class ScoutUiState(
    val competition: String = "",
    val matchId: Int = 0,
    val teamNumber: Int = 0,
    val scouterName: String = "",
    val positionLabel: String = "",           // e.g., "Red 1" / "Blue 3"
    val deviceAlliance: Alliance = Alliance.RED,
    val autoWinner: Alliance? = null,         // chosen on Auto menu (Red/Blue)
    val activeShifts: Set<Int> = emptySet(),  // computed based on autoWinner + deviceAlliance
    val stage: ScoutStage = ScoutStage.Start,

    // Collected data for Supabase insert
    val data: MutableMap<String, Any?> = mutableMapOf(),

    // Timer
    val isClockRunning: Boolean = false,
    val elapsedSec: Int = 0,
    val totalDurationSec: Int = 150, // 2:30 total; change to 160 for 2:40
    val error: String? = null
) {
    val remainingSec: Int get() = max(0, totalDurationSec - elapsedSec)
}

class ScoutViewModel : ViewModel() {

    // ---------- PHASE PLAN ----------
    // Default timing (2:30 total). If your field is 2:40, set totalDurationSec=160
    // and extend Endgame window to 160.
    private val phasePlan = listOf(
        PhaseWindow(ScoutStage.Auto,        0,   20),
        PhaseWindow(ScoutStage.Transition,  20,  30),
        PhaseWindow(ScoutStage.Shift1,      30,  55),
        PhaseWindow(ScoutStage.Shift2,      55,  80),
        PhaseWindow(ScoutStage.Shift3,      80,  105),
        PhaseWindow(ScoutStage.Shift4,      105, 130),
        PhaseWindow(ScoutStage.Endgame,     130, 150)
    )

    // ---------- STATE ----------
    var uiState by mutableStateOf(ScoutUiState())
        private set

    private var timerJob: Job? = null
    private var startMillis: Long = 0L

    // ---------- PUBLIC API ----------
    fun initialize(
        competition: String,
        matchId: Int,
        teamNumber: Int,
        positionLabel: String,
        scouterName: String
    ) {
        val alliance = allianceFromLabel(positionLabel)

        uiState = ScoutUiState(
            competition = competition,
            matchId = matchId,
            teamNumber = teamNumber,
            positionLabel = positionLabel,
            deviceAlliance = alliance,
            scouterName = scouterName,
            stage = ScoutStage.Start,
            data = mutableMapOf(
                "id" to matchId,              // PK if that's your pattern
                "team_number" to teamNumber,  // include if your table stores it
                "preload" to false,
                "on_field" to true,
                "won_auto" to null,

                // Auto counters (optional)
                "auto_intake_ct" to 0,
                "auto_shoot_ct" to 0,
                "auto_drop_ct" to 0,
                "auto_defend_ct" to 0,

                // Shift counters (optional; adjust or remove to match your schema)
                "s1_intake_ct" to 0, "s1_shoot_ct" to 0, "s1_drop_ct" to 0, "s1_defend_ct" to 0,
                "s2_intake_ct" to 0, "s2_shoot_ct" to 0, "s2_drop_ct" to 0, "s2_defend_ct" to 0,
                "s3_intake_ct" to 0, "s3_shoot_ct" to 0, "s3_drop_ct" to 0, "s3_defend_ct" to 0,
                "s4_intake_ct" to 0, "s4_shoot_ct" to 0, "s4_drop_ct" to 0, "s4_defend_ct" to 0,

                // Endgame counters (placeholder until you define specific endgame fields)
                "end_intake_ct" to 0, "end_shoot_ct" to 0, "end_drop_ct" to 0, "end_defend_ct" to 0
            ),
            totalDurationSec = 150 // change to 160 if your matches are 2:40
        )
    }

    fun updateField(field: String, value: Any?) {
        uiState.data[field] = value
        uiState = uiState.copy() // trigger recomposition
    }

    fun increment(field: String) {
        val cur = (uiState.data[field] as? Int) ?: 0
        updateField(field, cur + 1)
    }

    fun decrement(field: String) {
        val cur = (uiState.data[field] as? Int) ?: 0
        updateField(field, max(0, cur - 1))
    }

    fun setStage(stage: ScoutStage) {
        uiState = uiState.copy(stage = stage)
    }

    fun onPlayFromStart(preload: Boolean, onField: Boolean) {
        updateField("preload", preload)
        updateField("on_field", onField)

        setStage(ScoutStage.Auto)
        startMatchClock()
    }

    fun setAutoWinner(winner: Alliance) {
        val won = (winner == uiState.deviceAlliance)
        updateField("won_auto", won)

        uiState = uiState.copy(
            autoWinner = winner,
            activeShifts = activeShiftsFor(uiState.deviceAlliance, winner)
        )
    }

    fun formatClock(): String {
        val remaining = uiState.remainingSec
        val m = remaining / 60
        val s = remaining % 60
        return "%d:%02d".format(m, s)
    }

    fun stopMatchClock() {
        timerJob?.cancel()
        timerJob = null
        uiState = uiState.copy(isClockRunning = false)
    }

    fun resetMatchClock() {
        stopMatchClock()
        uiState = uiState.copy(elapsedSec = 0, stage = ScoutStage.Start)
    }

    // ---------- INTERNAL: TIMER ----------
    fun startMatchClock() {
        if (uiState.isClockRunning) return
        val now = SystemClock.elapsedRealtime()
        startMillis = now - (uiState.elapsedSec * 1000L)
        uiState = uiState.copy(isClockRunning = true)

        timerJob = viewModelScope.launch(Dispatchers.Default) {
            while (isActive && uiState.isClockRunning) {
                val elapsed = ((SystemClock.elapsedRealtime() - startMillis) / 1000L).toInt()
                val bounded = min(elapsed, uiState.totalDurationSec)

                val nextStage = stageForSecond(bounded)
                if (uiState.stage != nextStage && uiState.stage != ScoutStage.Start) {
                    withContext(Dispatchers.Main) {
                        uiState = uiState.copy(stage = nextStage)
                    }
                }

                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(elapsedSec = bounded)
                }

                if (bounded >= uiState.totalDurationSec) {
                    withContext(Dispatchers.Main) {
                        stopMatchClock()
                        uiState = uiState.copy(stage = ScoutStage.Summary)
                    }
                    break
                }

                delay(200L)
            }
        }
    }

    private fun stageForSecond(sec: Int): ScoutStage {
        val p = phasePlan.firstOrNull { sec in it.startSec until it.endSec }
        return p?.stage ?: if (sec >= uiState.totalDurationSec) ScoutStage.Summary else uiState.stage
    }

    private fun activeShiftsFor(alliance: Alliance, winner: Alliance): Set<Int> =
        if (alliance == winner) setOf(2, 4) else setOf(1, 3)

    // ---------- Supabase Submit (placeholder) ----------
    suspend fun submitData() {
        // TODO: plug into your SupabaseClientProvider + TableResolver and insert uiState.data
    }
}
