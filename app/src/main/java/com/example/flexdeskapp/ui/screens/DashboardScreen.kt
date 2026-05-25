package com.example.flexdeskapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import com.example.flexdeskapp.ui.theme.FlexDeskAppTheme
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flexdeskapp.data.model.*
import com.example.flexdeskapp.ui.components.*
import com.example.flexdeskapp.ui.theme.FlexPrimary
import com.example.flexdeskapp.ui.viewmodel.DashboardViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Dashboard — the app's home screen.
 *
 * Delegates to one of three layout variants based on the current
 * [WindowSizeClass], matching the mockup:
 *
 *  • Compact  → [DashboardPhone]   — single-column, scrollable
 *  • Medium   → [DashboardTablet]  — two-pane split
 *  • Expanded → [DashboardDesktop] — three-column grid
 */
@Composable
fun DashboardScreen(
    windowSizeClass: WindowSizeClass,
    viewModel: DashboardViewModel = viewModel()
) {
    val tasks        by viewModel.tasks.collectAsStateWithLifecycle()
    val notes        by viewModel.notes.collectAsStateWithLifecycle()
    val events       by viewModel.events.collectAsStateWithLifecycle()
    val focusSession by viewModel.focusSession.collectAsStateWithLifecycle()
    val stats        by viewModel.stats.collectAsStateWithLifecycle()
    val timerState   by viewModel.timerState
    val remaining    by viewModel.remainingSeconds

    when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.Compact -> DashboardPhone(
            tasks, notes, focusSession, timerState, remaining, viewModel::toggleTimer, viewModel::toggleTask
        )
        WindowWidthSizeClass.Medium  -> DashboardTablet(
            tasks, notes, events, focusSession, timerState, remaining, viewModel::toggleTimer, viewModel::toggleTask
        )
        else                         -> DashboardDesktop(
            tasks, notes, events, stats, focusSession, timerState, remaining, viewModel::toggleTimer, viewModel::toggleTask
        )
    }
}

// ── Phone layout — compact, single column ────────────────────────────────────

@Composable
private fun DashboardPhone(
    tasks: List<Task>,
    notes: List<Note>,
    focusSession: FocusSession,
    timerState: TimerState,
    remaining: Int,
    onToggleTimer: () -> Unit,
    onToggleTask: (String) -> Unit
) {
    val today = LocalDate.now()
    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── Header
        item {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.Top) {
                Column {
                    Text(
                        "Good morning, T 🌤",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        today.format(DateTimeFormatter.ofPattern("MMM d, yyyy")),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    IconButton(onClick = {}) { Icon(Icons.Default.Notifications, null) }
                    IconButton(onClick = {}) { Icon(Icons.Default.AccountCircle, null) }
                }
            }
        }
        // ── Focus Timer
        item {
            FocusTimerCard(
                session = focusSession,
                timerState = timerState,
                remainingSeconds = remaining,
                onToggleTimer = onToggleTimer,
                modifier = Modifier.fillMaxWidth(),
                compact = true
            )
        }
        // ── Today's Tasks
        item { SectionHeader(title = "Today's Tasks", onSeeAll = {}) }
        items(tasks.take(4), key = { it.id }) { task ->
            TaskItem(task = task, onToggle = { onToggleTask(task.id) })
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
        // ── Notes Preview
        item { SectionHeader(title = "Notes Preview", onSeeAll = {}) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                notes.take(2).forEach { NoteCard(note = it) }
            }
        }
        item { Spacer(Modifier.height(88.dp)) }  // bottom nav bar breathing room
    }
}

// ── Tablet layout — two pane ─────────────────────────────────────────────────

@Composable
private fun DashboardTablet(
    tasks: List<Task>,
    notes: List<Note>,
    events: List<CalendarEvent>,
    focusSession: FocusSession,
    timerState: TimerState,
    remaining: Int,
    onToggleTimer: () -> Unit,
    onToggleTask: (String) -> Unit
) {
    Row(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Left pane — task list
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            item {
                Text("My Tasks", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                TaskFilterChips()
                Spacer(Modifier.height(8.dp))
            }
            items(tasks, key = { it.id }) { task ->
                TaskItem(task = task, onToggle = { onToggleTask(task.id) })
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
        // Right pane — task detail + notes
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                tasks.firstOrNull()?.let { task ->
                    TaskDetailCard(task = task, onToggleSubtask = { _, _ -> })
                }
            }
            item { SectionHeader("Notes") }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    notes.take(3).forEach { NoteCard(note = it) }
                }
            }
        }
    }
}

// ── Desktop layout — three column grid ───────────────────────────────────────

@Composable
private fun DashboardDesktop(
    tasks: List<Task>,
    notes: List<Note>,
    events: List<CalendarEvent>,
    stats: ProductivityStats,
    focusSession: FocusSession,
    timerState: TimerState,
    remaining: Int,
    onToggleTimer: () -> Unit,
    onToggleTask: (String) -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // ── Top bar
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text("Dashboard", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = "", onValueChange = {},
                    placeholder = { Text("Search anything...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true,
                    modifier = Modifier.width(260.dp)
                )
                IconButton(onClick = {}) { Icon(Icons.Default.Notifications, null) }
                IconButton(onClick = {}) { Icon(Icons.Default.AccountCircle, null) }
            }
        }

        // ── Three-column body
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {

            // Col 1 — Focus + Schedule
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    FocusTimerCard(
                        session = focusSession,
                        timerState = timerState,
                        remainingSeconds = remaining,
                        onToggleTimer = onToggleTimer,
                        modifier = Modifier.fillMaxWidth(),
                        compact = false
                    )
                }
                item { DesktopScheduleCard(events) }
            }

            // Col 2 — Kanban overview + Productivity chart
            LazyColumn(Modifier.weight(2f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text("Tasks Kanban", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        TextButton(onClick = {}) { Text("See all") }
                    }
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        KanbanStatus.values().forEach { status ->
                            Box(Modifier.weight(1f)) {
                                MiniKanbanSummary(status)
                            }
                        }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Text("Productivity", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("This Week", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            ProductivityBarChart(
                                data = stats.weeklyData.map { it.day to it.focusHours },
                                highlightIndex = 1,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                item { DesktopQuickStats(stats) }
            }

            // Col 3 — Notes
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text("Notes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        TextButton(onClick = {}) { Text("See all") }
                    }
                }
                items(notes, key = { it.id }) { NoteCard(note = it) }
            }
        }
    }
}

// ── Shared sub-composables ────────────────────────────────────────────────────

@Composable
internal fun TaskFilterChips() {
    val filters = listOf("All", "Today", "Tomorrow", "Upcoming")
    var selected by remember { mutableIntStateOf(0) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        filters.forEachIndexed { i, label ->
            FilterChip(selected = selected == i, onClick = { selected = i }, label = { Text(label) })
        }
    }
}

@Composable
internal fun TaskDetailCard(task: Task, onToggleSubtask: (String, String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text(task.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                CategoryChip(task.category)
            }
            if (task.subtasks.isNotEmpty()) {
                Text("Subtasks", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                task.subtasks.forEach { sub ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Checkbox(checked = sub.isCompleted, onCheckedChange = { onToggleSubtask(task.id, sub.id) })
                        Text(sub.title, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add subtask")
            }
        }
    }
}

@Composable
private fun DesktopScheduleCard(events: List<CalendarEvent>) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Today's Schedule", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            events.forEach { event ->
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text(
                        event.startTime.format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a")),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(event.title, Modifier.weight(1f).padding(horizontal = 8.dp), style = MaterialTheme.typography.bodyMedium)
                    Text("${event.durationHours}h", style = MaterialTheme.typography.labelSmall)
                }
            }
            OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add event")
            }
        }
    }
}

@Composable
private fun MiniKanbanSummary(status: KanbanStatus) {
    val (label, count) = when (status) {
        KanbanStatus.TODO        -> "To Do"        to 3
        KanbanStatus.IN_PROGRESS -> "In Progress"  to 2
        KanbanStatus.DONE        -> "Done"          to 3
    }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Badge { Text("$count") }
            }
            Text("$count tasks", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DesktopQuickStats(stats: ProductivityStats) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text("Quick Stats", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text("This Week", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            QuickStatRow("Focus Time", "${stats.focusTimeHours}h", "+${stats.focusTimeTrend}%", MaterialTheme.colorScheme.primary)
            QuickStatRow("Tasks Completed", "${stats.tasksCompleted}", "+${stats.tasksCompletedTrend}%", MaterialTheme.colorScheme.secondary)
            QuickStatRow("Productivity Score", "${stats.productivityScore}", "+${stats.productivityScoreTrend}%", MaterialTheme.colorScheme.tertiary)
        }
    }
}

@Composable
private fun QuickStatRow(label: String, value: String, trend: String, accentColor: androidx.compose.ui.graphics.Color) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accentColor)
            Text(trend, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Preview(showBackground = true, widthDp = 400, heightDp = 800)
@Composable
fun DashboardPhonePreview() {
    FlexDeskAppTheme {
        DashboardScreen(
            windowSizeClass = WindowSizeClass.calculateFromSize(
                androidx.compose.ui.unit.DpSize(400.dp, 800.dp)
            )
        )
    }
}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Preview(showBackground = true, widthDp = 700, heightDp = 1000)
@Composable
fun DashboardTabletPreview() {
    FlexDeskAppTheme {
        DashboardScreen(
            windowSizeClass = WindowSizeClass.calculateFromSize(
                androidx.compose.ui.unit.DpSize(700.dp, 1000.dp)
            )
        )
    }
}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Preview(showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
fun DashboardDesktopPreview() {
    FlexDeskAppTheme {
        DashboardScreen(
            windowSizeClass = WindowSizeClass.calculateFromSize(
                androidx.compose.ui.unit.DpSize(1280.dp, 800.dp)
            )
        )
    }
}
