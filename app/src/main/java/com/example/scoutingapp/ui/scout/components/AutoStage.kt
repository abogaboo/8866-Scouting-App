package com.example.scoutingapp.ui.scout.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scoutingapp.ui.scout.Alliance

@Composable
fun AutoStage(
    teamNumber: Int,
    matchId: Int,
    positionLabel: String,
    clockText: String,
    intakeCount: Int,
    shootCount: Int,
    dropCount: Int,
    defendCount: Int,
    onIncrement: (field: String) -> Unit,
    onDecrement: (field: String) -> Unit,
    autoWinner: Alliance?,                // null until chosen
    onPickWinner: (Alliance) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // LEFT: Field + action buttons
        Column(
            modifier = Modifier
                .weight(3f)
                .fillMaxHeight()
        ) {
            StageTopBar(
                teamNumber = teamNumber,
                positionLabel = positionLabel,
                stageChipText = "Auto",
                matchLabel = "Quals $matchId",
                clockText = clockText,
                activeGrey = false // grey highlight reserved for active Shifts + Endgame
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
                    onPlus = { onIncrement("auto_intake_ct") },
                    onMinus = { onDecrement("auto_intake_ct") }
                )
                CounterButton(
                    label = "Shoot",
                    color = Color(0xFFFF5722),
                    count = shootCount,
                    onPlus = { onIncrement("auto_shoot_ct") },
                    onMinus = { onDecrement("auto_shoot_ct") }
                )
                CounterButton(
                    label = "Drop",
                    color = Color(0xFF9E9E9E),
                    count = dropCount,
                    onPlus = { onIncrement("auto_drop_ct") },
                    onMinus = { onDecrement("auto_drop_ct") }
                )
                CounterButton(
                    label = "Defend",
                    color = Color(0xFF607D8B),
                    count = defendCount,
                    onPlus = { onIncrement("auto_defend_ct") },
                    onMinus = { onDecrement("auto_defend_ct") }
                )
            }
        }

        Spacer(Modifier.width(16.dp))

        // RIGHT: Winner prompt (blocks visually until chosen)
        Column(
            modifier = Modifier
                .weight(2f)
                .fillMaxHeight()
                .background(Color(0xFF3B3838), RoundedCornerShape(12.dp)),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = clockText,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Who scored the most auto points?",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            Spacer(Modifier.height(16.dp))

            Row {
                WinnerButton(
                    text = "Red",
                    background = Color(0xFFB71C1C),
                    selected = autoWinner == Alliance.RED,
                    onClick = { onPickWinner(Alliance.RED) }
                )
                Spacer(Modifier.width(12.dp))
                WinnerButton(
                    text = "Blue",
                    background = Color(0xFF0D47A1),
                    selected = autoWinner == Alliance.BLUE,
                    onClick = { onPickWinner(Alliance.BLUE) }
                )
            }
        }
    }
}
