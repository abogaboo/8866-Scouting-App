package com.example.scoutingapp
import io.github.jan.supabase.postgrest.from

class UserRepository {

    private val supabase = SupabaseClientProvider.supabase

    // Insert (no return requested to avoid SELECT if you restrict policies later)
    suspend fun addUser(first: String, last: String) {
        val payload = UserInsert(first_name = first, last_name = last)
        // Insert is documented in the Kotlin API reference
        supabase.from("users").insert(payload)
        // If you needed the inserted row, you could:
        // val created = supabase.from("people").insert(payload) { select() }.decodeSingle<User>()
    }

    // Read back all people (requires the select policy we added)
    suspend fun listUsers(): List<User> {
        return supabase.from("users").select().decodeList<User>()
    }
}

