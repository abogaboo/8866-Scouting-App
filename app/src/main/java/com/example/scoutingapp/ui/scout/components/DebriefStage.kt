package com.example.scoutingapp.ui.scout.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BG         = Color(0xFF2A2A2A)
private val SURFACE    = Color(0xFF3A3A3A)
private val CARD       = Color(0xFF444444)
private val ACCENT     = Color(0xFFEBB302)
private val TEXT       = Color(0xFFF0F0F0)
private val TEXT_DIM   = Color(0xFFAAAAAA)
private val GREEN      = Color(0xFF4CAF50)
private val UNSELECTED = Color(0xFF555555)

@Composable
fun DebriefStage(
    teamNumber: Int,
    matchId: Int,
    positionLabel: String,
    // Fields
    allianceAutoFuelScore: String,
    allianceTeleopFuelScore: String,
    fuelPercent: Int,
    fuelPercentTouched: Boolean,
    wonMatch: Boolean?,
    notes: String,
    isSubmitting: Boolean,
    canSubmit: Boolean,
    // Callbacks
    onAllianceAutoFuelScoreChange: (String) -> Unit,
    onAllianceTeleopFuelScoreChange: (String) -> Unit,
    onFuelPercentChange: (Int) -> Unit,
    onFuelPercentTouched: () -> Unit,
    onWonMatchChange: (Boolean) -> Unit,
    onNotesChange: (String) -> Unit,
    onBack: () -> Unit,
    onSubmit: () -> Unit
) {
    val isRed         = positionLabel.startsWith("Red", ignoreCase = true)
    val allianceColor = if (isRed) Color(0xFFDC143C) else Color(0xFF1565C0)
    val allianceLight = if (isRed) Color(0xFFFF5252) else Color(0xFF42A5F5)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BG)
    ) {
        // ── Alliance banner ───────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(allianceColor),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = positionLabel.uppercase(),
                    color = Color.White.copy(alpha = 0.75f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    letterSpacing = 3.sp
                )
                Spacer(Modifier.width(24.dp))
                Text(
                    text = "Team $teamNumber",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp
                )
                Spacer(Modifier.width(24.dp))
                Surface(
                    color = Color.White.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "QUALS $matchId",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.width(24.dp))
                Text(
                    text = "MATCH DEBRIEF",
                    color = Color.White.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    letterSpacing = 2.sp
                )
            }
        }

        // ── Body ──────────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // ── LEFT: Fuel scores + contribution ─────────────────────────────
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DebriefSectionCard(title = "Alliance Fuel Score") {
                    val autoVal   = allianceAutoFuelScore.toIntOrNull() ?: 0
                    val teleopVal = allianceTeleopFuelScore.toIntOrNull() ?: 0
                    val total     = autoVal + teleopVal

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Auto",
                                color = TEXT_DIM,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            OutlinedTextField(
                                value = allianceAutoFuelScore,
                                onValueChange = { new ->
                                    if (new.all { it.isDigit() }) onAllianceAutoFuelScoreChange(new)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("0", color = TEXT_DIM, fontSize = 13.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                isError = allianceAutoFuelScore.isBlank() && !canSubmit,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor        = TEXT,
                                    unfocusedTextColor      = TEXT,
                                    focusedContainerColor   = Color(0xFF333333),
                                    unfocusedContainerColor = Color(0xFF333333),
                                    focusedBorderColor      = allianceLight,
                                    unfocusedBorderColor    = Color(0xFF666666),
                                    errorBorderColor        = Color(0xFFFF5252),
                                    errorTextColor          = TEXT
                                )
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Teleop",
                                color = TEXT_DIM,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            OutlinedTextField(
                                value = allianceTeleopFuelScore,
                                onValueChange = { new ->
                                    if (new.all { it.isDigit() }) onAllianceTeleopFuelScoreChange(new)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("0", color = TEXT_DIM, fontSize = 13.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                isError = allianceTeleopFuelScore.isBlank() && !canSubmit,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor        = TEXT,
                                    unfocusedTextColor      = TEXT,
                                    focusedContainerColor   = Color(0xFF333333),
                                    unfocusedContainerColor = Color(0xFF333333),
                                    focusedBorderColor      = allianceLight,
                                    unfocusedBorderColor    = Color(0xFF666666),
                                    errorBorderColor        = Color(0xFFFF5252),
                                    errorTextColor          = TEXT
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total", color = TEXT_DIM, fontSize = 12.sp)
                        Text("$total pts", color = allianceLight, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }

                DebriefSectionCard(title = "Fuel Contribution") {
                    Text(
                        text = "Est. % of alliance fuel scored by this robot",
                        color = TEXT_DIM,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Slider(
                        value = fuelPercent.toFloat(),
                        onValueChange = {
                            onFuelPercentTouched()
                            onFuelPercentChange(it.toInt())
                        },
                        valueRange = 0f..100f,
                        steps = 99,
                        colors = SliderDefaults.colors(
                            thumbColor        = if (fuelPercentTouched) allianceLight else Color(0xFF888888),
                            activeTrackColor  = if (fuelPercentTouched) allianceLight else Color(0xFF888888),
                            inactiveTrackColor = UNSELECTED
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$fuelPercent%",
                            color = if (fuelPercentTouched) TEXT else TEXT_DIM,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        if (!fuelPercentTouched) {
                            Text(
                                text = "Touch slider to confirm",
                                color = Color(0xFFFF5252),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // ── RIGHT: Won match + notes + actions ────────────────────────────
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DebriefSectionCard(title = "Won Match?") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val yesSelected = wonMatch == true
                        Surface(
                            color = if (yesSelected) GREEN else UNSELECTED,
                            shape = RoundedCornerShape(8.dp),
                            onClick = { onWonMatchChange(true) },
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .then(
                                    if (yesSelected) Modifier.border(
                                        1.dp, GREEN.copy(alpha = 0.6f), RoundedCornerShape(8.dp)
                                    ) else Modifier
                                )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "YES",
                                    color = if (yesSelected) Color.Black else TEXT_DIM,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    letterSpacing = 1.sp
                                )
                            }
                        }

                        val noSelected = wonMatch == false
                        Surface(
                            color = if (noSelected) Color(0xFFDC143C) else UNSELECTED,
                            shape = RoundedCornerShape(8.dp),
                            onClick = { onWonMatchChange(false) },
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .then(
                                    if (noSelected) Modifier.border(
                                        1.dp, Color(0xFFDC143C).copy(alpha = 0.6f), RoundedCornerShape(8.dp)
                                    ) else Modifier
                                )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "NO",
                                    color = if (noSelected) Color.White else TEXT_DIM,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                    if (wonMatch == null && !canSubmit) {
                        Text(
                            text = "Required before submitting",
                            color = Color(0xFFFF5252),
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                DebriefSectionCard(title = "Notes", modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = onNotesChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(),
                        placeholder = {
                            Text(
                                "Observations, strategy, anything notable.",
                                color = TEXT_DIM,
                                fontSize = 13.sp
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor        = TEXT,
                            unfocusedTextColor      = TEXT,
                            focusedContainerColor   = Color(0xFF333333),
                            unfocusedContainerColor = Color(0xFF333333),
                            focusedBorderColor      = allianceLight,
                            unfocusedBorderColor    = Color(0xFF666666)
                        ),
                        maxLines = 10
                    )
                }

                // ── Action row ────────────────────────────────────────────────
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(0.4f)
                            .height(64.dp)
                    ) {
                        Text("← Back", color = TEXT_DIM, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    Button(
                        onClick = onSubmit,
                        enabled = !isSubmitting && canSubmit,
                        colors = ButtonDefaults.buttonColors(
                            containerColor         = ACCENT,
                            contentColor           = Color.Black,
                            disabledContainerColor = ACCENT.copy(alpha = 0.35f),
                            disabledContentColor   = Color.Black.copy(alpha = 0.4f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(0.6f)
                            .height(64.dp)
                    ) {
                        if (isSubmitting) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = Color.Black,
                                    strokeWidth = 2.5.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Text("Submitting...", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                        } else {
                            Text(
                                "Submit Match Data",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                        }
                    }
                }

                if (!canSubmit && !isSubmitting) {
                    Text(
                        text = buildString {
                            val missing = mutableListOf<String>()
                            if (wonMatch == null) missing.add("won match")
                            if (allianceAutoFuelScore.isBlank()) missing.add("auto fuel score")
                            if (allianceTeleopFuelScore.isBlank()) missing.add("teleop fuel score")
                            if (!fuelPercentTouched) missing.add("fuel contribution")
                            append("Still needed: ${missing.joinToString(", ")}")
                        },
                        color = Color(0xFFFF5252),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

@Composable
private fun DebriefSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(color = CARD, shape = RoundedCornerShape(12.dp), modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title.uppercase(),
                color = ACCENT,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(bottom = 10.dp)
            )
            content()
        }
    }
}