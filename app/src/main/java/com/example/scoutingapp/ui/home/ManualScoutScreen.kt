package com.example.scoutingapp.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.scoutingapp.data.config.Competition
import com.example.scoutingapp.data.config.DeviceConfigStore
import com.example.scoutingapp.data.config.ScoutPosition
import com.example.scoutingapp.data.repository.MatchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ManualScoutState(
    val matchId: String = "",
    val teamNumber: String = "",
    val scouterName: String = "",
    val selectedPosition: ScoutPosition? = null,
    val defaultPosition: ScoutPosition = ScoutPosition.RED_1,
    val competition: Competition? = null,
    val isValidating: Boolean = false,
    val isAlreadyScouted: Boolean = false,
    val canSubmit: Boolean = false
)

class ManualScoutViewModel(
    configStore: DeviceConfigStore,
    private val matchRepository: MatchRepository = MatchRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(ManualScoutState())
    val state: StateFlow<ManualScoutState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            configStore.configFlow.collect { config ->
                _state.value = _state.value.copy(
                    defaultPosition = config.scoutPosition,
                    competition = config.competition,
                    scouterName = config.scoutName
                )
            }
        }
    }

    fun onMatchIdChange(value: String) {
        _state.value = _state.value.copy(matchId = value)
        validateForm()
    }

    fun onTeamNumberChange(value: String) {
        _state.value = _state.value.copy(teamNumber = value)
        validateForm()
    }

    fun onScouterNameChange(value: String) {
        _state.value = _state.value.copy(scouterName = value)
        validateForm()
    }

    fun onPositionChange(position: ScoutPosition) {
        _state.value = _state.value.copy(selectedPosition = position)
        validateForm()
    }

    private fun validateForm() {
        val state = _state.value
        val matchId = state.matchId.toIntOrNull()
        val teamNumber = state.teamNumber.toIntOrNull()
        val position = state.selectedPosition ?: state.defaultPosition
        val competition = state.competition

        if (matchId != null && teamNumber != null && state.scouterName.isNotBlank() && competition != null) {
            // Check if already scouted
            viewModelScope.launch {
                _state.value = _state.value.copy(isValidating = true)

                val isAlreadyScouted = matchRepository.isMatchScouted(
                    competition = competition,
                    position = position,
                    matchId = matchId
                )

                _state.value = _state.value.copy(
                    isValidating = false,
                    isAlreadyScouted = isAlreadyScouted,
                    canSubmit = !isAlreadyScouted
                )
            }
        } else {
            _state.value = _state.value.copy(
                canSubmit = false,
                isAlreadyScouted = false
            )
        }
    }

    companion object {
        fun factory(configStore: DeviceConfigStore): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ManualScoutViewModel(configStore) as T
                }
            }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualScoutScreen(
    configStore: DeviceConfigStore,
    onNavigateToScout: (competition: String, matchId: Int, teamNumber: Int, position: String, scouterName: String) -> Unit,
    onCancel: () -> Unit
) {
    val viewModel: ManualScoutViewModel = viewModel(
        factory = ManualScoutViewModel.factory(configStore)
    )
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scout Manually") },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Enter Match Information",
                style = MaterialTheme.typography.headlineSmall
            )

            state.competition?.let {
                Text(
                    text = "Competition: ${it.displayName}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            OutlinedTextField(
                value = state.matchId,
                onValueChange = viewModel::onMatchIdChange,
                label = { Text("Match Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = state.teamNumber,
                onValueChange = viewModel::onTeamNumberChange,
                label = { Text("Team Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = state.scouterName,
                onValueChange = viewModel::onScouterNameChange,
                label = { Text("Scouter Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Position Override (Optional)",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Default: ${state.defaultPosition.toLabel()}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Position selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Red Alliance", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PositionChip("Red 1", ScoutPosition.RED_1, state.selectedPosition, viewModel::onPositionChange)
                    PositionChip("Red 2", ScoutPosition.RED_2, state.selectedPosition, viewModel::onPositionChange)
                    PositionChip("Red 3", ScoutPosition.RED_3, state.selectedPosition, viewModel::onPositionChange)
                }

                Text("Blue Alliance", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PositionChip("Blue 1", ScoutPosition.BLUE_1, state.selectedPosition, viewModel::onPositionChange)
                    PositionChip("Blue 2", ScoutPosition.BLUE_2, state.selectedPosition, viewModel::onPositionChange)
                    PositionChip("Blue 3", ScoutPosition.BLUE_3, state.selectedPosition, viewModel::onPositionChange)
                }
            }

            Spacer(Modifier.weight(1f))

            // Error message
            if (state.isAlreadyScouted) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "This match has already been scouted for the selected position.",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            // Submit button
            Button(
                onClick = {
                    val competition = state.competition ?: return@Button
                    val matchId = state.matchId.toInt()
                    val teamNumber = state.teamNumber.toInt()
                    val position = state.selectedPosition ?: state.defaultPosition

                    onNavigateToScout(
                        competition.key,
                        matchId,
                        teamNumber,
                        position.toLabel(),
                        state.scouterName
                    )
                },
                enabled = state.canSubmit && !state.isValidating && state.competition != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isValidating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text("Start Scouting")
            }
        }
    }
}

@Composable
private fun PositionChip(
    label: String,
    position: ScoutPosition,
    selectedPosition: ScoutPosition?,
    onSelect: (ScoutPosition) -> Unit
) {
    FilterChip(
        selected = selectedPosition == position,
        onClick = { onSelect(position) },
        label = { Text(label) }
    )
}

private fun ScoutPosition.toLabel(): String = when (this) {
    ScoutPosition.RED_1 -> "Red 1"
    ScoutPosition.RED_2 -> "Red 2"
    ScoutPosition.RED_3 -> "Red 3"
    ScoutPosition.BLUE_1 -> "Blue 1"
    ScoutPosition.BLUE_2 -> "Blue 2"
    ScoutPosition.BLUE_3 -> "Blue 3"
}
