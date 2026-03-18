package com.example.scoutingapp.ui.scout.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── Palette ──────────────────────────────────────────────────────────────────
private val BG          = Color(0xFF2A2A2A)
private val SURFACE     = Color(0xFF3A3A3A)
private val CARD        = Color(0xFF444444)
private val ACCENT      = Color(0xFFEBB302)
private val TEXT        = Color(0xFFF0F0F0)
private val TEXT_DIM    = Color(0xFFAAAAAA)
private val GREEN       = Color(0xFF4CAF50)
private val UNSELECTED  = Color(0xFF555555)

@Composable
fun SummaryStage(
    teamNumber: Int,
    matchId: Int,
    positionLabel: String,
    // Fields
    bump: Boolean,
    trench: Boolean,
    groundIntake: Boolean,
    station: Boolean,
    driverSkill: Int,           // 1–5
    aclimbLevel: Int,           // 0–3
    eclimbLevel: Int,           // 0–3
    fuelPercent: Int,           // 0–100
    allianceAutoFuelScore: String,
    allianceTeleopFuelScore: String,
    wonMatch: Boolean?,         // boolean or null
    notes: String,
    isSubmitting: Boolean = false,
    canSubmit: Boolean = false,
    // Callbacks
    onBumpChange: (Boolean) -> Unit,
    onTrenchChange: (Boolean) -> Unit,
    onGroundIntakeChange: (Boolean) -> Unit,
    onStationChange: (Boolean) -> Unit,
    onDriverSkillChange: (Int) -> Unit,
    onAclimbLevelChange: (Int) -> Unit,
    onEclimbLevelChange: (Int) -> Unit,
    onFuelPercentChange: (Int) -> Unit,
    onAllianceAutoFuelScoreChange: (String) -> Unit,
    onAllianceTeleopFuelScoreChange: (String) -> Unit,
    onWonMatchChange: (Boolean) -> Unit,
    onNotesChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    val isRed         = positionLabel.startsWith("Red", ignoreCase = true)
    val allianceColor = if (isRed) Color(0xFFDC143C) else Color(0xFF1565C0)
    val allianceLight = if (isRed) Color(0xFFFF5252) else Color(0xFF42A5F5)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BG)
            .verticalScroll(rememberScrollState())
    ) {
        // ── Alliance banner ───────────────────────────────────────────────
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
                    text = "MATCH SUMMARY",
                    color = Color.White.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    letterSpacing = 2.sp
                )
            }
        }

        // ── Three-column body ─────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {

            // ── LEFT COLUMN: Driver Skill + Notes ─────────────────────────
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionCard(
                    title = "Driver Skill",
                    icon = Icons.Filled.Star,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val skillColors = listOf(
                            Color(0xFFDC143C),
                            Color(0xFFB05A2A),
                            Color(0xFFEBB302),
                            Color(0xFF7CB342),
                            Color(0xFF4CAF50)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            for (i in 1..5) {
                                val selected = i <= driverSkill
                                val buttonColor = if (selected) skillColors[i - 1] else UNSELECTED
                                Surface(
                                    color = buttonColor,
                                    shape = RoundedCornerShape(8.dp),
                                    onClick = { onDriverSkillChange(i) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "$i",
                                            color = if (selected) Color.Black else TEXT_DIM,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 22.sp
                                        )
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Poor", color = TEXT_DIM, fontSize = 11.sp)
                            Text("Excellent", color = TEXT_DIM, fontSize = 11.sp)
                        }
                    }
                }

                SectionCard(
                    title = "Notes",
                    icon = null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = onNotesChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp),
                        placeholder = {
                            Text(
                                "Put any observations. Keep it informative.",
                                color = TEXT_DIM,
                                fontSize = 13.sp
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TEXT,
                            unfocusedTextColor = TEXT,
                            focusedContainerColor = Color(0xFF333333),
                            unfocusedContainerColor = Color(0xFF333333),
                            focusedBorderColor = allianceLight,
                            unfocusedBorderColor = Color(0xFF666666)
                        ),
                        maxLines = 8
                    )
                }
            }

            // ── CENTER COLUMN: Robot Capabilities + Fuel ──────────────────
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionCard(
                    title = "Can Drive Through",
                    icon = null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        BigCheckRow(
                            label = "Under Trench",
                            checked = trench,
                            onCheckedChange = onTrenchChange,
                            accentColor = allianceLight
                        )
                        BigCheckRow(
                            label = "Over Bump",
                            checked = bump,
                            onCheckedChange = onBumpChange,
                            accentColor = allianceLight
                        )
                    }
                }

                SectionCard(
                    title = "Intake Sources",
                    icon = null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        BigCheckRow(
                            label = "Ground Pickup",
                            checked = groundIntake,
                            onCheckedChange = onGroundIntakeChange,
                            accentColor = allianceLight
                        )
                        BigCheckRow(
                            label = "Outpost / Station",
                            checked = station,
                            onCheckedChange = onStationChange,
                            accentColor = allianceLight
                        )
                    }
                }

                SectionCard(
                    title = "Fuel Contribution",
                    icon = null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Est. % of alliance fuel scored by this robot",
                            color = TEXT_DIM,
                            fontSize = 12.sp
                        )
                        Slider(
                            value = fuelPercent.toFloat(),
                            onValueChange = { onFuelPercentChange(it.toInt()) },
                            valueRange = 0f..100f,
                            steps = 99,
                            colors = SliderDefaults.colors(
                                thumbColor = allianceLight,
                                activeTrackColor = allianceLight,
                                inactiveTrackColor = UNSELECTED
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "$fuelPercent%",
                            color = TEXT,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }

                SectionCard(
                    title = "Alliance Fuel Score",
                    icon = null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val autoMissing = allianceAutoFuelScore.isBlank() && !canSubmit
                    val teleopMissing = allianceTeleopFuelScore.isBlank() && !canSubmit
                    val autoVal = allianceAutoFuelScore.toIntOrNull() ?: 0
                    val teleopVal = allianceTeleopFuelScore.toIntOrNull() ?: 0
                    val total = autoVal + teleopVal

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto", color = TEXT_DIM, fontSize = 12.sp,
                                modifier = Modifier.padding(bottom = 4.dp))
                            OutlinedTextField(
                                value = allianceAutoFuelScore,
                                onValueChange = { new ->
                                    if (new.all { it.isDigit() }) onAllianceAutoFuelScoreChange(new)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Enter score", color = TEXT_DIM, fontSize = 13.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                isError = autoMissing,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TEXT, unfocusedTextColor = TEXT,
                                    focusedContainerColor = Color(0xFF333333),
                                    unfocusedContainerColor = Color(0xFF333333),
                                    focusedBorderColor = allianceLight,
                                    unfocusedBorderColor = Color(0xFF666666),
                                    errorBorderColor = Color(0xFFFF5252),
                                    errorTextColor = TEXT
                                )
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Teleop", color = TEXT_DIM, fontSize = 12.sp,
                                modifier = Modifier.padding(bottom = 4.dp))
                            OutlinedTextField(
                                value = allianceTeleopFuelScore,
                                onValueChange = { new ->
                                    if (new.all { it.isDigit() }) onAllianceTeleopFuelScoreChange(new)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Enter score", color = TEXT_DIM, fontSize = 13.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                isError = teleopMissing,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TEXT, unfocusedTextColor = TEXT,
                                    focusedContainerColor = Color(0xFF333333),
                                    unfocusedContainerColor = Color(0xFF333333),
                                    focusedBorderColor = allianceLight,
                                    unfocusedBorderColor = Color(0xFF666666),
                                    errorBorderColor = Color(0xFFFF5252),
                                    errorTextColor = TEXT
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
                        Text("Total", color = TEXT_DIM, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Text("$total pts", color = allianceLight, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    if (autoMissing || teleopMissing) {
                        Text(
                            text = "Both fields required before submitting",
                            color = Color(0xFFFF5252),
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            // ── RIGHT COLUMN: Climbing + Won Match + Submit ───────────────
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionCard(
                    title = "Auto Climb Level",
                    icon = Icons.Filled.KeyboardArrowUp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ClimbSelector(
                        selectedLevel = aclimbLevel,
                        onLevelChange = onAclimbLevelChange,
                        accentColor = Color(0xFF64B5F6)
                    )
                }

                SectionCard(
                    title = "Endgame Climb Level",
                    icon = Icons.Filled.KeyboardArrowUp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ClimbSelector(
                        selectedLevel = eclimbLevel,
                        onLevelChange = onEclimbLevelChange,
                        accentColor = GREEN
                    )
                }

                SectionCard(
                    title = "Won Match?",
                    icon = null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // YES button
                            val yesSelected = wonMatch == true
                            Surface(
                                color = if (yesSelected) GREEN else UNSELECTED,
                                shape = RoundedCornerShape(8.dp),
                                onClick = { onWonMatchChange(true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .then(
                                        if (yesSelected) Modifier.border(
                                            1.dp,
                                            GREEN.copy(alpha = 0.6f),
                                            RoundedCornerShape(8.dp)
                                        ) else Modifier
                                    )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "YES",
                                        color = if (yesSelected) Color.Black else TEXT_DIM,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        letterSpacing = 1.sp
                                    )
                                }
                            }

                            // NO button
                            val noSelected = wonMatch == false
                            Surface(
                                color = if (noSelected) Color(0xFFDC143C) else UNSELECTED,
                                shape = RoundedCornerShape(8.dp),
                                onClick = { onWonMatchChange(false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .then(
                                        if (noSelected) Modifier.border(
                                            1.dp,
                                            Color(0xFFDC143C).copy(alpha = 0.6f),
                                            RoundedCornerShape(8.dp)
                                        ) else Modifier
                                    )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "NO",
                                        color = if (noSelected) Color.White else TEXT_DIM,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        letterSpacing = 1.sp
                                    )
                                }
                            }
                        }
                        // Hint shown only when won_match is still null and submit is blocked
                        if (wonMatch == null && !canSubmit) {
                            Text(
                                text = "Required before submitting",
                                color = Color(0xFFFF5252),
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                // Submit button — disabled until both required fields are filled
                Button(
                    onClick = onSubmit,
                    enabled = !isSubmitting && canSubmit,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ACCENT,
                        contentColor = Color.Black,
                        disabledContainerColor = ACCENT.copy(alpha = 0.35f),
                        disabledContentColor = Color.Black.copy(alpha = 0.4f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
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
                            Text(
                                "Submitting...",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                    } else {
                        Text(
                            "Submit Match Data",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                // Explanation of why the button is locked
                if (!canSubmit && !isSubmitting) {
                    Text(
                        text = "Fill in all fields..",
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

// ── Reusable composables ──────────────────────────────────────────────────────

@Composable
private fun SectionCard(
    title: String,
    icon: ImageVector?,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        color = CARD,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 10.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = ACCENT,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = title.uppercase(),
                    color = ACCENT,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp
                )
            }
            content()
        }
    }
}

@Composable
private fun BigCheckRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentColor: Color
) {
    Surface(
        color = if (checked) accentColor.copy(alpha = 0.18f) else SURFACE,
        shape = RoundedCornerShape(8.dp),
        onClick = { onCheckedChange(!checked) },
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .then(
                if (checked) Modifier.border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                else Modifier
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                color = if (checked) Color.White else TEXT_DIM,
                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = 15.sp
            )
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = accentColor,
                    uncheckedColor = Color(0xFF888888),
                    checkmarkColor = Color.Black
                )
            )
        }
    }
}

@Composable
private fun ClimbSelector(
    selectedLevel: Int,
    onLevelChange: (Int) -> Unit,
    accentColor: Color
) {
    val labels = listOf("None", "Low", "Mid", "High")
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        labels.forEachIndexed { index, label ->
            val selected = selectedLevel == index
            Surface(
                color = if (selected) accentColor else UNSELECTED,
                shape = RoundedCornerShape(8.dp),
                onClick = { onLevelChange(index) },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "$index",
                        color = if (selected) Color.Black else TEXT_DIM,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )
                    Text(
                        text = label,
                        color = if (selected) Color.Black.copy(alpha = 0.7f) else TEXT_DIM.copy(alpha = 0.7f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}