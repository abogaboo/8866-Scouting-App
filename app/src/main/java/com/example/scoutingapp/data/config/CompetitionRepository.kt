package com.example.scoutingapp.data.config

import com.example.scoutingapp.data.supabase.SupabaseClientProvider
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable

@Serializable
data class CompetitionDto(
    val key: String,
    val display_name: String
)

class CompetitionRepository(
    private val supabase: SupabaseClientProvider = SupabaseClientProvider
) {
    suspend fun fetchCompetitions(): List<Competition> {
        return try {
            val dtos = supabase.supabase
                .from("competitions")
                .select()
                .decodeList<CompetitionDto>()

            dtos.map { Competition(it.key, it.display_name) }
        } catch (e: Exception) {
// Fallback to defaults if fetch fails
            listOf(
                Competition("dalton", "Dalton"),
                Competition("albany", "Albany"),
                Competition("dcmp", "DCMP")
            )
        }
    }
}