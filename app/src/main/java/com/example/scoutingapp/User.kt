package com.example.scoutingapp

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Long? = null,
    val first_name: String,
    val last_name: String,
    val created_at: String? = null
)

@Serializable
data class UserInsert(
    val first_name: String,
    val last_name: String
)
