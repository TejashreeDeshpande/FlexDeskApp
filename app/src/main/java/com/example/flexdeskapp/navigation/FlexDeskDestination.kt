package com.example.flexdeskapp.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class FlexDeskDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Dashboard : FlexDeskDestination("dashboard", "Dashboard", Icons.Filled.Home, Icons.Filled.Home)
    object Tasks     : FlexDeskDestination("tasks",     "Tasks",     Icons.Filled.List, Icons.Filled.List)
    object Kanban    : FlexDeskDestination("kanban",    "Kanban",    Icons.Filled.GridView, Icons.Filled.GridView)
    object Calendar  : FlexDeskDestination("calendar",  "Calendar",  Icons.Filled.DateRange, Icons.Filled.DateRange)
    object Notes     : FlexDeskDestination("notes",     "Notes",     Icons.Filled.Edit, Icons.Filled.Edit)
    object Stats     : FlexDeskDestination("stats",     "Stats",     Icons.Filled.ShowChart, Icons.Filled.ShowChart)
    object Settings  : FlexDeskDestination("settings",  "Settings",  Icons.Filled.Settings, Icons.Filled.Settings)
}

val allDestinations: List<FlexDeskDestination> = listOf(
    FlexDeskDestination.Dashboard,
    FlexDeskDestination.Tasks,
    FlexDeskDestination.Kanban,
    FlexDeskDestination.Calendar,
    FlexDeskDestination.Notes,
    FlexDeskDestination.Stats,
    FlexDeskDestination.Settings
)
