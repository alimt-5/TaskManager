package com.example.taskmanager.tasks.data.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.Text
import com.example.taskmanager.MainActivity
import com.example.taskmanager.tasks.data.local.database.TaskDatabaseProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TaskManagerGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val widgetData = withContext(Dispatchers.IO) {
            val dao = TaskDatabaseProvider.get(context).taskDao()
            dao.getActiveTaskCount() to dao.getActiveTasksForWidget(5)
        }
        val activeCount = widgetData.first
        val tasks = widgetData.second

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(Color(0xFFF4F5F8))
                    .padding(12.dp),
                verticalAlignment = Alignment.Vertical.Top
            ) {
                Text(
                    text = "Task Manager",
                    modifier = GlanceModifier.clickable(actionStartActivity<MainActivity>())
                )
                Spacer(GlanceModifier.height(6.dp))
                Text("$activeCount active tasks")
                Spacer(GlanceModifier.height(6.dp))
                if (tasks.isEmpty()) {
                    Text("You're all caught up!")
                } else {
                    tasks.forEach { task ->
                        Row(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .clickable(actionStartActivity<MainActivity>())
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.Vertical.CenterVertically
                        ) {
                            Text("• ${task.title}")
                        }
                    }
                }
                Spacer(GlanceModifier.height(6.dp))
                Text(
                    text = "Open app",
                    modifier = GlanceModifier.clickable(actionStartActivity<MainActivity>())
                )
            }
        }
    }
}
