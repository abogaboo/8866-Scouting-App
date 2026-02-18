package com.example.scoutingapp.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.scoutingapp.data.config.Competition
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onScoutNextMatch: () -> Unit,
    onScoutManually: () -> Unit,
    onNavigateToData: () -> Unit,
) {
    val deviceConfig by viewModel.deviceConfig.collectAsState()
    val availableCompetitions by viewModel.availableCompetitions.collectAsState()
    val competitionsLoading by viewModel.competitionsLoading.collectAsState()
    val nextMatchLoading by viewModel.nextMatchLoading.collectAsState()
    val nextMatchError by viewModel.nextMatchError.collectAsState()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

// Show error dialog if next-match lookup fails
    nextMatchError?.let { error ->
        AlertDialog(
            onDismissRequest = { viewModel.clearNextMatchError() },
            title = { Text("Could not find next match") },
            text = { Text(error) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearNextMatchError() }) { Text("OK") }
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(16.dp))
                Text("Menu", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleLarge)
                HorizontalDivider()
                NavigationDrawerItem(
                    label = { Text("Scout") },
                    selected = true,
                    onClick = { scope.launch { drawerState.close() } },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text("View Data") },
                    selected = false,
                    onClick = {
                        scope.launch {
                            drawerState.close()
                            onNavigateToData()
                        }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Scout") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                HomeScreenContent(
                    competition = deviceConfig.competition,
                    availableCompetitions = availableCompetitions,
                    competitionsLoading = competitionsLoading,
                    nextMatchLoading = nextMatchLoading,
                    onChangeCompetition = viewModel::changeCompetition,
                    onRefreshCompetitions = viewModel::loadCompetitions,
                    onScoutNextMatch = onScoutNextMatch,
                    onScoutManually = onScoutManually
                )
            }
        }
    }
}

@Composable
private fun HomeScreenContent(
    competition: Competition,
    availableCompetitions: List<Competition>,
    competitionsLoading: Boolean,
    nextMatchLoading: Boolean,
    onChangeCompetition: (Competition) -> Unit,
    onRefreshCompetitions: () -> Unit,
    onScoutNextMatch: () -> Unit,
    onScoutManually: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        Text(text = competition.displayName, style = MaterialTheme.typography.headlineMedium)

        TextButton(onClick = { showDialog = true }) { Text("Change Competition") }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onScoutNextMatch,
            enabled = !nextMatchLoading,
            modifier = Modifier.fillMaxWidth(0.6f)
        ) {
            if (nextMatchLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Scout Next Match")
            }
        }

        OutlinedButton(
            onClick = onScoutManually,
            modifier = Modifier.fillMaxWidth(0.6f)
        ) {
            Text("Scout Manually")
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Select Competition") },
            text = {
                Column {
                    if (competitionsLoading) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) { CircularProgressIndicator() }
                    } else if (availableCompetitions.isEmpty()) {
                        Text("No competitions available")
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = onRefreshCompetitions) { Text("Retry") }
                    } else {
                        availableCompetitions.forEach { comp ->
                            Text(
                                text = comp.displayName,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onChangeCompetition(comp)
                                        showDialog = false
                                    }
                                    .padding(12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }
}
