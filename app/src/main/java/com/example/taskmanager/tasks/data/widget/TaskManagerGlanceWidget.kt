package com.example.taskmanager.tasks.data.widget

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.LocalSize
import androidx.glance.appwidget.LinearProgressIndicator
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

class TaskManagerGlanceWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    @SuppressLint("RestrictedApi")
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = withContext(Dispatchers.IO) {
            val dao = TaskDatabaseProvider.get(context).taskDao()
            val tasks = dao.getAllTasksOnce()
            Triple(tasks.count { !it.isCompleted }, tasks.count { it.isCompleted }, tasks.filter { !it.isCompleted }.take(10))
        }
        val active = snapshot.first
        val completed = snapshot.second
        val tasks = snapshot.third
        val total = active + completed
        val progress = if (total == 0) 0f else completed.toFloat() / total

        provideContent {
            val widgetSize = LocalSize.current
            val visibleLimit = when {
                widgetSize.height >= 250.dp -> 5
                widgetSize.height >= 195.dp -> 3
                else -> 2
            }
            val visibleTasks = tasks.take(visibleLimit)
            Column(
                modifier = GlanceModifier.fillMaxSize()
                    .background(Color(0xFF17251D))
                    .cornerRadius(24.dp)
                    .padding(12.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                verticalAlignment = Alignment.Vertical.Top
            ) {
                Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Vertical.CenterVertically) {
                    Column(GlanceModifier.width(126.dp)) {
                        Text("TASK MANAGER", style = TextStyle(color = ColorProvider(Color(0xFFB4DCC0)), fontSize = 10.sp, fontWeight = FontWeight.Bold))
                        Text("Your focus list", style = TextStyle(color = ColorProvider(Color.White), fontSize = 19.sp, fontWeight = FontWeight.Bold))
                    }
                    Box(
                        modifier = GlanceModifier.background(Color(0xFF315B43)).cornerRadius(18.dp).padding(horizontal = 10.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$active left", style = TextStyle(color = ColorProvider(Color.White), fontSize = 12.sp, fontWeight = FontWeight.Bold))
                    }
                }
                Spacer(GlanceModifier.height(6.dp))
                LinearProgressIndicator(
                    progress = progress,
                    modifier = GlanceModifier.fillMaxWidth().height(7.dp),
                    color = ColorProvider(Color(0xFF9ED2B2)),
                    backgroundColor = ColorProvider(Color(0xFF34483B))
                )
                Spacer(GlanceModifier.height(5.dp))
                Text("$completed of $total completed", style = TextStyle(color = ColorProvider(Color(0xFFB8C8BD)), fontSize = 11.sp))
                Spacer(GlanceModifier.height(6.dp))
                if (tasks.isEmpty()) {
                    Text("You're all caught up ✨", style = TextStyle(color = ColorProvider(Color.White), fontSize = 14.sp, fontWeight = FontWeight.Bold))
                    Text("Enjoy the space you've made.", style = TextStyle(color = ColorProvider(Color(0xFFB8C8BD)), fontSize = 11.sp))
                } else {
                    visibleTasks.forEachIndexed { _, task ->
                        Row(
                            modifier = GlanceModifier.fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable(
                                    actionRunCallback<ToggleTaskWidgetAction>(
                                        taskWidgetToggleParameters(task.id)
                                    )
                                ),
                            verticalAlignment = Alignment.Vertical.CenterVertically
                        ) {
                            Box(GlanceModifier.size(7.dp).background(priorityColor(task.priority)).cornerRadius(8.dp)) {}
                            Spacer(GlanceModifier.width(9.dp))
                            Column(GlanceModifier.width(126.dp)) {
                                Text(task.title, maxLines = 1, style = TextStyle(color = ColorProvider(Color.White), fontSize = 13.sp, fontWeight = FontWeight.Medium))
                                Text("${task.category} · ${task.priority}", maxLines = 1, style = TextStyle(color = ColorProvider(Color(0xFFB8C8BD)), fontSize = 10.sp))
                            }
                            Box(
                                GlanceModifier.size(24.dp)
                                    .background(Color(0xFF315B43))
                                    .cornerRadius(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("✓", style = TextStyle(color = ColorProvider(Color(0xFFB4DCC0)), fontSize = 12.sp, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                    if (active > visibleTasks.size) {
                        Text(
                            "+ ${active - visibleTasks.size} more tasks",
                            style = TextStyle(color = ColorProvider(Color(0xFFB8C8BD)), fontSize = 10.sp)
                        )
                    }
                }
                Spacer(GlanceModifier.height(6.dp))
                Text("Tap to open your tasks  →", style = TextStyle(color = ColorProvider(Color(0xFF9ED2B2)), fontSize = 11.sp, fontWeight = FontWeight.Bold))
            }
        }
    }

    private fun priorityColor(priority: String): Color = when (priority) {
        "High" -> Color(0xFFE8877E)
        "Medium" -> Color(0xFFE7B767)
        else -> Color(0xFF83B5D9)
    }
}
