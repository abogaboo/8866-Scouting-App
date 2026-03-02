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
import com.example.scoutingapp.ui.data.DataScreen
import com.example.scoutingapp.ui.home.HomeScreen
import com.example.scoutingapp.ui.home.HomeViewModel
import com.example.scoutingapp.ui.scout.ScoutScreen
import java.net.URLDecoder
import java.net.URLEncoder

@Composable
fun AppNavGraph(
    startDestination: String = AppRoutes.HOME
) {
    val navController = rememberNavController()
    val context       = LocalContext.current
    val configStore   = remember { DeviceConfigStore(context) }

    NavHost(navController = navController, startDestination = startDestination) {

        /* ── HOME ─────────────────────────────────────────────────────────── */
        composable(AppRoutes.HOME) {
            val homeViewModel = remember { HomeViewModel(configStore = configStore) }

            HomeScreen(
                viewModel        = homeViewModel,
                onScoutNextMatch = {
                    homeViewModel.scoutNextMatch(
                        onNavigate = { matchId, teamNumber, scouterName ->
                            val encodedName = URLEncoder.encode(scouterName, "UTF-8")
                            navController.navigate("${AppRoutes.SCOUT}/$matchId/$teamNumber?scouterName=$encodedName")
                        }
                    )
                },
                onScoutManually  = { navController.navigate(AppRoutes.MANUAL_SCOUT) },
                onNavigateToData = { navController.navigate(AppRoutes.DATA) }
            )
        }

        /* ── MANUAL SCOUT ─────────────────────────────────────────────────── */
        composable(AppRoutes.MANUAL_SCOUT) {
            com.example.scoutingapp.ui.home.ManualScoutScreen(
                configStore       = configStore,
                onNavigateToScout = { _, matchId, teamNumber, position, scouterName ->
                    val encodedName = URLEncoder.encode(scouterName, "UTF-8")
                    val encodedPos  = URLEncoder.encode(position, "UTF-8")
                    navController.navigate("${AppRoutes.SCOUT}/$matchId/$teamNumber?scouterName=$encodedName&position=$encodedPos")
                },
                onCancel = { navController.popBackStack() }
            )
        }

        /* ── SCOUT ────────────────────────────────────────────────────────── */
        composable(
            route     = "${AppRoutes.SCOUT}/{matchId}/{teamNumber}?scouterName={scouterName}&position={position}",
            arguments = listOf(
                navArgument("matchId")     { type = NavType.IntType },
                navArgument("teamNumber")  { type = NavType.IntType },
                navArgument("scouterName") {
                    type         = NavType.StringType
                    defaultValue = ""
                    nullable     = true
                },
                navArgument("position") {
                    type         = NavType.StringType
                    defaultValue = ""
                    nullable     = true
                }
            )
        ) { backStackEntry ->
            val matchId     = backStackEntry.arguments!!.getInt("matchId")
            val teamNumber  = backStackEntry.arguments!!.getInt("teamNumber")
            val encodedName = backStackEntry.arguments!!.getString("scouterName") ?: ""
            val encodedPos  = backStackEntry.arguments!!.getString("position") ?: ""
            val scouterName = URLDecoder.decode(encodedName, "UTF-8")
            val positionArg = URLDecoder.decode(encodedPos, "UTF-8")

            val homeViewModel = remember { HomeViewModel(configStore = configStore) }
            val deviceConfig by homeViewModel.deviceConfig.collectAsState()

            // Use the manually selected position if provided, otherwise fall back to device default
            val positionLabel = if (positionArg.isNotBlank()) positionArg else {
                when (deviceConfig.scoutPosition) {
                    ScoutPosition.RED_1  -> "Red 1"
                    ScoutPosition.RED_2  -> "Red 2"
                    ScoutPosition.RED_3  -> "Red 3"
                    ScoutPosition.BLUE_1 -> "Blue 1"
                    ScoutPosition.BLUE_2 -> "Blue 2"
                    ScoutPosition.BLUE_3 -> "Blue 3"
                }
            }

            ScoutScreen(
                competition   = deviceConfig.competition.key,
                matchId       = matchId,
                teamNumber    = teamNumber,
                positionLabel = positionLabel,
                scouterName   = scouterName,
                onFinish      = { navController.popBackStack() }
            )
        }

        /* ── DATA ─────────────────────────────────────────────────────────── */
        composable(AppRoutes.DATA) {
            val homeViewModel = remember { HomeViewModel(configStore = configStore) }
            val deviceConfig by homeViewModel.deviceConfig.collectAsState()

            DataScreen(
                competition      = deviceConfig.competition.key,
                onNavigateToHome = {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(AppRoutes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}