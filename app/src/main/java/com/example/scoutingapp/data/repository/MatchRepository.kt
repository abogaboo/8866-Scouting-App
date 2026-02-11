package com.example.scoutingapp.data.repository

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
     * Find the next unscouted match for the given position
     */
    suspend fun findNextMatch(
        competition: Competition,
        position: ScoutPosition
    ): Result<NextMatchInfo> {
        return try {
            val qualsTable = tables.quals(competition)
            val dataTable = tables.data(competition, position)

            // Get all matches sorted by ID
            val allMatches = supabase.supabase
                .from(qualsTable)
                .select()
                .decodeList<QualMatch>()
                .sortedBy { it.id }

            // Check each match to see if it's been scouted
            for (match in allMatches) {
                val isScounted = isMatchScouted(dataTable, match.id)

                if (!isScounted) {
                    val teamNumber = getTeamNumber(match, position)
                    val scouterName = getScouterName(match, position)

                    return Result.success(
                        NextMatchInfo(
                            matchId = match.id,
                            teamNumber = teamNumber,
                            scouterName = scouterName
                        )
                    )
                }
            }

            Result.failure(Exception("All matches have been scouted for this position"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Check if a specific match has been scouted for a position
     */
    suspend fun isMatchScouted(
        competition: Competition,
        position: ScoutPosition,
        matchId: Int
    ): Boolean = try {
        val dataTable = tables.data(competition, position)
        isMatchScouted(dataTable, matchId)
    } catch (e: Exception) {
        false
    }

    private suspend fun isMatchScouted(dataTable: String, matchId: Int): Boolean {
        val result = supabase.supabase
            .from(dataTable)
            .select(columns = Columns.list("id")) {
                filter {
                    eq("id", matchId)
                }
            }
            .decodeList<ScoutedCheck>()

        return result.isNotEmpty()
    }

    /**
     * Get match details for manual scouting
     */
    suspend fun getMatchDetails(
        competition: Competition,
        matchId: Int
    ): Result<QualMatch> = try {
        val qualsTable = tables.quals(competition)

        val match = supabase.supabase
            .from(qualsTable)
            .select {
                filter {
                    eq("id", matchId)
                }
            }
            .decodeSingleOrNull<QualMatch>()

        if (match != null) {
            Result.success(match)
        } else {
            Result.failure(Exception("Match $matchId not found"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    private fun getTeamNumber(match: QualMatch, position: ScoutPosition): Int =
        when (position) {
            ScoutPosition.RED_1 -> match.red1_team
            ScoutPosition.RED_2 -> match.red2_team
            ScoutPosition.RED_3 -> match.red3_team
            ScoutPosition.BLUE_1 -> match.blue1_team
            ScoutPosition.BLUE_2 -> match.blue2_team
            ScoutPosition.BLUE_3 -> match.blue3_team
        }

    private fun getScouterName(match: QualMatch, position: ScoutPosition): String =
        when (position) {
            ScoutPosition.RED_1 -> match.red1_scouter ?: ""
            ScoutPosition.RED_2 -> match.red2_scouter ?: ""
            ScoutPosition.RED_3 -> match.red3_scouter ?: ""
            ScoutPosition.BLUE_1 -> match.blue1_scouter ?: ""
            ScoutPosition.BLUE_2 -> match.blue2_scouter ?: ""
            ScoutPosition.BLUE_3 -> match.blue3_scouter ?: ""
        }
}