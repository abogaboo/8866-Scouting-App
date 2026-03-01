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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    var currentPressMs by remember { mutableLongStateOf(0L) }

    // Accumulated ms for the current merged press sequence.
    // Grows across multiple rapid taps; committed as a single entry once the
    // gap between taps exceeds 200 ms.
    var pendingMs by remember { mutableLongStateOf(0L) }

    // Timestamp of the most recent release — used to measure the gap before
    // the next press so we know whether to merge or commit.
    var lastReleaseTime by remember { mutableLongStateOf(0L) }

    // Debounce job: started on every release, cancelled if the button is
    // re-pressed within 200 ms. If it runs to completion it commits pendingMs.
    var commitJob by remember { mutableStateOf<Job?>(null) }

    val scope = rememberCoroutineScope()
    val liveDisplaySec = currentPressMs / 1000.0

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .width(140.dp)
            .heightIn(min = 90.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        val pressStart = System.currentTimeMillis()
                        val gapMs = pressStart - lastReleaseTime

                        // If we're within the 200 ms merge window, cancel the
                        // pending commit — this press continues the same sequence.
                        // Otherwise start fresh (pendingMs should already be 0
                        // because the previous commit job ran to completion, but
                        // reset defensively just in case).
                        if (gapMs < 200L) {
                            commitJob?.cancel()
                        } else {
                            pendingMs = 0L
                        }

                        isPressed = true

                        // Live display ticker
                        val tickJob = scope.launch {
                            while (true) {
                                currentPressMs = System.currentTimeMillis() - pressStart
                                delay(50)
                            }
                        }

                        tryAwaitRelease()

                        val heldMs = System.currentTimeMillis() - pressStart
                        tickJob.cancel()
                        currentPressMs = 0L
                        isPressed = false
                        lastReleaseTime = System.currentTimeMillis()

                        // Only count presses that were held for at least 200 ms.
                        if (heldMs >= 200L) {
                            pendingMs += heldMs

                            // Wait 200 ms; if no new press arrives, commit as one entry.
                            commitJob = scope.launch {
                                delay(200L)
                                val toCommit = pendingMs
                                pendingMs = 0L
                                onTimeUpdate(toCommit)
                            }
                        }
                        // If heldMs < 200 ms this tap is ignored entirely — pendingMs
                        // unchanged, no new commit job started.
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
            if (isPressed) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "▶ %.1fs".format(liveDisplaySec),
                    color = textColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}