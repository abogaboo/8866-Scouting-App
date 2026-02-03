package com.example.scoutingapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.scoutingapp.data.config.DeviceConfigStore
import com.example.scoutingapp.data.supabase.SupabaseClientProvider
import com.example.scoutingapp.ui.home.HomeScreen
import com.example.scoutingapp.ui.scout.ScoutScreen
import com.example.scoutingapp.ui.home.HomeViewModel
import com.example.scoutingapp.ui.scout.ScoutViewModel
import com.example.scoutingapp.ui.roster.RosterViewModel
import com.example.scoutingapp.ui.roster.RosterScreen
import com.example.scoutingapp.ui.data.DataScreen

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
                onNavigateToRoster = { navController.navigate(AppRoutes.ROSTER) }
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

            val competition = "DALTON"
            val positionLabel = "Red 1"
            val scouterName = "Scouter"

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

        /* ---------------- ROSTER ---------------- */
        composable(AppRoutes.ROSTER) {
            val vm = remember {
                RosterViewModel(
                    supabase = supabase,
                    configStore = configStore
                )
            }

            RosterScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }

        /* ---------------- DATA ---------------- */
        composable(AppRoutes.DATA) {
            val competition = "DALTON" // TODO: Get from config store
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