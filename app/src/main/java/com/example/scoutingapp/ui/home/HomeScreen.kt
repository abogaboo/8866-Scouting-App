package com.example.scoutingapp.ui.home

import com.example.scoutingapp.ui.home.HomeViewModel



@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onScoutMatch: (matchId: Int, teamNumber: Int) -> Unit
) {
    val scope = rememberCoroutineScope()

    Button(
        onClick = {
            scope.launch {
                val nextMatch = viewModel.getNextMatch()
                nextMatch?.let {
                    onScoutMatch(it.matchId, it.teamNumber)
                }
            }
        }
    ) {
        Text("Scout Next Match")
    }
}

