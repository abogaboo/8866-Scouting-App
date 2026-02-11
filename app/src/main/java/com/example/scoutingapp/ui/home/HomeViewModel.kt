package com.example.scoutingapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.scoutingapp.data.config.Competition
import com.example.scoutingapp.data.config.DeviceConfig
import com.example.scoutingapp.data.config.DeviceConfigStore
import com.example.scoutingapp.data.config.ScoutPosition
import com.example.scoutingapp.data.repository.MatchRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Ready(
        val competition: Competition,
        val scoutPosition: ScoutPosition
    ) : HomeUiState()
}

sealed class ScoutNavigation {
    data class ToScout(
        val competition: String,
        val matchId: Int,
        val teamNumber: Int,
        val positionLabel: String,
        val scouterName: String
    ) : ScoutNavigation()
}

class HomeViewModel(
    private val configStore: DeviceConfigStore,
    private val matchRepository: MatchRepository = MatchRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _navigation = MutableSharedFlow<ScoutNavigation>()
    val navigation: SharedFlow<ScoutNavigation> = _navigation.asSharedFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        viewModelScope.launch {
            configStore.configFlow.collect { config ->
                _uiState.value = HomeUiState.Ready(
                    competition = config.competition,
                    scoutPosition = config.scoutPosition
                )
            }
        }
    }

    fun changeCompetition(newComp: Competition) {
        viewModelScope.launch {
            configStore.updateCompetition(newComp)
        }
    }

    fun onScoutNextMatch() {
        val state = _uiState.value
        if (state !is HomeUiState.Ready) return

        viewModelScope.launch {
            val result = matchRepository.findNextMatch(
                competition = state.competition,
                position = state.scoutPosition
            )

            result.onSuccess { matchInfo ->
                _navigation.emit(
                    ScoutNavigation.ToScout(
                        competition = state.competition.key,
                        matchId = matchInfo.matchId,
                        teamNumber = matchInfo.teamNumber,
                        positionLabel = state.scoutPosition.toLabel(),
                        scouterName = matchInfo.scouterName
                    )
                )
            }.onFailure { error ->
                val state = _uiState.value as? HomeUiState.Ready
                val position = state?.scoutPosition?.toLabel() ?: "this position"
                _errorMessage.value = "Next match has already been scouted for $position. Please scout manually or contact admin."
            }
        }
    }

    fun dismissError() {
        _errorMessage.value = null
    }

    private fun ScoutPosition.toLabel(): String = when (this) {
        ScoutPosition.RED_1 -> "Red 1"
        ScoutPosition.RED_2 -> "Red 2"
        ScoutPosition.RED_3 -> "Red 3"
        ScoutPosition.BLUE_1 -> "Blue 1"
        ScoutPosition.BLUE_2 -> "Blue 2"
        ScoutPosition.BLUE_3 -> "Blue 3"
    }

    companion object {
        fun factory(configStore: DeviceConfigStore): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(configStore) as T
                }
            }
    }
}