package com.example.scoutingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.scoutingapp.navigation.AppNavGraph
import com.example.scoutingapp.ui.theme.ScoutingAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ScoutingAppTheme {
                AppNavGraph()
            }
        }
    }
}
