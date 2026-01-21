package com.example.scoutingapp.ui.scout

import com.example.scoutingapp.data.config.DeviceConfig
import com.example.scoutingapp.domain.TableResolver
import com.example.scoutingapp.data.scout.PendingMatch
import com.example.scoutingapp.data.scout.PendingMatchStore

class ScoutViewModel(
    private val supabase: SupabaseClient,
    private val config: DeviceConfig
) : ViewModel() {

    fun startMatch(matchId: Int, team: Int) {
        PendingMatchStore.start(PendingMatch(matchId, team))
    }

    fun recordEvent(event: String) {
        PendingMatchStore.get()?.events?.add(event)
    }

    suspend fun submitMatch() {
        val pending = PendingMatchStore.get() ?: return
        val table = TableResolver.data(config.competition, config.scoutPosition)

        supabase.from(table).insert(
            mapOf(
                "match_id" to pending.matchId,
                "team_number" to pending.teamNumber,
                "scout_name" to config.scoutName,
                "data" to pending.events
            )
        )

        PendingMatchStore.clear()
    }
}