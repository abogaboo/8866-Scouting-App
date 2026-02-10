package com.example.scoutingapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.scoutingapp.data.config.Competition
import com.example.scoutingapp.data.config.DeviceConfig
import com.example.scoutingapp.data.config.DeviceConfigStore
import com.example.scoutingapp.data.config.ScoutPosition
import com.example.scoutingapp.domain.TableResolver
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data class QualMatchRow(
    val id: Int,
    val red1_team: Int? = null,
    val red2_team: Int? = null,
    val red3_team: Int? = null,
    val blue1_team: Int? = null,
    val blue2_team: Int? = null,
    val blue3_team: Int? = null,
    val red1_scouter: String? = null,
    val red2_scouter: String? = null,
    val red3_scouter: String? = null,
    val blue1_scouter: String? = null,
    val blue2_scouter: String? = null,
    val blue3_scouter: String? = null
)

class HomeViewModel(
    private val configStore: DeviceConfigStore,
    private val supabase: SupabaseClient
) : ViewModel() {

    val deviceConfig: StateFlow<DeviceConfig> =
        configStore.configFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DeviceConfig(
                competition = Competition.DALTON,
                scoutPosition = ScoutPosition.RED_1,
                scoutName = ""
            )
        )

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun changeCompetition(newComp: Competition) {
        viewModelScope.launch {
            configStore.updateCompetition(newComp)
        }
    }

    fun scoutNextMatch(onSuccess: (matchId: Int, teamNumber: Int, position: String, scouterName: String, competition: String) -> Unit) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null

                val config = deviceConfig.value
                val tableName = TableResolver.quals(config.competition)

                // Fetch all matches for this competition
                val matches = supabase.from(tableName)
                    .select()
                    .decodeList<QualMatchRow>()

                if (matches.isEmpty()) {
                    _error.value = "No matches found in schedule"
                    return@launch
                }

                // Find the next unscouted match for this position
                val position = config.scoutPosition
                val dataTableName = TableResolver.data(config.competition, position)

                var nextMatch: QualMatchRow? = null

                for (match in matches.sortedBy { it.id }) {
                    // Check if this match has already been scouted for this position
                    val existingData = supabase.from(dataTableName)
                        .select {
                            filter {
                                eq("id", match.id)
                            }
                        }
                        .decodeSingleOrNull<Map<String, Any?>>()

                    if (existingData == null) {
                        nextMatch = match
                        break
                    }
                }

                if (nextMatch == null) {
                    _error.value = "All matches have been scouted for your position"
                    return@launch
                }

                // Get team number and scouter name for this position
                val (teamNumber, scouterName) = when (position) {
                    ScoutPosition.RED_1 -> Pair(nextMatch.red1_team, nextMatch.red1_scouter)
                    ScoutPosition.RED_2 -> Pair(nextMatch.red2_team, nextMatch.red2_scouter)
                    ScoutPosition.RED_3 -> Pair(nextMatch.red3_team, nextMatch.red3_scouter)
                    ScoutPosition.BLUE_1 -> Pair(nextMatch.blue1_team, nextMatch.blue1_scouter)
                    ScoutPosition.BLUE_2 -> Pair(nextMatch.blue2_team, nextMatch.blue2_scouter)
                    ScoutPosition.BLUE_3 -> Pair(nextMatch.blue3_team, nextMatch.blue3_scouter)
                }

                if (teamNumber == null) {
                    _error.value = "Team number not found for match ${nextMatch.id}"
                    return@launch
                }

                val positionLabel = position.name.replace("_", " ")

                onSuccess(
                    nextMatch.id,
                    teamNumber,
                    positionLabel,
                    scouterName ?: config.scoutName,
                    config.competition.key
                )

            } catch (e: Exception) {
                _error.value = "Error loading next match: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    companion object {
        fun factory(configStore: DeviceConfigStore, supabase: SupabaseClient): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(configStore, supabase) as T
                }
            }
    }
}