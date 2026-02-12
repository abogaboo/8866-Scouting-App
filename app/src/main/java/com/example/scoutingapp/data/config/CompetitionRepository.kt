package com.example.scoutingapp.data.config

import android.util.Log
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

            Log.e("CompetitionRepo", "Failed to fetch competitions: ${e.message}", e)
            listOf(
                Competition("dalton", "Error: Dalton"),
                Competition("albany", "Error: Albany"),
                Competition("dcmp", "Error: DCMP")
            )
        }
    }
}