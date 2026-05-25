package com.example.flexdeskapp.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun TasksScreen(windowSizeClass: WindowSizeClass) {
    PlaceholderScreen("Tasks")
}

@Composable
fun KanbanScreen(windowSizeClass: WindowSizeClass) {
    PlaceholderScreen("Kanban")
}

@Composable
fun CalendarScreen(windowSizeClass: WindowSizeClass) {
    PlaceholderScreen("Calendar")
}

@Composable
fun NotesScreen(windowSizeClass: WindowSizeClass) {
    PlaceholderScreen("Notes")
}

@Composable
fun StatsScreen(windowSizeClass: WindowSizeClass) {
    PlaceholderScreen("Stats")
}

@Composable
fun SettingsScreen() {
    PlaceholderScreen("Settings")
}

@Composable
private fun PlaceholderScreen(name: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(name, style = MaterialTheme.typography.headlineMedium)
    }
}
