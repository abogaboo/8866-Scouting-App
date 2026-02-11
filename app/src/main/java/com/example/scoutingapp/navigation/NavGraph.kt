package com.example.scoutingapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.scoutingapp.data.config.DeviceConfigStore
import com.example.scoutingapp.ui.home.HomeScreen
import com.example.scoutingapp.ui.home.HomeViewModel
import com.example.scoutingapp.ui.home.ManualScoutScreen
import com.example.scoutingapp.ui.scout.ScoutScreen
import com.example.scoutingapp.ui.data.DataScreen
import com.example.scoutingapp.ui.setup.SetupScreen
import kotlinx.coroutines.launch


@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val configStore = remember { DeviceConfigStore(context) }
    val scope = rememberCoroutineScope()

    // Check if setup is complete
    val deviceConfig by configStore.configFlow.collectAsState(
        initial = com.example.scoutingapp.data.config.DeviceConfig(
            competition = com.example.scoutingapp.data.config.Competition.DALTON,
            scoutPosition = com.example.scoutingapp.data.config.ScoutPosition.RED_1,
            setupComplete = false
        )
    )

    val startDestination = if (deviceConfig.setupComplete) AppRoutes.HOME else AppRoutes.SETUP

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        /* ---------------- SETUP ---------------- */
        composable(AppRoutes.SETUP) {
            SetupScreen(
                onSetupComplete = { position ->
                    scope.launch {
                        configStore.completeSetup(position)
                        navController.navigate(AppRoutes.HOME) {
                            popUpTo(AppRoutes.SETUP) { inclusive = true }
                        }
                    }
                }
            )
        }

        /* ---------------- HOME ---------------- */
        composable(AppRoutes.HOME) {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.factory(configStore)
            )

            HomeScreen(
                viewModel = homeViewModel,
                onNavigateToData = {
                    navController.navigate(AppRoutes.DATA)
                },
                onNavigateToScout = { competition, matchId, teamNumber, position, scouterName ->
                    navController.navigate(
                        "${AppRoutes.SCOUT}/$competition/$matchId/$teamNumber/$position/$scouterName"
                    )
                },
                onNavigateToManualScout = {
                    navController.navigate(AppRoutes.MANUAL_SCOUT)
                }
            )
        }

        /* ---------------- MANUAL SCOUT ---------------- */
        composable(AppRoutes.MANUAL_SCOUT) {
            ManualScoutScreen(
                configStore = configStore,
                onNavigateToScout = { competition, matchId, teamNumber, position, scouterName ->
                    navController.navigate(
                        "${AppRoutes.SCOUT}/$competition/$matchId/$teamNumber/$position/$scouterName"
                    ) {
                        popUpTo(AppRoutes.HOME) { inclusive = false }
                    }
                },
                onCancel = {
                    navController.popBackStack()
                }
            )
        }

        /* ---------------- SCOUT ---------------- */
        composable(
            route = "${AppRoutes.SCOUT}/{competition}/{matchId}/{teamNumber}/{position}/{scouterName}",
            arguments = listOf(
                navArgument("competition") { type = NavType.StringType },
                navArgument("matchId") { type = NavType.IntType },
                navArgument("teamNumber") { type = NavType.IntType },
                navArgument("position") { type = NavType.StringType },
                navArgument("scouterName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val competition = backStackEntry.arguments!!.getString("competition")!!
            val matchId = backStackEntry.arguments!!.getInt("matchId")
            val teamNumber = backStackEntry.arguments!!.getInt("teamNumber")
            val position = backStackEntry.arguments!!.getString("position")!!
            val scouterName = backStackEntry.arguments!!.getString("scouterName")!!

            ScoutScreen(
                competition = competition,
                matchId = matchId,
                teamNumber = teamNumber,
                positionLabel = position,
                scouterName = scouterName,
                onFinish = {
                    navController.popBackStack(AppRoutes.HOME, inclusive = false)
                }
            )
        }

        /* ---------------- DATA ---------------- */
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
                    // Optional: navigate to scout screen for this team
                    navController.navigate("${AppRoutes.SCOUT}/${competition}/$matchId/$team/$position/Manual")
                }
            )
        }
    }
}