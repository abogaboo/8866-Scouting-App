package com.example.scoutingapp.ui.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.scoutingapp.data.config.DeviceConfigStore
import com.example.scoutingapp.data.config.ScoutPosition
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(
    configStore: DeviceConfigStore,
    onSetupComplete: () -> Unit
) {
    var selectedPosition by remember { mutableStateOf<ScoutPosition?>(null) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("First Time Setup") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
        ) {
            Text(
                text = "Select This Tablet's Scouting Position",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "This will be the default position for this tablet. You can override this when scouting manually.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Red Alliance",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PositionButton(
                    label = "Red 1", position = ScoutPosition.RED_1,
                    selected = selectedPosition == ScoutPosition.RED_1,
                    onClick = { selectedPosition = ScoutPosition.RED_1 },
                    modifier = Modifier.weight(1f)
                )
                PositionButton(
                    label = "Red 2", position = ScoutPosition.RED_2,
                    selected = selectedPosition == ScoutPosition.RED_2,
                    onClick = { selectedPosition = ScoutPosition.RED_2 },
                    modifier = Modifier.weight(1f)
                )
                PositionButton(
                    label = "Red 3", position = ScoutPosition.RED_3,
                    selected = selectedPosition == ScoutPosition.RED_3,
                    onClick = { selectedPosition = ScoutPosition.RED_3 },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Blue Alliance",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PositionButton(
                    label = "Blue 1", position = ScoutPosition.BLUE_1,
                    selected = selectedPosition == ScoutPosition.BLUE_1,
                    onClick = { selectedPosition = ScoutPosition.BLUE_1 },
                    modifier = Modifier.weight(1f)
                )
                PositionButton(
                    label = "Blue 2", position = ScoutPosition.BLUE_2,
                    selected = selectedPosition == ScoutPosition.BLUE_2,
                    onClick = { selectedPosition = ScoutPosition.BLUE_2 },
                    modifier = Modifier.weight(1f)
                )
                PositionButton(
                    label = "Blue 3", position = ScoutPosition.BLUE_3,
                    selected = selectedPosition == ScoutPosition.BLUE_3,
                    onClick = { selectedPosition = ScoutPosition.BLUE_3 },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    selectedPosition?.let { pos ->
                        scope.launch {
                            configStore.completeSetup(pos)
                            onSetupComplete()
                        }
                    }
                },
                enabled = selectedPosition != null,
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                Text("Continue")
            }
        }
    }
}

@Composable
private fun PositionButton(
    label: String,
    position: ScoutPosition,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isRed = position.name.startsWith("RED")

    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(80.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) {
                if (isRed) MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
            } else MaterialTheme.colorScheme.surface,
            contentColor = if (isRed) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.primary
        ),
        border = ButtonDefaults.outlinedButtonBorder.copy(
            width = if (selected) 3.dp else 1.dp
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
