package com.example.scoutingapp.ui.data

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.scoutingapp.data.repository.DataRepository
import com.example.scoutingapp.ui.data.components.MatchListPane
import com.example.scoutingapp.ui.data.components.TeamBreakdownPane
import kotlinx.coroutines.launch

// ── Palette (mirrors HomeScreen) ──────────────────────────────────────────────
private val BG       = Color(0xFF2A2A2A)
private val SURFACE  = Color(0xFF3A3A3A)
private val CARD     = Color(0xFF444444)
private val ACCENT   = Color(0xFFEBB302)
private val TEXT     = Color(0xFFF0F0F0)
private val TEXT_DIM = Color(0xFFAAAAAA)

/**
 * Tablet master-detail layout.
 * Left: matches list (with ✓ / ✗ status)
 * Right: team breakdown for the selected team (read-only).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataScreen(
    competition: String,
    onNavigateToHome: () -> Unit = {},
    onTeamOpen: ((matchId: Int, position: String, team: Int) -> Unit)? = null,
    repository: IDataRepository = remember(competition) { DataRepository(competition) }
) {
    val vm: DataViewModel = viewModel(
        key = "data_$competition",
        factory = DataViewModel.factory(repository, competition)
    )
    val ui by vm.ui.collectAsState()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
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
                    label    = { Text("Scout", color = TEXT_DIM) },
                    selected = false,
                    onClick  = {
                        scope.launch {
                            drawerState.close()
                            onNavigateToHome()
                        }
                    },
                    colors   = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor   = ACCENT.copy(alpha = 0.15f),
                        unselectedContainerColor = Color.Transparent
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label    = { Text("View Data", color = ACCENT, fontWeight = FontWeight.Bold) },
                    selected = true,
                    onClick  = { scope.launch { drawerState.close() } },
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
                            text       = "View Data",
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
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF1A1A1A)
                    )
                )
            }
        ) { padding ->
            Row(
                Modifier
                    .fillMaxSize()
                    .background(BG)
                    .padding(padding)
                    .padding(16.dp)
            ) {
                // LEFT: Matches & statuses (fixed width on tablet)
                MatchListPane(
                    ui            = ui,
                    onQueryChange = vm::onQueryChange,
                    onSelect      = { sel -> vm.onTeamSelected(sel) },
                    modifier      = Modifier
                        .widthIn(min = 360.dp, max = 420.dp)
                        .fillMaxHeight()
                )

                Spacer(Modifier.width(16.dp))

                // RIGHT: Detail
                TeamBreakdownPane(
                    selection = ui.selection,
                    detail    = ui.detail,
                    loading   = ui.detailLoading,
                    onRefresh = { vm.reloadDetail() },
                    onOpen    = onTeamOpen,
                    modifier  = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }

        LaunchedEffect(competition) {
            vm.load()
        }
    }
}