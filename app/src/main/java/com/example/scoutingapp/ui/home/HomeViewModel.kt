package com.example.scoutingapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.scoutingapp.data.config.Competition
import com.example.scoutingapp.data.config.CompetitionRepository
import com.example.scoutingapp.data.config.DeviceConfig
import com.example.scoutingapp.data.config.DeviceConfigStore
import com.example.scoutingapp.data.config.ScoutPosition
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val configStore: DeviceConfigStore,
    private val competitionRepo: CompetitionRepository = CompetitionRepository()
) : ViewModel() {

    private val _availableCompetitions = MutableStateFlow<List<Competition>>(emptyList())
    val availableCompetitions = _availableCompetitions.asStateFlow()

    private val _competitionsLoading = MutableStateFlow(false)
    val competitionsLoading = _competitionsLoading.asStateFlow()

    val deviceConfig: StateFlow<DeviceConfig> =
        configStore.configFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DeviceConfig(
                competition = Competition("dalton", "Dalton"),
                scoutPosition = ScoutPosition.RED_1,
                scoutName = ""
            )
        )

    init {
        loadCompetitions()
    }

    fun loadCompetitions() {
        viewModelScope.launch {
            _competitionsLoading.value = true
            val competitions = competitionRepo.fetchCompetitions()
            _availableCompetitions.value = competitions
            _competitionsLoading.value = false
        }
    }

    fun changeCompetition(newComp: Competition) {
        viewModelScope.launch {
            configStore.updateCompetition(newComp)
        }
    }
}
