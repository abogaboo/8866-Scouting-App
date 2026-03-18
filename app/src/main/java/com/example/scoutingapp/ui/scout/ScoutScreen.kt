package com.example.scoutingapp.ui.scout

import android.util.Log
import android.util.Log.e
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.scoutingapp.data.supabase.SupabaseClientProvider
import com.example.scoutingapp.ui.scout.components.AutoStage
import com.example.scoutingapp.ui.scout.components.AutoWinnerScreen
import com.example.scoutingapp.ui.scout.components.EndgameStage
import com.example.scoutingapp.ui.scout.components.ShiftStage
import com.example.scoutingapp.ui.scout.components.StartStage
import com.example.scoutingapp.ui.scout.components.SummaryStage

@Composable
fun ScoutScreen(
    competition: String,
    matchId: Int,
    teamNumber: Int,
    positionLabel: String,
    scouterName: String,
    onFinish: () -> Unit
) {
    val supabase = SupabaseClientProvider.supabase
    val vm: ScoutViewModel = viewModel(
        factory = ScoutViewModel.factory(supabase)
    )

    LaunchedEffect(competition, matchId, teamNumber, positionLabel, scouterName) {
        vm.initialize(
            competition   = competition,
            matchId       = matchId,
            teamNumber    = teamNumber,
            positionLabel = positionLabel,
            scouterName   = scouterName
        )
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
                onPlay = { preload, onField ->
                    vm.onPlayFromStart(preload, onField)
                }
            )
        }

        is ScoutStage.Auto -> {
            AutoStage(
                teamNumber    = state.teamNumber,
                matchId       = state.matchId,
                positionLabel = state.positionLabel,
                clockText     = vm.formatClock(),
                scouterName   = state.scouterName,
                intakeTotalMs = state.timeTotals["auto_intake"] ?: 0L,
                shootTotalMs  = state.timeTotals["auto_shoot"] ?: 0L,
                defendTotalMs = state.timeTotals["auto_defend"] ?: 0L,
                onTimeUpdate  = { action, ms -> vm.addTime(action, ms) }
            )
        }

        is ScoutStage.AutoWinnerScreen -> {
            Log.e("CompetitionRepo", "moved to auto winner screen")
            AutoWinnerScreen(
                clockText     = vm.formatClock(),
                teamNumber    = state.teamNumber,
                positionLabel = state.positionLabel,
                onPickWinner  = { winner -> vm.setAutoWinner(winner) }
            )
        }

        is ScoutStage.Transition -> {
            ShiftStage(
                shiftNumber   = 0,
                isActive      = true,
                teamNumber    = state.teamNumber,
                matchId       = state.matchId,
                positionLabel = state.positionLabel,
                clockText     = vm.formatClock(),
                scouterName   = state.scouterName,
                intakeTotalMs = 0L,
                shootTotalMs  = 0L,
                defendTotalMs = 0L,
                onTimeUpdate  = { _, _ -> }
            )
        }

        is ScoutStage.Shift1 -> {
            ShiftStage(
                shiftNumber   = 1,
                isActive      = state.activeShifts.contains(1),
                teamNumber    = state.teamNumber,
                matchId       = state.matchId,
                positionLabel = state.positionLabel,
                clockText     = vm.formatClock(),
                scouterName   = state.scouterName,
                intakeTotalMs = state.timeTotals["s1_intake"] ?: 0L,
                shootTotalMs  = state.timeTotals["s1_shoot"] ?: 0L,
                defendTotalMs = state.timeTotals["s1_defend"] ?: 0L,
                onTimeUpdate  = { action, ms -> vm.addTime(action, ms) }
            )
        }

        is ScoutStage.Shift2 -> {
            ShiftStage(
                shiftNumber   = 2,
                isActive      = state.activeShifts.contains(2),
                teamNumber    = state.teamNumber,
                matchId       = state.matchId,
                positionLabel = state.positionLabel,
                clockText     = vm.formatClock(),
                scouterName   = state.scouterName,
                intakeTotalMs = state.timeTotals["s2_intake"] ?: 0L,
                shootTotalMs  = state.timeTotals["s2_shoot"] ?: 0L,
                defendTotalMs = state.timeTotals["s2_defend"] ?: 0L,
                onTimeUpdate  = { action, ms -> vm.addTime(action, ms) }
            )
        }

        is ScoutStage.Shift3 -> {
            ShiftStage(
                shiftNumber   = 3,
                isActive      = state.activeShifts.contains(3),
                teamNumber    = state.teamNumber,
                matchId       = state.matchId,
                positionLabel = state.positionLabel,
                clockText     = vm.formatClock(),
                scouterName   = state.scouterName,
                intakeTotalMs = state.timeTotals["s3_intake"] ?: 0L,
                shootTotalMs  = state.timeTotals["s3_shoot"] ?: 0L,
                defendTotalMs = state.timeTotals["s3_defend"] ?: 0L,
                onTimeUpdate  = { action, ms -> vm.addTime(action, ms) }
            )
        }

        is ScoutStage.Shift4 -> {
            ShiftStage(
                shiftNumber   = 4,
                isActive      = state.activeShifts.contains(4),
                teamNumber    = state.teamNumber,
                matchId       = state.matchId,
                positionLabel = state.positionLabel,
                clockText     = vm.formatClock(),
                scouterName   = state.scouterName,
                intakeTotalMs = state.timeTotals["s4_intake"] ?: 0L,
                shootTotalMs  = state.timeTotals["s4_shoot"] ?: 0L,
                defendTotalMs = state.timeTotals["s4_defend"] ?: 0L,
                onTimeUpdate  = { action, ms -> vm.addTime(action, ms) }
            )
        }

        is ScoutStage.Endgame -> {
            EndgameStage(
                teamNumber         = state.teamNumber,
                matchId            = state.matchId,
                positionLabel      = state.positionLabel,
                clockText          = vm.formatClock(),
                scouterName        = state.scouterName,
                intakeTotalMs      = state.timeTotals["end_intake"] ?: 0L,
                shootTotalMs       = state.timeTotals["end_shoot"] ?: 0L,
                defendTotalMs      = state.timeTotals["end_defend"] ?: 0L,
                onTimeUpdate       = { action, ms -> vm.addTime(action, ms) },
                onProceedToSummary = { vm.setStage(ScoutStage.Summary) },
                remainingSec = state.remainingSec
            )
        }

        is ScoutStage.Summary -> {
            SummaryStage(
                teamNumber                = state.teamNumber,
                matchId                   = state.matchId,
                positionLabel             = state.positionLabel,
                bump                      = (state.data["bump"] as? Boolean) ?: false,
                trench                    = (state.data["trench"] as? Boolean) ?: false,
                groundIntake              = (state.data["ground_intake"] as? Boolean) ?: false,
                station                   = (state.data["station"] as? Boolean) ?: false,
                driverSkill               = (state.data["driver_skill"] as? Int) ?: 3,
                aclimbLevel               = (state.data["aclimb_level"] as? Int) ?: 0,
                eclimbLevel               = (state.data["eclimb_level"] as? Int) ?: 0,
                fuelPercent               = (state.data["fuel_percent"] as? Int) ?: 0,
                allianceAutoFuelScore     = (state.data["alliance_auto_fuel_score"] as? String) ?: "",
                allianceTeleopFuelScore   = (state.data["alliance_teleop_fuel_score"] as? String) ?: "",
                wonMatch                  = state.data["won_match"] as? Boolean,
                notes                     = (state.data["notes"] as? String) ?: "",
                isSubmitting              = state.isSubmitting,
                canSubmit                 = state.canSubmit,
                onBumpChange              = { vm.updateField("bump", it) },
                onTrenchChange            = { vm.updateField("trench", it) },
                onGroundIntakeChange      = { vm.updateField("ground_intake", it) },
                onStationChange           = { vm.updateField("station", it) },
                onDriverSkillChange       = { vm.updateField("driver_skill", it) },
                onAclimbLevelChange       = { vm.updateField("aclimb_level", it) },
                onEclimbLevelChange       = { vm.updateField("eclimb_level", it) },
                onFuelPercentChange       = { vm.updateField("fuel_percent", it) },
                onAllianceAutoFuelScoreChange = { vm.updateField("alliance_auto_fuel_score", it) },
                onAllianceTeleopFuelScoreChange = { vm.updateField("alliance_teleop_fuel_score", it) },
                onWonMatchChange          = { vm.updateField("won_match", it) },
                onNotesChange             = { vm.updateField("notes", it) },
                onSubmit                  = { vm.submitData(onSuccess = onFinish) }
            )
        }
    }
}