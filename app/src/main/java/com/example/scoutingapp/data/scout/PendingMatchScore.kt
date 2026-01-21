package com.example.scoutingapp.data.scout


object PendingMatchStore {

    private var currentMatch: PendingMatch? = null

    fun start(match: PendingMatch) {
        currentMatch = match
    }

    fun get(): PendingMatch? = currentMatch

    fun clear() {
        currentMatch = null
    }
}

data class PendingMatch(
    val matchId: Int,
    val teamNumber: Int,
    val events: MutableList<String> = mutableListOf()
)
