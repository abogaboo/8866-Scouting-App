package com.example.scoutingapp.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.scoutingapp.data.config.Competition
import com.example.scoutingapp.data.config.ScoutPosition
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
    val error by viewModel.error.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var showManualDialog by remember { mutableStateOf(false) }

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
            },
            snackbarHost = {
                if (error != null) {
                    Snackbar(
                        action = {
                            TextButton(onClick = { viewModel.clearError() }) {
                                Text("Dismiss")
                            }
                        },
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(error ?: "")
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                HomeScreenContent(
                    competition = deviceConfig.competition,
                    isLoading = isLoading,
                    onChangeCompetition = viewModel::changeCompetition,
                    onScoutNextMatch = onScoutNextMatch,
                    onScoutManually = { showManualDialog = true }
                )
            }
        }
    }

    if (showManualDialog) {
        ManualScoutDialog(
            currentCompetition = deviceConfig.competition,
            currentPosition = deviceConfig.scoutPosition,
            currentScouterName = deviceConfig.scoutName,
            onDismiss = { showManualDialog = false },
            onConfirm = { matchId, teamNumber, position, scouterName, competition ->
                showManualDialog = false
                // This will be called from the dialog
            }
        )
    }
}

@Composable
private fun HomeScreenContent(
    competition: Competition,
    isLoading: Boolean,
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

        Spacer(Modifier.height(24.dp))

        // Main action buttons
        Button(
            onClick = onScoutNextMatch,
            modifier = Modifier.fillMaxWidth(0.6f),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Scout Next Match")
            }
        }

        OutlinedButton(
            onClick = onScoutManually,
            modifier = Modifier.fillMaxWidth(0.6f),
            enabled = !isLoading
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ManualScoutDialog(
    currentCompetition: Competition,
    currentPosition: ScoutPosition,
    currentScouterName: String,
    onDismiss: () -> Unit,
    onConfirm: (matchId: Int, teamNumber: Int, position: String, scouterName: String, competition: String) -> Unit
) {
    var matchId by remember { mutableStateOf("") }
    var teamNumber by remember { mutableStateOf("") }
    var scouterName by remember { mutableStateOf(currentScouterName) }
    var selectedPosition by remember { mutableStateOf(currentPosition) }
    var showPositionMenu by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    "Scout Manually",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = matchId,
                    onValueChange = { matchId = it },
                    label = { Text("Match Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = teamNumber,
                    onValueChange = { teamNumber = it },
                    label = { Text("Team Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                // Position selector
                ExposedDropdownMenuBox(
                    expanded = showPositionMenu,
                    onExpandedChange = { showPositionMenu = it }
                ) {
                    OutlinedTextField(
                        value = selectedPosition.name.replace("_", " "),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Position") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showPositionMenu) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = showPositionMenu,
                        onDismissRequest = { showPositionMenu = false }
                    ) {
                        ScoutPosition.values().forEach { position ->
                            DropdownMenuItem(
                                text = { Text(position.name.replace("_", " ")) },
                                onClick = {
                                    selectedPosition = position
                                    showPositionMenu = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = scouterName,
                    onValueChange = { scouterName = it },
                    label = { Text("Scouter Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }

                    Spacer(Modifier.width(8.dp))

                    Button(
                        onClick = {
                            val match = matchId.toIntOrNull()
                            val team = teamNumber.toIntOrNull()

                            if (match != null && team != null && scouterName.isNotBlank()) {
                                val positionLabel = selectedPosition.name.replace("_", " ")
                                onConfirm(match, team, positionLabel, scouterName, currentCompetition.key)
                            }
                        },
                        enabled = matchId.toIntOrNull() != null &&
                                teamNumber.toIntOrNull() != null &&
                                scouterName.isNotBlank()
                    ) {
                        Text("Start Scouting")
                    }
                }
            }
        }
    }
}