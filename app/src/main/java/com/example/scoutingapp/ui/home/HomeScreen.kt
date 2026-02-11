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
import com.example.scoutingapp.data.config.ScoutPosition
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToData: () -> Unit,
    onNavigateToScout: (competition: String, matchId: Int, teamNumber: Int, position: String, scouterName: String) -> Unit,
    onNavigateToManualScout: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Handle navigation
    LaunchedEffect(Unit) {
        viewModel.navigation.collect { nav ->
            when (nav) {
                is ScoutNavigation.ToScout -> {
                    onNavigateToScout(
                        nav.competition,
                        nav.matchId,
                        nav.teamNumber,
                        nav.positionLabel,
                        nav.scouterName
                    )
                }
            }
        }
    }

    // Error dialog
    if (errorMessage != null) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissError() },
            title = { Text("Cannot Scout Next Match") },
            text = { Text(errorMessage!!) },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissError() }) {
                    Text("OK")
                }
            }
        )
    }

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
                when (val state = uiState) {
                    is HomeUiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    is HomeUiState.Ready -> {
                        HomeScreenContent(
                            competition = state.competition,
                            scoutPosition = state.scoutPosition,
                            onChangeCompetition = viewModel::changeCompetition,
                            onScoutNextMatch = viewModel::onScoutNextMatch,
                            onScoutManually = onNavigateToManualScout
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreenContent(
    competition: Competition,
    scoutPosition: ScoutPosition,
    onChangeCompetition: (Competition) -> Unit,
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

        Spacer(Modifier.height(8.dp))

        // Position display
        Text(
            text = "Scouting Position: ${scoutPosition.toLabel()}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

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
                    Competition.values().forEach { comp ->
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
            },
            confirmButton = {}
        )
    }
}

private fun ScoutPosition.toLabel(): String = when (this) {
    ScoutPosition.RED_1 -> "Red 1"
    ScoutPosition.RED_2 -> "Red 2"
    ScoutPosition.RED_3 -> "Red 3"
    ScoutPosition.BLUE_1 -> "Blue 1"
    ScoutPosition.BLUE_2 -> "Blue 2"
    ScoutPosition.BLUE_3 -> "Blue 3"
}