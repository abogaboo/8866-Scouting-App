package com.example.scoutingapp.ui.home

import com.example.scoutingapp.data.config.DeviceConfig
import com.example.scoutingapp.data.config.DeviceConfigStore
import com.example.scoutingapp.data.config.ScoutPosition
import com.example.scoutingapp.domain.TableResolver
import kotlin.text.get

class HomeViewModel(
    private val supabase: SupabaseClient,
    private val configStore: DeviceConfigStore
) : ViewModel() {

    suspend fun getNextMatch(config: DeviceConfig): QualMatch? {
        val qualsTable = TableResolver.quals(config.competition)
        val dataTable = TableResolver.data(config.competition, config.scoutPosition)

        val assigned = supabase.from(qualsTable)
            .select()
            .eq("${columnForPosition(config.scoutPosition)}_scout", config.scoutName)
            .order("match_id")

        val completed = supabase.from(dataTable)
            .select("match_id")

        val completedIds = completed.map { it["match_id"] as Int }.toSet()

        return assigned.firstOrNull { it["match_id"] as Int !in completedIds }
    }

    private fun columnForPosition(pos: ScoutPosition) =
        pos.name.lowercase().replace("_", "")
}