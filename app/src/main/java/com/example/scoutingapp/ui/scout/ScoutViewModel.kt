package com.example.scoutingapp.ui.scout

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.scoutingapp.data.config.Competition
import com.example.scoutingapp.data.config.ScoutPosition
import com.example.scoutingapp.domain.TableResolver
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.math.max
import kotlin.math.min

data class PhaseWindow(val stage: ScoutStage, val startSec: Int, val endSec: Int)

data class ScoutUiState(
    val competition: String = "",
    val matchId: Int = 0,
    val teamNumber: Int = 0,
    val scouterName: String = "",
    val positionLabel: String = "",
    val deviceAlliance: Alliance = Alliance.RED,
    val autoWinner: Alliance? = null,
    val activeShifts: Set<Int> = emptySet(),
    val stage: ScoutStage = ScoutStage.Start,

    val timeTotals: MutableMap<String, Long> = mutableMapOf(),
    val timeCounts: MutableMap<String, Int> = mutableMapOf(),

    val data: MutableMap<String, Any?> = mutableMapOf(),

    val isClockRunning: Boolean = false,
    val elapsedSec: Int = 0,
    val totalDurationSec: Int = 160,
    val error: String? = null,

    val isSubmitting: Boolean = false,
    val submitSuccess: Boolean = false,
    val submitError: String? = null
) {
    val remainingSec: Int get() = max(0, totalDurationSec - elapsedSec)
}

@Serializable
data class ScoutDataPayload(
    val id: Int,
    val preload: Boolean,
    @SerialName("on_field") val onField: Boolean,
    @SerialName("won_auto") val wonAuto: Boolean,
    val bump: Boolean,
    val trench: Boolean,
    @SerialName("ground_intake") val groundIntake: Boolean,
    val station: Boolean,
    @SerialName("driver_skill") val driverSkill: Int,
    @SerialName("aclimb_level") val aclimbLevel: Int,
    @SerialName("eclimb_level") val eclimbLevel: Int,
    @SerialName("fuel_percent") val fuelPercent: Int,
    @SerialName("alliance_fuel_score") val allianceFuelScore: Int,  // NEW
    @SerialName("won_match") val wonMatch: Boolean,                  // NEW
    val notes: String,
    @SerialName("avg_intake") val avgIntake: Double,
    @SerialName("avg_shoot") val avgShoot: Double,
    @SerialName("avg_defend") val avgDefend: Double,
    @SerialName("scouter_name") val scouterName: String
)

class ScoutViewModel(
    private val supabase: SupabaseClient
) : ViewModel() {

    private val phasePlan = listOf(
        PhaseWindow(ScoutStage.Auto,       0,   20),
        PhaseWindow(ScoutStage.Transition, 20,  30),
        PhaseWindow(ScoutStage.Shift1,     30,  55),
        PhaseWindow(ScoutStage.Shift2,     55,  80),
        PhaseWindow(ScoutStage.Shift3,     80,  105),
        PhaseWindow(ScoutStage.Shift4,     105, 130),
        PhaseWindow(ScoutStage.Endgame,    130, 160)
    )

    var uiState by mutableStateOf(ScoutUiState())
        private set

    private var timerJob: Job? = null
    private var startMillis: Long = 0L

    fun initialize(
        competition: String,
        matchId: Int,
        teamNumber: Int,
        positionLabel: String,
        scouterName: String
    ) {
        val alliance = allianceFromLabel(positionLabel)

        uiState = ScoutUiState(
            competition   = competition,
            matchId       = matchId,
            teamNumber    = teamNumber,
            positionLabel = positionLabel,
            deviceAlliance = alliance,
            scouterName   = scouterName,
            stage         = ScoutStage.Start,
            timeTotals = mutableMapOf(
                "auto_intake" to 0L, "auto_shoot" to 0L, "auto_defend" to 0L,
                "s1_intake"   to 0L, "s1_shoot"   to 0L, "s1_defend"   to 0L,
                "s2_intake"   to 0L, "s2_shoot"   to 0L, "s2_defend"   to 0L,
                "s3_intake"   to 0L, "s3_shoot"   to 0L, "s3_defend"   to 0L,
                "s4_intake"   to 0L, "s4_shoot"   to 0L, "s4_defend"   to 0L,
                "end_intake"  to 0L, "end_shoot"  to 0L, "end_defend"  to 0L
            ),
            timeCounts = mutableMapOf(
                "auto_intake" to 0, "auto_shoot" to 0, "auto_defend" to 0,
                "s1_intake"   to 0, "s1_shoot"   to 0, "s1_defend"   to 0,
                "s2_intake"   to 0, "s2_shoot"   to 0, "s2_defend"   to 0,
                "s3_intake"   to 0, "s3_shoot"   to 0, "s3_defend"   to 0,
                "s4_intake"   to 0, "s4_shoot"   to 0, "s4_defend"   to 0,
                "end_intake"  to 0, "end_shoot"  to 0, "end_defend"  to 0
            ),
            data = mutableMapOf(
                "id"                  to matchId,
                "team_number"         to teamNumber,
                "preload"             to false,
                "on_field"            to true,
                "won_auto"            to null,
                "bump"                to false,
                "trench"              to false,
                "ground_intake"       to false,
                "station"             to false,
                "driver_skill"        to 3,
                "aclimb_level"        to 0,
                "eclimb_level"        to 0,
                "fuel_percent"        to 0,
                "alliance_fuel_score" to "",   // NEW
                "won_match"           to null, // NEW — null until scouter picks
                "notes"               to "",
                "avg_intake"          to 0.0,
                "avg_shoot"           to 0.0,
                "avg_defend"          to 0.0
            ),
            totalDurationSec = 160
        )
    }

    fun updateField(field: String, value: Any?) {
        val newData = uiState.data.toMutableMap()
        newData[field] = value
        uiState = uiState.copy(data = newData)
    }

    fun addTime(action: String, additionalMs: Long) {
        if (additionalMs < 200L) return
        val newTotals = uiState.timeTotals.toMutableMap()
        val newCounts = uiState.timeCounts.toMutableMap()
        newTotals[action] = (newTotals[action] ?: 0L) + additionalMs
        newCounts[action] = (newCounts[action] ?: 0) + 1
        uiState = uiState.copy(timeTotals = newTotals, timeCounts = newCounts)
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

        val correctStage = stageForSecond(uiState.elapsedSec)

        uiState = uiState.copy(
            autoWinner   = winner,
            activeShifts = activeShiftsFor(uiState.deviceAlliance, winner),
            stage        = correctStage
        )
    }

    fun formatClock(): String {
        val remaining = uiState.remainingSec
        val m = remaining / 60
        val s = remaining % 60
        return "%d:%02d".format(m, s)
    }

    private fun calculateAverages() {
        val intakeActions = listOf("auto_intake", "s1_intake", "s2_intake", "s3_intake", "s4_intake", "end_intake")
        val shootActions  = listOf("auto_shoot",  "s1_shoot",  "s2_shoot",  "s3_shoot",  "s4_shoot",  "end_shoot")
        val defendActions = listOf("auto_defend", "s1_defend", "s2_defend", "s3_defend", "s4_defend", "end_defend")
        updateField("avg_intake", calculateAvgTime(intakeActions))
        updateField("avg_shoot",  calculateAvgTime(shootActions))
        updateField("avg_defend", calculateAvgTime(defendActions))
    }

    private fun calculateAvgTime(actions: List<String>): Double {
        var totalMs    = 0L
        var totalCount = 0
        actions.forEach { action ->
            totalMs    += uiState.timeTotals[action] ?: 0L
            totalCount += uiState.timeCounts[action] ?: 0
        }
        return if (totalCount > 0) (totalMs.toDouble() / totalCount) / 1000.0 else 0.0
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

    fun startMatchClock() {
        if (uiState.isClockRunning) return
        val now = SystemClock.elapsedRealtime()
        startMillis = now - (uiState.elapsedSec * 1000L)
        uiState = uiState.copy(isClockRunning = true)

        timerJob = viewModelScope.launch(Dispatchers.Default) {
            while (isActive && uiState.isClockRunning) {
                val elapsed   = ((SystemClock.elapsedRealtime() - startMillis) / 1000L).toInt()
                val bounded   = min(elapsed, uiState.totalDurationSec)
                val nextStage = stageForSecond(bounded)

                withContext(Dispatchers.Main) {
                    val currentStage     = uiState.stage
                    val autoWinnerPicked = uiState.autoWinner != null

                    val resolvedStage = when {
                        currentStage == ScoutStage.AutoWinnerScreen && !autoWinnerPicked ->
                            currentStage
                        currentStage == ScoutStage.Auto && nextStage != ScoutStage.Auto && !autoWinnerPicked ->
                            ScoutStage.AutoWinnerScreen
                        currentStage != nextStage
                                && currentStage != ScoutStage.Start
                                && nextStage != ScoutStage.AutoWinnerScreen ->
                            nextStage
                        else -> currentStage
                    }

                    uiState = uiState.copy(stage = resolvedStage, elapsedSec = bounded)

                    if (bounded >= uiState.totalDurationSec) {
                        stopMatchClock()
                        calculateAverages()
                        uiState = uiState.copy(stage = ScoutStage.Summary)
                    }
                }

                if (bounded >= uiState.totalDurationSec) break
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

    fun submitData(onSuccess: () -> Unit) {
        // ── Validation ────────────────────────────────────────────────────
        val fuelScoreBlank = (uiState.data["alliance_fuel_score"] as? String).isNullOrBlank()
        val wonMatchUnset  = uiState.data["won_match"] as? Boolean == null

        if (fuelScoreBlank || wonMatchUnset) {
            val missing = listOfNotNull(
                "Alliance Fuel Score".takeIf { fuelScoreBlank },
                "Won Match".takeIf { wonMatchUnset }
            ).joinToString(" and ")
            uiState = uiState.copy(submitError = "Please fill in $missing before submitting.")
            return
        }

        viewModelScope.launch {
            try {
                uiState = uiState.copy(isSubmitting = true, submitError = null)

                calculateAverages()

                val d = uiState.data
                val payload = ScoutDataPayload(
                    id                = d["id"] as Int,
                    preload           = d["preload"] as? Boolean ?: false,
                    onField           = d["on_field"] as? Boolean ?: true,
                    wonAuto           = d["won_auto"] as? Boolean ?: false,
                    bump              = d["bump"] as? Boolean ?: false,
                    trench            = d["trench"] as? Boolean ?: false,
                    groundIntake      = d["ground_intake"] as? Boolean ?: false,
                    station           = d["station"] as? Boolean ?: false,
                    driverSkill       = d["driver_skill"] as? Int ?: 3,
                    aclimbLevel       = d["aclimb_level"] as? Int ?: 0,
                    eclimbLevel       = d["eclimb_level"] as? Int ?: 0,
                    fuelPercent       = d["fuel_percent"] as? Int ?: 0,
                    allianceFuelScore = (d["alliance_fuel_score"] as? String)?.toIntOrNull() ?: 0,
                    wonMatch          = d["won_match"] as Boolean, // safe: validated above
                    notes             = d["notes"] as? String ?: "",
                    avgIntake         = d["avg_intake"] as? Double ?: 0.0,
                    avgShoot          = d["avg_shoot"] as? Double ?: 0.0,
                    avgDefend         = d["avg_defend"] as? Double ?: 0.0,
                    scouterName       = uiState.scouterName
                )

                val scoutPosition = parsePositionLabel(uiState.positionLabel)
                val competition   = Competition(uiState.competition, "")
                val tableName     = TableResolver.data(competition, scoutPosition)

                supabase.from(tableName).insert(payload)

                uiState = uiState.copy(isSubmitting = false, submitSuccess = true)
                delay(500)
                onSuccess()

            } catch (e: Exception) {
                uiState = uiState.copy(
                    isSubmitting = false,
                    submitError  = "Failed to submit data: ${e.message}"
                )
            }
        }
    }

    private fun parsePositionLabel(label: String): ScoutPosition {
        return when (label.replace(" ", "_").uppercase()) {
            "RED_1"  -> ScoutPosition.RED_1
            "RED_2"  -> ScoutPosition.RED_2
            "RED_3"  -> ScoutPosition.RED_3
            "BLUE_1" -> ScoutPosition.BLUE_1
            "BLUE_2" -> ScoutPosition.BLUE_2
            "BLUE_3" -> ScoutPosition.BLUE_3
            else -> throw IllegalArgumentException("Invalid position label: $label")
        }
    }

    fun clearSubmitError() {
        uiState = uiState.copy(submitError = null)
    }

    companion object {
        fun factory(supabase: SupabaseClient): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ScoutViewModel(supabase) as T
                }
            }
    }
}