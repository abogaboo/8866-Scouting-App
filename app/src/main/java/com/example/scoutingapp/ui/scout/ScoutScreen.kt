package com.example.scoutingapp.ui.scout

import com.example.scoutingapp.ui.scout.ScoutViewModel



@Composable
fun ScoutScreen(
    matchId: Int,
    teamNumber: Int,
    viewModel: ScoutViewModel,
    onMatchFinished: () -> Unit
) {
    LaunchedEffect(Unit) {
        viewModel.startMatch(matchId, teamNumber)
    }

    Button(onClick = {
        // record scoring event
    }) {
        Text("Score")
    }

    Button(onClick = {
        onMatchFinished()
    }) {
        Text("End Match")
    }
}

