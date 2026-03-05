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
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ── NEW: dialog state sealed class ───────────────────────────────────────────

sealed class NextMatchDialogState {
    object Hidden                                : NextMatchDialogState()
    object Loading                               : NextMatchDialogState()
    data class Shifting(val info: NextMatchInfo) : NextMatchDialogState()
    data class Ready(val info: NextMatchInfo)    : NextMatchDialogState()
    data class Error(val message: String)        : NextMatchDialogState()
}

// ── ViewModel (original fields/functions preserved) ───────────────────────────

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

    // ── NEW ───────────────────────────────────────────────────────────────────
    private val _dialogState = MutableStateFlow<NextMatchDialogState>(NextMatchDialogState.Hidden)
    val dialogState: StateFlow<NextMatchDialogState> = _dialogState.asStateFlow()

    private var shiftJob: Job? = null
    private var pendingNavigate: ((matchId: Int, teamNumber: Int, scouterName: String) -> Unit)? = null
    // ─────────────────────────────────────────────────────────────────────────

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
     * Original function — kept intact.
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

    // ── NEW: dialog functions ─────────────────────────────────────────────────

    /**
     * Opens the confirmation dialog seeded with the lowest unscouted match.
     * [onNavigate] is the same lambda from NavGraph — called on confirm.
     */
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

    /**
     * Shift the pending match forward (+1) or backward (-1), skipping
     * already-scouted matches. Cancels any in-flight shift first.
     */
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
                onFailure = { NextMatchDialogState.Ready(currentInfo) } // stay at boundary
            )
        }
    }

    /** Confirm the displayed match and navigate. */
    fun confirmPendingMatch() {
        val info = (dialogState.value as? NextMatchDialogState.Ready)?.info ?: return
        _dialogState.value = NextMatchDialogState.Hidden
        pendingNavigate?.invoke(info.matchId, info.teamNumber, info.scouterName)
        pendingNavigate = null
    }

    /** Dismiss without navigating. */
    fun dismissScoutNextDialog() {
        shiftJob?.cancel()
        _dialogState.value = NextMatchDialogState.Hidden
        pendingNavigate = null
    }
}