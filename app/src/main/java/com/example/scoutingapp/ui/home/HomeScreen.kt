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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scoutingapp.data.config.Competition
import kotlinx.coroutines.launch
import com.example.scoutingapp.data.config.toLabel

// ── Palette (matches SummaryStage) ───────────────────────────────────────────
private val BG       = Color(0xFF2A2A2A)
private val SURFACE  = Color(0xFF3A3A3A)
private val CARD     = Color(0xFF444444)
private val ACCENT   = Color(0xFFEBB302)
private val TEXT     = Color(0xFFF0F0F0)
private val TEXT_DIM = Color(0xFFAAAAAA)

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
                        val isRed = deviceConfig.scoutPosition.toLabel().startsWith("Red", ignoreCase = true)
                        val posColor = if (isRed) Color(0xFFDC143C) else Color(0xFF1565C0)
                        Surface(
                            color    = posColor,
                            shape    = RoundedCornerShape(8.dp),
                            modifier = Modifier.padding(end = 16.dp)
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
        modifier            = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        // Competition name
        Text(
            text       = competition.displayName,
            color      = TEXT,
            fontWeight = FontWeight.ExtraBold,
            fontSize   = 32.sp
        )

        // Change competition button
        TextButton(onClick = { showDialog = true }) {
            Text(
                text       = "Change Competition",
                color      = ACCENT,
                fontWeight = FontWeight.SemiBold,
                fontSize   = 14.sp
            )
        }

        Spacer(Modifier.height(24.dp))

        // Scout Next Match — primary
        Button(
            onClick  = onScoutNextMatch,
            enabled  = !nextMatchLoading,
            colors   = ButtonDefaults.buttonColors(
                containerColor         = ACCENT,
                contentColor           = Color.Black,
                disabledContainerColor = ACCENT.copy(alpha = 0.5f),
                disabledContentColor   = Color.Black.copy(alpha = 0.5f)
            ),
            shape    = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(56.dp)
        ) {
            if (nextMatchLoading) {
                Row(
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        modifier    = Modifier.size(20.dp),
                        color       = Color.Black,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text       = "Finding match...",
                        fontWeight = FontWeight.Bold,
                        fontSize   = 16.sp
                    )
                }
            } else {
                Text(
                    text       = "Scout Next Match",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize   = 18.sp
                )
            }
        }

        // Scout Manually — secondary
        OutlinedButton(
            onClick  = onScoutManually,
            colors   = ButtonDefaults.outlinedButtonColors(contentColor = TEXT),
            border   = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF666666)),
            shape    = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(56.dp)
        ) {
            Text(
                text       = "Scout Manually",
                fontWeight = FontWeight.SemiBold,
                fontSize   = 18.sp
            )
        }
    }

    // Competition picker dialog
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor   = CARD,
            title = {
                Text(
                    text       = "Select Competition",
                    color      = TEXT,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (competitionsLoading) {
                        Box(
                            modifier         = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) { CircularProgressIndicator(color = ACCENT) }
                    } else if (availableCompetitions.isEmpty()) {
                        Text("No competitions available", color = TEXT_DIM)
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = onRefreshCompetitions) {
                            Text("Retry", color = ACCENT)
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
}