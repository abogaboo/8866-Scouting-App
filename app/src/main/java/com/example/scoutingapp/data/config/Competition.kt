package com.example.scoutingapp.data.config

import kotlinx.serialization.Serializable

@Serializable
data class Competition(
    val key: String,
    val displayName: String
)
