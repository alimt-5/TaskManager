package com.example.taskmanager.tasks.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanager.tasks.domain.model.Habit
import com.example.taskmanager.tasks.presentation.viewmodel.HabitViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HabitScreen(viewModel: HabitViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val today = LocalDate.now().toEpochDay()
    val completionsByHabit = remember(state.completions) {
        state.completions.groupBy { it.habitId }.mapValues { (_, rows) -> rows.map { it.dateEpochDay }.toSet() }
    }
    var editorOpen by rememberSaveable { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { editingHabit = null; editorOpen = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Habit") }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("Habit Tracker", style = MaterialTheme.typography.headlineMedium)
            Text(
                LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.ENGLISH)),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            if (state.habits.isEmpty()) {
                Text("No habits yet. Add your first habit.", modifier = Modifier.padding(top = 24.dp))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.habits, key = { it.id }) { habit ->
                        val days = completionsByHabit[habit.id].orEmpty()
                        val doneToday = today in days
                        val streak = currentStreak(days, today)
                        val best = bestStreak(days)
                        Card(Modifier.fillMaxWidth()) {
                            Row(
                                Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = doneToday,
                                    onCheckedChange = { viewModel.setDoneToday(habit.id, it, today) }
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(habit.title, style = MaterialTheme.typography.titleMedium)
                                    if (habit.description.isNotBlank()) {
                                        Text(habit.description, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text(
                                        "$streak day streak • Best: $best • ${days.size} check-ins",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { editingHabit = habit; editorOpen = true }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit habit")
                                }
                                IconButton(onClick = { viewModel.delete(habit.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete habit")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (editorOpen) {
        HabitEditorDialog(
            habit = editingHabit,
            onDismiss = { editorOpen = false; editingHabit = null },
            onSave = { title, description ->
                viewModel.save(editingHabit?.id, title, description)
                editorOpen = false
                editingHabit = null
            }
        )
    }
}

@Composable
private fun HabitEditorDialog(
    habit: Habit?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var title by remember(habit?.id) { mutableStateOf(habit?.title.orEmpty()) }
    var description by remember(habit?.id) { mutableStateOf(habit?.description.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (habit == null) "Add Habit" else "Edit Habit") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Habit name") }, singleLine = true)
                OutlinedTextField(description, { description = it }, label = { Text("Description (optional)") })
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(title, description) }, enabled = title.isNotBlank()) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private fun currentStreak(completedDays: Set<Long>, today: Long): Int {
    var cursor = if (today in completedDays) today else today - 1L
    var streak = 0
    while (cursor in completedDays) {
        streak++
        cursor--
    }
    return streak
}

private fun bestStreak(completedDays: Set<Long>): Int {
    if (completedDays.isEmpty()) return 0
    var best = 1
    var current = 1
    val sortedDays = completedDays.sorted()
    for (index in 1 until sortedDays.size) {
        if (sortedDays[index] == sortedDays[index - 1] + 1L) {
            current++
            best = maxOf(best, current)
        } else {
            current = 1
        }
    }
    return best
}
