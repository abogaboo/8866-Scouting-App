package com.example.scoutingapp.data.repository

import com.example.scoutingapp.data.config.ScoutPosition

/**
 * In-memory singleton cache shared by MatchRepository and DataRepository.
 *
 * - [qualMatches]  : full quals schedule, keyed by competition key.
 * - [scoutedIds]   : set of match IDs already scouted for a given
 *                    (competitionKey, ScoutPosition) pair.
 *
 * Call [invalidateScoutedIds] after a successful submit.
 * Call [invalidateAll] when the competition changes.
 */
object ScheduleCache {

    // ── Quals schedule ────────────────────────────────────────────────────────

    private val qualMatches = mutableMapOf<String, List<QualMatch>>()

    fun getSchedule(competitionKey: String): List<QualMatch>? =
        qualMatches[competitionKey]

    fun putSchedule(competitionKey: String, matches: List<QualMatch>) {
        qualMatches[competitionKey] = matches
    }

    fun invalidateSchedule(competitionKey: String) {
        qualMatches.remove(competitionKey)
    }

    // ── Scouted IDs ───────────────────────────────────────────────────────────

    private val scoutedIds = mutableMapOf<Pair<String, ScoutPosition>, Set<Int>>()

    fun getScoutedIds(competitionKey: String, position: ScoutPosition): Set<Int>? =
        scoutedIds[competitionKey to position]

    fun putScoutedIds(competitionKey: String, position: ScoutPosition, ids: Set<Int>) {
        scoutedIds[competitionKey to position] = ids
    }

    fun invalidateScoutedIds(competitionKey: String, position: ScoutPosition) {
        scoutedIds.remove(competitionKey to position)
    }

    // ── Nuclear option ────────────────────────────────────────────────────────

    fun invalidateAll() {
        qualMatches.clear()
        scoutedIds.clear()
    }
}