package com.example.flexdeskapp.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.flexdeskapp.ui.screens.*

/**
 * Root adaptive navigation scaffold.
 *
 * [NavigationSuiteScaffold] automatically switches between three navigation
 * components based on the [layoutType] we derive from [WindowSizeClass]:
 *
 * - Compact width  → [NavigationSuiteType.NavigationBar]   (bottom bar)
 * - Medium width   → [NavigationSuiteType.NavigationRail]  (side rail)
 * - Expanded width + tall → [NavigationSuiteType.NavigationDrawer] (persistent drawer)
 * - Expanded width + short (landscape tablet) → [NavigationSuiteType.NavigationRail]
 */
@Composable
fun FlexDeskAdaptiveNavigation(
    windowSizeClass: WindowSizeClass,
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    var currentDestination by remember {
        mutableStateOf<FlexDeskDestination>(FlexDeskDestination.Dashboard)
    }

    val navSuiteType = when {
        windowSizeClass.widthSizeClass == WindowWidthSizeClass.Compact ->
            NavigationSuiteType.NavigationBar

        windowSizeClass.widthSizeClass == WindowWidthSizeClass.Medium ->
            NavigationSuiteType.NavigationRail

        // Expanded width but compact height = landscape tablet → use rail
        windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded &&
                windowSizeClass.heightSizeClass == WindowHeightSizeClass.Compact ->
            NavigationSuiteType.NavigationRail

        // Expanded width + normal/expanded height → full persistent drawer
        else -> NavigationSuiteType.NavigationDrawer
    }

    NavigationSuiteScaffold(
        modifier = modifier,
        layoutType = navSuiteType,
        navigationSuiteItems = {
            allDestinations.forEach { destination ->
                item(
                    icon = {
                        Icon(
                            imageVector = if (currentDestination == destination)
                                destination.selectedIcon
                            else
                                destination.unselectedIcon,
                            contentDescription = destination.label
                        )
                    },
                    label = { Text(destination.label) },
                    selected = currentDestination == destination,
                    onClick = {
                        if (currentDestination != destination) {
                            currentDestination = destination
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) {
        FlexDeskNavHost(
            navController = navController,
            windowSizeClass = windowSizeClass
        )
    }
}

/**
 * [NavHost] wiring each route to its screen composable.
 * Every screen receives [WindowSizeClass] so it can adapt its own layout.
 */
@Composable
fun FlexDeskNavHost(
    navController: NavHostController,
    windowSizeClass: WindowSizeClass
) {
    NavHost(
        navController = navController,
        startDestination = FlexDeskDestination.Dashboard.route
    ) {
        composable(FlexDeskDestination.Dashboard.route) {
            DashboardScreen(windowSizeClass = windowSizeClass)
        }
        composable(FlexDeskDestination.Tasks.route) {
            TasksScreen(windowSizeClass = windowSizeClass)
        }
        composable(FlexDeskDestination.Kanban.route) {
            KanbanScreen(windowSizeClass = windowSizeClass)
        }
        composable(FlexDeskDestination.Calendar.route) {
            CalendarScreen(windowSizeClass = windowSizeClass)
        }
        composable(FlexDeskDestination.Notes.route) {
            NotesScreen(windowSizeClass = windowSizeClass)
        }
        composable(FlexDeskDestination.Stats.route) {
            StatsScreen(windowSizeClass = windowSizeClass)
        }
        composable(FlexDeskDestination.Settings.route) {
            SettingsScreen()
        }
    }
}
