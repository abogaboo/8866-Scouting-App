package com.example.scoutingapp.ui.scout.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scoutingapp.R
import kotlinx.coroutines.delay

@Composable
fun AutoStage(
    teamNumber: Int,
    matchId: Int,
    positionLabel: String,
    clockText: String,
    scouterName: String,
    intakeTotalMs: Long,
    shootTotalMs: Long,
    defendTotalMs: Long,
    onTimeUpdate: (action: String, additionalMs: Long) -> Unit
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
                    text = "Quals $matchId - Auto",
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
        }

        Spacer(Modifier.height(24.dp))

        // Field view — weight(1f) fills remaining space; buttons no longer steal from it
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

        // Action buttons — fixed min-height so the field never shifts when timer appears
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HoldTimerButton(
                label = "Intake",
                totalMs = intakeTotalMs,
                backgroundColor = Color(0xFFEBB302),
                textColor = Color.Black,
                onTimeUpdate = { onTimeUpdate("auto_intake", it) }
            )
            HoldTimerButton(
                label = "Shoot",
                totalMs = shootTotalMs,
                backgroundColor = Color(0xFFEBB302),
                textColor = Color.Black,
                onTimeUpdate = { onTimeUpdate("auto_shoot", it) }
            )
            HoldTimerButton(
                label = "Defend",
                totalMs = defendTotalMs,
                backgroundColor = Color(0xFF6B6B6B),
                textColor = Color.White,
                onTimeUpdate = { onTimeUpdate("auto_defend", it) }
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun HoldTimerButton(
    label: String,
    totalMs: Long,
    backgroundColor: Color,
    textColor: Color,
    onTimeUpdate: (additionalMs: Long) -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    var startTime by remember { mutableLongStateOf(0L) }
    var currentPressMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            startTime = System.currentTimeMillis()
            while (isPressed) {
                currentPressMs = System.currentTimeMillis() - startTime
                delay(50)
            }
            val elapsed = System.currentTimeMillis() - startTime
            currentPressMs = 0L
            onTimeUpdate(elapsed)
        } else {
            currentPressMs = 0L
        }
    }

    val totalDisplaySec = totalMs / 1000.0
    val liveDisplaySec = currentPressMs / 1000.0

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .width(140.dp)
            // Always reserve enough height for label + live timer + total + padding.
            // This prevents layout reflow from pushing the field image upward.
            .heightIn(min = 90.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .heightIn(min = 58.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                color = textColor,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            // Live timer — visible only while held
            if (isPressed) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "▶ %.1fs".format(liveDisplaySec),
                    color = textColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            // Cumulative total — visible once any time has been recorded
            if (totalDisplaySec > 0) {
                Spacer(Modifier.height(if (isPressed) 2.dp else 4.dp))
                Text(
                    text = "Σ %.1fs".format(totalDisplaySec),
                    color = textColor.copy(alpha = 0.75f),
                    fontSize = 13.sp
                )
            }
        }
    }
}