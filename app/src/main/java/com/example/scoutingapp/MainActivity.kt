package com.example.scoutingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.*
import com.example.scoutingapp.ui.data.DataScreen
import com.example.scoutingapp.ui.scout.ScoutScreen
import com.example.scoutingapp.ui.theme.ScoutingTheme // replace with your theme package
import com.example.scoutingapp.ui.home.HomeScreen

/**
 * Hosts the app's navigation and a Material3 Drawer (sidebar).
 *
 * Drawer items:
 *  - Scout (Home)
 *  - View data (DataScreen for the selected competition)
 *
 * HomeScreen must provide:
 *   - UI to switch competitions (you already have it)
 *   - A "Scout next match" button that calls onScoutNext(...)
 *   - An overflow/side menu button that calls openDrawer()
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ScoutingTheme {
                AppRoot()
            }
        }
    }
}

@Composable
private fun AppRoot() {
    val nav = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // App-scoped "current competition" (can come from Home VM / DeviceConfigStore)
    // If you already store this in a repository or ViewModel, you can lift it out.
    var currentCompetition by remember { mutableStateOf("Albany") }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                DrawerHeader()
                NavigationDrawerItem(
                    label = { Text("Scout") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        nav.navigate("home") {
                            popUpTo(nav.graph.startDestinationId) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
                NavigationDrawerItem(
                    label = { Text("View data") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        nav.navigate("data/${currentCompetition}") {
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    ) {
        // Host all routes
        NavHost(
            navController = nav,
            startDestination = "home",
            modifier = Modifier.fillMaxSize()
        ) {
            // HOME
            composable("home") {
                HomeScreen(
                    competition = currentCompetition,
                    onCompetitionChange = { comp ->
                        currentCompetition = comp
                    },
                    openDrawer = {
                        scope.launch { drawerState.open() }
                    },
                    onScoutNext = { next ->
                        // next should provide all params for the next scheduled match
                        // e.g. competition, matchId, teamNumber, positionLabel ("Red 1"), scouterName
                        nav.navigate(
                            "scout/${next.competition}/${next.matchId}/${next.teamNumber}/${next.positionLabel}/${next.scouterName}"
                        )
                    },
                    onOpenData = {
                        nav.navigate("data/${currentCompetition}")
                    }
                )
            }

            // DATA (read-only)
            composable(
                route = "data/{competition}",
                arguments = listOf(navArgument("competition") { type = NavType.StringType })
            ) { backStack ->
                val comp = backStack.arguments?.getString("competition") ?: currentCompetition
                // Keep our app-level competition in sync if user deep-links here
                LaunchedEffect(comp) { currentCompetition = comp }

                DataScreen(
                    competition = comp,
                    onTeamOpen = { matchId, position, teamNumber ->
                        // Optional: jump from detail to scout (manual viewing)
                        nav.navigate("scout/$comp/$matchId/$teamNumber/$position/Unknown")
                    }
                )
            }

            // SCOUT
            composable(
                route = "scout/{competition}/{matchId}/{teamNumber}/{positionLabel}/{scouterName}",
                arguments = listOf(
                    navArgument("competition") { type = NavType.StringType },
                    navArgument("matchId") { type = NavType.IntType },
                    navArgument("teamNumber") { type = NavType.IntType },
                    navArgument("positionLabel") { type = NavType.StringType },
                    navArgument("scouterName") { type = NavType.StringType }
                )
            ) { backStack ->
                val comp = backStack.arguments?.getString("competition") ?: currentCompetition
                val matchId = backStack.arguments?.getInt("matchId") ?: 0
                val teamNumber = backStack.arguments?.getInt("teamNumber") ?: 0
                val positionLabel = backStack.arguments?.getString("positionLabel") ?: "Red 1"
                val scouterName = backStack.arguments?.getString("scouterName") ?: "Unknown"

                // Keep current competition in sync
                LaunchedEffect(comp) { currentCompetition = comp }

                ScoutScreen(
                    competition = comp,
                    matchId = matchId,
                    teamNumber = teamNumber,
                    positionLabel = positionLabel,
                    scouterName = scouterName,
                    onFinish = {
                        // After submitting, navigate back to Home or Data
                        nav.popBackStack()
                    }
                )
            }
        }
    }
}

@Composable
private fun DrawerHeader() {
    Surface(tonalElevation = 1.dp) {
        Text(
            text = "Menu",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(16.dp)
        )
    }
}

/**
 * Helper DTO you can use from HomeScreen when the user presses "Scout next match".
 *
 * Example usage inside HomeScreen's VM:
 *   onScoutNext(
 *      NextMatchArgs(
 *          competition = selectedComp,
 *          matchId = nextMatch.id,
 *          teamNumber = nextMatch.red1Team,  // depends on this device's position
 *          positionLabel = "Red 1",
 *          scouterName = assignedScouter
 *      )
 *   )
 */
data class NextMatchArgs(
    val competition: String,
    val matchId: Int,
    val teamNumber: Int,
    val positionLabel: String,
    val scouterName: String
)
``