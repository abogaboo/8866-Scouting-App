package com.example.scoutingapp

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.scoutingapp.navigation.AppNavGraph
import com.example.scoutingapp.ui.theme.ScoutingAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        Log.d("Supabase", "URL: ${BuildConfig.SUPABASE_URL}")
        super.onCreate(savedInstanceState)

        setContent {
            ScoutingAppTheme {
                AppNavGraph()
            }
        }
    }
}
