package com.example.taskmanager.tasks.data.widget

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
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
import java.time.format.TextStyle as DateTextStyle
import java.util.Locale

private data class WidgetDay(val label: String, val taskCount: Int, val habitCount: Int) {
    val total: Int get() = taskCount + habitCount
}

class WeeklyProgressGlanceWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    @SuppressLint("RestrictedApi")
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = withContext(Dispatchers.IO) {
            val database = TaskDatabaseProvider.get(context)
            val tasks = database.taskDao().getAllTasksOnce()
            val completions = database.habitDao().getAllCompletionsOnce()
            val today = LocalDate.now()
            (6 downTo 0).map { offset ->
                val date = today.minusDays(offset.toLong())
                val epochDay = date.toEpochDay()
                val taskCount = tasks.count { task ->
                    task.completedAt?.let { java.time.Instant.ofEpochMilli(it).atZone(java.time.ZoneId.systemDefault()).toLocalDate() == date } == true
                }
                val habitCount = completions.count { it.dateEpochDay == epochDay }
                WidgetDay(date.dayOfWeek.getDisplayName(DateTextStyle.SHORT, Locale.ENGLISH), taskCount, habitCount)
            }
        }
        val maxValue = (snapshot.maxOfOrNull { it.total } ?: 0).coerceAtLeast(1)

        provideContent {
            val widgetSize = LocalSize.current
            val visibleDays = snapshot.takeLast(
                when {
                    widgetSize.height >= 280.dp -> 7
                    widgetSize.height >= 230.dp -> 5
                    widgetSize.height >= 180.dp -> 3
                    else -> 2
                }
            )
            Column(
                modifier = GlanceModifier.fillMaxSize().background(Color(0xFF282438)).cornerRadius(24.dp)
                    .padding(16.dp).clickable(actionStartActivity<MainActivity>()),
                verticalAlignment = Alignment.Vertical.Top
            ) {
                Text("WEEKLY MOMENTUM", style = TextStyle(color = ColorProvider(Color(0xFFC6B6F0)), fontSize = 10.sp, fontWeight = FontWeight.Bold))
                Spacer(GlanceModifier.height(4.dp))
                Text("Your activity", style = TextStyle(color = ColorProvider(Color.White), fontSize = 18.sp, fontWeight = FontWeight.Bold))
                Spacer(GlanceModifier.height(12.dp))
                visibleDays.forEach { day ->
                    Row(GlanceModifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.Vertical.CenterVertically) {
                        Text(day.label, style = TextStyle(color = ColorProvider(Color(0xFFD2CCDF)), fontSize = 10.sp))
                        Spacer(GlanceModifier.width(10.dp))
                        Box(GlanceModifier.width(132.dp).height(8.dp).background(Color(0xFF464055)).cornerRadius(8.dp)) {
                            Row {
                                if (day.taskCount > 0) Box(GlanceModifier.width((132f * day.taskCount / maxValue).dp).height(8.dp).background(Color(0xFF9D8BE2)).cornerRadius(8.dp)) {}
                                if (day.habitCount > 0) Box(GlanceModifier.width((132f * day.habitCount / maxValue).dp).height(8.dp).background(Color(0xFF75C6A1)).cornerRadius(8.dp)) {}
                            }
                        }
                        Spacer(GlanceModifier.width(8.dp))
                        Text(day.total.toString(), style = TextStyle(color = ColorProvider(Color.White), fontSize = 11.sp, fontWeight = FontWeight.Bold))
                    }
                }
                Spacer(GlanceModifier.height(8.dp))
                Row(horizontalAlignment = Alignment.Horizontal.Start, verticalAlignment = Alignment.Vertical.CenterVertically) {
                    Box(GlanceModifier.size(7.dp).background(Color(0xFF9D8BE2)).cornerRadius(8.dp)) {}
                    Spacer(GlanceModifier.width(4.dp))
                    Text("Tasks", style = TextStyle(color = ColorProvider(Color(0xFFD2CCDF)), fontSize = 10.sp))
                    Spacer(GlanceModifier.width(12.dp))
                    Box(GlanceModifier.size(7.dp).background(Color(0xFF75C6A1)).cornerRadius(8.dp)) {}
                    Spacer(GlanceModifier.width(4.dp))
                    Text("Habits", style = TextStyle(color = ColorProvider(Color(0xFFD2CCDF)), fontSize = 10.sp))
                }
            }
        }
    }
}
