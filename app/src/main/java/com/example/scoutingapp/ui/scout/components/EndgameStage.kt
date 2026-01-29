package com.example.scoutingapp.ui.scout.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun EndgameStage(
    teamNumber: Int,
    matchId: Int,
    positionLabel: String,
    clockText: String,
    intakeCount: Int,
    shootCount: Int,
    dropCount: Int,
    defendCount: Int,
    onIncrement: (key: String) -> Unit,
    onDecrement: (key: String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Endgame is active for both alliances; greyed stage chip
        StageTopBar(
            teamNumber = teamNumber,
            positionLabel = positionLabel,
            stageChipText = "Endgame",
            matchLabel = "Quals $matchId",
            clockText = clockText,
            activeGrey = true
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Endgame is ACTIVE for both alliances.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFBDBDBD)
        )

        Spacer(Modifier.height(12.dp))

        FieldBox()

        Spacer(Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            CounterButton(
                label = "Intake",
                color = Color(0xFFFFC107),
                count = intakeCount,
                onPlus = { onIncrement("end_intake_ct") },
                onMinus = { onDecrement("end_intake_ct") }
            )
            CounterButton(
                label = "Shoot",
                color = Color(0xFFFF5722),
                count = shootCount,
                onPlus = { onIncrement("end_shoot_ct") },
                onMinus = { onDecrement("end_shoot_ct") }
            )
            CounterButton(
                label = "Drop",
                color = Color(0xFF9E9E9E),
                count = dropCount,
                onPlus = { onIncrement("end_drop_ct") },
                onMinus = { onDecrement("end_drop_ct") }
            )
            CounterButton(
                label = "Defend",
                color = Color(0xFF607D8B),
                count = defendCount,
                onPlus = { onIncrement("end_defend_ct") },
                onMinus = { onDecrement("end_defend_ct") }
            )
        }
    }
}