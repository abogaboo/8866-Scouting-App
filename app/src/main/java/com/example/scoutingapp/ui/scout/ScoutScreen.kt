package com.example.scoutingapp.ui.scout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.scoutingapp.ui.scout.components.AutoStage
import com.example.scoutingapp.ui.scout.components.EndgameStage
import com.example.scoutingapp.ui.scout.components.ShiftStage
import com.example.scoutingapp.ui.scout.components.StartStage

@Composable
fun ScoutScreen(
    competition: String,
    matchId: Int,
    teamNumber: Int,
    positionLabel: String,   // "Red 1" / "Blue 3"
    scouterName: String,
    onFinish: () -> Unit
) {
    val vm: ScoutViewModel = viewModel()

    // Run initialize once for this match
    LaunchedEffect(competition, matchId, teamNumber, positionLabel, scouterName) {
        vm.initialize(
            competition = competition,
            matchId = matchId,
            teamNumber = teamNumber,
            positionLabel = positionLabel,
            scouterName = scouterName
        )
    }

    val state = vm.uiState

    when (state.stage) {
        is ScoutStage.Start -> {
            StartStage(
                teamNumber = state.teamNumber,
                matchId = state.matchId,
                positionLabel = state.positionLabel,
                clockText = vm.formatClock(),
                initialPreload = (state.data["preload"] as? Boolean) ?: false,
                initialOnField = (state.data["on_field"] as? Boolean) ?: true,
                onPlay = { preload, onField ->
                    vm.onPlayFromStart(preload, onField)
                }
            )
        }

        is ScoutStage.Auto -> {
            AutoStage(
                teamNumber = state.teamNumber,
                matchId = state.matchId,
                positionLabel = state.positionLabel,
                clockText = vm.formatClock(),
                intakeCount = (state.data["auto_intake_ct"] as? Int) ?: 0,
                shootCount  = (state.data["auto_shoot_ct"]  as? Int) ?: 0,
                dropCount   = (state.data["auto_drop_ct"]   as? Int) ?: 0,
                defendCount = (state.data["auto_defend_ct"] as? Int) ?: 0,
                onIncrement = { field -> vm.increment(field) },
                onDecrement = { field -> vm.decrement(field) },
                autoWinner = state.autoWinner,
                onPickWinner = { winner -> vm.setAutoWinner(winner) }
            )
        }

        is ScoutStage.Transition -> {
            // Optional: simple banner if you want; leaving empty per request
        }

        is ScoutStage.Shift1 -> {
            val active = state.activeShifts.contains(1)
            ShiftStage(
                shiftNumber = 1,
                isActive = active,
                teamNumber = state.teamNumber,
                matchId = state.matchId,
                positionLabel = state.positionLabel,
                clockText = vm.formatClock(),
                intakeCount = (state.data["s1_intake_ct"] as? Int) ?: 0,
                shootCount  = (state.data["s1_shoot_ct"]  as? Int) ?: 0,
                dropCount   = (state.data["s1_drop_ct"]   as? Int) ?: 0,
                defendCount = (state.data["s1_defend_ct"] as? Int) ?: 0,
                onIncrement = { key -> vm.increment(key) },
                onDecrement = { key -> vm.decrement(key) }
            )
        }

        is ScoutStage.Shift2 -> {
            val active = state.activeShifts.contains(2)
            ShiftStage(
                shiftNumber = 2,
                isActive = active,
                teamNumber = state.teamNumber,
                matchId = state.matchId,
                positionLabel = state.positionLabel,
                clockText = vm.formatClock(),
                intakeCount = (state.data["s2_intake_ct"] as? Int) ?: 0,
                shootCount  = (state.data["s2_shoot_ct"]  as? Int) ?: 0,
                dropCount   = (state.data["s2_drop_ct"]   as? Int) ?: 0,
                defendCount = (state.data["s2_defend_ct"] as? Int) ?: 0,
                onIncrement = { key -> vm.increment(key) },
                onDecrement = { key -> vm.decrement(key) }
            )
        }

        is ScoutStage.Shift3 -> {
            val active = state.activeShifts.contains(3)
            ShiftStage(
                shiftNumber = 3,
                isActive = active,
                teamNumber = state.teamNumber,
                matchId = state.matchId,
                positionLabel = state.positionLabel,
                clockText = vm.formatClock(),
                intakeCount = (state.data["s3_intake_ct"] as? Int) ?: 0,
                shootCount  = (state.data["s3_shoot_ct"]  as? Int) ?: 0,
                dropCount   = (state.data["s3_drop_ct"]   as? Int) ?: 0,
                defendCount = (state.data["s3_defend_ct"] as? Int) ?: 0,
                onIncrement = { key -> vm.increment(key) },
                onDecrement = { key -> vm.decrement(key) }
            )
        }

        is ScoutStage.Shift4 -> {
            val active = state.activeShifts.contains(4)
            ShiftStage(
                shiftNumber = 4,
                isActive = active,
                teamNumber = state.teamNumber,
                matchId = state.matchId,
                positionLabel = state.positionLabel,
                clockText = vm.formatClock(),
                intakeCount = (state.data["s4_intake_ct"] as? Int) ?: 0,
                shootCount  = (state.data["s4_shoot_ct"]  as? Int) ?: 0,
                dropCount   = (state.data["s4_drop_ct"]   as? Int) ?: 0,
                defendCount = (state.data["s4_defend_ct"] as? Int) ?: 0,
                onIncrement = { key -> vm.increment(key) },
                onDecrement = { key -> vm.decrement(key) }
            )
        }

        is ScoutStage.Endgame -> {
            // Endgame is active for both alliances
            EndgameStage(
                teamNumber = state.teamNumber,
                matchId = state.matchId,
                positionLabel = state.positionLabel,
                clockText = vm.formatClock(),
                intakeCount = (state.data["end_intake_ct"] as? Int) ?: 0,
                shootCount  = (state.data["end_shoot_ct"]  as? Int) ?: 0,
                dropCount   = (state.data["end_drop_ct"]   as? Int) ?: 0,
                defendCount = (state.data["end_defend_ct"] as? Int) ?: 0,
                onIncrement = { key -> vm.increment(key) },
                onDecrement = { key -> vm.decrement(key) }
            )
        }

        is ScoutStage.Summary -> {
            // Build your summary, then:
            // LaunchedEffect(Unit) { vm.submitData(); onFinish() }
        }
    }
}