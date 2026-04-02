package com.example.scoutingapp.ui.scout.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BG       = Color(0xFF2A2A2A)
private val SURFACE  = Color(0xFF3A3A3A)
private val CARD     = Color(0xFF444444)
private val ACCENT   = Color(0xFFEBB302)
private val TEXT     = Color(0xFFF0F0F0)
private val TEXT_DIM = Color(0xFFAAAAAA)
private val UNSELECTED = Color(0xFF555555)

@Composable
fun CapabilitiesStage(
    teamNumber: Int,
    matchId: Int,
    positionLabel: String,
    // Fields
    bump: Boolean,
    trench: Boolean,
    groundIntake: Boolean,
    station: Boolean,
    driverSkill: Int?,           // null = not yet selected
    // Callbacks
    onBumpChange: (Boolean) -> Unit,
    onTrenchChange: (Boolean) -> Unit,
    onGroundIntakeChange: (Boolean) -> Unit,
    onStationChange: (Boolean) -> Unit,
    onDriverSkillChange: (Int) -> Unit,
    onNext: () -> Unit
) {
    val isRed         = positionLabel.startsWith("Red", ignoreCase = true)
    val allianceColor = if (isRed) Color(0xFFDC143C) else Color(0xFF1565C0)
    val allianceLight = if (isRed) Color(0xFFFF5252) else Color(0xFF42A5F5)
    val canProceed    = driverSkill != null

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
                    text = "ROBOT CAPABILITIES",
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
            // ── LEFT: Drive + Intake ──────────────────────────────────────────
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CapSectionCard(title = "Can Drive Through") {
                    BigCheckRow(
                        label = "Under Trench",
                        checked = trench,
                        onCheckedChange = onTrenchChange,
                        accentColor = allianceLight
                    )
                    Spacer(Modifier.height(8.dp))
                    BigCheckRow(
                        label = "Over Bump",
                        checked = bump,
                        onCheckedChange = onBumpChange,
                        accentColor = allianceLight
                    )
                }

                CapSectionCard(title = "Intake Sources") {
                    BigCheckRow(
                        label = "Ground Pickup",
                        checked = groundIntake,
                        onCheckedChange = onGroundIntakeChange,
                        accentColor = allianceLight
                    )
                    Spacer(Modifier.height(8.dp))
                    BigCheckRow(
                        label = "Outpost / Station",
                        checked = station,
                        onCheckedChange = onStationChange,
                        accentColor = allianceLight
                    )
                }
            }

            // ── RIGHT: Driver Skill + Next button ─────────────────────────────
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CapSectionCard(title = "Driver Skill") {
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
                            val selected = driverSkill == i
                            Surface(
                                color = if (selected) skillColors[i - 1] else UNSELECTED,
                                shape = RoundedCornerShape(8.dp),
                                onClick = { onDriverSkillChange(i) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$i",
                                        color = if (selected) Color.Black else TEXT_DIM,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 24.sp
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Poor", color = TEXT_DIM, fontSize = 11.sp)
                        if (driverSkill == null) {
                            Text(
                                "Select a rating to continue",
                                color = Color(0xFFFF5252),
                                fontSize = 11.sp
                            )
                        }
                        Text("Excellent", color = TEXT_DIM, fontSize = 11.sp)
                    }
                }

                Spacer(Modifier.weight(1f))

                Button(
                    onClick = onNext,
                    enabled = canProceed,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ACCENT,
                        disabledContainerColor = ACCENT.copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                ) {
                    Text(
                        text = "Next →",
                        color = if (canProceed) Color.Black else TEXT_DIM,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )
                }

                if (!canProceed) {
                    Text(
                        text = "Rate driver skill to continue",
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

// ── Shared sub-composables ────────────────────────────────────────────────────

@Composable
private fun CapSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(color = CARD, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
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

@Composable
private fun BigCheckRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentColor: Color
) {
    Surface(
        color = if (checked) accentColor.copy(alpha = 0.18f) else Color(0xFF3A3A3A),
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