package com.example.scoutingapp.data.repository

import android.util.Log
import com.example.scoutingapp.data.supabase.SupabaseClientProvider
import com.example.scoutingapp.ui.data.IDataRepository
import com.example.scoutingapp.ui.data.MatchGroup
import com.example.scoutingapp.ui.data.PitScoutEntry
import com.example.scoutingapp.ui.data.TeamAggregate
import com.example.scoutingapp.ui.data.TeamChip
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
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull

// ── Serializable helpers ──────────────────────────────────────────────────────

@Serializable
private data class ScoutedId(val id: Int)

// ── Repository ────────────────────────────────────────────────────────────────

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

    // ── fetchAllMatches ───────────────────────────────────────────────────────

    override suspend fun fetchAllMatches(competition: String, query: String): List<MatchGroup> {
        return try {
            coroutineScope {
                val qualsDeferred = async {
                    supabase.supabase
                        .from(qualsTable())
                        .select()
                        .decodeList<QualMatch>()
                        .sortedBy { it.id }
                }

                val scoutedDeferred = TeamPosition.values().associateWith { pos ->
                    async {
                        try {
                            supabase.supabase
                                .from(dataTable(pos))
                                .select(columns = Columns.list("id"))
                                .decodeList<ScoutedId>()
                                .map { it.id }
                                .toSet()
                        } catch (e: Exception) {
                            Log.w("DataRepository", "Failed scouted IDs for $pos: ${e.message}")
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
            Log.e("DataRepository", "fetchAllMatches failed: ${e.message}", e)
            emptyList()
        }
    }

    // ── fetchTeamAggregate ────────────────────────────────────────────────────

    /**
     * Aggregates all scouted data rows for [teamNumber] in this competition.
     *
     * Strategy:
     * 1. Fetch the full quals schedule (already needed by fetchAllMatches so likely cached by Supabase).
     * 2. For each of the 6 position columns, collect every matchId where that team appears.
     * 3. For each (matchId, position) pair, fetch the scouted row from the data table if it exists.
     * 4. Aggregate all rows into TeamAggregate.
     *
     * All 6 position lookups are fired in parallel.
     */
    override suspend fun fetchTeamAggregate(competition: String, teamNumber: Int): TeamAggregate? {
        return try {
            coroutineScope {
                // Step 1: fetch quals to find which matches this team played and in which position
                val quals = supabase.supabase
                    .from(qualsTable())
                    .select()
                    .decodeList<QualMatch>()

                // Step 2: collect (matchId -> TeamPosition) for this team
                val matchPositionPairs = mutableListOf<Pair<Int, TeamPosition>>()
                for (m in quals) {
                    if (m.red1_team  == teamNumber) matchPositionPairs += m.id to TeamPosition.RED1
                    if (m.red2_team  == teamNumber) matchPositionPairs += m.id to TeamPosition.RED2
                    if (m.red3_team  == teamNumber) matchPositionPairs += m.id to TeamPosition.RED3
                    if (m.blue1_team == teamNumber) matchPositionPairs += m.id to TeamPosition.BLUE1
                    if (m.blue2_team == teamNumber) matchPositionPairs += m.id to TeamPosition.BLUE2
                    if (m.blue3_team == teamNumber) matchPositionPairs += m.id to TeamPosition.BLUE3
                }

                if (matchPositionPairs.isEmpty()) {
                    Log.w("DataRepository", "Team $teamNumber not found in quals schedule")
                    return@coroutineScope null
                }

                // Step 3: fetch each scouted row in parallel, grouped by position table
                // Group by position to minimise the number of round-trips
                val grouped = matchPositionPairs.groupBy { it.second }
                val rowDeferreds = grouped.map { (pos, pairs) ->
                    async {
                        val ids = pairs.map { it.first }
                        try {
                            supabase.supabase
                                .from(dataTable(pos))
                                .select {
                                    filter { isIn("id", ids) }
                                }
                                .decodeList<JsonObject>()
                        } catch (e: Exception) {
                            Log.w("DataRepository", "Failed fetching rows for $pos: ${e.message}")
                            emptyList()
                        }
                    }
                }

                val allRows: List<JsonObject> = rowDeferreds.flatMap { it.await() }

                if (allRows.isEmpty()) {
                    // Team is in the schedule but nothing scouted yet
                    return@coroutineScope TeamAggregate(
                        teamNumber          = teamNumber,
                        matchesScoutedCount = 0,
                        preloadPct          = 0.0,
                        onFieldPct          = 0.0,
                        wonAutoPct          = 0.0,
                        wonMatchPct         = 0.0,
                        bump                = false,
                        trench              = false,
                        groundIntake        = false,
                        station             = false,
                        avgIntake           = 0.0,
                        avgShoot            = 0.0,
                        avgDefend           = 0.0,
                        avgFuelPercent      = 0.0,
                        avgDriverSkill      = 0.0,
                        avgAclimb           = 0.0,
                        avgEclimb           = 0.0,
                        avgFuelPerMatch     = 0.0,
                        notes               = emptyList()
                    )
                }

                // Step 4: aggregate
                aggregate(teamNumber, allRows)
            }
        } catch (e: Exception) {
            Log.e("DataRepository", "fetchTeamAggregate failed: ${e.message}", e)
            null
        }
    }

    override suspend fun fetchAllPitScoutEntries(competition: String, teamNumber: Int): List<PitScoutEntry> {
        Log.d("DataRepository", "fetchPitScoutEntries: competition=$competition, teamNumber=$teamNumber")
        return try {
            supabase.supabase
                .from("pit_scouting_data")
                .select {
                    filter {
                        eq("competition", competition)
                        eq("team_number", teamNumber.toString())
                    }
                }
                .decodeList<JsonObject>()
                .map { row ->
                    fun JsonObject.str(key: String) =
                        (this[key] as? JsonPrimitive)?.contentOrNull.orEmpty()
                    PitScoutEntry(
                        id = (row["id"] as? JsonPrimitive)?.intOrNull ?: 0,
                        scouterName = row.str("scouter_name"),
                        competition = row.str("competition"),
                        teamNumber = (row["team_number"] as? JsonPrimitive)?.intOrNull ?: 0,
                        driveTrain = row.str("drive_train"),
                        driveTrainOther = row.str("drive_train_other"),
                        shooter = row.str("shooter"),
                        shooterOther = row.str("shooter_other"),
                        camera = row.str("camera"),
                        hopperCapacity = (row["hopper_capacity"] as? JsonPrimitive)?.intOrNull ?: 0,
                        indexer = row.str("indexer"),
                        indexerOther = row.str("indexer_other"),
                        notes = row.str("notes")
                    )
                }
        } catch (e: Exception) {
            Log.e("DataRepository", "fetchAllPitScoutEntries failed: ${e.message}", e)
            emptyList()
        }
    }


    // ── Aggregation logic ─────────────────────────────────────────────────────

    private fun aggregate(teamNumber: Int, rows: List<JsonObject>): TeamAggregate {
        val n = rows.size

        // Helpers to extract typed values from JsonObject
        fun JsonObject.bool(key: String): Boolean? =
            (this[key] as? JsonPrimitive)?.booleanOrNull

        fun JsonObject.int(key: String): Int? =
            (this[key] as? JsonPrimitive)?.intOrNull

        fun JsonObject.double(key: String): Double? =
            (this[key] as? JsonPrimitive)?.doubleOrNull
                ?: (this[key] as? JsonPrimitive)?.intOrNull?.toDouble()

        fun JsonObject.str(key: String): String? =
            (this[key] as? JsonPrimitive)?.takeIf { it !is JsonNull }?.content

        // Percentage booleans: count trues / n * 100
        fun pct(key: String) = rows.count { it.bool(key) == true }.toDouble() / n * 100.0

        // Majority vote: true if trueCount >= falseCount (ties go to true)
        fun majority(key: String): Boolean {
            val trues = rows.count { it.bool(key) == true }
            return trues >= (n - trues)
        }

        // Numeric average (skip nulls)
        fun avg(key: String, extractor: (JsonObject) -> Double?): Double {
            val vals = rows.mapNotNull { extractor(it) }
            return if (vals.isEmpty()) 0.0 else vals.average()
        }

        // Numeric average that excludes zero values (for action times that weren't recorded)
        fun avgNonZero(key: String, extractor: (JsonObject) -> Double?): Double {
            val vals = rows.mapNotNull { extractor(it) }.filter { it > 0.0 }
            return if (vals.isEmpty()) 0.0 else vals.average()
        }

        fun round1(d: Double) = (d * 10).toLong() / 10.0

        // Fuel per match: for each row, estimate = allianceFuelScore * fuelPercent / 100
        val fuelPerMatchVals = rows.mapNotNull { row ->
            val autoF = row.int("alliance_auto_fuel_score")?.toDouble() ?: row.double("alliance_auto_fuel_score") ?: 0.0
            val teleopF = row.int("alliance_teleop_fuel_score")?.toDouble() ?: row.double("alliance_teleop_fuel_score") ?: 0.0
            val score: Double? = if (autoF == 0.0 && teleopF == 0.0 && row.int("alliance_auto_fuel_score") == null) null
            else autoF + teleopF
            val pctVal = row.int("fuel_percent")?.toDouble()
                ?: row.double("fuel_percent")
            if (score != null && pctVal != null) score * pctVal / 100.0
            else null
        }
        val avgFuelPerMatch = if (fuelPerMatchVals.isEmpty()) 0.0
        else fuelPerMatchVals.average()

        val notes = rows.mapNotNull { row ->
            row.str("notes")?.takeIf { it.isNotBlank() }
        }

        return TeamAggregate(
            teamNumber          = teamNumber,
            matchesScoutedCount = n,
            preloadPct          = run { val r = rows.filter { it.bool("on_field") == true }; if (r.isEmpty()) 0.0 else round1(r.count { it.bool("preload") == true }.toDouble() / r.size * 100.0) },
            onFieldPct          = round1(pct("on_field")),
            wonAutoPct          = round1(pct("won_auto")),
            wonMatchPct         = round1(pct("won_match")),
            bump                = majority("bump"),
            trench              = majority("trench"),
            groundIntake        = majority("ground_intake"),
            station             = majority("station"),
            avgIntake           = round1(avgNonZero("avg_intake") { it.double("avg_intake") }),
            avgShoot            = round1(avgNonZero("avg_shoot")  { it.double("avg_shoot") }),
            avgDefend           = round1(avgNonZero("avg_defend") { it.double("avg_defend") }),
            avgFuelPercent      = round1(avg("fuel_percent")  { it.double("fuel_percent") }),
            avgDriverSkill      = round1(avg("driver_skill")  { it.double("driver_skill") }),
            avgAclimb           = round1(avg("aclimb_level")  { it.double("aclimb_level") }),
            avgEclimb           = round1(avg("eclimb_level")  { it.double("eclimb_level") }),
            avgFuelPerMatch     = round1(avgFuelPerMatch),
            notes               = notes
        )
    }
}