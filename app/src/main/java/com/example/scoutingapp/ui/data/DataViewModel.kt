package com.example.scoutingapp.ui.data

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ----- Public data types -----

/** The six scouting positions. Keep strings to avoid coupling to your enum names. */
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

/** Selecting one chip to view detail */
data class TeamSelection(
    val matchId: Int,
    val teamNumber: Int,
    val position: TeamPosition
)

/** Raw detail map for the right pane */
data class TeamDetail(
    val fields: Map<String, Any?> = emptyMap()
)

// ----- Repository abstraction (plug your Supabase here) -----

interface IDataRepository {
    suspend fun fetchAllMatches(competition: String, query: String): List<MatchGroup>
    suspend fun fetchDetail(competition: String, sel: TeamSelection): TeamDetail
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
        val detailLoading: Boolean = false,
        val detail: TeamDetail? = null
    )

    private val _ui = MutableStateFlow(Ui())
    val ui = _ui.asStateFlow()

    fun onQueryChange(q: String) {
        _ui.value = _ui.value.copy(query = q)
        load() // simple live filtering; for large data add debounce
    }

    fun onTeamSelected(sel: TeamSelection) {
        _ui.value = _ui.value.copy(selection = sel, detailLoading = true, detail = null)
        reloadDetail()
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

    fun reloadDetail() {
        val sel = _ui.value.selection ?: return
        viewModelScope.launch {
            _ui.value = _ui.value.copy(detailLoading = true)
            val detail = repository.fetchDetail(competition, sel)
            _ui.value = _ui.value.copy(detailLoading = false, detail = detail)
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
