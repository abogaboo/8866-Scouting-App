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
import com.example.scoutingapp.data.config.ScoutPosition
import com.example.scoutingapp.data.supabase.SupabaseClientProvider
import com.example.scoutingapp.ui.data.DataScreen
import com.example.scoutingapp.ui.home.HomeScreen
import com.example.scoutingapp.ui.home.HomeViewModel
import com.example.scoutingapp.ui.home.ManualScoutScreen
import com.example.scoutingapp.ui.home.ScoutLoadingScreen
import com.example.scoutingapp.ui.scout.ScoutScreen
import com.example.scoutingapp.ui.setup.SetupScreen
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val configStore = remember { DeviceConfigStore(context) }

// Determine start destination synchronously from a snapshot
// We use a blocking first() equivalent via collectAsState with no initial — but
// to avoid suspend in a Composable we read setupComplete reactively and gate the NavHost.
    val homeViewModel = remember { HomeViewModel(configStore = configStore) }
    val deviceConfig by homeViewModel.deviceConfig.collectAsState()

// Use setupComplete from the config to pick start destination.
// On very first launch setupComplete = false → show SETUP.
    val startDestination = if (deviceConfig.setupComplete) AppRoutes.HOME else AppRoutes.SETUP

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

/* ─────────── SETUP ─────────── */
        composable(AppRoutes.SETUP) {
            SetupScreen(
                configStore = configStore,
                onSetupComplete = {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(AppRoutes.SETUP) { inclusive = true }
                    }
                }
            )
        }

        /* ─────────── HOME ─────────── */
        composable(AppRoutes.HOME) {
            HomeScreen(
                viewModel = homeViewModel,
                onScoutNextMatch = {
                    navController.navigate(AppRoutes.SCOUT_LOADING)
                },
                onScoutManually = {
                    navController.navigate(AppRoutes.MANUAL_SCOUT)
                },
                onNavigateToData = {
                    navController.navigate(AppRoutes.DATA)
                }
            )
        }

        /* ─────────── SCOUT LOADING ─────────── */
        composable(AppRoutes.SCOUT_LOADING) {
            val config = deviceConfig

            ScoutLoadingScreen(
                competition = config.competition,
                scoutPosition = config.scoutPosition,
                onMatchFound = { matchId, teamNumber, positionLabel, scouterName ->
                    val encodedLabel = URLEncoder.encode(positionLabel, StandardCharsets.UTF_8.toString())
                    val encodedName = URLEncoder.encode(scouterName, StandardCharsets.UTF_8.toString())
                    navController.navigate(
                        "${AppRoutes.SCOUT}/$matchId/$teamNumber/$encodedLabel/$encodedName"
                    ) {
// Remove loading screen from back stack
                        popUpTo(AppRoutes.SCOUT_LOADING) { inclusive = true }
                    }
                },
                onCancel = { navController.popBackStack() }
            )
        }

        /* ─────────── MANUAL SCOUT ─────────── */
        composable(AppRoutes.MANUAL_SCOUT) {
            ManualScoutScreen(
                configStore = configStore,
                onNavigateToScout = { competition, matchId, teamNumber, positionLabel, scouterName ->
                    val encodedLabel = URLEncoder.encode(positionLabel, StandardCharsets.UTF_8.toString())
                    val encodedName = URLEncoder.encode(scouterName, StandardCharsets.UTF_8.toString())
                    navController.navigate(
                        "${AppRoutes.SCOUT}/$matchId/$teamNumber/$encodedLabel/$encodedName"
                    ) {
                        popUpTo(AppRoutes.MANUAL_SCOUT) { inclusive = true }
                    }
                },
                onCancel = { navController.popBackStack() }
            )
        }

        /* ─────────── SCOUT ─────────── */
        composable(
            route = "${AppRoutes.SCOUT}/{matchId}/{teamNumber}/{positionLabel}/{scouterName}",
            arguments = listOf(
                navArgument("matchId") { type = NavType.IntType },
                navArgument("teamNumber") { type = NavType.IntType },
                navArgument("positionLabel") { type = NavType.StringType },
                navArgument("scouterName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val matchId = backStackEntry.arguments!!.getInt("matchId")
            val teamNumber = backStackEntry.arguments!!.getInt("teamNumber")
            val positionLabel = URLDecoder.decode(
                backStackEntry.arguments!!.getString("positionLabel") ?: "Red 1",
                StandardCharsets.UTF_8.toString()
            )
            val scouterName = URLDecoder.decode(
                backStackEntry.arguments!!.getString("scouterName") ?: "",
                StandardCharsets.UTF_8.toString()
            )
            val competition = deviceConfig.competition.key

            ScoutScreen(
                competition = competition,
                matchId = matchId,
                teamNumber = teamNumber,
                positionLabel = positionLabel,
                scouterName = scouterName,
                onFinish = {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(AppRoutes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        /* ─────────── DATA ─────────── */
        composable(AppRoutes.DATA) {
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
                    val encodedLabel = URLEncoder.encode(position, StandardCharsets.UTF_8.toString())
                    val encodedName = URLEncoder.encode("", StandardCharsets.UTF_8.toString())
                    navController.navigate(
                        "${AppRoutes.SCOUT}/$matchId/$team/$encodedLabel/$encodedName"
                    )
                }
            )
        }
    }
}
