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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
fun EndgameStage(
    teamNumber: Int,
    matchId: Int,
    positionLabel: String,
    clockText: String,
    remainingSec: Int,
    scouterName: String,
    intakeTotalMs: Long,
    shootTotalMs: Long,
    defendTotalMs: Long,
    onTimeUpdate: (action: String, additionalMs: Long) -> Unit,
    onProceedToSummary: () -> Unit
) {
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "$teamNumber",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                if (scouterName.isNotBlank()) {
                    val displayName = scouterName.replace('_', ' ')
                        .split(' ')
                        .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                    Surface(
                        color = Color(0xFF555555),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Scouter: ",
                                color = Color(0xFF888888),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = displayName,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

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
                    text = "Quals $matchId - Endgame",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            Text(
                text = clockText,
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )

            if (remainingSec == 0) {
                Button(
                    onClick = onProceedToSummary,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Proceed to Summary →",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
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

        // Action buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.wrapContentWidth()
        ) {
            HoldTimerButton(
                label = "Intake",
                totalMs = intakeTotalMs,
                backgroundColor = Color(0xFFEBB302),
                textColor = Color.Black,
                onTimeUpdate = { onTimeUpdate("end_intake", it) }
            )
            HoldTimerButton(
                label = "Shoot",
                totalMs = shootTotalMs,
                backgroundColor = Color(0xFFEBB302),
                textColor = Color.Black,
                onTimeUpdate = { onTimeUpdate("end_shoot", it) }
            )
            HoldTimerButton(
                label = "Defend",
                totalMs = defendTotalMs,
                backgroundColor = Color(0xFF6B6B6B),
                textColor = Color.White,
                onTimeUpdate = { onTimeUpdate("end_defend", it) }
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}