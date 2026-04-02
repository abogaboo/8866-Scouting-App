package com.example.scoutingapp.ui.scout

import android.util.Log
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.scoutingapp.data.scout.MatchStateStore
import com.example.scoutingapp.data.supabase.SupabaseClientProvider
import com.example.scoutingapp.ui.scout.components.AutoWinnerScreen
import com.example.scoutingapp.ui.scout.components.CapabilitiesStage
import com.example.scoutingapp.ui.scout.components.DebriefStage
import com.example.scoutingapp.ui.scout.components.MainScoutingStage
import com.example.scoutingapp.ui.scout.components.StartStage
import kotlinx.coroutines.flow.first

@Composable
fun ScoutScreen(
    competition: String,
    matchId: Int,
    teamNumber: Int,
    positionLabel: String,
    scouterName: String,
    isResume: Boolean = false,
    matchStateStore: MatchStateStore,
    onFinish: () -> Unit
) {
    val supabase = SupabaseClientProvider.supabase
    val vm: ScoutViewModel = viewModel(
        factory = ScoutViewModel.factory(supabase, matchStateStore)
    )

    LaunchedEffect(competition, matchId, teamNumber, positionLabel, scouterName, isResume) {
        if (scouterName.isBlank()) return@LaunchedEffect
        if (isResume) {
            val saved = matchStateStore.savedStateFlow.first()
            if (saved != null) {
                val effectiveName = saved.scouterName.ifBlank { scouterName }
                vm.restoreFrom(saved.copy(scouterName = effectiveName))
            } else {
                vm.initialize(competition, matchId, teamNumber, positionLabel, scouterName)
            }
        } else {
            vm.initialize(competition, matchId, teamNumber, positionLabel, scouterName)
        }
    }

    val state = vm.uiState

    if (state.submitError != null) {
        AlertDialog(
            onDismissRequest = { vm.clearSubmitError() },
            title = { Text("Submission Error") },
            text  = { Text(state.submitError) },
            confirmButton = {
                TextButton(onClick = { vm.clearSubmitError() }) { Text("OK") }
            }
        )
    }

    when (state.stage) {
        is ScoutStage.Start -> {
            StartStage(
                teamNumber     = state.teamNumber,
                matchId        = state.matchId,
                positionLabel  = state.positionLabel,
                clockText      = vm.formatClock(),
                scouterName    = state.scouterName,
                initialPreload = state.data["preload"] as? Boolean,
                initialOnField = state.data["on_field"] as? Boolean,
                onPlay         = { preload, onField -> vm.onPlayFromStart(preload, onField) }
            )
        }

        is ScoutStage.Auto -> {
            MainScoutingStage(
                teamNumber         = state.teamNumber,
                matchId            = state.matchId,
                positionLabel      = state.positionLabel,
                stageLabel         = "Auto",
                clockText          = vm.formatClock(),
                scouterName        = state.scouterName,
                remainingSec       = state.remainingSec,
                showProceedButton  = false,
                onTimeUpdate       = { action, ms -> vm.addTime(action, ms) },
                onProceedToSummary = {}
            )
        }

        is ScoutStage.AutoWinnerScreen -> {
            Log.e("ScoutScreen", "moved to auto winner screen")
            AutoWinnerScreen(
                clockText     = vm.formatClock(),
                teamNumber    = state.teamNumber,
                positionLabel = state.positionLabel,
                onPickWinner  = { winner -> vm.setAutoWinner(winner) }
            )
        }

        // Single composition node across Transition → Shift1–4 → Endgame
        // prevents button release on stage change.
        is ScoutStage.Transition,
        is ScoutStage.Shift1,
        is ScoutStage.Shift2,
        is ScoutStage.Shift3,
        is ScoutStage.Shift4,
        is ScoutStage.Endgame -> {
            key("main_scouting_stage") {
                val stageLabel = when (state.stage) {
                    is ScoutStage.Transition -> "Transition"
                    is ScoutStage.Shift1     -> if (state.activeShifts.contains(1)) "Active Shift" else "Inactive Shift"
                    is ScoutStage.Shift2     -> if (state.activeShifts.contains(2)) "Active Shift" else "Inactive Shift"
                    is ScoutStage.Shift3     -> if (state.activeShifts.contains(3)) "Active Shift" else "Inactive Shift"
                    is ScoutStage.Shift4     -> if (state.activeShifts.contains(4)) "Active Shift" else "Inactive Shift"
                    is ScoutStage.Endgame    -> "Endgame"
                    else                     -> ""
                }
                MainScoutingStage(
                    teamNumber         = state.teamNumber,
                    matchId            = state.matchId,
                    positionLabel      = state.positionLabel,
                    stageLabel         = stageLabel,
                    clockText          = vm.formatClock(),
                    scouterName        = state.scouterName,
                    remainingSec       = state.remainingSec,
                    showProceedButton  = state.stage is ScoutStage.Endgame,
                    onTimeUpdate       = { action, ms -> vm.addTime(action, ms) },
                    onProceedToSummary = { vm.setStage(ScoutStage.Capabilities) }
                )
            }
        }

        is ScoutStage.Capabilities -> {
            CapabilitiesStage(
                teamNumber           = state.teamNumber,
                matchId              = state.matchId,
                positionLabel        = state.positionLabel,
                bump                 = (state.data["bump"]          as? Boolean) ?: false,
                trench               = (state.data["trench"]        as? Boolean) ?: false,
                groundIntake         = (state.data["ground_intake"] as? Boolean) ?: false,
                station              = (state.data["station"]       as? Boolean) ?: false,
                driverSkill          = state.data["driver_skill"]   as? Int,
                onBumpChange         = { vm.updateField("bump", it) },
                onTrenchChange       = { vm.updateField("trench", it) },
                onGroundIntakeChange = { vm.updateField("ground_intake", it) },
                onStationChange      = { vm.updateField("station", it) },
                onDriverSkillChange  = { vm.updateField("driver_skill", it) },
                onNext               = { vm.setStage(ScoutStage.Debrief) }
            )
        }

        is ScoutStage.Debrief -> {
            DebriefStage(
                teamNumber                      = state.teamNumber,
                matchId                         = state.matchId,
                positionLabel                   = state.positionLabel,
                allianceAutoFuelScore           = (state.data["alliance_auto_fuel_score"]   as? String) ?: "",
                allianceTeleopFuelScore         = (state.data["alliance_teleop_fuel_score"] as? String) ?: "",
                fuelPercent                     = (state.data["fuel_percent"] as? Int) ?: 0,
                fuelPercentTouched              = state.fuelPercentTouched,
                wonMatch                        = state.data["won_match"] as? Boolean,
                notes                           = (state.data["notes"] as? String) ?: "",
                isSubmitting                    = state.isSubmitting,
                canSubmit                       = state.canSubmit,
                onAllianceAutoFuelScoreChange   = { vm.updateField("alliance_auto_fuel_score", it) },
                onAllianceTeleopFuelScoreChange = { vm.updateField("alliance_teleop_fuel_score", it) },
                onFuelPercentChange             = { vm.updateField("fuel_percent", it) },
                onFuelPercentTouched            = { vm.setFuelPercentTouched() },
                onWonMatchChange                = { vm.updateField("won_match", it) },
                onNotesChange                   = { vm.updateField("notes", it) },
                onBack                          = { vm.setStage(ScoutStage.Capabilities) },
                onSubmit                        = { vm.submitData(onSuccess = onFinish) }
            )
        }
    }
}