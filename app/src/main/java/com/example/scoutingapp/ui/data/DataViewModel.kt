package com.example.scoutingapp.ui.data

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

/**
 * TEMP: Fake in-memory data so the screen renders immediately.
 * Replace with SupabaseRepository (see bottom of this file).
 */
class FakeRepository : IDataRepository {
    override suspend fun fetchAllMatches(competition: String, query: String): List<MatchGroup> {
        val list = (1..10).map { match ->
            val redTeams = listOf(1111, 2222, 3333)
            val blueTeams = listOf(4444, 5555, 6666)
            MatchGroup(
                matchId = match,
                red = redTeams.mapIndexed { idx, t ->
                    TeamChip(match, t, TeamPosition.values()[idx], scouted = (match + idx) % 2 == 0)
                },
                blue = blueTeams.mapIndexed { idx, t ->
                    TeamChip(match, t, TeamPosition.values()[3 + idx], scouted = (match + idx) % 3 != 0)
                }
            )
        }
        return if (query.isBlank()) list else list.filter {
            it.red.any { c -> c.teamNumber.toString().contains(query) } ||
                    it.blue.any { c -> c.teamNumber.toString().contains(query) } ||
                    it.matchId.toString().contains(query)
        }
    }

    override suspend fun fetchDetail(competition: String, sel: TeamSelection): TeamDetail {
        // Demo values that mirror your example columns
        return TeamDetail(
            mapOf(
                "team_number" to sel.teamNumber,
                "match_id" to sel.matchId,
                "position" to sel.position.name,
                "won_auto" to (sel.matchId % 2 == 0),
                "fuel_percent" to 42,
                "avg_intake" to 11,
                "avg_shoot" to 31,
                "driver_ability" to 3,
                "on_field" to true,
                "preload" to false,
                "match_final_fuel" to 10,
                "aclimb_level" to 1,
                "eclimb_level" to 2,
                "climb_side" to "R1",
                "won_match" to (sel.matchId % 3 == 0)
            )
        )
    }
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
            _ui.value = _ui.value.copy(loading = true)
            val data = repository.fetchAllMatches(competition, _ui.value.query)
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

/* -------------------- SupabaseRepository (WIRE THIS WHEN READY) --------------------

import com.example.scoutingapp.supabase.SupabaseClientProvider
import com.example.scoutingapp.domain.TableResolver
import com.example.scoutingapp.config.ScoutPosition

class SupabaseRepository(
    private val supabase: SupabaseClientProvider,
    private val tables: TableResolver
) : IDataRepository {

    override suspend fun fetchAllMatches(competition: String, query: String): List<MatchGroup> {
        // 1) Get matches from your "qualification match" table.
        val scheduleTable = tables.scheduleTable(competition) // <- implement in your TableResolver
        val rows = supabase.client.from(scheduleTable)
            .select() // narrow columns for performance
            .execute()
            .decodeList<YourMatchRow>() // your data class

        // 2) For each row, probe whether a row exists in each position's data table for id = matchId.
        //    Use "select(count=exact)" or "maybeSingle()" for efficiency.
        // 3) Build MatchGroup (red 1..3, blue 1..3) with scouted=true if row exists.

        // 4) Apply "query" filtering here if needed.
        // return groups
        TODO()
    }

    override suspend fun fetchDetail(competition: String, sel: TeamSelection): TeamDetail {
        val table = tables.dataTable(competition, sel.position.toScoutPosition())
        val row = supabase.client.from(table)
            .select()
            .eq("id", sel.matchId)
            .maybeSingle()
            .execute()
            .decodeOrNull<Map<String, Any?>>() ?: emptyMap()
        return TeamDetail(row)
    }

    private fun TeamPosition.toScoutPosition(): ScoutPosition = when (this) {
        TeamPosition.RED1 -> ScoutPosition.Red1
        TeamPosition.RED2 -> ScoutPosition.Red2
        TeamPosition.RED3 -> ScoutPosition.Red3
        TeamPosition.BLUE1 -> ScoutPosition.Blue1
        TeamPosition.BLUE2 -> ScoutPosition.Blue2
        TeamPosition.BLUE3 -> ScoutPosition.Blue3
    }
}
------------------------------------------------------------------------------------- */