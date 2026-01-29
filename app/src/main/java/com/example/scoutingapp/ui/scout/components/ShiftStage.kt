package com.example.scoutingapp.ui.scout.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun ShiftStage(
    shiftNumber: Int,
    isActive: Boolean,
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
    val prefix = "s${shiftNumber}"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top bar with ACTIVE highlight (greyed when active)
        StageTopBar(
            teamNumber = teamNumber,
            positionLabel = positionLabel,
            stageChipText = "Shift $shiftNumber",
            matchLabel = "Quals $matchId",
            clockText = clockText,
            activeGrey = isActive
        )

        Spacer(Modifier.height(12.dp))

        // Optional hint
        Text(
            text = if (isActive) "This shift is ACTIVE for your alliance." else "This shift is INACTIVE for your alliance.",
            style = MaterialTheme.typography.bodyMedium,
            color = if (isActive) Color(0xFFBDBDBD) else Color(0xFFB0BEC5)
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
                onPlus = { onIncrement("${prefix}_intake_ct") },
                onMinus = { onDecrement("${prefix}_intake_ct") }
            )
            CounterButton(
                label = "Shoot",
                color = Color(0xFFFF5722),
                count = shootCount,
                onPlus = { onIncrement("${prefix}_shoot_ct") },
                onMinus = { onDecrement("${prefix}_shoot_ct") }
            )
            CounterButton(
                label = "Drop",
                color = Color(0xFF9E9E9E),
                count = dropCount,
                onPlus = { onIncrement("${prefix}_drop_ct") },
                onMinus = { onDecrement("${prefix}_drop_ct") }
            )
            CounterButton(
                label = "Defend",
                color = Color(0xFF607D8B),
                count = defendCount,
                onPlus = { onIncrement("${prefix}_defend_ct") },
                onMinus = { onDecrement("${prefix}_defend_ct") }
            )
        }
    }
}