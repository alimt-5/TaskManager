package com.example.taskmanager.tasks.presentation.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanager.tasks.domain.model.Task
import com.example.taskmanager.tasks.presentation.state.todayFlow
import com.example.taskmanager.tasks.presentation.viewmodel.HabitViewModel
import com.example.taskmanager.tasks.presentation.viewmodel.TaskViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DashboardScreen(
    onOpenTasks: () -> Unit,
    onOpenHabits: () -> Unit,
    onOpenInsights: () -> Unit,
    taskViewModel: TaskViewModel = hiltViewModel(),
    habitViewModel: HabitViewModel = hiltViewModel()
) {
    val tasks by taskViewModel.tasks.collectAsStateWithLifecycle()
    val habitState by habitViewModel.uiState.collectAsStateWithLifecycle()
    val today by remember { todayFlow() }.collectAsStateWithLifecycle(LocalDate.now())
    val todayEpoch = today.toEpochDay()
    val zone = remember { ZoneId.systemDefault() }
    val completedToday = tasks.count { task ->
        task.completedAt?.let {
            Instant.ofEpochMilli(it).atZone(zone).toLocalDate() == today
        } == true
    }
    val dueToday = tasks.count { task ->
        !task.isCompleted && task.dueDate?.let {
            Instant.ofEpochMilli(it).atZone(zone).toLocalDate() == today
        } == true
    }
    val todayCompletions = remember(habitState.completions, todayEpoch) {
        habitState.completions.filter { it.dateEpochDay == todayEpoch }.map { it.habitId }.toSet()
    }
    val habitsDone = todayCompletions.size
    val habitProgress = if (habitState.habits.isEmpty()) 0f else habitsDone.toFloat() / habitState.habits.size
    val focusTasks = remember(tasks) {
        tasks.filter { !it.isCompleted }
            .sortedWith(
                compareBy<Task> {
                    when (it.priority) { "High" -> 0; "Medium" -> 1; else -> 2 }
                }.thenBy { it.dueDate ?: Long.MAX_VALUE }
            )
            .take(3)
    }
    val greeting = when (java.time.LocalTime.now().hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Welcome back"
    }
    val dateLabel = today.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.ENGLISH))

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(greeting, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(dateLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().background(
                    Brush.linearGradient(
                        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary.copy(alpha = 0.78f), Color(0xFF263F32))
                    )
                ).padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("YOUR DAY AT A GLANCE", color = Color.White.copy(alpha = 0.74f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, letterSpacing = 1.1.sp)
                    Text("Small steps.\nReal progress.", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, lineHeight = 29.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MiniHeroMetric("$completedToday", "Done today")
                        MiniHeroMetric("$dueToday", "Due today")
                    }
                }
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp)) {
                    Canvas(Modifier.fillMaxSize()) {
                        val stroke = 9.dp.toPx()
                        drawArc(Color.White.copy(alpha = 0.20f), -90f, 360f, false, style = Stroke(stroke, cap = StrokeCap.Round))
                        drawArc(Color.White, -90f, 360f * habitProgress.coerceIn(0f, 1f), false, style = Stroke(stroke, cap = StrokeCap.Round))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${(habitProgress * 100).toInt()}%", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 23.sp)
                        Text("habits", color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            DashboardMetricCard("Active tasks", tasks.count { !it.isCompleted }.toString(), "Across all lists", Modifier.weight(1f), MaterialTheme.colorScheme.secondaryContainer)
            DashboardMetricCard("Habit check-ins", "$habitsDone/${habitState.habits.size}", "Today", Modifier.weight(1f), MaterialTheme.colorScheme.tertiaryContainer)
        }

        SectionHeading("Focus list", "See all", onOpenTasks)
        if (focusTasks.isEmpty()) {
            EmptyDashboardCard("You're all caught up", "Add a task when something needs your attention.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                focusTasks.forEach { task ->
                    DashboardTaskRow(task = task, onComplete = { taskViewModel.toggleTask(task) })
                }
            }
        }

        SectionHeading("Today's habits", "View habits", onOpenHabits)
        if (habitState.habits.isEmpty()) {
            EmptyDashboardCard("Build a daily rhythm", "Create your first habit and start tracking consistency.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                habitState.habits.take(4).forEach { habit ->
                    val done = habit.id in todayCompletions
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable {
                            habitViewModel.setDoneToday(habit.id, !done, todayEpoch)
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = if (done) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    ) {
                        Row(Modifier.padding(horizontal = 15.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(Modifier.size(34.dp).clip(CircleShape).background(Color(habit.colorArgb)), contentAlignment = Alignment.Center) {
                                if (done) Icon(Icons.Default.Check, null, tint = Color.White)
                            }
                            Column(Modifier.weight(1f)) {
                                Text(habit.title, fontWeight = FontWeight.SemiBold)
                                if (habit.description.isNotBlank()) Text(habit.description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                            }
                            Icon(if (done) Icons.Default.CheckCircle else Icons.Default.LocalFireDepartment, null, tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary)
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenInsights),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Your progress is adding up", fontWeight = FontWeight.SemiBold)
                    Text("Explore trends, streaks and activity history", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open insights")
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun MiniHeroMetric(value: String, label: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
        Text(label, color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun DashboardMetricCard(title: String, value: String, caption: String, modifier: Modifier, container: Color) {
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = container) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(caption, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SectionHeading(title: String, action: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        TextButton(onClick = onClick) { Text(action) }
    }
}

@Composable
private fun DashboardTaskRow(task: Task, onComplete: () -> Unit) {
    val priorityColor = when (task.priority) {
        "High" -> MaterialTheme.colorScheme.error
        "Medium" -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.secondary
    }
    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Surface(Modifier.size(9.dp), shape = CircleShape, color = priorityColor) {}
            Column(Modifier.weight(1f)) {
                Text(task.title, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text("${task.category}  ·  ${task.priority} priority", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
            }
            Surface(
                modifier = Modifier.size(36.dp).clickable(onClick = onComplete),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Check, "Complete task", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun EmptyDashboardCard(title: String, description: String) {
    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}
