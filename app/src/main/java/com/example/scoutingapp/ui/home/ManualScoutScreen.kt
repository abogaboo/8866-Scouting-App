package com.example.scoutingapp.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.scoutingapp.data.config.Competition
import com.example.scoutingapp.data.config.DeviceConfigStore
import com.example.scoutingapp.data.config.ScoutPosition
import com.example.scoutingapp.data.config.toLabel
import com.example.scoutingapp.data.repository.MatchRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ── Palette ───────────────────────────────────────────────────────────────────
private val BG       = Color(0xFF2A2A2A)
private val SURFACE  = Color(0xFF3A3A3A)
private val ACCENT   = Color(0xFFEBB302)
private val TEXT     = Color(0xFFF0F0F0)
private val TEXT_DIM = Color(0xFFAAAAAA)
private val RED_CLR  = Color(0xFFDC143C)
private val BLUE_CLR = Color(0xFF1565C0)
private val ERROR_BG = Color(0xFF5C1A1A)

// ── State & ViewModel ─────────────────────────────────────────────────────────

data class ManualScoutState(
    val matchId: String = "",
    val teamNumber: String = "",
    val scouterName: String = "",
    val selectedPosition: ScoutPosition? = null,
    val defaultPosition: ScoutPosition = ScoutPosition.RED_1,
    val competition: Competition? = null,
    val isValidating: Boolean = false,
    val isAlreadyScouted: Boolean = false,
    val canSubmit: Boolean = false
)

class ManualScoutViewModel(
    configStore: DeviceConfigStore,
    private val matchRepository: MatchRepository = MatchRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(ManualScoutState())
    val state: StateFlow<ManualScoutState> = _state.asStateFlow()

    // Debounce job — cancelled and restarted on every field change
    private var validationJob: Job? = null

    init {
        viewModelScope.launch {
            configStore.configFlow.collect { config ->
                _state.value = _state.value.copy(
                    defaultPosition = config.scoutPosition,
                    competition     = config.competition,
                    scouterName     = config.scoutName
                )
            }
        }
    }

    fun onMatchIdChange(value: String) {
        _state.value = _state.value.copy(matchId = value)
        scheduleValidation()
    }

    fun onTeamNumberChange(value: String) {
        _state.value = _state.value.copy(teamNumber = value)
        scheduleValidation()
    }

    fun onScouterNameChange(value: String) {
        _state.value = _state.value.copy(scouterName = value)
        scheduleValidation()
    }

    fun onPositionChange(position: ScoutPosition) {
        _state.value = _state.value.copy(selectedPosition = position)
        scheduleValidation()
    }

    /**
     * Cancels any in-flight validation and schedules a new one after 500ms.
     * This means a network call only fires once the user pauses typing.
     */
    private fun scheduleValidation() {
        validationJob?.cancel()
        validationJob = viewModelScope.launch {
            delay(500)
            validateForm()
        }
    }

    private suspend fun validateForm() {
        val state       = _state.value
        val matchId     = state.matchId.toIntOrNull()
        val competition = state.competition
        val position    = state.selectedPosition ?: state.defaultPosition

        if (matchId == null || state.scouterName.isBlank() || competition == null) {
            _state.value = _state.value.copy(canSubmit = false, isAlreadyScouted = false)
            return
        }

        _state.value = _state.value.copy(isValidating = true)

        val isAlreadyScouted = matchRepository.isMatchScouted(
            competition = competition,
            position    = position,
            matchId     = matchId
        )

        _state.value = _state.value.copy(
            isValidating     = false,
            isAlreadyScouted = isAlreadyScouted,
            canSubmit        = !isAlreadyScouted
        )
    }

    companion object {
        fun factory(configStore: DeviceConfigStore): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    ManualScoutViewModel(configStore) as T
            }
    }
}

// ── Screen ────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualScoutScreen(
    configStore: DeviceConfigStore,
    onNavigateToScout: (competition: String, matchId: Int, teamNumber: Int, position: String, scouterName: String) -> Unit,
    onCancel: () -> Unit
) {
    val vm: ManualScoutViewModel = viewModel(factory = ManualScoutViewModel.factory(configStore))
    val state by vm.state.collectAsState()

    Scaffold(
        containerColor = BG,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text       = "Scout Manually",
                        color      = TEXT,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(
                            imageVector        = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint               = TEXT
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1A1A1A))
            )
        }
    ) { padding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 32.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            // ── LEFT: match info fields ───────────────────────────────────────
            Column(
                modifier            = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SectionLabel("Match Info")

                state.competition?.let { CompetitionBadge(it) }

                DarkTextField(
                    value         = state.matchId,
                    onValueChange = vm::onMatchIdChange,
                    label         = "Match Number",
                    keyboardType  = KeyboardType.Number
                )

                DarkTextField(
                    value         = state.teamNumber,
                    onValueChange = vm::onTeamNumberChange,
                    label         = "Team Number",
                    keyboardType  = KeyboardType.Number
                )

                DarkTextField(
                    value         = state.scouterName,
                    onValueChange = vm::onScouterNameChange,
                    label         = "Scouter Name",
                    keyboardType  = KeyboardType.Text
                )

                if (state.isAlreadyScouted) {
                    Row(
                        modifier              = Modifier
                            .fillMaxWidth()
                            .background(ERROR_BG, RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector        = Icons.Default.Warning,
                            contentDescription = null,
                            tint               = Color(0xFFFF6B6B),
                            modifier           = Modifier.size(18.dp)
                        )
                        Text(
                            text       = "This match has already been scouted for the selected position.",
                            color      = Color(0xFFFF6B6B),
                            fontSize   = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // ── RIGHT: position selector + submit ─────────────────────────────
            Column(
                modifier            = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SectionLabel("Scouting Position")

                Text(
                    text  = "Device default: ${state.defaultPosition.toLabel()}",
                    color = TEXT_DIM,
                    fontSize = 13.sp
                )

                AllianceRow(
                    label       = "Red Alliance",
                    labelColor  = RED_CLR,
                    positions   = listOf(
                        ScoutPosition.RED_1 to "Red 1",
                        ScoutPosition.RED_2 to "Red 2",
                        ScoutPosition.RED_3 to "Red 3"
                    ),
                    selected    = state.selectedPosition ?: state.defaultPosition,
                    accentColor = RED_CLR,
                    onSelect    = vm::onPositionChange
                )

                AllianceRow(
                    label       = "Blue Alliance",
                    labelColor  = BLUE_CLR,
                    positions   = listOf(
                        ScoutPosition.BLUE_1 to "Blue 1",
                        ScoutPosition.BLUE_2 to "Blue 2",
                        ScoutPosition.BLUE_3 to "Blue 3"
                    ),
                    selected    = state.selectedPosition ?: state.defaultPosition,
                    accentColor = BLUE_CLR,
                    onSelect    = vm::onPositionChange
                )

                Spacer(Modifier.weight(1f))

                Button(
                    onClick = {
                        val competition = state.competition ?: return@Button
                        val matchId     = state.matchId.toIntOrNull() ?: return@Button
                        val teamNumber  = state.teamNumber.toIntOrNull() ?: return@Button
                        val position    = state.selectedPosition ?: state.defaultPosition
                        onNavigateToScout(
                            competition.key,
                            matchId,
                            teamNumber,
                            position.toLabel(),
                            state.scouterName
                        )
                    },
                    enabled  = state.canSubmit && !state.isValidating,
                    colors   = ButtonDefaults.buttonColors(
                        containerColor         = ACCENT,
                        disabledContainerColor = ACCENT.copy(alpha = 0.3f)
                    ),
                    shape    = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    if (state.isValidating) {
                        CircularProgressIndicator(
                            color       = Color.Black,
                            modifier    = Modifier.size(22.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text       = "Start Scouting",
                            color      = Color.Black,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize   = 18.sp
                        )
                    }
                }
            }
        }
    }
}

// ── Sub-composables ───────────────────────────────────────────────────────────

@Composable
private fun SectionLabel(text: String) {
    Text(
        text          = text.uppercase(),
        color         = ACCENT,
        fontWeight    = FontWeight.Bold,
        fontSize      = 11.sp,
        letterSpacing = 2.sp
    )
    HorizontalDivider(color = ACCENT.copy(alpha = 0.3f), thickness = 1.dp)
}

@Composable
private fun CompetitionBadge(competition: Competition) {
    Surface(
        color    = SURFACE,
        shape    = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier          = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Competition", color = TEXT_DIM, fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            Text(
                text       = competition.displayName,
                color      = ACCENT,
                fontWeight = FontWeight.Bold,
                fontSize   = 14.sp
            )
        }
    }
}

@Composable
private fun DarkTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value           = value,
        onValueChange   = onValueChange,
        label           = { Text(label, color = TEXT_DIM) },
        singleLine      = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors          = OutlinedTextFieldDefaults.colors(
            focusedTextColor        = TEXT,
            unfocusedTextColor      = TEXT,
            focusedBorderColor      = ACCENT,
            unfocusedBorderColor    = Color(0xFF666666),
            cursorColor             = ACCENT,
            focusedLabelColor       = ACCENT,
            unfocusedLabelColor     = TEXT_DIM,
            focusedContainerColor   = SURFACE,
            unfocusedContainerColor = SURFACE
        ),
        shape    = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun AllianceRow(
    label: String,
    labelColor: Color,
    positions: List<Pair<ScoutPosition, String>>,
    selected: ScoutPosition,
    accentColor: Color,
    onSelect: (ScoutPosition) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text       = label,
            color      = labelColor,
            fontWeight = FontWeight.Bold,
            fontSize   = 13.sp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            positions.forEach { (pos, chipLabel) ->
                val isSelected = selected == pos
                Surface(
                    color    = if (isSelected) accentColor.copy(alpha = 0.18f) else SURFACE,
                    shape    = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .then(
                            if (isSelected)
                                Modifier.border(1.5.dp, accentColor, RoundedCornerShape(8.dp))
                            else
                                Modifier.border(1.dp, Color(0xFF555555), RoundedCornerShape(8.dp))
                        )
                        .clickable { onSelect(pos) }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier         = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text       = chipLabel,
                            color      = if (isSelected) accentColor else TEXT_DIM,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize   = 14.sp
                        )
                    }
                }
            }
        }
    }
}