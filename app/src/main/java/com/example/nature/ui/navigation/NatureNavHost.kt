package com.example.nature.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nature.R
import com.example.nature.data.ThemeMode
import com.example.nature.ui.catalog.CatalogRoute
import com.example.nature.ui.detail.ObservationDetailRoute
import com.example.nature.ui.favorites.FavoritesRoute
import com.example.nature.ui.settings.SettingsRoute
import com.example.nature.ui.theme.spacing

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
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int
) {
    CATALOG(NatureDestinations.CATALOG, R.string.tab_catalog, R.drawable.ic_list),
    FAVORITES(NatureDestinations.FAVORITES, R.string.tab_favorites, R.drawable.ic_favorite_border)
}

@Composable
fun NatureNavHost(
    isDarkTheme: Boolean,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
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
                NatureBottomBar(
                    currentRoute = currentRoute,
                    onSelect = { destination -> openTab(destination.route) }
                )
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
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = {
                        onThemeModeChange(if (isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK)
                    },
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
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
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

/**
 * Нижня панель на 64 dp (стандартна NavigationBar має фіксовані 80 dp):
 * лінія зверху, без «пігулки»-індикатора, активна вкладка — зелений акцент.
 */
@Composable
private fun NatureBottomBar(
    currentRoute: String?,
    onSelect: (TopLevelDestination) -> Unit
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column {
            HorizontalDivider(
                thickness = MaterialTheme.spacing.border,
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(64.dp)
                    .selectableGroup()
            ) {
                TopLevelDestination.entries.forEach { destination ->
                    val selected = currentRoute == destination.route
                    val color = if (selected) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .selectable(
                                selected = selected,
                                onClick = { onSelect(destination) },
                                role = Role.Tab
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painter = painterResource(destination.icon),
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraSmall))
                        Text(
                            text = stringResource(destination.label),
                            style = MaterialTheme.typography.labelMedium,
                            color = color
                        )
                    }
                }
            }
        }
    }
}
