package com.example.scoutingapp.ui.data.components

import androidx.compose.foundation.background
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
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.scoutingapp.ui.data.TeamDetail
import com.example.scoutingapp.ui.data.TeamSelection

@Composable
fun TeamBreakdownPane(
    selection: TeamSelection?,
    detail: TeamDetail?,
    loading: Boolean,
    onRefresh: () -> Unit,
    onOpen: ((matchId: Int, position: String, team: Int) -> Unit)?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(Color(0xFF2E2E2E), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        // Top: team number + actions — pinned, does not scroll
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = selection?.teamNumber?.toString() ?: "—",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.width(12.dp))
            AssistChip(onClick = { /* reserved */ }, label = {
                Text(selection?.position?.name ?: "—")
            })
            Spacer(Modifier.weight(1f))
            OutlinedButton(onClick = { if (selection != null) onRefresh() }) { Text("Refresh") }
            Spacer(Modifier.width(8.dp))
            if (selection != null && onOpen != null) {
                Button(onClick = {
                    onOpen(selection.matchId, selection.position.name, selection.teamNumber)
                }) { Text("Open…") }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (selection == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Select a team from the left.", color = Color.LightGray)
            }
            return
        }

        if (loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return
        }

        val fields = detail?.fields ?: emptyMap()

        // Scrollable grid of cards
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Row(Modifier.fillMaxWidth()) {
                StatCard(
                    title = "Auto Won",
                    value = fields.boolStr("won_auto"),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(12.dp))
                StatCard(
                    title = "Fuel %",
                    value = fields.intOrDash("fuel_percent")?.let { "$it%" } ?: "—",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth()) {
                StatCard(
                    title = "Avg Intake",
                    value = fields.intOrDash("avg_intake")?.toString() ?: "—",
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(12.dp))
                StatCard(
                    title = "Avg Shoot",
                    value = fields.intOrDash("avg_shoot")?.toString() ?: "—",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth()) {
                StatCard(
                    title = "Driver Ability",
                    value = fields.intOrDash("driver_ability")?.toString() ?: "—",
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(12.dp))
                StatCard(
                    title = "On Field",
                    value = fields.boolStr("on_field"),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth()) {
                StatCard(
                    title = "Preload",
                    value = fields.boolStr("preload"),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(12.dp))
                StatCard(
                    title = "Final Fuel",
                    value = fields.intOrDash("match_final_fuel")?.toString() ?: "—",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth()) {
                StatCard(
                    title = "Auto Climb",
                    value = fields.intOrDash("aclimb_level")?.toString() ?: "—",
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(12.dp))
                StatCard(
                    title = "End Climb",
                    value = fields.intOrDash("eclimb_level")?.toString() ?: "—",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth()) {
                Spacer(Modifier.width(12.dp))
                StatCard(
                    title = "Win Percent",
                    value = fields.boolStr("won_match"),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))

            // Notes section
            StatCard(
                title = "Notes",
                value = fields.stringOrDash("notes"),
                fullHeight = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    fullHeight: Boolean = false
) {
    Surface(
        color = Color(0xFF424242),
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 0.dp,
        modifier = modifier
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Color.LightGray, style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                value,
                color = Color.White,
                style = if (fullHeight) MaterialTheme.typography.bodyLarge
                else MaterialTheme.typography.headlineSmall,
                fontWeight = if (fullHeight) FontWeight.Normal else FontWeight.Bold
            )
        }
    }
}

// Field helpers
private fun Map<String, Any?>.intOrDash(key: String): Int? =
    (this[key] as? Number)?.toInt()

private fun Map<String, Any?>.stringOrDash(key: String): String =
    when (val v = this[key]) {
        null -> "—"
        is String -> if (v.isBlank()) "—" else v
        is Number, is Boolean -> v.toString()
        else -> v.toString()
    }

private fun Map<String, Any?>.boolStr(key: String): String =
    when (val v = this[key]) {
        is Boolean -> if (v) "Yes" else "No"
        is Number -> if (v.toInt() != 0) "Yes" else "No"
        else -> "—"
    }