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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.scoutingapp.ui.scout.Alliance
import kotlinx.coroutines.delay

@Composable
fun AutoStage(
    teamNumber: Int,
    matchId: Int,
    positionLabel: String,
    clockText: String,
    intakeTotalMs: Long,
    shootTotalMs: Long,
    defendTotalMs: Long,
    onTimeUpdate: (action: String, additionalMs: Long) -> Unit,
    autoWinner: Alliance?,
    onPickWinner: (Alliance) -> Unit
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

        // Action buttons (hold to track time)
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

        // Auto winner selection
        if (autoWinner == null) {
            Text(
                text = "Who won auto?",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)) {
                Surface(
                    color = Color(0xFFDC143C),
                    shape = RoundedCornerShape(12.dp),
                    onClick = { onPickWinner(Alliance.RED) }
                ) {
                    Text(
                        text = "Red",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 32.dp, vertical = 12.dp)
                    )
                }
                Surface(
                    color = Color(0xFF1E90FF),
                    shape = RoundedCornerShape(12.dp),
                    onClick = { onPickWinner(Alliance.BLUE) }
                ) {
                    Text(
                        text = "Blue",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 32.dp, vertical = 12.dp)
                    )
                }
            }
        }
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
    var startTime by remember { mutableStateOf(0L) }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            startTime = System.currentTimeMillis()
            while (isPressed) {
                delay(100)
            }
            // When released, calculate elapsed time
            val elapsed = System.currentTimeMillis() - startTime
            onTimeUpdate(elapsed)
        }
    }

    val displayTime = totalMs / 1000.0

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .width(140.dp)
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
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                color = textColor,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            if (displayTime > 0) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "%.1fs".format(displayTime),
                    color = textColor,
                    fontSize = 14.sp
                )
            }
        }
    }
}
