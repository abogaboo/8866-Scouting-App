package com.example.scoutingapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.scoutingapp.data.config.Competition
import com.example.scoutingapp.data.config.CompetitionRepository
import com.example.scoutingapp.data.config.DeviceConfig
import com.example.scoutingapp.data.config.DeviceConfigStore
import com.example.scoutingapp.data.config.ScoutPosition
import com.example.scoutingapp.data.repository.MatchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val configStore: DeviceConfigStore,
    private val competitionRepo: CompetitionRepository = CompetitionRepository(),
    private val matchRepository: MatchRepository = MatchRepository()
) : ViewModel() {

    private val _availableCompetitions = MutableStateFlow<List<Competition>>(emptyList())
    val availableCompetitions = _availableCompetitions.asStateFlow()

    private val _competitionsLoading = MutableStateFlow(false)
    val competitionsLoading = _competitionsLoading.asStateFlow()

    private val _nextMatchError = MutableStateFlow<String?>(null)
    val nextMatchError = _nextMatchError.asStateFlow()

    private val _nextMatchLoading = MutableStateFlow(false)
    val nextMatchLoading = _nextMatchLoading.asStateFlow()

    val deviceConfig: StateFlow<DeviceConfig> =
        configStore.configFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DeviceConfig(
                competition = Competition("dalton", "Dalton"),
                scoutPosition = ScoutPosition.RED_1,
                scoutName = ""
            )
        )

    init {
        loadCompetitions()
    }

    fun loadCompetitions() {
        viewModelScope.launch {
            _competitionsLoading.value = true
            val competitions = competitionRepo.fetchCompetitions()
            _availableCompetitions.value = competitions
            _competitionsLoading.value = false
        }
    }

    fun changeCompetition(newComp: Competition) {
        viewModelScope.launch {
            configStore.updateCompetition(newComp)
        }
    }

    fun changeScoutPosition(newPosition: ScoutPosition) {
        viewModelScope.launch {
            configStore.updateScoutPosition(newPosition)
        }
    }

    fun clearNextMatchError() {
        _nextMatchError.value = null
    }

    /**
     * Finds the next unscouted match for this tablet's assigned position,
     * then calls [onNavigate] with matchId, teamNumber, and the scouterName
     * fetched from the quals table.
     */
    fun scoutNextMatch(onNavigate: (matchId: Int, teamNumber: Int, scouterName: String) -> Unit) {
        viewModelScope.launch {
            _nextMatchLoading.value = true
            _nextMatchError.value = null

            val config = configStore.configFlow.first()

            val result = matchRepository.findNextMatch(
                competition = config.competition,
                position    = config.scoutPosition
            )

            _nextMatchLoading.value = false

            result.fold(
                onSuccess = { info ->
                    onNavigate(info.matchId, info.teamNumber, info.scouterName)
                },
                onFailure = { e ->
                    _nextMatchError.value = e.message ?: "Failed to find next match"
                }
            )
        }
    }
}