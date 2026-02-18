package com.example.scoutingapp.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.scoutingapp.data.config.Competition
import com.example.scoutingapp.data.config.ScoutPosition
import com.example.scoutingapp.data.repository.MatchRepository
import com.example.scoutingapp.data.repository.NextMatchInfo
import com.example.scoutingapp.data.config.toLabel

private sealed class LoadState {
    object Loading : LoadState()
    data class Success(val info: NextMatchInfo) : LoadState()
    data class Error(val message: String) : LoadState()
}

@Composable
fun ScoutLoadingScreen(
    competition: Competition,
    scoutPosition: ScoutPosition,
    onMatchFound: (matchId: Int, teamNumber: Int, positionLabel: String, scouterName: String) -> Unit,
    onCancel: () -> Unit,
    repository: MatchRepository = remember { MatchRepository() }
) {
    var state by remember { mutableStateOf<LoadState>(LoadState.Loading) }

    LaunchedEffect(competition, scoutPosition) {
        state = LoadState.Loading
        val result = repository.findNextMatch(competition, scoutPosition)
        state = result.fold(
            onSuccess = { LoadState.Success(it) },
            onFailure = { LoadState.Error(it.message ?: "Unknown error") }
        )
    }

// Auto-navigate on success
    LaunchedEffect(state) {
        if (state is LoadState.Success) {
            val info = (state as LoadState.Success).info
            onMatchFound(
                info.matchId,
                info.teamNumber,
                scoutPosition.toLabel(),
                info.scouterName
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (val s = state) {
            is LoadState.Loading -> {
                CircularProgressIndicator()
                Spacer(Modifier.height(16.dp))
                Text("Finding next match…", style = MaterialTheme.typography.titleMedium)
            }

            is LoadState.Success -> {
// Brief flash before navigation triggers — show nothing or a spinner
                CircularProgressIndicator()
            }

            is LoadState.Error -> {
                Text(
                    text = "Could not find next match",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = s.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(24.dp))
                Button(onClick = onCancel) { Text("Go Back") }
            }
        }
    }
}