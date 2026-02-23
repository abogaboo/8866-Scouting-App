package com.example.scoutingapp.data.repository

import android.util.Log
import com.example.scoutingapp.data.supabase.SupabaseClientProvider
import com.example.scoutingapp.ui.data.IDataRepository
import com.example.scoutingapp.ui.data.MatchGroup
import com.example.scoutingapp.ui.data.TeamChip
import com.example.scoutingapp.ui.data.TeamDetail
import com.example.scoutingapp.ui.data.TeamPosition
import com.example.scoutingapp.ui.data.TeamSelection
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull

@Serializable
private data class ScoutedId(val id: Int)

class DataRepository(
    private val competition: String,
    private val supabase: SupabaseClientProvider = SupabaseClientProvider
) : IDataRepository {

    private fun qualsTable() = "${competition}_quals"

    private fun dataTable(pos: TeamPosition) = when (pos) {
        TeamPosition.RED1  -> "${competition}_red1_data"
        TeamPosition.RED2  -> "${competition}_red2_data"
        TeamPosition.RED3  -> "${competition}_red3_data"
        TeamPosition.BLUE1 -> "${competition}_blue1_data"
        TeamPosition.BLUE2 -> "${competition}_blue2_data"
        TeamPosition.BLUE3 -> "${competition}_blue3_data"
    }

    override suspend fun fetchAllMatches(competition: String, query: String): List<MatchGroup> {
        return try {
            coroutineScope {
                // Fetch quals table
                val qualsDeferred = async {
                    supabase.supabase
                        .from(qualsTable())
                        .select()
                        .decodeList<QualMatch>()
                        .sortedBy { it.id }
                }

                // Fetch scouted match IDs for all 6 positions in parallel
                val scoutedDeferred = TeamPosition.values().associateWith { pos ->
                    async {
                        try {
                            val table = dataTable(pos)
                            val ids = supabase.supabase
                                .from(table)
                                .select(columns = Columns.list("id"))
                                .decodeList<ScoutedId>()
                                .map { it.id }
                                .toSet()
                            Log.d("DataRepository", "Table $table scouted IDs: $ids")
                            ids
                        } catch (e: Exception) {
                            Log.w("DataRepository", "Failed to fetch scouted IDs for $pos from ${dataTable(pos)}: ${e.message}")
                            emptySet<Int>()
                        }
                    }
                }

                val quals = qualsDeferred.await()
                val scoutedById = scoutedDeferred.mapValues { (_, d) -> d.await() }

                quals
                    .filter { m ->
                        if (query.isBlank()) true
                        else {
                            val q = query.lowercase()
                            m.id.toString().contains(q) ||
                                    listOf(m.red1_team, m.red2_team, m.red3_team,
                                        m.blue1_team, m.blue2_team, m.blue3_team)
                                        .any { it.toString().contains(q) }
                        }
                    }
                    .map { m ->
                        fun scouted(pos: TeamPosition) = m.id in (scoutedById[pos] ?: emptySet())
                        MatchGroup(
                            matchId = m.id,
                            red = listOf(
                                TeamChip(m.id, m.red1_team,  TeamPosition.RED1,  scouted(TeamPosition.RED1)),
                                TeamChip(m.id, m.red2_team,  TeamPosition.RED2,  scouted(TeamPosition.RED2)),
                                TeamChip(m.id, m.red3_team,  TeamPosition.RED3,  scouted(TeamPosition.RED3)),
                            ),
                            blue = listOf(
                                TeamChip(m.id, m.blue1_team, TeamPosition.BLUE1, scouted(TeamPosition.BLUE1)),
                                TeamChip(m.id, m.blue2_team, TeamPosition.BLUE2, scouted(TeamPosition.BLUE2)),
                                TeamChip(m.id, m.blue3_team, TeamPosition.BLUE3, scouted(TeamPosition.BLUE3)),
                            )
                        )
                    }
            }
        } catch (e: Exception) {
            Log.e("SupabaseDataRepo", "fetchAllMatches failed: ${e.message}", e)
            emptyList()
        }
    }

    override suspend fun fetchDetail(competition: String, sel: TeamSelection): TeamDetail {
        return try {
            val raw: List<JsonObject> = supabase.supabase
                .from(dataTable(sel.position))
                .select {
                    filter { eq("id", sel.matchId) }
                }
                .decodeList()

            val obj = raw.firstOrNull() ?: return TeamDetail(emptyMap())

            val fields: Map<String, Any?> = obj.entries.associate { (k, v) ->
                k to when (v) {
                    is JsonNull      -> null
                    is JsonPrimitive -> v.booleanOrNull ?: v.intOrNull ?: v.doubleOrNull ?: v.content
                    else             -> v.toString()
                }
            }
            TeamDetail(fields)
        } catch (e: Exception) {
            Log.e("SupabaseDataRepo", "fetchDetail failed: ${e.message}", e)
            TeamDetail(emptyMap())
        }
    }
}