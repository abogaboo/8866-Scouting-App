package com.example.scoutingapp.ui.data

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ----- Public data types -----

/** The six scouting positions. */
enum class TeamPosition { RED1, RED2, RED3, BLUE1, BLUE2, BLUE3 }

/** One team chip inside a match row (left pane) */
data class TeamChip(
    val matchId: Int,
    val teamNumber: Int,
    val position: TeamPosition,
    val scouted: Boolean
)

/** A group for one Quals match (left pane) */
data class MatchGroup(
    val matchId: Int,
    val red: List<TeamChip>,  // size=3
    val blue: List<TeamChip>  // size=3
)

/** Selecting one team chip to view their aggregate breakdown */
data class TeamSelection(
    val matchId: Int,       // used only to identify which chip is highlighted
    val teamNumber: Int,
    val position: TeamPosition
)

/**
 * Aggregate stats for a team across all their scouted matches.
 *
 * Percentage fields (0.0–100.0): preloadPct, onFieldPct, wonAutoPct, wonMatchPct
 * Majority-vote booleans:        bump, trench, groundIntake, station
 * Numeric averages:              avgIntake, avgShoot, avgDefend, avgFuelPercent,
 *                                avgDriverSkill, avgAclimb, avgEclimb, avgFuelPerMatch
 * List:                          notes (one entry per match, blank entries filtered out)
 * Count:                         matchesScoutedCount
 */
data class TeamAggregate(
    val teamNumber: Int,
    val matchesScoutedCount: Int,

    // Percentage booleans
    val preloadPct: Double,
    val onFieldPct: Double,
    val wonAutoPct: Double,
    val wonMatchPct: Double,

    // Majority-vote booleans
    val bump: Boolean,
    val trench: Boolean,
    val groundIntake: Boolean,
    val station: Boolean,

    // Numeric averages
    val avgIntake: Double,
    val avgShoot: Double,
    val avgDefend: Double,
    val avgFuelPercent: Double,
    val avgDriverSkill: Double,
    val avgAclimb: Double,
    val avgEclimb: Double,

    // Derived: estimated fuel scored per match
    // = (allianceFuelScore * fuelPercent / 100) averaged across matches
    val avgFuelPerMatch: Double,

    // Per-match notes (non-blank only)
    val notes: List<String>
)

//pit scouting
data class PitScoutEntry(
    val id: Int,
    val scouterName: String,
    val competition: String,
    val teamNumber: String,
    val driveTrain: String,
    val driveTrainOther: String,
    val shooter: String,
    val shooterOther: String,
    val camera: String,
    val hopperCapacity: Int,
    val indexer: String,
    val indexerOther: String,
    val notes: String
    )

// ----- Repository abstraction -----

interface IDataRepository {
    suspend fun fetchAllMatches(competition: String, query: String): List<MatchGroup>
    suspend fun fetchTeamAggregate(competition: String, teamNumber: Int): TeamAggregate?
    suspend fun fetchAllPitScoutEntries(competition: String, teamNumber: Int): List<PitScoutEntry>
}

// ----- ViewModel -----

class DataViewModel(
    private val repository: IDataRepository,
    private val competition: String
) : ViewModel() {

    data class Ui(
        val query: String = "",
        val loading: Boolean = false,
        val matches: List<MatchGroup> = emptyList(),
        val selection: TeamSelection? = null,
        val aggregateLoading: Boolean = false,
        val aggregate: TeamAggregate? = null,
        val pitEntries: List<PitScoutEntry> = emptyList(),
        val pitLoading: Boolean = false
    )

    private val _ui = MutableStateFlow(Ui())
    val ui = _ui.asStateFlow()

    fun onQueryChange(q: String) {
        _ui.value = _ui.value.copy(query = q)
        load()
    }

    fun onTeamSelected(sel: TeamSelection) {
        // Only reload if we're selecting a different team number
        val sameTeam = _ui.value.selection?.teamNumber == sel.teamNumber
        _ui.value = _ui.value.copy(
            selection = sel,
            aggregateLoading = !sameTeam,
            aggregate = if (sameTeam) _ui.value.aggregate else null
        )
        if (!sameTeam) reloadAggregate(sel.teamNumber)
        if (!sameTeam) reloadPit(sel.teamNumber)
    }

    fun load() {
        viewModelScope.launch {
            Log.d("DataViewModel", "load() called, competition=$competition")
            _ui.value = _ui.value.copy(loading = true)
            val data = repository.fetchAllMatches(competition, _ui.value.query)
            Log.d("DataViewModel", "load() got ${data.size} matches")
            _ui.value = _ui.value.copy(loading = false, matches = data)
        }
    }

    fun reloadAggregate(teamNumber: Int? = null) {
        val team = teamNumber ?: _ui.value.selection?.teamNumber ?: return
        viewModelScope.launch {
            _ui.value = _ui.value.copy(aggregateLoading = true)
            val agg = repository.fetchTeamAggregate(competition, team)
            _ui.value = _ui.value.copy(aggregateLoading = false, aggregate = agg)
        }
    }

    fun reloadPit(teamNumber: Int? = null) {
        val team = teamNumber ?: _ui.value.selection?.teamNumber ?: return
        viewModelScope.launch {
            _ui.value = _ui.value.copy(pitLoading = true)
            val entries = repository.fetchAllPitScoutEntries(competition, team)
            Log.d("DataViewModel","pit filter: competition=$competition, team_number = ${teamNumber.toString()}")
            _ui.value = _ui.value.copy(pitLoading = false, pitEntries = entries)
        }
    }

    companion object {
        fun factory(repo: IDataRepository, competition: String): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DataViewModel(repo, competition) as T
                }
            }
    }
}