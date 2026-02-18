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

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

/* ---------------- HOME ---------------- */
        composable(AppRoutes.HOME) {
            val homeViewModel = remember { HomeViewModel(configStore = configStore) }

            HomeScreen(
                viewModel = homeViewModel,
                onScoutNextMatch = {
// HomeViewModel exposes the next match info after loading
                    homeViewModel.scoutNextMatch(
                        onNavigate = { matchId, teamNumber ->
                            navController.navigate("${AppRoutes.SCOUT}/$matchId/$teamNumber")
                        }
                    )
                },
                onScoutManually = {
                    navController.navigate(AppRoutes.MANUAL_SCOUT)
                },
                onNavigateToData = { navController.navigate(AppRoutes.DATA) },
            )
        }

        /* ---------------- MANUAL SCOUT ---------------- */
        composable(AppRoutes.MANUAL_SCOUT) {
            val homeViewModel = remember { HomeViewModel(configStore = configStore) }
            val deviceConfig by homeViewModel.deviceConfig.collectAsState()

            com.example.scoutingapp.ui.home.ManualScoutScreen(
                configStore = configStore,
                onNavigateToScout = { competition, matchId, teamNumber, position, scouterName ->
                    navController.navigate("${AppRoutes.SCOUT}/$matchId/$teamNumber")
                },
                onCancel = { navController.popBackStack() }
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
                onFinish = { navController.popBackStack() }
            )
        }

        /* ---------------- DATA ---------------- */
        composable(AppRoutes.DATA) {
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
                    navController.navigate("${AppRoutes.SCOUT}/$matchId/$team")
                }
            )
        }
    }
}