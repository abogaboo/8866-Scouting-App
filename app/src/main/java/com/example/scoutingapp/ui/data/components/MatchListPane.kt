package com.example.scoutingapp.ui.data.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.scoutingapp.ui.data.DataViewModel
import com.example.scoutingapp.ui.data.TeamSelection

@Composable
fun MatchListPane(
    ui: DataViewModel.Ui,
    onQueryChange: (String) -> Unit,
    onSelect: (TeamSelection) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(Color(0xFF3B3B3B), RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        // Top row: hamburger + search
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = { /* hook to open app-wide menu if desired */ }) {
                Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
            }
            Spacer(Modifier.width(8.dp))
            OutlinedTextField(
                value = ui.query,
                onValueChange = onQueryChange,
                singleLine = true,
                placeholder = { Text("Search…") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xFF4A4A4A), unfocusedContainerColor = Color(0xFF4A4A4A),
                    focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent
                )
            )
        }

        Spacer(Modifier.height(8.dp))

        val scroll = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
        ) {
            ui.matches.forEach { group ->
                Text(
                    text = "Quals ${group.matchId}",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp)
                )

                // Red row
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                    group.red.forEach { chip ->
                        TeamChip(
                            team = chip.teamNumber,
                            alliance = "RED",
                            scouted = chip.scouted,
                            onClick = {
                                onSelect(
                                    TeamSelection(
                                        matchId = chip.matchId,
                                        teamNumber = chip.teamNumber,
                                        position = chip.position
                                    )
                                )
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                }
                Spacer(Modifier.height(6.dp))
                // Blue row
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                    group.blue.forEach { chip ->
                        TeamChip(
                            team = chip.teamNumber,
                            alliance = "BLUE",
                            scouted = chip.scouted,
                            onClick = {
                                onSelect(
                                    TeamSelection(
                                        matchId = chip.matchId,
                                        teamNumber = chip.teamNumber,
                                        position = chip.position
                                    )
                                )
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                }

                HorizontalDivider(
                    color = Color(0xFF565656),
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }

            if (ui.matches.isEmpty() && !ui.loading) {
                Text(
                    "No matches found.",
                    color = Color.LightGray,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun TeamChip(
    team: Int,
    alliance: String, // "RED" or "BLUE"
    scouted: Boolean,
    onClick: () -> Unit
) {
    val bg = if (alliance == "RED") Color(0xFFB71C1C) else Color(0xFF0D47A1)
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text("$team", color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(8.dp))
            if (scouted) {
                Icon(Icons.Default.Check, contentDescription = "Scouted", tint = Color(0xFFB2FF59))
            } else {
                Icon(Icons.Default.Close, contentDescription = "Unscouted", tint = Color(0xFFFF8A80))
            }
        }
    }
}
