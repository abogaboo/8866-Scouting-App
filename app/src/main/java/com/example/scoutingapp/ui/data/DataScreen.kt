package com.example.scoutingapp.ui.data

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.scoutingapp.ui.data.components.MatchListPane
import com.example.scoutingapp.ui.data.components.TeamBreakdownPane
import kotlinx.coroutines.launch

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
    // Optional: if you want to deep-link to Scout or another page from detail
    onTeamOpen: ((matchId: Int, position: String, team: Int) -> Unit)? = null,
    // DI hook: swap FakeRepository with SupabaseRepository once wired
    repository: IDataRepository = FakeRepository()
) {
    val vm: DataViewModel = viewModel(factory = DataViewModel.factory(repository, competition))
    val ui by vm.ui.collectAsState()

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
                    selected = false,
                    onClick = {
                        scope.launch {
                            drawerState.close()
                            onNavigateToHome()
                        }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text("View Data") },
                    selected = true,
                    onClick = {
                        scope.launch { drawerState.close() }
                        // Already on data screen
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("View Data") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            }
        ) { padding ->
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.padding(padding)
            ) {
                Row(Modifier.fillMaxSize().padding(16.dp)) {
                    // LEFT: Matches & statuses (fixed width on tablet)
                    MatchListPane(
                        ui = ui,
                        onQueryChange = vm::onQueryChange,
                        onSelect = { sel -> vm.onTeamSelected(sel) },
                        modifier = Modifier
                            .widthIn(min = 360.dp, max = 420.dp)
                            .fillMaxHeight()
                    )

                    Spacer(Modifier.width(16.dp))

                    // RIGHT: Detail
                    TeamBreakdownPane(
                        selection = ui.selection,
                        detail = ui.detail,
                        loading = ui.detailLoading,
                        onRefresh = { vm.reloadDetail() },
                        onOpen = onTeamOpen, // optional
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }
        }
    }

    // INITIAL LOAD
    LaunchedEffect(competition) {
        vm.load()
    }
}