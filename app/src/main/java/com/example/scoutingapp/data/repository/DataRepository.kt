package com.example.scoutingapp.data.repository

import android.util.Log
import com.example.scoutingapp.data.supabase.SupabaseClientProvider
import com.example.scoutingapp.domain.TableResolver
import com.example.scoutingapp.ui.data.IDataRepository
import com.example.scoutingapp.ui.data.MatchGroup
import com.example.scoutingapp.ui.data.PitScoutEntry
import com.example.scoutingapp.ui.data.TeamAggregate
import com.example.scoutingapp.ui.data.TeamChip
import com.example.scoutingapp.ui.data.TeamPosition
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
private data class ScoutedMatchNumber(val match_number: Int)

// ── Repository ────────────────────────────────────────────────────────────────

class DataRepository(
    private val competition: String,
    private val supabase: SupabaseClientProvider = SupabaseClientProvider
) : IDataRepository {

    private fun qualsTable() = "${competition}_quals"
    private fun dataTable() = "${competition}_data"

    private fun positionString(pos: TeamPosition) = when (pos) {
        TeamPosition.RED1  -> "red1"
        TeamPosition.RED2  -> "red2"
        TeamPosition.RED3  -> "red3"
        TeamPosition.BLUE1 -> "blue1"
        TeamPosition.BLUE2 -> "blue2"
        TeamPosition.BLUE3 -> "blue3"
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

                val scoutedDeferred = TeamPosition.entries.associateWith { pos ->
                    async {
                        try {
                            supabase.supabase
                                .from(dataTable())
                                .select(columns = Columns.list("match_number")) {
                                    filter { eq("scouting_position", positionString(pos)) }
                                }
                                .decodeList<ScoutedMatchNumber>()
                                .map { it.match_number }
                                .toSet()
                        } catch (e: Exception) {
                            Log.w("DataRepository", "Failed scouted IDs for $pos: ${e.message}")
                            emptySet()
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

    override suspend fun fetchTeamAggregate(competition: String, teamNumber: Int): TeamAggregate? {
        return try {
            coroutineScope {
                // Step 1: check team is in the schedule
                val quals = supabase.supabase
                    .from(qualsTable())
                    .select()
                    .decodeList<QualMatch>()

                val appearsInSchedule = quals.any { m ->
                    m.red1_team == teamNumber || m.red2_team == teamNumber ||
                            m.red3_team == teamNumber || m.blue1_team == teamNumber ||
                            m.blue2_team == teamNumber || m.blue3_team == teamNumber
                }

                if (!appearsInSchedule) {
                    Log.w("DataRepository", "Team $teamNumber not found in quals schedule")
                    return@coroutineScope null
                }

                // Step 2: fetch all scouted rows for this team in one query
                val allRows: List<JsonObject> = try {
                    supabase.supabase
                        .from(dataTable())
                        .select {
                            filter { eq("team_number", teamNumber) }
                        }
                        .decodeList<JsonObject>()
                } catch (e: Exception) {
                    Log.w("DataRepository", "Failed fetching rows for team $teamNumber: ${e.message}")
                    emptyList()
                }

                if (allRows.isEmpty()) {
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

                aggregate(teamNumber, allRows)
            }
        } catch (e: Exception) {
            Log.e("DataRepository", "fetchTeamAggregate failed: ${e.message}", e)
            null
        }
    }

    // ── fetchAllPitScoutEntries ───────────────────────────────────────────────

    override suspend fun fetchAllPitScoutEntries(competition: String, teamNumber: Int): List<PitScoutEntry> {
        Log.d("DataRepository", "fetchPitScoutEntries: competition=$competition, teamNumber=$teamNumber")
        return try {
            supabase.supabase
                .from("pit_scouting_data")
                .select {
                    filter {
                        eq("competition", competition)
                        eq("team_number", teamNumber).toString()
                    }
                }
                .decodeList<JsonObject>()
                .also { Log.d("DataRepository", "pit rows returned: ${it.size}") }
                .map { row ->
                    fun JsonObject.str(key: String) =
                        (this[key] as? JsonPrimitive)?.contentOrNull.orEmpty()
                    PitScoutEntry(
                        id              = (row["id"] as? JsonPrimitive)?.intOrNull ?: 0,
                        scouterName     = row.str("scouter_name"),
                        competition     = row.str("competition"),
                        teamNumber      = row.str("team_number"),
                        driveTrain      = row.str("drive_train"),
                        driveTrainOther = row.str("drive_train_other"),
                        shooter         = row.str("shooter"),
                        shooterOther    = row.str("shooter_other"),
                        camera          = row.str("camera"),
                        hopperCapacity  = (row["hopper_capacity"] as? JsonPrimitive)?.intOrNull ?: 0,
                        indexer         = row.str("indexer"),
                        indexerOther    = row.str("indexer_other"),
                        notes           = row.str("notes")
                    )
                }
        } catch (e: Exception) {
            Log.e("DataRepository", "fetchAllPitScoutEntries failed: ${e.message}", e)
            emptyList()
        }
    }

    // ── Aggregation logic ─────────────────────────────────────────────────────

    private fun aggregate(teamNumber: Int, rows: List<JsonObject>): TeamAggregate {
        val n = rows.size // includes off-field entries for matchesScoutedCount

        fun JsonObject.bool(key: String): Boolean? =
            (this[key] as? JsonPrimitive)?.booleanOrNull
        fun JsonObject.int(key: String): Int? =
            (this[key] as? JsonPrimitive)?.intOrNull
        fun JsonObject.double(key: String): Double? =
            (this[key] as? JsonPrimitive)?.doubleOrNull
                ?: (this[key] as? JsonPrimitive)?.intOrNull?.toDouble()
        fun JsonObject.str(key: String): String? =
            (this[key] as? JsonPrimitive)?.takeIf { it !is JsonNull }?.content

// most stats use only on-field rows
        val onField = rows.filter { it.bool("on_field") == true }
        val nOnField = onField.size

        fun pct(key: String) = if (nOnField == 0) 0.0
        else onField.count { it.bool(key) == true }.toDouble() / nOnField * 100.0

        fun majority(key: String): Boolean {
            val trues = onField.count { it.bool(key) == true }
            return trues >= (nOnField - trues)
        }

        fun avg(extractor: (JsonObject) -> Double?): Double {
            val vals = onField.mapNotNull { extractor(it) }
            return if (vals.isEmpty()) 0.0 else vals.average()
        }

        fun avgNonZero(extractor: (JsonObject) -> Double?): Double {
            val vals = onField.mapNotNull { extractor(it) }.filter { it > 0.0 }
            return if (vals.isEmpty()) 0.0 else vals.average()
        }

        fun round1(d: Double) = (d * 10).toLong() / 10.0

        val fuelPerMatchVals = onField.mapNotNull { row ->
            val autoF = row.int("alliance_auto_fuel_score")?.toDouble() ?: row.double("alliance_auto_fuel_score") ?: 0.0
            val teleopF = row.int("alliance_teleop_fuel_score")?.toDouble() ?: row.double("alliance_teleop_fuel_score") ?: 0.0
            val score: Double? = if (autoF == 0.0 && teleopF == 0.0 && row.int("alliance_auto_fuel_score") == null) null
            else autoF + teleopF
            val pctVal = row.int("fuel_percent")?.toDouble() ?: row.double("fuel_percent")
            if (score != null && pctVal != null) score * pctVal / 100.0 else null
        }

// notes are kept from all rows regardless of if a team is off field or not
        val notes = rows.mapNotNull { it.str("notes")?.takeIf { s -> s.isNotBlank() } }

        return TeamAggregate(
            teamNumber = teamNumber,
            matchesScoutedCount = n,
            preloadPct = if (nOnField == 0) 0.0 else round1(onField.count { it.bool("preload") == true }.toDouble() / nOnField * 100.0),
            onFieldPct = if (n == 0) 0.0 else round1(nOnField.toDouble() / n * 100.0),
            wonAutoPct = round1(pct("won_auto")),
            wonMatchPct = round1(pct("won_match")),
            bump = majority("bump"),
            trench = majority("trench"),
            groundIntake = majority("ground_intake"),
            station = majority("station"),
            avgIntake = round1(avgNonZero { it.double("avg_intake") }),
            avgShoot = round1(avgNonZero { it.double("avg_shoot") }),
            avgDefend = round1(avgNonZero { it.double("avg_defend") }),
            avgFuelPercent = round1(avg { it.double("fuel_percent") }),
            avgDriverSkill = round1(avg { it.double("driver_skill") }),
            avgAclimb = round1(avg { it.double("aclimb_level") }),
            avgEclimb = round1(avg { it.double("eclimb_level") }),
            avgFuelPerMatch = round1(if (fuelPerMatchVals.isEmpty()) 0.0 else fuelPerMatchVals.average()),
            notes = notes
        )
    }
}