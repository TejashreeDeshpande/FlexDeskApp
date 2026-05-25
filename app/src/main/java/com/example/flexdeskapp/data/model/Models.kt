package com.example.flexdeskapp.data.model

import java.time.LocalTime

data class Subtask(
    val id: String,
    val title: String,
    val isCompleted: Boolean
)

data class Task(
    val id: String,
    val title: String,
    val isCompleted: Boolean,
    val dueTime: LocalTime? = null,
    val category: TaskCategory,
    val subtasks: List<Subtask> = emptyList()
)

data class Note(
    val id: String,
    val title: String,
    val content: String,
    val color: NoteColor = NoteColor.DEFAULT
)

data class CalendarEvent(
    val id: String,
    val title: String,
    val startTime: LocalTime,
    val durationHours: Float
)

data class FocusSession(
    val title: String,
    val sessionsCompleted: Int,
    val sessionsTarget: Int,
    val goalCompletedHours: Float,
    val goalHours: Float
)

data class DailyStats(
    val day: String,
    val focusHours: Float
)

data class ProductivityStats(
    val focusTimeHours: Float,
    val focusTimeTrend: Float,
    val tasksCompleted: Int,
    val tasksCompletedTrend: Float,
    val productivityScore: Int,
    val productivityScoreTrend: Float,
    val weeklyData: List<DailyStats>
)

data class KanbanCard(
    val id: String,
    val title: String,
    val category: TaskCategory
)

enum class TaskCategory { WORK, PERSONAL }

enum class NoteColor { PURPLE, GREEN, YELLOW, DEFAULT }

enum class KanbanStatus { TODO, IN_PROGRESS, DONE }

enum class TimerState { IDLE, RUNNING, PAUSED, FINISHED }
