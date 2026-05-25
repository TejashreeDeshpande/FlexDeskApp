package com.example.flexdeskapp.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.flexdeskapp.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalTime

class DashboardViewModel : ViewModel() {

    private val _tasks = MutableStateFlow(sampleTasks())
    val tasks: StateFlow<List<Task>> = _tasks

    private val _notes = MutableStateFlow(sampleNotes())
    val notes: StateFlow<List<Note>> = _notes

    private val _events = MutableStateFlow(sampleEvents())
    val events: StateFlow<List<CalendarEvent>> = _events

    private val _focusSession = MutableStateFlow(
        FocusSession(
            title = "Deep Work — Product Spec",
            sessionsCompleted = 2,
            sessionsTarget = 4,
            goalCompletedHours = 1.5f,
            goalHours = 3f
        )
    )
    val focusSession: StateFlow<FocusSession> = _focusSession

    private val _stats = MutableStateFlow(sampleStats())
    val stats: StateFlow<ProductivityStats> = _stats

    private val _timerState = mutableStateOf(TimerState.IDLE)
    val timerState: State<TimerState> = _timerState

    private val _remainingSeconds = mutableIntStateOf(25 * 60)
    val remainingSeconds: State<Int> = _remainingSeconds

    fun toggleTimer() {
        _timerState.value = when (_timerState.value) {
            TimerState.IDLE, TimerState.PAUSED -> TimerState.RUNNING
            TimerState.RUNNING -> TimerState.PAUSED
            TimerState.FINISHED -> {
                _remainingSeconds.intValue = 25 * 60
                TimerState.IDLE
            }
        }
    }

    fun toggleTask(id: String) {
        _tasks.value = _tasks.value.map { task ->
            if (task.id == id) task.copy(isCompleted = !task.isCompleted) else task
        }
    }

    private fun sampleTasks() = listOf(
        Task("1", "Review product spec document", false, LocalTime.of(10, 0), TaskCategory.WORK),
        Task("2", "Team standup call", false, LocalTime.of(11, 30), TaskCategory.WORK),
        Task(
            "3", "Update Figma mockups", false, LocalTime.of(14, 0), TaskCategory.WORK,
            subtasks = listOf(
                Subtask("3a", "Homepage redesign", true),
                Subtask("3b", "Dashboard wireframe", false)
            )
        ),
        Task("4", "Gym session", false, LocalTime.of(18, 0), TaskCategory.PERSONAL),
        Task("5", "Read chapter 5", false, null, TaskCategory.PERSONAL),
    )

    private fun sampleNotes() = listOf(
        Note("1", "Meeting notes", "Q3 roadmap — focus on mobile-first features and perf improvements.", NoteColor.PURPLE),
        Note("2", "Ideas backlog", "Dark mode, offline support, widget integration.", NoteColor.GREEN),
        Note("3", "Shopping list", "Groceries for the week.", NoteColor.YELLOW),
    )

    private fun sampleEvents() = listOf(
        CalendarEvent("1", "Standup", LocalTime.of(9, 0), 0.5f),
        CalendarEvent("2", "Design review", LocalTime.of(11, 0), 1f),
        CalendarEvent("3", "1:1 with manager", LocalTime.of(14, 30), 0.5f),
    )

    private fun sampleStats() = ProductivityStats(
        focusTimeHours = 4.5f,
        focusTimeTrend = 12f,
        tasksCompleted = 18,
        tasksCompletedTrend = 8f,
        productivityScore = 87,
        productivityScoreTrend = 5f,
        weeklyData = listOf(
            DailyStats("Mon", 3f),
            DailyStats("Tue", 4.5f),
            DailyStats("Wed", 2f),
            DailyStats("Thu", 5f),
            DailyStats("Fri", 3.5f),
            DailyStats("Sat", 1f),
            DailyStats("Sun", 0.5f),
        )
    )
}
