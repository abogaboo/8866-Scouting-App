package com.example.scoutingapp.ui.scout.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StartStage(
    teamNumber: Int,
    matchId: Int,
    positionLabel: String, // "Red 1" / "Blue 3"
    clockText: String,
    initialPreload: Boolean,
    initialOnField: Boolean,
    onPlay: (preload: Boolean, onField: Boolean) -> Unit
) {
    var preload by remember { mutableStateOf(initialPreload) }
    var onField by remember { mutableStateOf(initialOnField) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // Top bar
        StageTopBar(
            teamNumber = teamNumber,
            positionLabel = positionLabel,
            stageChipText = "Start",
            matchLabel = "Quals $matchId",
            clockText = clockText,
            activeGrey = false
        )

        Spacer(Modifier.height(16.dp))

        // Field graphic placeholder
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFF2B2B2B), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Field View",
                color = Color.LightGray,
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(Modifier.height(16.dp))

        // Bottom controls
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            YesNoSelector(
                label = "Fuel Preload",
                value = preload,
                onChange = { preload = it }
            )

            YesNoSelector(
                label = "On Field",
                value = onField,
                onChange = { onField = it }
            )

            FilledTonalButton(
                onClick = { onPlay(preload, onField) },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("▶ Start", fontSize = 18.sp)
            }
        }
    }
}