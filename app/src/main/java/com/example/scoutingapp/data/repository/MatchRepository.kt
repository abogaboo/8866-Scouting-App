package com.example.scoutingapp.data.repository

import android.util.Log
import com.example.scoutingapp.data.config.Competition
import com.example.scoutingapp.data.config.ScoutPosition
import com.example.scoutingapp.data.supabase.SupabaseClientProvider
import com.example.scoutingapp.domain.TableResolver
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.Serializable

@Serializable
data class QualMatch(
    val id: Int,
    val red1_team: Int,
    val red2_team: Int,
    val red3_team: Int,
    val blue1_team: Int,
    val blue2_team: Int,
    val blue3_team: Int,
    val red1_scouter: String? = null,
    val red2_scouter: String? = null,
    val red3_scouter: String? = null,
    val blue1_scouter: String? = null,
    val blue2_scouter: String? = null,
    val blue3_scouter: String? = null
)

@Serializable
data class ScoutedCheck(
    val id: Int
)

data class NextMatchInfo(
    val matchId: Int,
    val teamNumber: Int,
    val scouterName: String
)

class MatchRepository(
    private val supabase: SupabaseClientProvider = SupabaseClientProvider,
    private val tables: TableResolver = TableResolver
) {
    /**
     * Find the next unscouted match for the given position.
     * Fetches all scouted IDs in a single query, then filters in-memory.
     */
    suspend fun findNextMatch(
        competition: Competition,
        position: ScoutPosition
    ): Result<NextMatchInfo> {
        return try {
            val qualsTable = tables.quals(competition)
            val dataTable  = tables.data(competition, position)

            val allMatches = supabase.supabase
                .from(qualsTable)
                .select()
                .decodeList<QualMatch>()
                .sortedBy { it.id }

            val scoutedIds = fetchScoutedIds(dataTable)

            val next = allMatches.firstOrNull { it.id !in scoutedIds }
                ?: return Result.failure(Exception("All matches have been scouted for this position"))

            Result.success(
                NextMatchInfo(
                    matchId     = next.id,
                    teamNumber  = getTeamNumber(next, position),
                    scouterName = getScouterName(next, position)
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * NEW: Starting from [currentMatchId], find the next unscouted match in
     * [direction] (+1 forward, -1 backward), skipping already-scouted matches.
     */
    suspend fun findNextUnscoutedFrom(
        competition: Competition,
        position: ScoutPosition,
        currentMatchId: Int,
        direction: Int
    ): Result<NextMatchInfo> {
        require(direction == 1 || direction == -1) { "direction must be +1 or -1" }

        return try {
            val qualsTable = tables.quals(competition)
            val dataTable  = tables.data(competition, position)

            val allMatches = supabase.supabase
                .from(qualsTable)
                .select()
                .decodeList<QualMatch>()
                .sortedBy { it.id }

            val scoutedIds = fetchScoutedIds(dataTable)

            val candidates = if (direction > 0) {
                allMatches.filter { it.id > currentMatchId && it.id !in scoutedIds }
            } else {
                allMatches.filter { it.id < currentMatchId && it.id !in scoutedIds }.reversed()
            }

            val next = candidates.firstOrNull()
                ?: return Result.failure(
                    Exception(
                        if (direction > 0) "No more unscouted matches after Qual $currentMatchId"
                        else               "No unscouted matches before Qual $currentMatchId"
                    )
                )

            Result.success(
                NextMatchInfo(
                    matchId     = next.id,
                    teamNumber  = getTeamNumber(next, position),
                    scouterName = getScouterName(next, position)
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Fetch all match IDs that have been scouted in a given data table.
     * Returns an empty set if the table is empty or an error occurs.
     */
    private suspend fun fetchScoutedIds(dataTable: String): Set<Int> {
        return try {
            val result = supabase.supabase
                .from(dataTable)
                .select(columns = Columns.list("id"))
                .decodeList<ScoutedCheck>()
                .map { it.id }
                .toSet()
            Log.d("MatchRepository", "fetchScoutedIds($dataTable) = $result")
            result
        } catch (e: Exception) {
            Log.e("MatchRepository", "fetchScoutedIds($dataTable) failed: ${e.message}")
            emptySet()
        }
    }

    /**
     * Check if a specific match has been scouted for a position.
     */
    suspend fun isMatchScouted(
        competition: Competition,
        position: ScoutPosition,
        matchId: Int
    ): Boolean = try {
        val dataTable = tables.data(competition, position)
        fetchScoutedIds(dataTable).contains(matchId)
    } catch (e: Exception) {
        false
    }

    /**
     * Get match details for manual scouting.
     */
    suspend fun getMatchDetails(
        competition: Competition,
        matchId: Int
    ): Result<QualMatch> = try {
        val qualsTable = tables.quals(competition)

        val match = supabase.supabase
            .from(qualsTable)
            .select {
                filter { eq("id", matchId) }
            }
            .decodeSingleOrNull<QualMatch>()

        if (match != null) Result.success(match)
        else Result.failure(Exception("Match $matchId not found"))
    } catch (e: Exception) {
        Result.failure(e)
    }

    private fun getTeamNumber(match: QualMatch, position: ScoutPosition): Int =
        when (position) {
            ScoutPosition.RED_1  -> match.red1_team
            ScoutPosition.RED_2  -> match.red2_team
            ScoutPosition.RED_3  -> match.red3_team
            ScoutPosition.BLUE_1 -> match.blue1_team
            ScoutPosition.BLUE_2 -> match.blue2_team
            ScoutPosition.BLUE_3 -> match.blue3_team
        }

    private fun getScouterName(match: QualMatch, position: ScoutPosition): String =
        when (position) {
            ScoutPosition.RED_1  -> match.red1_scouter ?: ""
            ScoutPosition.RED_2  -> match.red2_scouter ?: ""
            ScoutPosition.RED_3  -> match.red3_scouter ?: ""
            ScoutPosition.BLUE_1 -> match.blue1_scouter ?: ""
            ScoutPosition.BLUE_2 -> match.blue2_scouter ?: ""
            ScoutPosition.BLUE_3 -> match.blue3_scouter ?: ""
        }
}