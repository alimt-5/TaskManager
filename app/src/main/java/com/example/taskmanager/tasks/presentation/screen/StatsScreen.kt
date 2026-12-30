package com.example.taskmanager.tasks.presentation.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanager.tasks.presentation.viewmodel.StatsViewModel

@Composable
fun StatsScreen(viewModel: StatsViewModel = hiltViewModel()) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val taskColor = MaterialTheme.colorScheme.primary
    val habitColor = MaterialTheme.colorScheme.tertiary

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Performance", style = MaterialTheme.typography.headlineMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Completed tasks", "${state.completedTasks}", Modifier.weight(1f))
            StatCard("Active tasks", "${state.activeTasks}", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Task completion", "${state.taskCompletionRate}%", Modifier.weight(1f))
            StatCard("Habit check-ins", "${state.checkInsThisWeek}", Modifier.weight(1f))
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Last 7 days", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(14.dp))
                Canvas(Modifier.fillMaxWidth().height(160.dp)) {
                    val maxValue = state.dailyPerformance.maxOfOrNull { it.completedTasks + it.completedHabits }
                        ?.coerceAtLeast(1) ?: 1
                    val slot = size.width / state.dailyPerformance.size.coerceAtLeast(1)
                    val barWidth = slot * 0.24f
                    state.dailyPerformance.forEachIndexed { index, item ->
                        val taskHeight = size.height * 0.78f * item.completedTasks / maxValue
                        val habitHeight = size.height * 0.78f * item.completedHabits / maxValue
                        val baseY = size.height - 4.dp.toPx()
                        val x = index * slot + slot * 0.22f
                        if (taskHeight > 0f) {
                            drawRoundRect(
                                color = taskColor,
                                topLeft = Offset(x, baseY - taskHeight),
                                size = Size(barWidth, taskHeight),
                                cornerRadius = CornerRadius(6.dp.toPx())
                            )
                        }
                        if (habitHeight > 0f) {
                            drawRoundRect(
                                color = habitColor,
                                topLeft = Offset(x + barWidth + 3.dp.toPx(), baseY - habitHeight),
                                size = Size(barWidth, habitHeight),
                                cornerRadius = CornerRadius(6.dp.toPx())
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    state.dailyPerformance.forEach { Text(it.dayLabel, style = MaterialTheme.typography.labelSmall) }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    LegendDot(taskColor, "Tasks")
                    LegendDot(habitColor, "Habits")
                }
            }
        }
        Text(
            "Task history starts accumulating completion dates from this version. Older completed tasks without a completion timestamp are included in totals but not in the daily chart.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.padding(14.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(Modifier.padding(top = 3.dp).height(10.dp).fillMaxWidth(0.08f)) {
            drawCircle(color)
        }
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
