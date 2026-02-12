package com.example.scoutingapp.ui.scout.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    driverSkill: Int, // 1-5
    aclimbLevel: Int, // 0-3
    eclimbLevel: Int, // 0-3
    notes: String,
    isSubmitting: Boolean = false,
    // Callbacks
    onBumpChange: (Boolean) -> Unit,
    onTrenchChange: (Boolean) -> Unit,
    onGroundIntakeChange: (Boolean) -> Unit,
    onStationChange: (Boolean) -> Unit,
    onDriverSkillChange: (Int) -> Unit,
    onAclimbLevelChange: (Int) -> Unit,
    onEclimbLevelChange: (Int) -> Unit,
    onNotesChange: (String) -> Unit,
    onSubmit: () -> Unit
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
        // Top bar (no timer on summary)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = allianceColor,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Quals $matchId",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    fontSize = 18.sp
                )
            }
            Spacer(Modifier.width(16.dp))
            Text(
                text = "$teamNumber",
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(24.dp))

        // Content grid
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Can drive
                SummaryCard(title = "Can drive") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CheckboxRow(
                            label = "Under trench",
                            checked = trench,
                            onCheckedChange = onTrenchChange
                        )
                        CheckboxRow(
                            label = "Over bump",
                            checked = bump,
                            onCheckedChange = onBumpChange
                        )
                    }
                }

                // Driver skill
                SummaryCard(title = "Driver skill") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (i in 1..5) {
                            Surface(
                                color = when {
                                    i == driverSkill -> Color(0xFF4CAF50) // Green for selected
                                    i < driverSkill -> Color(0xFFFF5252) // Red for lower
                                    else -> Color(0xFF6B6B6B) // Gray for higher
                                },
                                shape = RoundedCornerShape(8.dp),
                                onClick = { onDriverSkillChange(i) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "$i",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    modifier = Modifier.padding(12.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Auto climb
                SummaryCard(title = "Auto Climb") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (i in 0..3) {
                            Surface(
                                color = if (aclimbLevel == i) Color(0xFF4CAF50) else Color(0xFF6B6B6B),
                                shape = RoundedCornerShape(8.dp),
                                onClick = { onAclimbLevelChange(i) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "$i",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    modifier = Modifier.padding(12.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Notes
                SummaryCard(title = "Notes:") {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = onNotesChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xFF2B2B2B),
                            unfocusedContainerColor = Color(0xFF2B2B2B),
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.Gray
                        )
                    )
                }
            }

            // Right column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Intake
                SummaryCard(title = "Intake") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CheckboxRow(
                            label = "Field",
                            checked = groundIntake,
                            onCheckedChange = onGroundIntakeChange
                        )
                        CheckboxRow(
                            label = "Outpost",
                            checked = station,
                            onCheckedChange = onStationChange
                        )
                    }
                }

                // Endgame climb
                SummaryCard(title = "Endgame Climb") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (i in 0..3) {
                            Surface(
                                color = if (eclimbLevel == i) Color(0xFF4CAF50) else Color(0xFF6B6B6B),
                                shape = RoundedCornerShape(8.dp),
                                onClick = { onEclimbLevelChange(i) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "$i",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    modifier = Modifier.padding(12.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // Submit button with loading state
        Button(
            onClick = onSubmit,
            enabled = !isSubmitting,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFEBB302),
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(56.dp)
        ) {
            if (isSubmitting) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.Black,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Submitting...",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
            } else {
                Text(
                    text = "Submit Data",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SummaryCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        color = Color(0xFF5B5B5B),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun CheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = Color(0xFFEBB302),
                uncheckedColor = Color.Gray
            )
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 14.sp
        )
    }
}