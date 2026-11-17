package com.example.nature.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nature.R
import com.example.nature.ui.catalog.CatalogRoute
import com.example.nature.ui.detail.ObservationDetailRoute
import com.example.nature.ui.favorites.FavoritesRoute
import com.example.nature.ui.settings.SettingsRoute

object NatureDestinations {
    const val CATALOG = "catalog"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
    const val OBSERVATION_ID = "observationId"
    const val DETAIL = "observation/{$OBSERVATION_ID}"

    fun detail(observationId: Long): String = "observation/$observationId"
}

enum class TopLevelDestination(
    val route: String,
    @StringRes val label: Int,
    @DrawableRes val icon: Int
) {
    CATALOG(NatureDestinations.CATALOG, R.string.tab_catalog, R.drawable.ic_list),
    FAVORITES(NatureDestinations.FAVORITES, R.string.tab_favorites, R.drawable.ic_favorite)
}

@Composable
fun NatureNavHost(
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    fun openTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (TopLevelDestination.entries.any { it.route == currentRoute }) {
                NavigationBar {
                    TopLevelDestination.entries.forEach { destination ->
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = { openTab(destination.route) },
                            icon = {
                                Icon(
                                    painter = painterResource(destination.icon),
                                    contentDescription = null
                                )
                            },
                            label = { Text(stringResource(destination.label)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NatureDestinations.CATALOG,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(NatureDestinations.CATALOG) {
                CatalogRoute(
                    onItemClick = { id -> navController.navigate(NatureDestinations.detail(id)) },
                    onSettingsClick = { navController.navigate(NatureDestinations.SETTINGS) },
                    onFavoritesClick = { openTab(NatureDestinations.FAVORITES) }
                )
            }
            composable(NatureDestinations.FAVORITES) {
                FavoritesRoute(
                    onItemClick = { id -> navController.navigate(NatureDestinations.detail(id)) },
                    onBrowseCatalog = { openTab(NatureDestinations.CATALOG) }
                )
            }
            composable(NatureDestinations.SETTINGS) {
                SettingsRoute(
                    onBackClick = { navController.navigateUp() }
                )
            }
            composable(
                route = NatureDestinations.DETAIL,
                arguments = listOf(
                    navArgument(NatureDestinations.OBSERVATION_ID) { type = NavType.LongType }
                )
            ) {
                ObservationDetailRoute(
                    onBackClick = { navController.navigateUp() }
                )
            }
        }
    }
}
