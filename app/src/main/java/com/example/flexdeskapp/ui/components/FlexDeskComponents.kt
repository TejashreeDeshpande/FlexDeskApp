package com.example.flexdeskapp.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flexdeskapp.data.model.*
import com.example.flexdeskapp.ui.theme.*
import java.time.format.DateTimeFormatter

// ────────────────────────────────────────────────────────────────────────────
// FocusTimerCard
// ────────────────────────────────────────────────────────────────────────────

/**
 * Purple gradient card showing the Pomodoro countdown.
 * [compact] = true  → phone single-column layout
 * [compact] = false → tablet/desktop expanded layout with session stats
 */
@Composable
fun FocusTimerCard(
    session: FocusSession,
    timerState: TimerState,
    remainingSeconds: Int,
    onToggleTimer: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val timeString = "%02d:%02d".format(minutes, seconds)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(colors = listOf(FlexPrimary, FlexPrimaryDark)))
            .padding(if (compact) 16.dp else 24.dp)
    ) {
        if (compact) {
            CompactTimerContent(session, timeString, timerState, onToggleTimer)
        } else {
            ExpandedTimerContent(session, timeString, timerState, onToggleTimer)
        }
    }
}

@Composable
private fun CompactTimerContent(
    session: FocusSession,
    timeString: String,
    timerState: TimerState,
    onToggle: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text("Focus Time", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.8f))
            Icon(Icons.Default.ExpandMore, null, tint = Color.White.copy(0.7f), modifier = Modifier.size(20.dp))
        }
        Text(session.title, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.SemiBold)
        Text(
            text = timeString,
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp),
            color = Color.White
        )
        Spacer(Modifier.height(4.dp))
        TimerStartButton(timerState, onToggle)
    }
}

@Composable
private fun ExpandedTimerContent(
    session: FocusSession,
    timeString: String,
    timerState: TimerState,
    onToggle: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text("Focus Time", style = MaterialTheme.typography.titleMedium, color = Color.White.copy(0.8f))
            IconButton(onClick = {}) {
                Icon(Icons.Default.Close, null, tint = Color.White.copy(0.6f), modifier = Modifier.size(18.dp))
            }
        }
        Text(session.title, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
        Text(
            text = timeString,
            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 4.sp),
            color = Color.White
        )
        TimerStartButton(timerState, onToggle)
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            TimerStatItem("Sessions", "${session.sessionsCompleted}/${session.sessionsTarget}")
            TimerStatItem("Today's Goal", "${session.goalCompletedHours.toInt()}/${session.goalHours.toInt()}h")
        }
    }
}

@Composable
private fun TimerStartButton(timerState: TimerState, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White.copy(alpha = 0.2f),
            contentColor   = Color.White
        ),
        shape = RoundedCornerShape(50.dp),
        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 10.dp)
    ) {
        Icon(
            imageVector = if (timerState == TimerState.RUNNING) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = when (timerState) {
                TimerState.RUNNING -> "Pause"
                TimerState.PAUSED  -> "Resume"
                TimerState.FINISHED -> "Reset"
                else               -> "Start"
            },
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun TimerStatItem(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.7f))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = Color.White, fontWeight = FontWeight.SemiBold)
    }
}

// ────────────────────────────────────────────────────────────────────────────
// TaskItem
// ────────────────────────────────────────────────────────────────────────────

@Composable
fun TaskItem(
    task: Task,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Checkbox(
            checked = task.isCompleted,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(checkedColor = FlexPrimary)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                color = if (task.isCompleted)
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                else
                    MaterialTheme.colorScheme.onSurface
            )
            task.dueTime?.let { time ->
                Text(
                    text = time.format(DateTimeFormatter.ofPattern("hh:mm a")),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        CategoryChip(task.category)
    }
}

// ────────────────────────────────────────────────────────────────────────────
// CategoryChip
// ────────────────────────────────────────────────────────────────────────────

@Composable
fun CategoryChip(category: TaskCategory, modifier: Modifier = Modifier) {
    val (bg, textColor) = when (category) {
        TaskCategory.WORK     -> FlexTagWorkBg     to FlexTagWorkText
        TaskCategory.PERSONAL -> FlexTagPersonalBg to FlexTagPersonalText
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = category.name.lowercase().replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ────────────────────────────────────────────────────────────────────────────
// NoteCard
// ────────────────────────────────────────────────────────────────────────────

@Composable
fun NoteCard(note: Note, modifier: Modifier = Modifier) {
    val accentColor = when (note.color) {
        NoteColor.PURPLE  -> FlexNotePurple
        NoteColor.GREEN   -> FlexNoteGreen
        NoteColor.YELLOW  -> FlexNoteYellow
        NoteColor.DEFAULT -> MaterialTheme.colorScheme.outline
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(accentColor)
        )
        Column {
            Text(note.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Text(
                text = note.content,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}

// ────────────────────────────────────────────────────────────────────────────
// SectionHeader
// ────────────────────────────────────────────────────────────────────────────

@Composable
fun SectionHeader(title: String, onSeeAll: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        if (onSeeAll != null) {
            TextButton(onClick = onSeeAll, contentPadding = PaddingValues(0.dp)) {
                Text("See all", style = MaterialTheme.typography.labelMedium, color = FlexPrimary)
            }
        }
    }
}

// ────────────────────────────────────────────────────────────────────────────
// KanbanColumn + KanbanCardItem
// ────────────────────────────────────────────────────────────────────────────

@Composable
fun KanbanColumn(status: KanbanStatus, cards: List<KanbanCard>, modifier: Modifier = Modifier) {
    val label = when (status) {
        KanbanStatus.TODO        -> "To Do"
        KanbanStatus.IN_PROGRESS -> "In Progress"
        KanbanStatus.DONE        -> "Done"
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Column header
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Badge { Text("${cards.size}") }
        }
        // Cards
        cards.forEach { card -> KanbanCardItem(card) }
        // Add button
        TextButton(onClick = {}, contentPadding = PaddingValues(0.dp)) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Add task", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun KanbanCardItem(card: KanbanCard, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(card.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        CategoryChip(category = card.category)
    }
}

// ────────────────────────────────────────────────────────────────────────────
// ProductivityBarChart  (simple canvas-free bar chart using Box)
// ────────────────────────────────────────────────────────────────────────────

@Composable
fun ProductivityBarChart(
    data: List<Pair<String, Float>>,   // day label → hours
    highlightIndex: Int = 1,
    modifier: Modifier = Modifier
) {
    val maxVal = data.maxOfOrNull { it.second }?.coerceAtLeast(1f) ?: 1f
    Row(
        modifier = modifier.height(80.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        data.forEachIndexed { i, (day, hours) ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .fillMaxHeight(hours / maxVal)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        .background(
                            if (i == highlightIndex) FlexPrimary
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                        )
                )
                Spacer(Modifier.height(4.dp))
                Text(day, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
