package com.example.taskmanager.tasks.data.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.example.taskmanager.tasks.domain.repository.TaskWidgetUpdater
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GlanceTaskWidgetUpdater @Inject constructor(
    @ApplicationContext private val context: Context
) : TaskWidgetUpdater {
    override suspend fun refresh() {
        TaskManagerGlanceWidget().updateAll(context)
        HabitOverviewGlanceWidget().updateAll(context)
        WeeklyProgressGlanceWidget().updateAll(context)
    }
}
