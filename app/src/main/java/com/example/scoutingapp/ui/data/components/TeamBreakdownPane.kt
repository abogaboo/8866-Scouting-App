package com.example.scoutingapp.ui.data.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scoutingapp.ui.data.TeamAggregate
import com.example.scoutingapp.ui.data.TeamSelection

// ── Colour palette (mirrors rest of app) ─────────────────────────────────────
private val CARD_BG    = Color(0xFF424242)
private val PANE_BG    = Color(0xFF2E2E2E)
private val LABEL_CLR  = Color(0xFFBDBDBD)
private val VALUE_CLR  = Color.White
private val DIM_CLR    = Color(0xFF888888)
private val ACCENT_CLR = Color(0xFF82B1FF)
private val YES_CLR    = Color(0xFFB2FF59)
private val NO_CLR     = Color(0xFFFF8A80)
private val SECTION_CLR = Color(0xFF555555)

@Composable
fun TeamBreakdownPane(
    selection: TeamSelection?,
    aggregate: TeamAggregate?,
    loading: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(PANE_BG, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        // ── Header ────────────────────────────────────────────────────────────
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                text       = if (selection != null) "Team ${selection.teamNumber}" else "—",
                color      = VALUE_CLR,
                style      = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
            if (aggregate != null) {
                Spacer(Modifier.width(12.dp))
                Text(
                    text     = "${aggregate.matchesScoutedCount} match${if (aggregate.matchesScoutedCount != 1) "es" else ""} scouted",
                    color    = DIM_CLR,
                    fontSize = 13.sp
                )
            }
            Spacer(Modifier.weight(1f))
            OutlinedButton(
                onClick  = { if (selection != null) onRefresh() },
                enabled  = selection != null && !loading
            ) { Text("Refresh") }
        }

        Spacer(Modifier.height(12.dp))

        // ── Body ──────────────────────────────────────────────────────────────
        when {
            selection == null -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Select a team from the left.", color = DIM_CLR)
                }
            }

            loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ACCENT_CLR)
                }
            }

            aggregate == null -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No data available.", color = DIM_CLR)
                }
            }

            aggregate.matchesScoutedCount == 0 -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No scouted matches yet for this team.", color = DIM_CLR)
                }
            }

            else -> AggregateContent(aggregate)
        }
    }
}

@Composable
private fun AggregateContent(agg: TeamAggregate) {
    // balls/sec = avgFuelPerMatch / avgShoot; guard against zero shoot time
    val ballsPerSec = if (agg.avgShoot > 0.0) agg.avgFuelPerMatch / agg.avgShoot else 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ── Section: Match Outcomes ───────────────────────────────────────────
        SectionHeader("Match Outcomes")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Win Rate",      "${agg.wonMatchPct.fmt()}%", modifier = Modifier.weight(1f))
            StatCard("Auto Win Rate", "${agg.wonAutoPct.fmt()}%",  modifier = Modifier.weight(1f))
            StatCard("On Field",      "${agg.onFieldPct.fmt()}%",  modifier = Modifier.weight(1f))
            StatCard("Has Preload",   "${agg.preloadPct.fmt()}%",  modifier = Modifier.weight(1f))
        }

        // ── Section: Activity Averages ────────────────────────────────────────
        // Four cards: the three time averages are given weight(1f) each; the
        // derived balls/sec card gets weight(1.4f) to accommodate its label
        // while still keeping everything on one row.
        SectionHeader("Activity Averages")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Avg Intake (s)",  agg.avgIntake.fmt(), modifier = Modifier.weight(1f))
            StatCard("Avg Shoot (s)",   agg.avgShoot.fmt(),  modifier = Modifier.weight(1f))
            StatCard("Avg Defend (s)",  agg.avgDefend.fmt(), modifier = Modifier.weight(1f))
            StatCard("Balls / Sec",     ballsPerSec.fmt2(),  modifier = Modifier.weight(1.4f))
        }

        // ── Section: Robot Capabilities ───────────────────────────────────────
        SectionHeader("Robot Capabilities")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BoolCard("Over Bump",      agg.bump,         modifier = Modifier.weight(1f))
            BoolCard("Under Trench",   agg.trench,       modifier = Modifier.weight(1f))
            BoolCard("Ground Pickup",  agg.groundIntake, modifier = Modifier.weight(1f))
            BoolCard("Station Intake", agg.station,      modifier = Modifier.weight(1f))
        }

        // ── Section: Climb & Driver ───────────────────────────────────────────
        SectionHeader("Climb & Driver")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Auto Climb Lvl", agg.avgAclimb.fmt(),      modifier = Modifier.weight(1f))
            StatCard("End Climb Lvl",  agg.avgEclimb.fmt(),      modifier = Modifier.weight(1f))
            StatCard("Driver Skill",   agg.avgDriverSkill.fmt(), modifier = Modifier.weight(1f))
        }

        // ── Section: Fuel ─────────────────────────────────────────────────────
        SectionHeader("Fuel")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Avg Fuel %",      "${agg.avgFuelPercent.fmt()}%", modifier = Modifier.weight(1f))
            StatCard("Est. Fuel/Match", agg.avgFuelPerMatch.fmt(),      modifier = Modifier.weight(1f))
        }

        // ── Section: Notes ────────────────────────────────────────────────────
        SectionHeader("Scouter Notes (${agg.notes.size})")
        if (agg.notes.isEmpty()) {
            Text("No notes recorded.", color = DIM_CLR, fontSize = 13.sp,
                modifier = Modifier.padding(start = 4.dp))
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                agg.notes.forEachIndexed { i, note ->
                    NoteCard(index = i + 1, text = note)
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

// ── Sub-components ────────────────────────────────────────────────────────────

@Composable
private fun SectionHeader(title: String) {
    Column {
        Text(
            text       = title.uppercase(),
            color      = ACCENT_CLR,
            fontSize   = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )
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
            Text(
                text       = value,
                color      = VALUE_CLR,
                fontSize   = 22.sp,
                fontWeight = FontWeight.Bold
            )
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
                text       = if (value) "Yes" else "No",
                color      = if (value) YES_CLR else NO_CLR,
                fontSize   = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun NoteCard(index: Int, text: String) {
    Surface(
        color  = Color(0xFF383838),
        shape  = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Text(
                text       = "#$index",
                color      = DIM_CLR,
                fontSize   = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier   = Modifier.width(28.dp)
            )
            Text(
                text      = text,
                color     = VALUE_CLR,
                fontSize  = 13.sp,
                fontStyle = FontStyle.Normal
            )
        }
    }
}

// ── Formatting helpers ────────────────────────────────────────────────────────

/** 1 decimal place, drops trailing ".0" */
private fun Double.fmt(): String {
    val s = "%.1f".format(this)
    return if (s.endsWith(".0")) s.dropLast(2) else s
}

/** 2 decimal places for higher-precision derived metrics like balls/sec */
private fun Double.fmt2(): String = "%.2f".format(this)