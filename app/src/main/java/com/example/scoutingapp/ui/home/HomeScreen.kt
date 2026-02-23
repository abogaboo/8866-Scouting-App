package com.example.scoutingapp.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import kotlinx.coroutines.launch

// ── Palette ──────────────────────────────────────────────────────────────────
private val BG       = Color(0xFF2A2A2A)
private val SURFACE  = Color(0xFF3A3A3A)
private val CARD     = Color(0xFF444444)
private val ACCENT   = Color(0xFFEBB302)
private val TEXT     = Color(0xFFF0F0F0)
private val TEXT_DIM = Color(0xFFAAAAAA)

private const val POSITION_CHANGE_PIN = "4321"

// ── PIN Dialog ───────────────────────────────────────────────────────────────

@Composable
private fun PinDialog(
    onDismiss: () -> Unit,
    onPinCorrect: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CARD,
        title = {
            Text(
                "Enter PIN to Change Position",
                color = TEXT,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // PIN dots display
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { index ->
                        val filled = index < pin.length
                        Surface(
                            color = if (filled) ACCENT else Color(0xFF666666),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.size(16.dp)
                        ) {}
                    }
                }

                if (error) {
                    Text(
                        "Incorrect PIN",
                        color = Color(0xFFFF5555),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Numpad
                val digits = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("⌫", "0", "")
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    digits.forEach { row ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            row.forEach { key ->
                                if (key.isEmpty()) {
                                    Spacer(Modifier.weight(1f))
                                } else {
                                    Surface(
                                        color = Color(0xFF555555),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(52.dp)
                                            .clickable {
                                                error = false
                                                when (key) {
                                                    "⌫" -> if (pin.isNotEmpty()) pin = pin.dropLast(1)
                                                    else -> if (pin.length < 4) {
                                                        pin += key
                                                        if (pin.length == 4) {
                                                            if (pin == POSITION_CHANGE_PIN) {
                                                                onPinCorrect()
                                                            } else {
                                                                error = true
                                                                pin = ""
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                            Text(
                                                text = key,
                                                color = TEXT,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TEXT_DIM)
            }
        }
    )
}

// ── Position Picker Dialog ────────────────────────────────────────────────────

@Composable
private fun PositionPickerDialog(
    currentPosition: ScoutPosition,
    onDismiss: () -> Unit,
    onPositionSelected: (ScoutPosition) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CARD,
        title = {
            Text("Change Scouting Position", color = TEXT, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Red Alliance", color = Color(0xFFFF6B6B), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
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
                Text("Blue Alliance", color = Color(0xFF6B9FFF), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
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
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TEXT_DIM)
            }
        }
    )
}

@Composable
private fun PositionOption(
    label: String,
    selected: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) color else Color(0xFF555555),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .height(44.dp)
            .clickable(onClick = onClick)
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
) {
    val deviceConfig          by viewModel.deviceConfig.collectAsState()
    val availableCompetitions by viewModel.availableCompetitions.collectAsState()
    val competitionsLoading   by viewModel.competitionsLoading.collectAsState()
    val nextMatchLoading      by viewModel.nextMatchLoading.collectAsState()
    val nextMatchError        by viewModel.nextMatchError.collectAsState()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope       = rememberCoroutineScope()

    // ── Position change dialog state ──────────────────────────────────────────
    var showPinDialog      by remember { mutableStateOf(false) }
    var showPositionPicker by remember { mutableStateOf(false) }

    // ── Error dialog ──────────────────────────────────────────────────────────
    nextMatchError?.let { error ->
        AlertDialog(
            onDismissRequest = { viewModel.clearNextMatchError() },
            containerColor   = CARD,
            title = { Text("Could not find next match", color = TEXT, fontWeight = FontWeight.Bold) },
            text  = { Text(error, color = TEXT_DIM) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearNextMatchError() }) {
                    Text("OK", color = ACCENT, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showPinDialog) {
        PinDialog(
            onDismiss = { showPinDialog = false },
            onPinCorrect = {
                showPinDialog = false
                showPositionPicker = true
            }
        )
    }

    if (showPositionPicker) {
        PositionPickerDialog(
            currentPosition = deviceConfig.scoutPosition,
            onDismiss = { showPositionPicker = false },
            onPositionSelected = { newPosition ->
                viewModel.changeScoutPosition(newPosition)
                showPositionPicker = false
            }
        )
    }

    ModalNavigationDrawer(
        drawerState   = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = SURFACE) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text          = "MENU",
                    modifier      = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    color         = ACCENT,
                    fontWeight    = FontWeight.Bold,
                    fontSize      = 12.sp,
                    letterSpacing = 2.sp
                )
                HorizontalDivider(color = Color(0xFF555555))
                Spacer(Modifier.height(8.dp))
                NavigationDrawerItem(
                    label    = { Text("Scout", color = ACCENT, fontWeight = FontWeight.Bold) },
                    selected = true,
                    onClick  = { scope.launch { drawerState.close() } },
                    colors   = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor   = ACCENT.copy(alpha = 0.15f),
                        unselectedContainerColor = Color.Transparent
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label    = { Text("View Data", color = TEXT_DIM) },
                    selected = false,
                    onClick  = { scope.launch { drawerState.close(); onNavigateToData() } },
                    colors   = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor   = ACCENT.copy(alpha = 0.15f),
                        unselectedContainerColor = Color.Transparent
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    ) {
        Scaffold(
            containerColor = BG,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text       = "Scout",
                            color      = TEXT,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 20.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = TEXT)
                        }
                    },
                    actions = {
                        val isRed    = deviceConfig.scoutPosition.toLabel().startsWith("Red", ignoreCase = true)
                        val posColor = if (isRed) Color(0xFFDC143C) else Color(0xFF1565C0)
                        Surface(
                            color    = posColor,
                            shape    = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .clickable { showPinDialog = true }
                        ) {
                            Text(
                                text          = deviceConfig.scoutPosition.toLabel().uppercase(),
                                color         = Color.White,
                                fontWeight    = FontWeight.Bold,
                                fontSize      = 13.sp,
                                letterSpacing = 1.sp,
                                modifier      = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF1A1A1A)
                    )
                )
            }
        ) { padding ->
            Box(
                modifier         = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .background(BG),
                contentAlignment = Alignment.Center
            ) {
                HomeScreenContent(
                    competition           = deviceConfig.competition,
                    availableCompetitions = availableCompetitions,
                    competitionsLoading   = competitionsLoading,
                    nextMatchLoading      = nextMatchLoading,
                    onChangeCompetition   = viewModel::changeCompetition,
                    onRefreshCompetitions = viewModel::loadCompetitions,
                    onScoutNextMatch      = onScoutNextMatch,
                    onScoutManually       = onScoutManually
                )
            }
        }
    }
}

// ── HomeScreenContent (unchanged from original) ───────────────────────────────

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
            containerColor   = CARD,
            title = { Text("Select Competition", color = TEXT, fontWeight = FontWeight.Bold) },
            text  = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (competitionsLoading) {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = ACCENT)
                        }
                    } else {
                        availableCompetitions.forEach { comp ->
                            val isSelected = comp.key == competition.key
                            Surface(
                                color    = if (isSelected) ACCENT.copy(alpha = 0.15f) else Color.Transparent,
                                shape    = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onChangeCompetition(comp)
                                        showDialog = false
                                    }
                            ) {
                                Row(
                                    modifier              = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment     = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text       = comp.displayName,
                                        color      = if (isSelected) ACCENT else TEXT,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize   = 15.sp
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector        = Icons.Default.Check,
                                            contentDescription = null,
                                            tint               = ACCENT,
                                            modifier           = Modifier.size(18.dp)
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
        modifier            = Modifier.padding(32.dp)
    ) {
        // Competition card
        Surface(
            color  = SURFACE,
            shape  = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(0.6f)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier            = Modifier.padding(24.dp)
            ) {
                Text(
                    text       = "COMPETITION",
                    color      = TEXT_DIM,
                    fontSize   = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text       = competition.displayName,
                    color      = TEXT,
                    fontSize   = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        onRefreshCompetitions()
                        showDialog = true
                    }
                ) {
                    Text("Change", color = ACCENT)
                }
            }
        }

        // Scout Next Match button
        Button(
            onClick  = onScoutNextMatch,
            enabled  = !nextMatchLoading,
            colors   = ButtonDefaults.buttonColors(containerColor = ACCENT),
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .height(56.dp),
            shape    = RoundedCornerShape(12.dp)
        ) {
            if (nextMatchLoading) {
                CircularProgressIndicator(
                    color     = Color.Black,
                    modifier  = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    "Scout Next Match",
                    color      = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 16.sp
                )
            }
        }

        // Scout Manually button
        OutlinedButton(
            onClick  = onScoutManually,
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .height(56.dp),
            shape    = RoundedCornerShape(12.dp)
        ) {
            Text("Scout Manually", color = ACCENT, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}