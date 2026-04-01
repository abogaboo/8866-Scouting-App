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

data class NextMatchInfo(
    val matchId: Int,
    val teamNumber: Int,
    val scouterName: String
)

@Serializable
data class ScoutedCheck(
    val match_number: Int
)

class MatchRepository(
    private val supabase: SupabaseClientProvider = SupabaseClientProvider,
    private val tables: TableResolver = TableResolver
) {

    // ── Schedule fetch (cached) ───────────────────────────────────────────────

    private suspend fun getSchedule(competition: Competition): List<QualMatch> {
        ScheduleCache.getSchedule(competition.key)?.let { return it }

        val fetched = supabase.supabase
            .from(tables.quals(competition))
            .select()
            .decodeList<QualMatch>()
            .sortedBy { it.id }

        ScheduleCache.putSchedule(competition.key, fetched)
        return fetched
    }

    // ── Scouted IDs fetch (cached) ────────────────────────────────────────────

    private suspend fun getScoutedIds(
        competition: Competition,
        position: ScoutPosition
    ): Set<Int> {
        ScheduleCache.getScoutedIds(competition.key, position)?.let { return it }

        val fetched = fetchScoutedIdsFromNetwork(competition, position)
        ScheduleCache.putScoutedIds(competition.key, position, fetched)
        return fetched
    }

    private suspend fun fetchScoutedIdsFromNetwork(
        competition: Competition,
        position: ScoutPosition
    ): Set<Int> = try {
        val posStr = TableResolver.positionString(position)
        supabase.supabase
            .from(tables.data(competition))
            .select(columns = Columns.list("match_number")) {
                filter { eq("scouting_position", posStr) }
            }
            .decodeList<ScoutedCheck>()
            .map { it.match_number }
            .toSet()
    } catch (e: Exception) {
        Log.e("MatchRepository", "fetchScoutedIds failed: ${e.message}")
        emptySet()
    }

    // ── Public API ────────────────────────────────────────────────────────────

    suspend fun findNextMatch(
        competition: Competition,
        position: ScoutPosition
    ): Result<NextMatchInfo> = try {
        val allMatches = getSchedule(competition)
        val scoutedIds = getScoutedIds(competition, position)

        val next = allMatches.firstOrNull { it.id !in scoutedIds }
            ?: return Result.failure(Exception("All matches have been scouted for this position"))

        Result.success(NextMatchInfo(
            matchId     = next.id,
            teamNumber  = getTeamNumber(next, position),
            scouterName = getScouterName(next, position)
        ))
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun findNextUnscoutedFrom(
        competition: Competition,
        position: ScoutPosition,
        currentMatchId: Int,
        direction: Int
    ): Result<NextMatchInfo> {
        require(direction == 1 || direction == -1)
        return try {
            val allMatches = getSchedule(competition)
            val scoutedIds = getScoutedIds(competition, position)

            val candidates = if (direction > 0)
                allMatches.filter { it.id > currentMatchId && it.id !in scoutedIds }
            else
                allMatches.filter { it.id < currentMatchId && it.id !in scoutedIds }.reversed()

            val next = candidates.firstOrNull()
                ?: return Result.failure(Exception(
                    if (direction > 0) "No more unscouted matches after Qual $currentMatchId"
                    else "No unscouted matches before Qual $currentMatchId"
                ))

            Result.success(NextMatchInfo(
                matchId     = next.id,
                teamNumber  = getTeamNumber(next, position),
                scouterName = getScouterName(next, position)
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun isMatchScouted(
        competition: Competition,
        position: ScoutPosition,
        matchId: Int
    ): Boolean = try {
        getScoutedIds(competition, position).contains(matchId)
    } catch (e: Exception) {
        false
    }

    suspend fun getMatchDetails(
        competition: Competition,
        matchId: Int
    ): Result<QualMatch> = try {
        // Try cache first
        val cached = ScheduleCache.getSchedule(competition.key)?.firstOrNull { it.id == matchId }
        if (cached != null) {
            Result.success(cached)
        } else {
            val match = supabase.supabase
                .from(tables.quals(competition))
                .select { filter { eq("id", matchId) } }
                .decodeSingleOrNull<QualMatch>()
            if (match != null) Result.success(match)
            else Result.failure(Exception("Match $matchId not found"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * after successful submit, next [findNextMatch] re-fetches
     * scouted IDs from the network for this position.
     */
    fun invalidateScoutedIds(competition: Competition, position: ScoutPosition) {
        ScheduleCache.invalidateScoutedIds(competition.key, position)
    }

    /**
     * when competition changes, schedule is re-fetched from network.
     */
    fun invalidateSchedule(competition: Competition) {
        ScheduleCache.invalidateSchedule(competition.key)
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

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