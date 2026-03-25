package com.example.scoutingapp.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check

import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scoutingapp.data.config.Competition
import com.example.scoutingapp.data.config.ScoutPosition
import com.example.scoutingapp.data.config.toLabel
import com.example.scoutingapp.data.repository.NextMatchInfo
import com.example.scoutingapp.data.scout.SavedMatchState
import kotlinx.coroutines.launch

private val BG = Color(0xFF2A2A2A)
private val SURFACE = Color(0xFF3A3A3A)
private val CARD = Color(0xFF444444)
private val ACCENT = Color(0xFFEBB302)
private val TEXT = Color(0xFFF0F0F0)
private val TEXT_DIM = Color(0xFFAAAAAA)

// ── Resume dialog ─────────────────────────────────────────────────────────────

@Composable
fun ResumeMatchDialog(
    saved: SavedMatchState,
    onResume: () -> Unit,
    onDiscard: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { /* force an explicit choice */ },
        containerColor = CARD,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text("Resume Match?", color = TEXT, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "You have an unfinished scouting session.",
                    color = TEXT_DIM, fontSize = 14.sp
                )
                Surface(color = Color(0xFF3A3A00), shape = RoundedCornerShape(10.dp)) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ResumeInfoRow("Match", "Qual ${saved.matchId}")
                        ResumeInfoRow("Team", saved.teamNumber.toString())
                        ResumeInfoRow("Position", saved.positionLabel)
                        val displayName = saved.scouterName.replace('_', ' ')
                            .split(' ')
                            .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                        ResumeInfoRow("Scouter", displayName.ifBlank { "—" })
                        if (saved.clockWasRunning) {
                            val remaining = maxOf(0, 160 - saved.elapsedSec)
                            ResumeInfoRow(
                                "Time left (approx)",
                                "%d:%02d".format(remaining / 60, remaining % 60)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onResume,
                colors = ButtonDefaults.buttonColors(containerColor = ACCENT),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Resume", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDiscard) {
                Text("Discard", color = Color(0xFFFF6B6B))
            }
        }
    )
}

@Composable
private fun ResumeInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TEXT_DIM, fontSize = 13.sp)
        Text(value, color = ACCENT, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ── Scout-next confirmation dialog ───────────────────────────────────────────

@Composable
fun ScoutNextMatchDialog(
    state: NextMatchDialogState,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CARD,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text("Scout Next Match", color = TEXT, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        },
        text = {
            when (state) {
                is NextMatchDialogState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ACCENT)
                    }
                }

                is NextMatchDialogState.Error -> {
                    Text(state.message, color = Color(0xFFFF6B6B), fontSize = 15.sp)
                }

                is NextMatchDialogState.Ready,
                is NextMatchDialogState.Shifting -> {
                    val info = if (state is NextMatchDialogState.Ready) state.info
                    else (state as NextMatchDialogState.Shifting).info
                    val shifting = state is NextMatchDialogState.Shifting

                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            IconButton(onClick = onDecrement, enabled = !shifting) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Previous match",
                                    tint = if (shifting) TEXT_DIM else ACCENT,
                                    modifier = Modifier.size(36.dp)
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "Qual ${info.matchId}",
                                    color = TEXT, fontWeight = FontWeight.Bold, fontSize = 28.sp
                                )
                                if (shifting) {
                                    Spacer(Modifier.height(4.dp))
                                    CircularProgressIndicator(
                                        color = ACCENT, modifier = Modifier.size(16.dp), strokeWidth = 2.dp
                                    )
                                }
                            }

                            IconButton(onClick = onIncrement, enabled = !shifting) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Next match",
                                    tint = if (shifting) TEXT_DIM else ACCENT,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = Color(0xFF555555))

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text("Team", color = TEXT_DIM, fontSize = 11.sp, letterSpacing = 1.sp)
                                Text(
                                    info.teamNumber.toString(),
                                    color = TEXT, fontWeight = FontWeight.SemiBold, fontSize = 16.sp
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                val displayName = info.scouterName.replace('_', ' ')
                                    .split(' ')
                                    .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                                Text("Scouter", color = TEXT_DIM, fontSize = 11.sp, letterSpacing = 1.sp)
                                Text(
                                    displayName.ifBlank { "—" },
                                    color = TEXT,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp,
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }
                }

                NextMatchDialogState.Hidden -> { /* never shown */ }
            }
        },
        confirmButton = {
            val canConfirm = state is NextMatchDialogState.Ready
            Button(
                onClick = onConfirm,
                enabled = canConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ACCENT,
                    disabledContainerColor = Color(0xFF665000)
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    "Scout This Match",
                    color = if (canConfirm) Color.Black else TEXT_DIM,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TEXT_DIM) }
        }
    )
}

// ── PIN / position dialogs ────────────────────────────────────────────────────

@Composable
fun PinDialog(onDismiss: () -> Unit, onPinCorrect: () -> Unit) {
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    val correctPin = "2026"

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CARD,
        title = { Text("Enter PIN", color = TEXT, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it; error = false },
                    label = { Text("PIN", color = TEXT_DIM) },
                    singleLine = true,
                    isError = error,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ACCENT,
                        unfocusedBorderColor = Color(0xFF666666),
                        cursorColor = ACCENT,
                        focusedTextColor = TEXT,
                        unfocusedTextColor = TEXT
                    )
                )
                if (error) Text("Incorrect PIN", color = Color(0xFFFF6B6B), fontSize = 13.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = { if (input == correctPin) onPinCorrect() else error = true }) {
                Text("Confirm", color = ACCENT, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TEXT_DIM) }
        }
    )
}

@Composable
fun PositionPickerDialog(
    currentPosition: ScoutPosition,
    onDismiss: () -> Unit,
    onPositionSelected: (ScoutPosition) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CARD,
        title = { Text("Select Position", color = TEXT, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Red Alliance", color = Color(0xFFDC143C), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(ScoutPosition.RED_1, ScoutPosition.RED_2, ScoutPosition.RED_3).forEach { pos ->
                        PositionOption(
                            label = pos.toLabel(),
                            selected = pos == currentPosition,
                            color = Color(0xFFDC143C),
                            modifier = Modifier.weight(1f),
                            onClick = { onPositionSelected(pos) }
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text("Blue Alliance", color = Color(0xFF1565C0), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(ScoutPosition.BLUE_1, ScoutPosition.BLUE_2, ScoutPosition.BLUE_3).forEach { pos ->
                        PositionOption(
                            label = pos.toLabel(),
                            selected = pos == currentPosition,
                            color = Color(0xFF1565C0),
                            modifier = Modifier.weight(1f),
                            onClick = { onPositionSelected(pos) }
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TEXT_DIM) }
        }
    )
}

@Composable
private fun PositionOption(
    label: String, selected: Boolean, color: Color,
    modifier: Modifier = Modifier, onClick: () -> Unit
) {
    Surface(
        color = if (selected) color else Color(0xFF555555),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.height(44.dp).clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                text = label,
                color = Color.White,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ── HomeScreen ────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onScoutNextMatch: () -> Unit,
    onScoutManually: () -> Unit,
    onNavigateToData: () -> Unit,
    onResumeMatch: (SavedMatchState) -> Unit,
) {
    val deviceConfig by viewModel.deviceConfig.collectAsState()
    val availableCompetitions by viewModel.availableCompetitions.collectAsState()
    val competitionsLoading by viewModel.competitionsLoading.collectAsState()
    val nextMatchLoading by viewModel.nextMatchLoading.collectAsState()
    val dialogState by viewModel.dialogState.collectAsState()
    val pendingResume by viewModel.pendingResume.collectAsState()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var showPinDialog by remember { mutableStateOf(false) }
    var showPositionPicker by remember { mutableStateOf(false) }

// Resume dialog — takes priority over everything else
    pendingResume?.let { saved ->
        ResumeMatchDialog(
            saved = saved,
            onResume = { onResumeMatch(saved) },
            onDiscard = { viewModel.discardResume() }
        )
    }

    if (dialogState != NextMatchDialogState.Hidden) {
        ScoutNextMatchDialog(
            state = dialogState,
            onIncrement = { viewModel.shiftPendingMatch(+1) },
            onDecrement = { viewModel.shiftPendingMatch(-1) },
            onConfirm = { viewModel.confirmPendingMatch() },
            onDismiss = { viewModel.dismissScoutNextDialog() }
        )
    }

    if (showPinDialog) {
        PinDialog(
            onDismiss = { showPinDialog = false },
            onPinCorrect = { showPinDialog = false; showPositionPicker = true }
        )
    }

    if (showPositionPicker) {
        PositionPickerDialog(
            currentPosition = deviceConfig.scoutPosition,
            onDismiss = { showPositionPicker = false },
            onPositionSelected = { pos -> viewModel.changeScoutPosition(pos); showPositionPicker = false }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = SURFACE) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "MENU",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    color = ACCENT,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 2.sp
                )
                HorizontalDivider(color = Color(0xFF555555))
                Spacer(Modifier.height(8.dp))
                NavigationDrawerItem(
                    label = { Text("Scout", color = ACCENT, fontWeight = FontWeight.Bold) },
                    selected = true,
                    onClick = { scope.launch { drawerState.close() } },
                    colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = Color(0xFF3A3A00))
                )
                NavigationDrawerItem(
                    label = { Text("View Data", color = TEXT) },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() }; onNavigateToData() },
                    colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent)
                )
            }
        }
    ) {
        Scaffold(
            containerColor = Color(0xFF1A1A1A),
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Scout",
                            color = ACCENT,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = ACCENT)
                        }
                    },
                    actions = {
                        TextButton(onClick = { showPinDialog = true }) {
                            Text(
                                deviceConfig.scoutPosition.toLabel(),
                                color = if (deviceConfig.scoutPosition.name.startsWith("RED"))
                                    Color(0xFFDC143C) else Color(0xFF1565C0),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1A1A1A))
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier.padding(padding).fillMaxSize().background(BG),
                contentAlignment = Alignment.Center
            ) {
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

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = CARD,
            title = { Text("Select Competition", color = TEXT, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (competitionsLoading) {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = ACCENT)
                        }
                    } else {
                        availableCompetitions.forEach { comp ->
                            val isSelected = comp.key == competition.key
                            Surface(
                                color = if (isSelected) ACCENT.copy(alpha = 0.15f) else Color.Transparent,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    onChangeCompetition(comp); showDialog = false
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = comp.displayName,
                                        color = if (isSelected) ACCENT else TEXT,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 15.sp
                                    )
                                    if (isSelected) {
                                        Icon(
                                            Icons.Default.Check, contentDescription = null,
                                            tint = ACCENT, modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier.padding(32.dp)
    ) {
        Surface(color = SURFACE, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(0.6f)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "COMPETITION",
                    color = TEXT_DIM,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(text = competition.displayName, color = TEXT, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = { onRefreshCompetitions(); showDialog = true }) {
                    Text("Change", color = ACCENT)
                }
            }
        }

        Button(
            onClick = onScoutNextMatch,
            enabled = !nextMatchLoading,
            colors = ButtonDefaults.buttonColors(containerColor = ACCENT),
            modifier = Modifier.fillMaxWidth(0.5f).height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (nextMatchLoading) {
                CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text("Scout Next Match", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }

        OutlinedButton(
            onClick = onScoutManually,
            modifier = Modifier.fillMaxWidth(0.5f).height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Scout Manually", color = ACCENT, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

