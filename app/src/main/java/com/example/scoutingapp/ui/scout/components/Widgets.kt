package com.example.scoutingapp.ui.scout.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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

@Composable
fun HoldTimerButton(
    label: String,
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

                        // If within the 200 ms merge window, cancel the
                        // pending commit — this press continues the same sequence.
                        // Otherwise, start fresh (pendingMs should already be 0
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
                                delay(50)
                                currentPressMs = System.currentTimeMillis() - pressStart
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