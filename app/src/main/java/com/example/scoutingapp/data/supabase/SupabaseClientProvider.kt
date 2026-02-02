package com.example.scoutingapp.data.supabase

import com.example.scoutingapp.BuildConfig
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
}