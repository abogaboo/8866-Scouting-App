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
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.factory(configStore, supabase)
            )

            HomeScreen(
                viewModel = homeViewModel,
                onScoutNextMatch = {
                    homeViewModel.scoutNextMatch { matchId, teamNumber, position, scouterName, competition ->
                        navController.navigate("${AppRoutes.SCOUT}/$competition/$matchId/$teamNumber/$position/$scouterName")
                    }
                },
                onScoutManually = {
                    // Dialog is shown in HomeScreen
                },
                onNavigateToData = { navController.navigate(AppRoutes.DATA) },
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
                    navController.popBackStack()
                }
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