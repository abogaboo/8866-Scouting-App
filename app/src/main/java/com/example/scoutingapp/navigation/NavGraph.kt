package com.example.scoutingapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.scoutingapp.data.config.DeviceConfigStore
import com.example.scoutingapp.data.supabase.SupabaseClientProvider
import com.example.scoutingapp.ui.data.DataScreen
import com.example.scoutingapp.ui.home.HomeScreen
import com.example.scoutingapp.ui.home.HomeViewModel
import com.example.scoutingapp.ui.scout.ScoutScreen

@Composable
fun AppNavGraph(
    startDestination: String = AppRoutes.HOME
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val configStore = remember { DeviceConfigStore(context) }
    val supabase = SupabaseClientProvider.supabase

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

/* ---------------- HOME ---------------- */
        composable(AppRoutes.HOME) {
            val homeViewModel = remember { HomeViewModel(configStore = configStore) }

            HomeScreen(
                viewModel = homeViewModel,
                onScoutNextMatch = { /* TODO: navigate to scout */ },
                onScoutManually = { /* TODO: manual screen */ },
                onNavigateToData = { navController.navigate(AppRoutes.DATA) },
            )
        }

        /* ---------------- SCOUT ---------------- */
        composable(
            route = "${AppRoutes.SCOUT}/{matchId}/{teamNumber}",
            arguments = listOf(
                navArgument("matchId") { type = NavType.IntType },
                navArgument("teamNumber") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val matchId = backStackEntry.arguments!!.getInt("matchId")
            val teamNumber = backStackEntry.arguments!!.getInt("teamNumber")

// Get current config to access competition, position, and scouter name
            val homeViewModel = remember { HomeViewModel(configStore = configStore) }
            val deviceConfig by homeViewModel.deviceConfig.collectAsState()

            val competition = deviceConfig.competition.key
            val positionLabel = when (deviceConfig.scoutPosition) {
                com.example.scoutingapp.data.config.ScoutPosition.RED_1 -> "Red 1"
                com.example.scoutingapp.data.config.ScoutPosition.RED_2 -> "Red 2"
                com.example.scoutingapp.data.config.ScoutPosition.RED_3 -> "Red 3"
                com.example.scoutingapp.data.config.ScoutPosition.BLUE_1 -> "Blue 1"
                com.example.scoutingapp.data.config.ScoutPosition.BLUE_2 -> "Blue 2"
                com.example.scoutingapp.data.config.ScoutPosition.BLUE_3 -> "Blue 3"
            }
            val scouterName = deviceConfig.scoutName

            ScoutScreen(
                competition = competition,
                matchId = matchId,
                teamNumber = teamNumber,
                positionLabel = positionLabel,
                scouterName = scouterName,
                onFinish = {
                    navController.popBackStack()
                }
            )
        }

        /* ---------------- DATA ---------------- */
        composable(AppRoutes.DATA) {
// Get current competition from config
            val homeViewModel = remember { HomeViewModel(configStore = configStore) }
            val deviceConfig by homeViewModel.deviceConfig.collectAsState()
            val competition = deviceConfig.competition.key

            DataScreen(
                competition = competition,
                onNavigateToHome = {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(AppRoutes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onTeamOpen = { matchId, position, team ->
// Optional: navigate to scout screen for this team
                    navController.navigate("${AppRoutes.SCOUT}/$matchId/$team")
                }
            )
        }
    }
}
