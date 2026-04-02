package com.example.scoutingapp.ui.scout

import android.os.SystemClock
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.scoutingapp.data.config.Competition
import com.example.scoutingapp.data.config.ScoutPosition
import com.example.scoutingapp.data.repository.MatchRepository
import com.example.scoutingapp.data.repository.ScheduleCache
import com.example.scoutingapp.data.scout.MatchStateStore
import com.example.scoutingapp.data.scout.SavedMatchState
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
    val isSubmitting: Boolean = false,
    val submitSuccess: Boolean = false,
    val submitError: String? = null,
    val submitPending: Boolean = false,
    // Tracks whether the fuel percent slider has been explicitly touched
    val fuelPercentTouched: Boolean = false
) {
    val remainingSec: Int get() = max(0, totalDurationSec - elapsedSec)

    val canSubmit: Boolean get() {
        val wonMatchFilled = data["won_match"] as? Boolean != null
        val autoFuelFilled = (data["alliance_auto_fuel_score"] as? String).orEmpty().isNotBlank()
        val teleopFuelFilled = (data["alliance_teleop_fuel_score"] as? String).orEmpty().isNotBlank()
        return wonMatchFilled && autoFuelFilled && teleopFuelFilled
    }
}

@Serializable
data class ScoutDataPayload(
    @SerialName("match_number")               val matchNumber: Int,
    @SerialName("team_number")                val teamNumber: Int,
    @SerialName("scouting_position")          val scoutingPosition: String,
    @SerialName("scouter_name")               val scouterName: String,
    val preload: Boolean,
    @SerialName("on_field")                   val onField: Boolean,
    @SerialName("won_auto")                   val wonAuto: Boolean,
    val bump: Boolean,
    val trench: Boolean,
    @SerialName("ground_intake")              val groundIntake: Boolean,
    val station: Boolean,
    @SerialName("driver_skill")               val driverSkill: Int,
    @SerialName("aclimb_level")               val aclimbLevel: Int,
    @SerialName("eclimb_level")               val eclimbLevel: Int,
    @SerialName("fuel_percent")               val fuelPercent: Int,
    @SerialName("alliance_auto_fuel_score")   val allianceAutoFuelScore: Int,
    @SerialName("alliance_teleop_fuel_score") val allianceTeleopFuelScore: Int,
    @SerialName("won_match")                  val wonMatch: Boolean,
    val notes: String,
    @SerialName("avg_intake")                 val avgIntake: Double,
    @SerialName("avg_shoot")                  val avgShoot: Double,
    @SerialName("avg_defend")                 val avgDefend: Double,
)

class ScoutViewModel(
    private val supabase: SupabaseClient,
    private val matchStateStore: MatchStateStore,
    private val matchRepository: MatchRepository = MatchRepository()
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
    private var periodicSaveJob: Job? = null
    private var retryJob: Job? = null
    private var startMillis: Long = 0L
    private var initialized = false

    // In-memory submit queue — holds at most one payload at a time
    // (a scouter submits once per match)
    private var pendingPayload: ScoutDataPayload? = null
    private var pendingTableName: String? = null

    // ── Init ──────────────────────────────────────────────────────────────────

    fun initialize(
        competition: String,
        matchId: Int,
        teamNumber: Int,
        positionLabel: String,
        scouterName: String
    ) {
        if (initialized) return
        if (scouterName.isBlank()) return
        initialized = true

        timerJob?.cancel()
        periodicSaveJob?.cancel()

        uiState = ScoutUiState(
            competition    = competition,
            matchId        = matchId,
            teamNumber     = teamNumber,
            positionLabel  = positionLabel,
            deviceAlliance = allianceFromLabel(positionLabel),
            scouterName    = scouterName,
            stage          = ScoutStage.Start,
            timeTotals     = mutableMapOf("intake" to 0L, "shoot" to 0L, "defend" to 0L),
            timeCounts     = mutableMapOf("intake" to 0,  "shoot" to 0,  "defend" to 0),
            data = mutableMapOf(
                "team_number"                to teamNumber,
                "preload"                    to false,
                "on_field"                   to true,
                "won_auto"                   to null,
                "bump"                       to false,
                "trench"                     to false,
                "ground_intake"              to false,
                "station"                    to false,
                "driver_skill"               to 3,
                "aclimb_level"               to 0,
                "eclimb_level"               to 0,
                "fuel_percent"               to 0,
                "alliance_auto_fuel_score"   to "",
                "alliance_teleop_fuel_score" to "",
                "won_match"                  to null,
                "notes"                      to "",
                "avg_intake"                 to 0.0,
                "avg_shoot"                  to 0.0,
                "avg_defend"                 to 0.0
            ),
            totalDurationSec  = 160,
            fuelPercentTouched = false
        )
        Log.d("ScoutVM", "initialized: match=$matchId team=$teamNumber scouter=$scouterName")
        viewModelScope.launch { saveSnapshot() }
    }

    // ── Resume ────────────────────────────────────────────────────────────────

    fun restoreFrom(saved: SavedMatchState) {
        Log.d("ScoutVM", "restoring scouterName=${saved.scouterName}")
        timerJob?.cancel()
        periodicSaveJob?.cancel()

        val data = mutableMapOf<String, Any?>()
        saved.dataFields.forEach { (key, strVal) ->
            data[key] = when (saved.dataTypes[key]) {
                "bool"   -> strVal?.toBooleanStrictOrNull()
                "int"    -> strVal?.toIntOrNull()
                "double" -> strVal?.toDoubleOrNull()
                "string" -> strVal
                else     -> null
            }
        }

        val fastForwardSec = if (saved.clockWasRunning)
            ((System.currentTimeMillis() - saved.exitEpochMs) / 1000L).toInt()
        else 0
        val resumedElapsed = min(saved.elapsedSec + fastForwardSec, 160)
        val stage = resolveStageOnResume(saved.stageName, resumedElapsed, saved.autoWinnerName)

        // Collapse any old per-stage keys into the three unified keys
        val restoredTotals = mutableMapOf("intake" to 0L, "shoot" to 0L, "defend" to 0L)
        val restoredCounts = mutableMapOf("intake" to 0,  "shoot" to 0,  "defend" to 0)
        saved.timeTotals.forEach { (key, ms) ->
            when {
                key.endsWith("intake") -> restoredTotals["intake"] = restoredTotals["intake"]!! + ms
                key.endsWith("shoot")  -> restoredTotals["shoot"]  = restoredTotals["shoot"]!!  + ms
                key.endsWith("defend") -> restoredTotals["defend"] = restoredTotals["defend"]!! + ms
            }
        }
        saved.timeCounts.forEach { (key, count) ->
            when {
                key.endsWith("intake") -> restoredCounts["intake"] = restoredCounts["intake"]!! + count
                key.endsWith("shoot")  -> restoredCounts["shoot"]  = restoredCounts["shoot"]!!  + count
                key.endsWith("defend") -> restoredCounts["defend"] = restoredCounts["defend"]!! + count
            }
        }

        // fuelPercentTouched: infer from saved data — if fuel_percent is non-zero
        // it was definitely touched; if zero we can't tell, so we restore conservatively
        // as untouched so the scouter must confirm it.
        val fuelPercentTouched = (data["fuel_percent"] as? Int ?: 0) > 0

        uiState = ScoutUiState(
            competition      = saved.competition,
            matchId          = saved.matchId,
            teamNumber       = saved.teamNumber,
            positionLabel    = saved.positionLabel,
            deviceAlliance   = allianceFromLabel(saved.positionLabel),
            autoWinner       = saved.autoWinnerName?.let { Alliance.valueOf(it) },
            activeShifts     = saved.activeShifts.toSet(),
            stage            = stage,
            timeTotals       = restoredTotals,
            timeCounts       = restoredCounts,
            data             = data,
            isClockRunning   = saved.clockWasRunning,
            elapsedSec       = resumedElapsed,
            totalDurationSec = 160
        )

        if (saved.clockWasRunning) {
            startMillis = SystemClock.elapsedRealtime() - (resumedElapsed * 1000L)
            launchTimerLoop()
            startPeriodicSave()
        }
    }

    // ── Mutations ─────────────────────────────────────────────────────────────

    fun updateField(field: String, value: Any?) {
        uiState = uiState.copy(data = uiState.data.toMutableMap().also { it[field] = value })
        viewModelScope.launch { saveSnapshot() }
    }

    fun setFuelPercentTouched() {
        uiState = uiState.copy(fuelPercentTouched = true)
    }

    fun addTime(action: String, additionalMs: Long) {
        if (additionalMs < 200L) return
        val totals = uiState.timeTotals.toMutableMap()
        val counts = uiState.timeCounts.toMutableMap()
        totals[action] = (totals[action] ?: 0L) + additionalMs
        counts[action] = (counts[action] ?: 0) + 1
        uiState = uiState.copy(timeTotals = totals, timeCounts = counts)
        viewModelScope.launch { saveSnapshot() }
    }

    fun setStage(stage: ScoutStage) {
        uiState = uiState.copy(stage = stage)
        viewModelScope.launch { saveSnapshot() }
    }

    fun onPlayFromStart(preload: Boolean, onField: Boolean) {
        uiState = uiState.copy(
            data = uiState.data.toMutableMap().also {
                it["preload"]  = preload
                it["on_field"] = onField
            },
            stage = ScoutStage.Auto
        )
        startMatchClock()
    }

    fun setAutoWinner(winner: Alliance) {
        val won = (winner == uiState.deviceAlliance)
        uiState = uiState.copy(
            data         = uiState.data.toMutableMap().also { it["won_auto"] = won },
            autoWinner   = winner,
            activeShifts = activeShiftsFor(uiState.deviceAlliance, winner),
            stage        = stageForSecond(uiState.elapsedSec)
        )
        viewModelScope.launch { saveSnapshot() }
    }

    fun formatClock(): String {
        val r = uiState.remainingSec
        return "%d:%02d".format(r / 60, r % 60)
    }

    fun clearSubmitError() {
        uiState = uiState.copy(submitError = null)
    }

    // ── Timer ─────────────────────────────────────────────────────────────────

    private fun startMatchClock() {
        timerJob?.cancel()
        startMillis = SystemClock.elapsedRealtime()
        uiState = uiState.copy(isClockRunning = true, elapsedSec = 0)
        launchTimerLoop()
        startPeriodicSave()
    }

    private fun launchTimerLoop() {
        timerJob = viewModelScope.launch(Dispatchers.Default) {
            while (isActive) {
                delay(500)
                val elapsed = min(
                    ((SystemClock.elapsedRealtime() - startMillis) / 1000L).toInt(),
                    uiState.totalDurationSec
                )
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(elapsedSec = elapsed)
                    if (uiState.stage != ScoutStage.Summary) {
                        uiState = uiState.copy(
                            stage = when {
                                elapsed >= 20 && uiState.autoWinner == null -> ScoutStage.AutoWinnerScreen
                                else -> stageForSecond(elapsed)
                            }
                        )
                    }
                }
                if (elapsed >= uiState.totalDurationSec) break
            }
        }
    }

    private fun startPeriodicSave() {
        periodicSaveJob?.cancel()
        periodicSaveJob = viewModelScope.launch {
            while (isActive) {
                delay(3_000)
                saveSnapshot()
            }
        }
    }

    // ── Snapshot ──────────────────────────────────────────────────────────────

    private suspend fun saveSnapshot() {
        val s = uiState
        val fields = mutableMapOf<String, String?>()
        val types  = mutableMapOf<String, String>()
        s.data.forEach { (key, value) ->
            when (value) {
                null       -> { fields[key] = null;             types[key] = "null"   }
                is Boolean -> { fields[key] = value.toString(); types[key] = "bool"   }
                is Int     -> { fields[key] = value.toString(); types[key] = "int"    }
                is Double  -> { fields[key] = value.toString(); types[key] = "double" }
                else       -> { fields[key] = value.toString(); types[key] = "string" }
            }
        }
        matchStateStore.save(
            SavedMatchState(
                competition     = s.competition,
                matchId         = s.matchId,
                teamNumber      = s.teamNumber,
                positionLabel   = s.positionLabel,
                scouterName     = s.scouterName,
                elapsedSec      = s.elapsedSec,
                exitEpochMs     = System.currentTimeMillis(),
                clockWasRunning = s.isClockRunning,
                stageName       = stageToName(s.stage),
                autoWinnerName  = s.autoWinner?.name,
                activeShifts    = s.activeShifts.toList(),
                timeTotals      = s.timeTotals.toMap(),
                timeCounts      = s.timeCounts.toMap(),
                dataFields      = fields,
                dataTypes       = types
            )
        )
    }

    private fun stageToName(stage: ScoutStage) = when (stage) {
        is ScoutStage.Start            -> "Start"
        is ScoutStage.Auto             -> "Auto"
        is ScoutStage.AutoWinnerScreen -> "AutoWinnerScreen"
        is ScoutStage.Transition       -> "Transition"
        is ScoutStage.Shift1           -> "Shift1"
        is ScoutStage.Shift2           -> "Shift2"
        is ScoutStage.Shift3           -> "Shift3"
        is ScoutStage.Shift4           -> "Shift4"
        is ScoutStage.Endgame          -> "Endgame"
        is ScoutStage.Summary          -> "Summary"
    }

    private fun resolveStageOnResume(
        name: String,
        elapsedSec: Int,
        autoWinnerName: String?
    ): ScoutStage = when (name) {
        "Start"            -> ScoutStage.Start
        "Auto"             -> ScoutStage.Auto
        "AutoWinnerScreen" -> if (autoWinnerName != null) stageForSecond(elapsedSec)
        else ScoutStage.AutoWinnerScreen
        "Transition"       -> ScoutStage.Transition
        "Shift1"           -> ScoutStage.Shift1
        "Shift2"           -> ScoutStage.Shift2
        "Shift3"           -> ScoutStage.Shift3
        "Shift4"           -> ScoutStage.Shift4
        "Endgame"          -> ScoutStage.Endgame
        "Summary"          -> ScoutStage.Summary
        else               -> stageForSecond(elapsedSec)
    }

    private fun stageForSecond(sec: Int): ScoutStage =
        phasePlan.lastOrNull { sec >= it.startSec }?.stage ?: ScoutStage.Auto

    private fun activeShiftsFor(alliance: Alliance, winner: Alliance): Set<Int> =
        if (alliance == winner) setOf(2, 4) else setOf(1, 3)

    // ── Submit ────────────────────────────────────────────────────────────────

    fun submitData(onSuccess: () -> Unit) {
        if (!uiState.canSubmit) {
            uiState = uiState.copy(
                submitError = "Please fill in all required fields before submitting."
            )
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, submitError = null)
            calculateAverages()

            val d           = uiState.data
            val positionStr = TableResolver.positionString(parsePositionLabel(uiState.positionLabel))
            val payload = ScoutDataPayload(
                matchNumber             = uiState.matchId,
                teamNumber              = uiState.teamNumber,
                scoutingPosition        = positionStr,
                scouterName             = uiState.scouterName,
                preload                 = d["preload"]  as? Boolean ?: false,
                onField                 = d["on_field"] as? Boolean ?: true,
                wonAuto                 = d["won_auto"] as? Boolean ?: false,
                bump                    = d["bump"]     as? Boolean ?: false,
                trench                  = d["trench"]   as? Boolean ?: false,
                groundIntake            = d["ground_intake"] as? Boolean ?: false,
                station                 = d["station"]  as? Boolean ?: false,
                driverSkill             = d["driver_skill"]  as? Int ?: 3,
                aclimbLevel             = d["aclimb_level"]  as? Int ?: 0,
                eclimbLevel             = d["eclimb_level"]  as? Int ?: 0,
                fuelPercent             = d["fuel_percent"]  as? Int ?: 0,
                allianceAutoFuelScore   = (d["alliance_auto_fuel_score"]   as? String)?.toIntOrNull() ?: 0,
                allianceTeleopFuelScore = (d["alliance_teleop_fuel_score"] as? String)?.toIntOrNull() ?: 0,
                wonMatch                = d["won_match"] as Boolean,
                notes                   = d["notes"]    as? String ?: "",
                avgIntake               = d["avg_intake"] as? Double ?: 0.0,
                avgShoot                = d["avg_shoot"]  as? Double ?: 0.0,
                avgDefend               = d["avg_defend"] as? Double ?: 0.0,
            )
            val tableName = TableResolver.data(Competition(uiState.competition, ""))

            // Attempt immediate send
            val sent = trySend(payload, tableName)
            if (sent) {
                onSubmitSuccess(payload, onSuccess)
            } else {
                // Queue it and show pending state — retry loop will drain it
                pendingPayload   = payload
                pendingTableName = tableName
                uiState = uiState.copy(
                    isSubmitting  = false,
                    submitPending = true
                )
                startRetryLoop(onSuccess)
            }
        }
    }

    /**
     * Attempt a single insert. Returns true on success, false on any exception.
     */
    private suspend fun trySend(payload: ScoutDataPayload, tableName: String): Boolean = try {
        supabase.from(tableName).insert(payload)
        Log.d("ScoutVM", "Submit succeeded: $tableName match=${payload.matchNumber}")
        true
    } catch (e: Exception) {
        Log.w("ScoutVM", "Submit failed (will retry): ${e.message}")
        false
    }

    /**
     * Exponential-backoff retry loop. Retries at 5s, 10s, 20s, 40s, then every 60s.
     * Keeps running until the payload is sent or the ViewModel is cleared.
     */
    private fun startRetryLoop(onSuccess: () -> Unit) {
        retryJob?.cancel()
        retryJob = viewModelScope.launch {
            val backoffMs = longArrayOf(5_000, 10_000, 20_000, 40_000)
            var attempt = 0
            while (isActive) {
                val waitMs = if (attempt < backoffMs.size) backoffMs[attempt] else 60_000L
                delay(waitMs)
                attempt++

                val payload   = pendingPayload   ?: break
                val tableName = pendingTableName ?: break

                if (trySend(payload, tableName)) {
                    onSubmitSuccess(payload, onSuccess)
                    break
                }
            }
        }
    }

    private fun onSubmitSuccess(payload: ScoutDataPayload, onSuccess: () -> Unit) {
        timerJob?.cancel()
        periodicSaveJob?.cancel()
        retryJob?.cancel()

        pendingPayload   = null
        pendingTableName = null

        // Invalidate scouted-IDs cache so findNextMatch reflects this submission
        val competition = Competition(uiState.competition, "")
        val position    = parsePositionLabel(uiState.positionLabel)
        matchRepository.invalidateScoutedIds(competition, position)

        viewModelScope.launch { matchStateStore.clear() }

        uiState = uiState.copy(
            isSubmitting  = false,
            submitSuccess = true,
            submitPending = false
        )
        viewModelScope.launch {
            delay(500)
            onSuccess()
        }
    }

    // ── Averages ──────────────────────────────────────────────────────────────

    private fun calculateAverages() {
        updateField("avg_intake", calcAvg("intake"))
        updateField("avg_shoot",  calcAvg("shoot"))
        updateField("avg_defend", calcAvg("defend"))
    }

    private fun calcAvg(action: String): Double {
        val totalMs    = uiState.timeTotals[action] ?: 0L
        val totalCount = uiState.timeCounts[action]  ?: 0
        return if (totalCount == 0) 0.0
        else ((totalMs.toDouble() / totalCount / 1000.0) * 10).toLong() / 10.0
    }

    private fun parsePositionLabel(label: String): ScoutPosition =
        when (label.replace(" ", "_").uppercase()) {
            "RED_1"  -> ScoutPosition.RED_1
            "RED_2"  -> ScoutPosition.RED_2
            "RED_3"  -> ScoutPosition.RED_3
            "BLUE_1" -> ScoutPosition.BLUE_1
            "BLUE_2" -> ScoutPosition.BLUE_2
            "BLUE_3" -> ScoutPosition.BLUE_3
            else     -> throw IllegalArgumentException("Invalid position label: $label")
        }

    companion object {
        fun factory(
            supabase: SupabaseClient,
            matchStateStore: MatchStateStore
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    ScoutViewModel(supabase, matchStateStore) as T
            }
    }
}