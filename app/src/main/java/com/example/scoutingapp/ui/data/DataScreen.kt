package com.example.scoutingapp.ui.data

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.scoutingapp.ui.data.components.MatchListPane
import com.example.scoutingapp.ui.data.components.TeamBreakdownPane
import com.example.scoutingapp.ui.data.DataViewModel.Ui
import com.example.scoutingapp.ui.data.DataViewModel

/**
 * Tablet master-detail layout.
 * Left: matches list (with ✓ / ✗ status)
 * Right: team breakdown for the selected team (read-only).
 */
@Composable
fun DataScreen(
    competition: String,
    // Optional: if you want to deep-link to Scout or another page from detail
    onTeamOpen: ((matchId: Int, position: String, team: Int) -> Unit)? = null,
    // DI hook: swap FakeRepository with SupabaseRepository once wired
    repository: IDataRepository = FakeRepository()
) {
    val vm: DataViewModel = viewModel(factory = DataViewModel.factory(repository, competition))
    val ui by vm.ui.collectAsState()

    Surface(color = MaterialTheme.colorScheme.background) {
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

    // INITIAL LOAD
    LaunchedEffect(competition) {
        vm.load()
    }
}