
package com.example.scoutingapp.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.scoutingapp.data.config.Competition
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)


@Composable
private fun HomeScreen(
    viewModel: HomeViewModel,
    onScoutNextMatch: () -> Unit,
    onScoutManually: () -> Unit,
    onViewSchedule: () -> Unit,
    onNavigateToRoster: () -> Unit,
    onNavigateToData: () -> Unit,
) {

    val deviceConfig by viewModel.deviceConfig.collectAsState()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    HomeScreenContent(
        competition = deviceConfig.competition,
        onChangeCompetition = viewModel::changeCompetition,
        onScoutNextMatch = onScoutNextMatch,
        onScoutManually = onScoutManually,
        onViewSchedule = onViewSchedule


    )
}


@Composable
fun HomeScreenContent(
    competition: Competition,
    onChangeCompetition: (Competition) -> Unit,
    onScoutNextMatch: () -> Unit,
    onScoutManually: () -> Unit,
    onViewSchedule: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    Text(text = competition.displayName)

    TextButton(onClick = { showDialog = true }) {
        Text("Change Comp")
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Select Competition") },
            text = {
                Column {
                    Competition.values().forEach {
                        Text(
                            text = it.displayName,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onChangeCompetition(it)
                                    showDialog = false
                                }
                                .padding(12.dp)
                        )
                    }
                }
            },
            confirmButton = {}
        )
    }

    Button(onClick = onScoutNextMatch) {
        Text("Scout Next Match")
    }

    OutlinedButton(onClick = onScoutManually) {
        Text("Scout Manually")
    }

    OutlinedButton(onClick = onViewSchedule) {
        Text("Schedule")
    }
}
