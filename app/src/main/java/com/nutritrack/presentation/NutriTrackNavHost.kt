package com.nutritrack.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nutritrack.presentation.log.LogScreen
import com.nutritrack.presentation.scanner.ScannerScreen
import com.nutritrack.presentation.search.SearchScreen
import com.nutritrack.presentation.stats.StatsScreen

sealed class Screen(val route: String, val label: String) {
    object Log : Screen("log", "Log")
    object Search : Screen("search", "Search")
    object Scanner : Screen("scanner", "Scan")
    object Stats : Screen("stats", "Stats")
}

@Composable
fun NutriTrackNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomNavItems = listOf(
        Triple(Screen.Log, Icons.Filled.Book, "Log"),
        Triple(Screen.Search, Icons.Filled.Search, "Search"),
        Triple(Screen.Stats, Icons.Filled.BarChart, "Stats"),
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { (screen, icon, label) ->
                    NavigationBarItem(
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Log.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Log.route) {
                LogScreen(
                    onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                    onNavigateToScanner = { navController.navigate(Screen.Scanner.route) }
                )
            }
            composable(Screen.Search.route) {
                SearchScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.Scanner.route) {
                ScannerScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.Stats.route) {
                StatsScreen()
            }
        }
    }
}
