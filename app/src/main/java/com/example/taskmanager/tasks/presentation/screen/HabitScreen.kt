package com.example.taskmanager.tasks.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanager.tasks.domain.model.Habit
import com.example.taskmanager.tasks.presentation.state.todayFlow
import com.example.taskmanager.tasks.presentation.viewmodel.HabitViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val habitPalette = listOf(
    0xFF4F8A68, 0xFF6B91C9, 0xFFD58A55, 0xFFB66F8D,
    0xFF8E7CC3, 0xFF4C9A9A, 0xFFB18A45, 0xFF708090
)

@Composable
fun HabitScreen(viewModel: HabitViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val today by remember { todayFlow() }.collectAsStateWithLifecycle(LocalDate.now())
    val todayEpoch = today.toEpochDay()
    val completionsByHabit = remember(state.completions) {
        state.completions.groupBy { it.habitId }.mapValues { (_, rows) -> rows.map { it.dateEpochDay }.toSet() }
    }
    val doneToday = state.completions.count { it.dateEpochDay == todayEpoch }
    val weekStart = today.minusDays(6)
    val checkInsThisWeek = state.completions.count { it.dateEpochDay in weekStart.toEpochDay()..todayEpoch }
    var editorOpen by rememberSaveable { mutableStateOf(false) }
    var editingHabitId by rememberSaveable { mutableStateOf<Long?>(null) }
    val editingHabit = state.habits.firstOrNull { it.id == editingHabitId }
    var analyticsHabit by remember { mutableStateOf<Habit?>(null) }
    var habitToDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { editingHabitId = null; editorOpen = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("New habit") }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Spacer(Modifier.height(4.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Habits", style = MaterialTheme.typography.headlineLarge)
                Text(today.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.ENGLISH)), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Your consistency", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("A little progress every day adds up.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f))
                        }
                        Text("${if (state.habits.isEmpty()) 0 else doneToday * 100 / state.habits.size}%", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    }
                    val progress = if (state.habits.isEmpty()) 0f else doneToday.toFloat() / state.habits.size
                    Box(
                        Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f))
                    ) {
                        Box(
                            Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(8.dp)
                                .clip(CircleShape).background(MaterialTheme.colorScheme.primary)
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("$doneToday of ${state.habits.size} completed today", style = MaterialTheme.typography.labelMedium)
                        Text("$checkInsThisWeek check-ins this week", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                HabitSummary("Active habits", state.habits.size.toString(), Modifier.weight(1f))
                HabitSummary("Total check-ins", state.completions.size.toString(), Modifier.weight(1f))
                HabitSummary("Done today", "$doneToday/${state.habits.size}", Modifier.weight(1f))
            }

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Your routine", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("${state.habits.size} habits", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            if (state.habits.isEmpty()) {
                Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.LocalFireDepartment, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                        Text("Start with one small habit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Create a routine, check in each day, and watch your streak grow.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                state.habits.forEach { habit ->
                    HabitCard(
                        habit = habit,
                        completedDays = completionsByHabit[habit.id].orEmpty(),
                        today = today,
                        onToggleDay = { day, checked -> viewModel.setDoneToday(habit.id, checked, day.toEpochDay()) },
                        onEdit = { editingHabitId = habit.id; editorOpen = true },
                        onDelete = { habitToDeleteId = habit.id },
                        onAnalytics = { analyticsHabit = habit }
                    )
                }
            }
            Spacer(Modifier.height(92.dp))
        }
    }

    if (editorOpen && (editingHabitId == null || editingHabit != null)) {
        HabitEditorDialog(
            habit = editingHabit,
            onDismiss = { editorOpen = false; editingHabitId = null },
            onSave = { title, description, color ->
                viewModel.save(editingHabit?.id, title, description, color)
                editorOpen = false
                editingHabitId = null
            }
        )
    }

    analyticsHabit?.let { habit ->
        HabitAnalyticsDialog(
            habit = habit,
            completedDays = completionsByHabit[habit.id].orEmpty(),
            today = today,
            onDismiss = { analyticsHabit = null }
        )
    }
    habitToDeleteId?.let { id ->
        AlertDialog(
            onDismissRequest = { habitToDeleteId = null },
            title = { Text("Delete habit?") },
            text = { Text("Its check-in history will also be deleted.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(id)
                    habitToDeleteId = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { habitToDeleteId = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun HabitCard(
    habit: Habit,
    completedDays: Set<Long>,
    today: LocalDate,
    onToggleDay: (LocalDate, Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAnalytics: () -> Unit
) {
    val todayDone = today.toEpochDay() in completedDays
    val streak = currentStreak(completedDays, today.toEpochDay())
    val best = bestStreak(completedDays)
    val days = (6 downTo 0).map { today.minusDays(it.toLong()) }
    val accent = Color(habit.colorArgb)

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onAnalytics),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = if (todayDone) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(accent), contentAlignment = Alignment.Center) {
                    Text(habit.title.take(1).uppercase(Locale.ENGLISH), color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(habit.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                    if (habit.description.isNotBlank()) Text(habit.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
                IconButton(onClick = onAnalytics) { Icon(Icons.Default.Analytics, "Habit analytics") }
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Edit habit") }
                IconButton(onClick = onDelete) { Icon(Icons.Default.DeleteOutline, "Delete habit", tint = MaterialTheme.colorScheme.error) }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                HabitPill(Icons.Default.LocalFireDepartment, "$streak day streak", MaterialTheme.colorScheme.tertiaryContainer)
                HabitPill(Icons.Default.Check, "Best $best", MaterialTheme.colorScheme.secondaryContainer)
                HabitPill(Icons.Default.CheckCircle, "${completedDays.size} done", MaterialTheme.colorScheme.primaryContainer)
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                days.forEach { day ->
                    val epoch = day.toEpochDay()
                    val done = epoch in completedDays
                    val isFuture = day.isAfter(today)
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(day.dayOfWeek.name.take(1), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Surface(
                            shape = CircleShape,
                            color = if (done) accent else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (day == today) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier.size(34.dp).clickable(enabled = !isFuture) {
                                onToggleDay(day, !done)
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (done) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(17.dp))
                                else Text(day.dayOfMonth.toString(), style = MaterialTheme.typography.labelMedium, color = if (isFuture) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
            Text(
                if (todayDone) "Completed today · Tap a day to update your history" else "Tap a day to check in",
                style = MaterialTheme.typography.labelSmall,
                color = if (todayDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HabitPill(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, container: Color) {
    Surface(color = container, shape = RoundedCornerShape(50)) {
        Row(Modifier.padding(horizontal = 9.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, null, modifier = Modifier.size(13.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
    }
}

@Composable
private fun HabitSummary(title: String, value: String, modifier: Modifier) {
    Surface(modifier, color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun HabitEditorDialog(
    habit: Habit?,
    onDismiss: () -> Unit,
    onSave: (String, String, Long) -> Unit
) {
    var title by rememberSaveable(habit?.id) { mutableStateOf(habit?.title.orEmpty()) }
    var description by rememberSaveable(habit?.id) { mutableStateOf(habit?.description.orEmpty()) }
    var selectedColor by rememberSaveable(habit?.id) { mutableStateOf(habit?.colorArgb ?: habitPalette.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (habit == null) "Create a habit" else "Edit habit") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(title, { title = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Habit name") }, singleLine = true)
                OutlinedTextField(description, { description = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Description") }, minLines = 2)
                Text("Choose a color", style = MaterialTheme.typography.labelLarge)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    habitPalette.forEach { color ->
                        Surface(
                            shape = CircleShape,
                            color = Color(color),
                            border = if (selectedColor == color) BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface) else null,
                            modifier = Modifier.size(34.dp).clickable {
                                selectedColor = color
                            }
                        ) {}
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(title.trim(), description.trim(), selectedColor) }, enabled = title.isNotBlank()) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun HabitAnalyticsDialog(
    habit: Habit,
    completedDays: Set<Long>,
    today: LocalDate,
    onDismiss: () -> Unit
) {
    val streak = currentStreak(completedDays, today.toEpochDay())
    val best = bestStreak(completedDays)
    val last28Days = (27 downTo 0).map { today.minusDays(it.toLong()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(habit.title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HabitSummary("Current streak", streak.toString(), Modifier.weight(1f))
                    HabitSummary("Best streak", best.toString(), Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HabitSummary("Check-ins", completedDays.size.toString(), Modifier.weight(1f))
                    HabitSummary("Last 28 days", last28Days.count { it.toEpochDay() in completedDays }.toString(), Modifier.weight(1f))
                }
                Text("Activity history", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    last28Days.chunked(7).forEach { week ->
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            week.forEach { day ->
                                val done = day.toEpochDay() in completedDays
                                Box(
                                    Modifier.weight(1f).height(22.dp).clip(RoundedCornerShape(5.dp))
                                        .background(if (done) Color(habit.colorArgb) else MaterialTheme.colorScheme.surfaceVariant)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

private fun currentStreak(completedDays: Set<Long>, today: Long): Int {
    var cursor = if (today in completedDays) today else today - 1L
    var streak = 0
    while (cursor in completedDays) { streak++; cursor-- }
    return streak
}

private fun bestStreak(completedDays: Set<Long>): Int {
    if (completedDays.isEmpty()) return 0
    var best = 1
    var current = 1
    val sorted = completedDays.sorted()
    for (index in 1 until sorted.size) {
        if (sorted[index] == sorted[index - 1] + 1L) { current++; best = maxOf(best, current) }
        else current = 1
    }
    return best
}
