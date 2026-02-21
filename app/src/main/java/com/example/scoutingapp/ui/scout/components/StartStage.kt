// app/src/main/java/com/example/scoutingapp/ui/scout/components/StartStage.kt

package com.example.scoutingapp.ui.scout.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scoutingapp.R

@Composable
fun StartStage(
    teamNumber: Int,
    matchId: Int,
    positionLabel: String,
    clockText: String,
    initialPreload: Boolean?,
    initialOnField: Boolean?,
    onPlay: (preload: Boolean, onField: Boolean) -> Unit
) {
    var preload by remember { mutableStateOf(initialPreload) }
    var onField by remember { mutableStateOf(initialOnField) }
    var showValidationError by remember { mutableStateOf(false) }

    val bothSelected = preload != null && onField != null

    val isRed = positionLabel.startsWith("Red", ignoreCase = true)
    val allianceColor = if (isRed) Color(0xFFDC143C) else Color(0xFF1E90FF)

    if (showValidationError) {
        val missing = buildList {
            if (preload == null) add("Fuel Preload")
            if (onField == null) add("On Field")
        }
        AlertDialog(
            onDismissRequest = { showValidationError = false },
            title = { Text("Selection Required") },
            text = { Text("Please select a value for ${missing.joinToString(" and ")} before starting the match.") },
            confirmButton = {
                TextButton(onClick = { showValidationError = false }) {
                    Text("OK")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF3E3E3E))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
// Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$teamNumber",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Surface(color = allianceColor, shape = RoundedCornerShape(8.dp)) {
                Text(
                    text = positionLabel,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            Surface(color = Color(0xFFEBB302), shape = RoundedCornerShape(8.dp)) {
                Text(
                    text = "Quals $matchId - Start",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

// Play button — shows validation dialog if selectors not filled
            Surface(
                color = if (bothSelected) Color(0xFFEBB302) else Color(0xFF6B6B6B),
                shape = RoundedCornerShape(8.dp),
                onClick = {
                    if (bothSelected) onPlay(preload!!, onField!!)
                    else showValidationError = true
                }
            ) {
                Text(
                    text = "▶",
                    color = if (bothSelected) Color.Black else Color(0xFF9E9E9E),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            Text(
                text = clockText,
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(24.dp))

// Field view
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFF2B2B2B), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.field_layout),
                contentDescription = "Field",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }

        Spacer(Modifier.height(24.dp))

// Bottom controls
        Row(
            horizontalArrangement = Arrangement.spacedBy(48.dp, Alignment.CenterHorizontally),
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StartStageYesNoSelector(
                label = "Fuel Preload",
                value = preload,
                onChange = { preload = it }
            )
            StartStageYesNoSelector(
                label = "On Field",
                value = onField,
                onChange = { onField = it }
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun StartStageYesNoSelector(
    label: String,
    value: Boolean?,
    onChange: (Boolean) -> Unit
) {
    val yesColor = when (value) {
        true -> Color(0xFFEBB302)
        false -> Color(0xFF6B6B6B)
        null -> Color(0xFF6B6B6B)
    }
    val noColor = when (value) {
        false -> Color(0xFFEBB302)
        true -> Color(0xFF6B6B6B)
        null -> Color(0xFF6B6B6B)
    }
    val yesTextColor = if (value == true) Color.Black else Color.White
    val noTextColor = if (value == false) Color.Black else Color.White

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                color = yesColor,
                shape = RoundedCornerShape(8.dp),
                onClick = { onChange(true) }
            ) {
                Text(
                    text = "Yes",
                    color = yesTextColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
            Surface(
                color = noColor,
                shape = RoundedCornerShape(8.dp),
                onClick = { onChange(false) }
            ) {
                Text(
                    text = "No",
                    color = noTextColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
        }
    }
}