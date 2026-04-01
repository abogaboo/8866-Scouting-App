package com.example.scoutingapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.scoutingapp.data.config.Competition
import com.example.scoutingapp.data.config.CompetitionRepository
import com.example.scoutingapp.data.config.DeviceConfig
import com.example.scoutingapp.data.config.DeviceConfigStore
import com.example.scoutingapp.data.config.ScoutPosition
import com.example.scoutingapp.data.repository.MatchRepository
import com.example.scoutingapp.data.repository.NextMatchInfo
import com.example.scoutingapp.data.repository.ScheduleCache
import com.example.scoutingapp.data.scout.MatchStateStore
import com.example.scoutingapp.data.scout.SavedMatchState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class NextMatchDialogState {
    object Hidden : NextMatchDialogState()
    object Loading : NextMatchDialogState()
    data class Shifting(val info: NextMatchInfo) : NextMatchDialogState()
    data class Ready(val info: NextMatchInfo) : NextMatchDialogState()
    data class Error(val message: String) : NextMatchDialogState()
}

class HomeViewModel(
    private val configStore: DeviceConfigStore,
    private val matchStateStore: MatchStateStore,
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

    private val _dialogState = MutableStateFlow<NextMatchDialogState>(NextMatchDialogState.Hidden)
    val dialogState: StateFlow<NextMatchDialogState> = _dialogState.asStateFlow()

    private var shiftJob: Job? = null
    private var pendingNavigate: ((matchId: Int, teamNumber: Int, scouterName: String) -> Unit)? = null

    // ── Resume ────────────────────────────────────────────────────────────────

    val pendingResume: StateFlow<SavedMatchState?> =
        matchStateStore.savedStateFlow
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun discardResume() {
        viewModelScope.launch { matchStateStore.clear() }
    }

    // ── Device config ─────────────────────────────────────────────────────────

    val deviceConfig: StateFlow<DeviceConfig> =
        configStore.configFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DeviceConfig(
                competition   = Competition("dalton", "Dalton"),
                scoutPosition = ScoutPosition.RED_1,
                scoutName     = ""
            )
        )

    init {
        loadCompetitions()
    }

    fun loadCompetitions() {
        viewModelScope.launch {
            _competitionsLoading.value = true
            _availableCompetitions.value = competitionRepo.fetchCompetitions()
            _competitionsLoading.value = false
        }
    }

    fun changeCompetition(newComp: Competition) {
        viewModelScope.launch {
            // Invalidate all cached data for the old competition before switching
            val old = configStore.configFlow.first()
            ScheduleCache.invalidateAll()
            matchRepository.invalidateSchedule(old.competition)

            configStore.updateCompetition(newComp)
        }
    }

    fun changeScoutPosition(newPosition: ScoutPosition) {
        viewModelScope.launch { configStore.updateScoutPosition(newPosition) }
    }

    fun clearNextMatchError() {
        _nextMatchError.value = null
    }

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
                onSuccess = { info -> onNavigate(info.matchId, info.teamNumber, info.scouterName) },
                onFailure = { e -> _nextMatchError.value = e.message ?: "Failed to find next match" }
            )
        }
    }

    fun openScoutNextDialog(
        onNavigate: (matchId: Int, teamNumber: Int, scouterName: String) -> Unit
    ) {
        pendingNavigate = onNavigate
        viewModelScope.launch {
            _dialogState.value = NextMatchDialogState.Loading
            val config = configStore.configFlow.first()
            val result = matchRepository.findNextMatch(
                competition = config.competition,
                position    = config.scoutPosition
            )
            _dialogState.value = result.fold(
                onSuccess = { NextMatchDialogState.Ready(it) },
                onFailure = { NextMatchDialogState.Error(it.message ?: "Failed to find next match") }
            )
        }
    }

    fun shiftPendingMatch(direction: Int) {
        val currentInfo = when (val s = _dialogState.value) {
            is NextMatchDialogState.Ready    -> s.info
            is NextMatchDialogState.Shifting -> s.info
            else -> return
        }
        shiftJob?.cancel()
        shiftJob = viewModelScope.launch {
            _dialogState.value = NextMatchDialogState.Shifting(currentInfo)
            val config = configStore.configFlow.first()
            val result = matchRepository.findNextUnscoutedFrom(
                competition    = config.competition,
                position       = config.scoutPosition,
                currentMatchId = currentInfo.matchId,
                direction      = direction
            )
            _dialogState.value = result.fold(
                onSuccess = { NextMatchDialogState.Ready(it) },
                onFailure = { NextMatchDialogState.Ready(currentInfo) }
            )
        }
    }

    fun confirmPendingMatch() {
        val info = (dialogState.value as? NextMatchDialogState.Ready)?.info ?: return
        _dialogState.value = NextMatchDialogState.Hidden
        pendingNavigate?.invoke(info.matchId, info.teamNumber, info.scouterName)
        pendingNavigate = null
    }

    fun dismissScoutNextDialog() {
        shiftJob?.cancel()
        _dialogState.value = NextMatchDialogState.Hidden
        pendingNavigate = null
    }
}