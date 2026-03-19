package com.example.scoutingapp.ui.data.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scoutingapp.ui.data.PitScoutEntry
import com.example.scoutingapp.ui.data.TeamAggregate
import com.example.scoutingapp.ui.data.TeamSelection

private val CARD_BG = Color(0xFF424242)
private val PANE_BG = Color(0xFF2E2E2E)
private val LABEL_CLR = Color(0xFFBDBDBD)
private val VALUE_CLR = Color.White
private val DIM_CLR = Color(0xFF888888)
private val ACCENT_CLR = Color(0xFF82B1FF)
private val YES_CLR = Color(0xFFB2FF59)
private val NO_CLR = Color(0xFFFF8A80)
private val SECTION_CLR = Color(0xFF555555)

@Composable
fun TeamBreakdownPane(
    selection: TeamSelection?,
    aggregate: TeamAggregate?,
    loading: Boolean,
    pitEntries: List<PitScoutEntry>,
    pitLoading: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember(selection?.teamNumber) { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .background(PANE_BG, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
// ── Header ────────────────────────────────────────────────────────────
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = if (selection != null) "Team ${selection.teamNumber}" else "—",
                color = VALUE_CLR,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
            if (aggregate != null) {
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "${aggregate.matchesScoutedCount} match${if (aggregate.matchesScoutedCount != 1) "es" else ""} scouted",
                    color = DIM_CLR,
                    fontSize = 13.sp
                )
            }
            Spacer(Modifier.weight(1f))
            OutlinedButton(
                onClick = { if (selection != null) onRefresh() },
                enabled = selection != null && !loading && !pitLoading
            ) { Text("Refresh") }
        }

        Spacer(Modifier.height(8.dp))

// ── Tabs ──────────────────────────────────────────────────────────────
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color(0xFF3A3A3A),
            contentColor = ACCENT_CLR
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Match Scouting") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Pit Scouting") }
            )
        }

        Spacer(Modifier.height(12.dp))

// ── Tab content ───────────────────────────────────────────────────────
        when (selectedTab) {
            0 -> MatchScoutingTab(selection, aggregate, loading)
            1 -> PitScoutingTab(selection, pitEntries, pitLoading)
        }
    }
}

// ── Tab 1: Match Scouting ─────────────────────────────────────────────────────

@Composable
private fun MatchScoutingTab(
    selection: TeamSelection?,
    aggregate: TeamAggregate?,
    loading: Boolean
) {
    when {
        selection == null -> CenteredMessage("Select a team from the left.")
        loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = ACCENT_CLR)
        }
        aggregate == null -> CenteredMessage("No data available.")
        aggregate.matchesScoutedCount == 0 -> CenteredMessage("No scouted matches yet for this team.")
        else -> MatchScoutingContent(aggregate)
    }
}

@Composable
private fun MatchScoutingContent(agg: TeamAggregate) {
    val ballsPerSec = if (agg.avgShoot > 0) 1.0 / (agg.avgShoot / 1000.0) else 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader("Win Rates")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Won Match", "${agg.wonMatchPct.fmtPct()}%", modifier = Modifier.weight(1f))
            StatCard("Won Auto", "${agg.wonAutoPct.fmtPct()}%", modifier = Modifier.weight(1f))
            StatCard("Preloaded", "${agg.preloadPct.fmtPct()}%", modifier = Modifier.weight(1f))
            StatCard("On Field", "${agg.onFieldPct.fmtPct()}%", modifier = Modifier.weight(1f))
        }

        SectionHeader("Activity Averages")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Avg Intake (s)", agg.avgIntake.fmt(), modifier = Modifier.weight(1f))
            StatCard("Avg Shoot (s)", agg.avgShoot.fmt(), modifier = Modifier.weight(1f))
            StatCard("Avg Defend (s)", agg.avgDefend.fmt(), modifier = Modifier.weight(1f))
            StatCard("Balls / Sec", ballsPerSec.fmt2(), modifier = Modifier.weight(1.4f))
        }

        SectionHeader("Robot Capabilities")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BoolCard("Over Bump", agg.bump, modifier = Modifier.weight(1f))
            BoolCard("Under Trench", agg.trench, modifier = Modifier.weight(1f))
            BoolCard("Ground Pickup", agg.groundIntake, modifier = Modifier.weight(1f))
            BoolCard("Station Intake", agg.station, modifier = Modifier.weight(1f))
        }

        SectionHeader("Climb & Driver")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Auto Climb Lvl", agg.avgAclimb.fmt(), modifier = Modifier.weight(1f))
            StatCard("End Climb Lvl", agg.avgEclimb.fmt(), modifier = Modifier.weight(1f))
            StatCard("Driver Skill", agg.avgDriverSkill.fmt(), modifier = Modifier.weight(1f))
        }

        SectionHeader("Fuel")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Avg Fuel %", "${agg.avgFuelPercent.fmt()}%", modifier = Modifier.weight(1f))
            StatCard("Est. Fuel/Match", agg.avgFuelPerMatch.fmt(), modifier = Modifier.weight(1f))
        }

        SectionHeader("Scouter Notes (${agg.notes.size})")
        if (agg.notes.isEmpty()) {
            Text("No notes recorded.", color = DIM_CLR, fontSize = 13.sp,
                modifier = Modifier.padding(start = 4.dp))
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                agg.notes.forEachIndexed { i, note -> NoteCard(index = i + 1, text = note) }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

// ── Tab 2: Pit Scouting ───────────────────────────────────────────────────────

@Composable
private fun PitScoutingTab(
    selection: TeamSelection?,
    entries: List<PitScoutEntry>,
    loading: Boolean
) {
    when {
        selection == null -> CenteredMessage("Select a team from the left.")
        loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = ACCENT_CLR)
        }
        entries.isEmpty() -> CenteredMessage("No pit scouting data for this team.")
        else -> Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            entries.forEach { entry -> PitEntryCard(entry) }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PitEntryCard(entry: PitScoutEntry) {
    val hopperCapacityStr = entry.hopperCapacity.toString()
    Surface(
        color = CARD_BG,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Entry #${entry.id}",
                    color = ACCENT_CLR,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "Scouted by: ${entry.scouterName.ifBlank { "—" }}",
                    color = DIM_CLR,
                    fontSize = 12.sp
                )
            }

            HorizontalDivider(color = SECTION_CLR)


            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PitField(
                    label = "Drive Train",
                    value = entry.driveTrain.ifBlank { "—" },
                    subValue = entry.driveTrainOther.ifBlank { null },
                    modifier = Modifier.weight(1f)
                )
                PitField(
                    label = "Shooter",
                    value = entry.shooter.ifBlank { "—" },
                    subValue = entry.shooterOther.ifBlank { null },
                    modifier = Modifier.weight(1f)
                )
                PitField(
                    label = "Indexer",
                    value = entry.indexer.ifBlank { "—" },
                    subValue = entry.indexerOther.ifBlank { null },
                    modifier = Modifier.weight(1f)
                )
                PitField(
                    label = "Camera",
                    value = entry.camera.ifBlank { "—" },
                    modifier = Modifier.weight(1f)
                )
                PitField(
                    label = "Hopper Capacity",
                    value = hopperCapacityStr.ifBlank { "—" },
                    modifier = Modifier.weight(1f)
                )
            }

            if (entry.notes.isNotBlank()) {
                Column {
                    Text(
                        text = "NOTES",
                        color = ACCENT_CLR,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(text = entry.notes, color = VALUE_CLR, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun PitField(
    label: String,
    value: String,
    subValue: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        Text(label, color = LABEL_CLR, fontSize = 10.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(2.dp))
        Text(value, color = VALUE_CLR, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        if (subValue != null) {
            Text("($subValue)", color = DIM_CLR, fontSize = 12.sp, fontStyle = FontStyle.Italic)
        }
    }
}

// ── Shared sub-components ─────────────────────────────────────────────────────

@Composable
private fun CenteredMessage(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, color = DIM_CLR)
    }
}

@Composable
private fun SectionHeader(title: String) {
    Column {
        Text(title.uppercase(), color = ACCENT_CLR, fontSize = 11.sp,
            fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        HorizontalDivider(color = SECTION_CLR, thickness = 1.dp,
            modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(color = CARD_BG, shape = RoundedCornerShape(12.dp), modifier = modifier) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(title, color = LABEL_CLR, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
            Text(value, color = VALUE_CLR, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun BoolCard(title: String, value: Boolean, modifier: Modifier = Modifier) {
    Surface(color = CARD_BG, shape = RoundedCornerShape(12.dp), modifier = modifier) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(title, color = LABEL_CLR, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (value) "Yes" else "No",
                color = if (value) YES_CLR else NO_CLR,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun NoteCard(index: Int, text: String) {
    Surface(color = Color(0xFF383838), shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Text("#$index", color = DIM_CLR, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.width(28.dp))
            Text(text, color = VALUE_CLR, fontSize = 13.sp)
        }
    }
}

private fun Double.fmt(): String {
    val s = "%.1f".format(this)
    return if (s.endsWith(".0")) s.dropLast(2) else s
}
private fun Double.fmt2(): String = "%.2f".format(this)
private fun Double.fmtPct(): String = "%.1f".format(this)