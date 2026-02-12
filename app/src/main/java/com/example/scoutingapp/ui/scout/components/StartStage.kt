package com.example.scoutingapp.ui.scout.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    initialPreload: Boolean,
    initialOnField: Boolean,
    onPlay: (preload: Boolean, onField: Boolean) -> Unit
) {
    var preload by remember { mutableStateOf(initialPreload) }
    var onField by remember { mutableStateOf(initialOnField) }

    val isRed = positionLabel.startsWith("Red", ignoreCase = true)
    val allianceColor = if (isRed) Color(0xFFDC143C) else Color(0xFF1E90FF)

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

            Surface(
                color = allianceColor,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = positionLabel,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Surface(
                color = Color(0xFFEBB302),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Quals $matchId - Start",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            Surface(
                color = Color(0xFFEBB302),
                shape = RoundedCornerShape(8.dp),
                onClick = { onPlay(preload, onField) }
            ) {
                Text(
                    text = "▶",
                    color = Color.Black,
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
    value: Boolean,
    onChange: (Boolean) -> Unit
) {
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
                color = if (value) Color(0xFFEBB302) else Color(0xFF6B6B6B),
                shape = RoundedCornerShape(8.dp),
                onClick = { onChange(true) }
            ) {
                Text(
                    text = "Yes",
                    color = if (value) Color.Black else Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
            Surface(
                color = if (!value) Color(0xFF6B6B6B) else Color(0xFF3E3E3E),
                shape = RoundedCornerShape(8.dp),
                onClick = { onChange(false) }
            ) {
                Text(
                    text = "No",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
        }
    }
}
