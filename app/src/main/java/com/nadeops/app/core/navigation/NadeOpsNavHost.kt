package com.nadeops.app.core.navigation

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nadeops.app.ui.components.FavoritesRoute
import com.nadeops.app.ui.components.PracticeRoute
import com.nadeops.app.ui.components.RecentsRoute
import com.nadeops.app.ui.components.SettingsRoute
import com.nadeops.app.ui.editor.UtilityEditorRoute
import com.nadeops.app.ui.home.HomeRoute
import com.nadeops.app.ui.home.MapRoute
import com.nadeops.app.ui.utilities.ExecutePackDetailRoute
import com.nadeops.app.ui.utilities.UtilityDetailRoute
import com.nadeops.app.ui.utilities.UtilityListRoute

@Composable
fun NadeOpsNavHost(
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = NadeOpsDestinations.topLevel.any { destination ->
        currentDestination?.hierarchy?.any { it.route == destination.route } == true
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NadeOpsDestinations.topLevel.forEach { destination ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == destination.route
                        } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { androidx.compose.material3.Icon(destination.icon, contentDescription = destination.label) },
                            label = { androidx.compose.material3.Text(destination.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NadeOpsDestinations.HOME,
        ) {
            composable(NadeOpsDestinations.HOME) {
                HomeRoute(
                    paddingValues = innerPadding,
                    onOpenMap = { navController.navigate(NadeOpsDestinations.map(it)) },
                    onOpenCreateUtility = { navController.navigate(NadeOpsDestinations.CREATE_UTILITY) },
                )
            }
            composable(NadeOpsDestinations.FAVORITES) {
                FavoritesRoute(
                    paddingValues = innerPadding,
                    onOpenUtility = { navController.navigate(NadeOpsDestinations.detail(it)) },
                )
            }
            composable(NadeOpsDestinations.PRACTICE) {
                PracticeRoute(
                    paddingValues = innerPadding,
                    onOpenUtility = { navController.navigate(NadeOpsDestinations.detail(it)) },
                )
            }
            composable(NadeOpsDestinations.RECENTS) {
                RecentsRoute(
                    paddingValues = innerPadding,
                    onOpenUtility = { navController.navigate(NadeOpsDestinations.detail(it)) },
                )
            }
            composable(NadeOpsDestinations.SETTINGS) {
                SettingsRoute(
                    paddingValues = innerPadding,
                )
            }
            composable(
                route = NadeOpsDestinations.MAP_ROUTE,
                arguments = listOf(navArgument("mapId") { type = NavType.StringType }),
            ) { backStackEntry ->
                MapRoute(
                    paddingValues = innerPadding,
                    onBack = { navController.popBackStack() },
                    onOpenCategory = { category ->
                        val mapId = requireNotNull(backStackEntry.arguments?.getString("mapId"))
                        navController.navigate(NadeOpsDestinations.utilities(mapId, category, null))
                    },
                )
            }
            composable(
                route = NadeOpsDestinations.UTILITIES_ROUTE,
                arguments = listOf(
                    navArgument("mapId") { type = NavType.StringType },
                    navArgument("category") { type = NavType.StringType },
                    navArgument("side") { type = NavType.StringType },
                ),
            ) {
                UtilityListRoute(
                    paddingValues = innerPadding,
                    onBack = { navController.popBackStack() },
                    onOpenUtility = { navController.navigate(NadeOpsDestinations.detail(it)) },
                )
            }
            composable(
                route = NadeOpsDestinations.DETAIL_ROUTE,
                arguments = listOf(navArgument("utilityId") { type = NavType.StringType }),
            ) {
                UtilityDetailRoute(
                    paddingValues = innerPadding,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(NadeOpsDestinations.CREATE_UTILITY) {
                UtilityEditorRoute(
                    paddingValues = innerPadding,
                    onBack = { navController.popBackStack() },
                    onSaved = { utilityId ->
                        navController.navigate(NadeOpsDestinations.detail(utilityId))
                    },
                )
            }
            composable(
                route = NadeOpsDestinations.EXECUTE_PACK_ROUTE,
                arguments = listOf(navArgument("packId") { type = NavType.StringType }),
            ) {
                ExecutePackDetailRoute(
                    paddingValues = innerPadding,
                    onBack = { navController.popBackStack() },
                    onOpenUtility = { navController.navigate(NadeOpsDestinations.detail(it)) },
                )
            }
        }
    }
}

@Composable
fun RootLoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}
