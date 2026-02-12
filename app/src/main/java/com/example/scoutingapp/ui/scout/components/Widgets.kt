package com.example.scoutingapp.ui.scout.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TeamPill(teamNumber: Int, positionLabel: String) {
    val isRed = positionLabel.startsWith("Red", ignoreCase = true)
    Surface(
        color = if (isRed) Color(0xFFB71C1C) else Color(0xFF0D47A1),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = "$teamNumber",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(8.dp))
            AssistChip(
                onClick = {},
                label = { Text(positionLabel, color = Color.White) },
                colors = AssistChipDefaults.assistChipColors(containerColor = Color.Transparent)
            )
        }
    }
}

@Composable
private fun StageChip(text: String, activeGrey: Boolean) {
    val bg = if (activeGrey) Color(0xFF616161) else Color(0xFFFFD54F) // grey when ACTIVE
    val fg = if (activeGrey) Color.White else Color.Black
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * Standardized top bar with:
 * - Team pill (team + alliance)
 * - Stage chip (greyed when ACTIVE for shifts / endgame)
 * - Match label
 * - Clock (right aligned)
 */
@Composable
fun StageTopBar(
    teamNumber: Int,
    positionLabel: String,
    stageChipText: String?,
    matchLabel: String,
    clockText: String,
    activeGrey: Boolean = false
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        TeamPill(teamNumber, positionLabel)
        Spacer(Modifier.width(12.dp))

        if (stageChipText != null) {
            StageChip(stageChipText, activeGrey = activeGrey)
            Spacer(Modifier.width(12.dp))
        }

        Text(matchLabel, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))

        Text(
            text = clockText,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )
    }
}

@Composable
fun FieldBox(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(Color(0xFF2B2B2B), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text("Field View", color = Color.LightGray, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun CounterButton(
    label: String,
    color: Color,
    count: Int,
    onPlus: () -> Unit,
    onMinus: () -> Unit
) {
    Surface(
        color = color.copy(alpha = 0.18f),
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            Modifier
                .width(140.dp)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text("$count", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Row {
                FilledTonalButton(onClick = onMinus, enabled = count > 0) { Text("−") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = onPlus) { Text("+") }
            }
        }
    }
}

@Composable
fun WinnerButton(
    text: String,
    background: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) background else background.copy(alpha = 0.8f)
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun YesNoSelector(
    label: String,
    value: Boolean,
    onChange: (Boolean) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(6.dp))
        Row {
            FilterChip(
                selected = value,
                onClick = { onChange(true) },
                label = { Text("Yes") }
            )
            Spacer(Modifier.width(8.dp))
            FilterChip(
                selected = !value,
                onClick = { onChange(false) },
                label = { Text("No") }
            )
        }
    }
}