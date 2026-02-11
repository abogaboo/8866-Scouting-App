package com.example.scoutingapp.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(16.dp))
                Text(
                    "Menu",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleLarge
                )
                HorizontalDivider()
                NavigationDrawerItem(
                    label = { Text("Scout") },
                    selected = true,
                    onClick = {
                        scope.launch { drawerState.close() }
                    },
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
// Competition display
        Text(
            text = competition.displayName,
            style = MaterialTheme.typography.headlineMedium
        )

        TextButton(onClick = { showDialog = true }) {
            Text("Change Competition")
        }

        Spacer(Modifier.height(24.dp))

// Main action buttons
        Button(
            onClick = onScoutNextMatch,
            modifier = Modifier.fillMaxWidth(0.6f)
        ) {
            Text("Scout Next Match")
        }

        OutlinedButton(
            onClick = onScoutManually,
            modifier = Modifier.fillMaxWidth(0.6f)
        ) {
            Text("Scout Manually")
        }
    }

// Competition selection dialog
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Select Competition") },
            text = {
                Column {
                    if (competitionsLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else if (availableCompetitions.isEmpty()) {
                        Text("No competitions available")
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = onRefreshCompetitions) {
                            Text("Retry")
                        }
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
