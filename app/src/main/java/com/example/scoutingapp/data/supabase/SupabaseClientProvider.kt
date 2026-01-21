package com.example.scoutingapp.data.supabase

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable

object SupabaseClientProvider {

    private const val SUPABASE_URL: String = BuildConfig.SUPABASE_URL
    private const val SUPABASE_ANON_KEY: String = BuildConfig.SUPABASE_ANON_KEY

    val supabase =
        createSupabaseClient(supabaseUrl = SUPABASE_URL, supabaseKey = SUPABASE_ANON_KEY) {
            install(Postgrest.Companion)
        }

    @Serializable
    data class Person(
        val id: Long? = null,
        val first_name: String,
        val last_name: String
    )

    suspend fun addUser(first: String, last: String) {
        supabase.from("users").insert(
            mapOf("first_name" to first, "last_name" to last)
        )
        // If you want the inserted row back:
        // val created = supabase.from("people")
        //     .insert(Person(first_name = first, last_name = last)) { select() }
        //     .decodeSingle<Person>()
    }

    suspend fun listUsers(): List<Person> {
        return supabase.from("users").select().decodeList<Person>()


    }
}