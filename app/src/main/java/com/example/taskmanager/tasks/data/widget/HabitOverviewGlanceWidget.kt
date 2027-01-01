package com.example.taskmanager.tasks.data.widget

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.LocalSize
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.taskmanager.MainActivity
import com.example.taskmanager.tasks.data.local.database.TaskDatabaseProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

class HabitOverviewGlanceWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    @SuppressLint("RestrictedApi")
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val today = LocalDate.now().toEpochDay()
        val snapshot = withContext(Dispatchers.IO) {
            val dao = TaskDatabaseProvider.get(context).habitDao()
            val habits = dao.getAllHabitsOnce()
            val completions = dao.getAllCompletionsOnce()
            val completedIds = completions.filter { it.dateEpochDay == today }.map { it.habitId }.toSet()
            val daysByHabit = completions.groupBy { it.habitId }.mapValues { (_, rows) -> rows.map { it.dateEpochDay }.toSet() }
            val streaks = habits.associate { habit -> habit.id to currentStreak(daysByHabit[habit.id].orEmpty(), today) }
            Triple(habits, completedIds, streaks)
        }
        val habits = snapshot.first
        val completedIds = snapshot.second
        val streaks = snapshot.third

        provideContent {
            val widgetSize = LocalSize.current
            val visibleHabits = habits.take(
                when {
                    widgetSize.height >= 250.dp -> 5
                    widgetSize.height >= 195.dp -> 3
                    else -> 2
                }
            )
            Column(
                modifier = GlanceModifier.fillMaxSize().background(Color(0xFF202A35)).cornerRadius(24.dp)
                    .padding(16.dp).clickable(actionStartActivity<MainActivity>()),
                verticalAlignment = Alignment.Vertical.Top
            ) {
                Text("DAILY HABITS", style = TextStyle(color = ColorProvider(Color(0xFFB3C9E6)), fontSize = 10.sp, fontWeight = FontWeight.Bold))
                Spacer(GlanceModifier.height(3.dp))
                Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Vertical.CenterVertically) {
                    Text("Show up for yourself", style = TextStyle(color = ColorProvider(Color.White), fontSize = 17.sp, fontWeight = FontWeight.Bold))
                    Spacer(GlanceModifier.width(8.dp))
                    Text("${completedIds.size}/${habits.size}", style = TextStyle(color = ColorProvider(Color(0xFFB3C9E6)), fontSize = 13.sp, fontWeight = FontWeight.Bold))
                }
                Spacer(GlanceModifier.height(10.dp))
                if (habits.isEmpty()) {
                    Text("Add your first habit in TaskManager.", style = TextStyle(color = ColorProvider(Color(0xFFD5DCE5)), fontSize = 12.sp))
                } else {
                    visibleHabits.forEach { habit ->
                        val done = habit.id in completedIds
                        Row(GlanceModifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.Vertical.CenterVertically) {
                            Box(
                                GlanceModifier.size(24.dp)
                                    .background(if (done) Color(0xFF77B99A) else Color(0xFF3B4B5C))
                                    .cornerRadius(12.dp)
                                    .clickable(
                                        actionRunCallback<ToggleHabitWidgetCheckInAction>(
                                            habitWidgetToggleParameters(habit.id, today)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(if (done) "✓" else "·", style = TextStyle(color = ColorProvider(Color.White), fontSize = 13.sp, fontWeight = FontWeight.Bold))
                            }
                            Spacer(GlanceModifier.width(9.dp))
                            Column(GlanceModifier.width(122.dp)) {
                                Text(habit.title, maxLines = 1, style = TextStyle(color = ColorProvider(Color.White), fontSize = 13.sp, fontWeight = FontWeight.Medium))
                                Text("${streaks[habit.id] ?: 0} day streak", style = TextStyle(color = ColorProvider(Color(0xFFB3C9E6)), fontSize = 10.sp))
                            }
                            Text(if (done) "Done" else "Today", style = TextStyle(color = ColorProvider(if (done) Color(0xFF9ED2B2) else Color(0xFFB7C1CE)), fontSize = 10.sp))
                        }
                    }
                    if (habits.size > visibleHabits.size) {
                        Text(
                            "+ ${habits.size - visibleHabits.size} more habits",
                            style = TextStyle(color = ColorProvider(Color(0xFFB3C9E6)), fontSize = 10.sp)
                        )
                    }
                }
                Spacer(GlanceModifier.height(8.dp))
                Text("Tap to open Habit Tracker  →", style = TextStyle(color = ColorProvider(Color(0xFFB3C9E6)), fontSize = 11.sp, fontWeight = FontWeight.Bold))
            }
        }
    }

    private fun currentStreak(days: Set<Long>, today: Long): Int {
        var cursor = if (today in days) today else today - 1
        var result = 0
        while (cursor in days) { result++; cursor-- }
        return result
    }
}
