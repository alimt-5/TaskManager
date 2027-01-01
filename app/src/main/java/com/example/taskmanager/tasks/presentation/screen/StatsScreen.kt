package com.example.taskmanager.tasks.presentation.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanager.tasks.presentation.state.ActivityDay
import com.example.taskmanager.tasks.presentation.state.BreakdownItem
import com.example.taskmanager.tasks.presentation.state.DailyPerformance
import com.example.taskmanager.tasks.presentation.state.WeekdayActivity
import com.example.taskmanager.tasks.presentation.viewmodel.StatsViewModel

@Composable
fun StatsScreen(viewModel: StatsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val taskColor = MaterialTheme.colorScheme.primary
    val habitColor = MaterialTheme.colorScheme.tertiary
    val maxActivity = state.activityHistory.maxOfOrNull { it.total } ?: 0

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Insights", style = MaterialTheme.typography.headlineLarge)
            Text(
                "A clearer picture of how you spend your days.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            MetricCard(
                "Completion rate",
                "${state.taskCompletionRate}%",
                "All tasks",
                Modifier.weight(1f),
                taskColor
            )
            MetricCard(
                "Habit consistency",
                "${state.habitConsistencyThisWeek}%",
                "This week",
                Modifier.weight(1f),
                habitColor
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            CompactMetric("Completed", state.completedTasks.toString(), Modifier.weight(1f))
            CompactMetric("Active", state.activeTasks.toString(), Modifier.weight(1f))
            CompactMetric("Overdue", state.overdueTasks.toString(), Modifier.weight(1f))
        }

        AnalyticsCard(title = "Weekly activity", subtitle = "Completed tasks and habit check-ins") {
            WeeklyActivityChart(state.dailyPerformance, taskColor, habitColor)
            Spacer(Modifier.height(10.dp))
            Legend(taskColor, "Tasks", habitColor, "Habits")
        }

        AnalyticsCard(
            title = "Activity map",
            subtitle = "Your last 12 weeks · darker means more activity"
        ) {
            ActivityHeatmap(state.activityHistory, maxActivity)
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Less",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.size(5.dp))
                (0..4).forEach { level ->
                    Box(
                        Modifier
                            .padding(horizontal = 2.dp)
                            .size(10.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(heatColor(level))
                    )
                }
                Spacer(Modifier.size(5.dp))
                Text(
                    "More",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        AnalyticsCard(
            title = "Best days",
            subtitle = "Activity by day of the week · last 12 weeks"
        ) {
            WeekdayBreakdown(state.weekdayActivity)
        }

        AnalyticsCard(title = "Task categories", subtitle = "Where your tasks are concentrated") {
            if (state.categoryBreakdown.isEmpty()) EmptyAnalytics("No category data yet")
            else DistributionList(state.categoryBreakdown, listOf(taskColor))
        }

        AnalyticsCard(
            title = "Priority distribution",
            subtitle = "How your workload is prioritized"
        ) {
            if (state.priorityBreakdown.isEmpty()) EmptyAnalytics("No priority data yet")
            else DistributionList(
                state.priorityBreakdown,
                listOf(
                    MaterialTheme.colorScheme.error,
                    MaterialTheme.colorScheme.tertiary,
                    MaterialTheme.colorScheme.secondary
                )
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            StreakMetric("Current streak", "${state.currentStreak} days", Modifier.weight(1f))
            StreakMetric("Best streak", "${state.bestStreak} days", Modifier.weight(1f))
        }
        Text(
            "Daily task history is available from the date completion tracking was introduced. Older completed tasks without a timestamp remain in lifetime totals, but are not assigned to a chart day.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(92.dp))
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    caption: String,
    modifier: Modifier,
    accent: Color
) {
    Surface(
        modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(Modifier.size(54.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    drawArc(
                        accent.copy(alpha = 0.15f),
                        -90f,
                        360f,
                        false,
                        style = Stroke(6.dp.toPx(), cap = StrokeCap.Round)
                    )
                    val valueNumber =
                        value.removeSuffix("%").toFloatOrNull()?.coerceIn(0f, 100f) ?: 0f
                    drawArc(
                        accent,
                        -90f,
                        360f * valueNumber / 100f,
                        false,
                        style = Stroke(6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text(value, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    caption,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CompactMetric(title: String, value: String, modifier: Modifier) {
    Surface(
        modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StreakMetric(title: String, value: String, modifier: Modifier) {
    Surface(
        modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun AnalyticsCard(title: String, subtitle: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            content()
        }
    }
}

@Composable
private fun WeeklyActivityChart(
    data: List<DailyPerformance>,
    taskColor: Color,
    habitColor: Color
) {
    val maxValue = (data.maxOfOrNull { it.total } ?: 0).coerceAtLeast(1)
    Canvas(Modifier
        .fillMaxWidth()
        .height(158.dp)) {
        val chartBottom = size.height - 5.dp.toPx()
        val chartTop = 8.dp.toPx()
        val chartHeight = chartBottom - chartTop
        val slot = size.width / data.size.coerceAtLeast(1)
        val barWidth = (slot * 0.23f).coerceAtMost(15.dp.toPx())
        for (grid in 0..3) {
            val y = chartTop + chartHeight * grid / 3f
            drawLine(
                Color.Gray.copy(alpha = 0.16f),
                Offset(0f, y),
                Offset(size.width, y),
                1.dp.toPx()
            )
        }
        data.forEachIndexed { index, day ->
            val x = index * slot + slot / 2f - barWidth - 2.dp.toPx()
            val taskHeight = chartHeight * day.completedTasks / maxValue
            val habitHeight = chartHeight * day.completedHabits / maxValue
            if (taskHeight > 0f) drawRoundRect(
                taskColor,
                Offset(x, chartBottom - taskHeight),
                Size(barWidth, taskHeight),
                CornerRadius(5.dp.toPx())
            )
            if (habitHeight > 0f) drawRoundRect(
                habitColor,
                Offset(x + barWidth + 4.dp.toPx(), chartBottom - habitHeight),
                Size(barWidth, habitHeight),
                CornerRadius(5.dp.toPx())
            )
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        data.forEach {
            Text(
                it.dayLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun Legend(firstColor: Color, firstLabel: String, secondColor: Color, secondLabel: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
        LegendItem(firstColor, firstLabel)
        LegendItem(secondColor, secondLabel)
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ActivityHeatmap(days: List<ActivityDay>, maxValue: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        days.chunked(7).forEach { week ->
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { day ->
                    val level = when {
                        day.total == 0 -> 0
                        maxValue <= 1 -> 4
                        day.total.toFloat() / maxValue >= 0.75f -> 4
                        day.total.toFloat() / maxValue >= 0.5f -> 3
                        day.total.toFloat() / maxValue >= 0.25f -> 2
                        else -> 1
                    }
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(13.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(heatColor(level))
                    )
                }
            }
        }
    }
}

@Composable
private fun heatColor(level: Int): Color = when (level) {
    0 -> MaterialTheme.colorScheme.surfaceVariant
    1 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
    2 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
    3 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.68f)
    else -> MaterialTheme.colorScheme.primary
}

@Composable
private fun WeekdayBreakdown(items: List<WeekdayActivity>) {
    val maximum = (items.maxOfOrNull { it.count } ?: 0).coerceAtLeast(1)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.forEach { item ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    item.label,
                    modifier = Modifier.size(width = 32.dp, height = 20.dp),
                    style = MaterialTheme.typography.labelMedium
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height(9.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(item.count.toFloat() / maximum)
                            .height(9.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
                Text(
                    item.count.toString(),
                    modifier = Modifier.size(width = 28.dp, height = 20.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DistributionList(items: List<BreakdownItem>, colors: List<Color>) {
    val total = items.sumOf { it.count }.coerceAtLeast(1)
    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        items.forEachIndexed { index, item ->
            val color = colors[index % colors.size]
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color))
                    Spacer(Modifier.size(7.dp))
                    Text(
                        item.label,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        "${item.count} · ${item.count * 100 / total}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(item.count.toFloat() / total)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyAnalytics(message: String) {
    Text(
        message,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
