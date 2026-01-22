
package com.example.scoutingapp.ui.roster

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.scoutingapp.data.config.DeviceConfig
import com.example.scoutingapp.data.config.DeviceConfigStore
import com.example.scoutingapp.domain.TableResolver
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class RosterEntry(
    val name: String,        // "first_last"
    val isExempt: Boolean
)

sealed interface RosterUiState {
    object Loading : RosterUiState
    data class Success(val entries: List<RosterEntry>) : RosterUiState
    data class Error(val message: String) : RosterUiState
}

class RosterViewModel(
    private val supabase: SupabaseClient,
    private val configStore: DeviceConfigStore
) : ViewModel() {

    private val _uiState = MutableStateFlow<RosterUiState>(RosterUiState.Loading)
    val uiState: StateFlow<RosterUiState> = _uiState.asStateFlow()

    private var latestConfig: DeviceConfig? = null

    init {
        // react to competition changes
        viewModelScope.launch {
            configStore.configFlow.collect { cfg ->
                latestConfig = cfg
                loadRoster(cfg)
            }
        }
    }

    fun refresh() {
        latestConfig?.let { loadRoster(it) }
    }

    private fun loadRoster(cfg: DeviceConfig) {
        viewModelScope.launch {
            _uiState.value = RosterUiState.Loading
            try {
                val table = TableResolver.roster(cfg.competition)
                // Select only needed columns, sorted by name
                val rows = supabase.postgrest
                    .from(table)
                    .select(columns = "name,is_exempt")
                    .order(column = "name")
                    .decodeList<DbRosterRow>()

                val entries = rows.map { RosterEntry(name = it.name, isExempt = it.is_exempt) }
                _uiState.value = RosterUiState.Success(entries)
            } catch (e: Exception) {
                _uiState.value = RosterUiState.Error(
                    "Failed to load roster. Check network and permissions."
                )
            }
        }
    }
}

@kotlinx.serialization.Serializable
private data class DbRosterRow(
    val name: String,
    val is_exempt: Boolean
)
