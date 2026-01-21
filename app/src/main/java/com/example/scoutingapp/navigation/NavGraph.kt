
package com.example.scoutingapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.scoutingapp.data.config.DeviceConfigStore
import com.example.scoutingapp.data.supabase.SupabaseClientProvider
import com.example.scoutingapp.ui.home.HomeScreen
import com.example.scoutingapp.ui.scout.ScoutScreen
import com.example.scoutingapp.ui.home.HomeViewModel
import com.example.scoutingapp.ui.scout.ScoutViewModel

@Composable
fun AppNavGraph(
    startDestination: String = AppRoutes.HOME
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val configStore = DeviceConfigStore(context)
    val supabase = SupabaseClientProvider.client

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        /* ---------------- HOME ---------------- */
        composable(AppRoutes.HOME) {

            val homeViewModel = HomeViewModel(
                supabase = supabase,
                configStore = configStore
            )

            HomeScreen(
                viewModel = homeViewModel,
                onScoutMatch = { matchId, teamNumber ->
                    navController.navigate(
                        "${AppRoutes.SCOUT}/$matchId/$teamNumber"
                    )
                }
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

            val scoutViewModel = ScoutViewModel(
                supabase = supabase,
                config = configStore.configFlow
            )

            ScoutScreen(
                matchId = matchId,
                teamNumber = teamNumber,
                viewModel = scoutViewModel,
                onMatchFinished = {
                    navController.popBackStack()
                }
            )
        }

        /* ---------------- ADMIN (future) ---------------- */
        composable(AppRoutes.ADMIN) {
            // AdminConfigScreen(navController)
        }

        /* ---------------- DATA (future) ---------------- */
        composable(AppRoutes.DATA) {
            // DataScreen()
        }
    }
}
