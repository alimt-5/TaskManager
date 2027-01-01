package com.example.taskmanager.tasks.data.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import com.example.taskmanager.tasks.data.local.database.TaskDatabaseProvider
import com.example.taskmanager.tasks.data.local.entity.HabitCompletionEntity
import com.example.taskmanager.tasks.data.mapper.toDomain
import com.example.taskmanager.tasks.data.reminder.WorkManagerReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val TaskIdParameter = ActionParameters.Key<Long>("task_id")
private val HabitIdParameter = ActionParameters.Key<Long>("habit_id")
private val DateEpochDayParameter = ActionParameters.Key<Long>("date_epoch_day")

fun taskWidgetToggleParameters(taskId: Long) =
    actionParametersOf(TaskIdParameter to taskId)

fun habitWidgetToggleParameters(habitId: Long, dateEpochDay: Long) =
    actionParametersOf(
        HabitIdParameter to habitId,
        DateEpochDayParameter to dateEpochDay
    )

class ToggleTaskWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val taskId = parameters[TaskIdParameter] ?: return
        val database = TaskDatabaseProvider.get(context)

        val updatedTask = withContext(Dispatchers.IO) {
            val current = database.taskDao().getAllTasksOnce()
                .firstOrNull { it.id == taskId }
                ?: return@withContext null

            current.copy(
                isCompleted = !current.isCompleted,
                completedAt = if (current.isCompleted) null else System.currentTimeMillis()
            ).also { database.taskDao().updateTask(it) }
        } ?: return

        WorkManagerReminderScheduler(context).schedule(updatedTask.toDomain())
        refreshAllWidgets(context)
    }
}

class ToggleHabitWidgetCheckInAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val habitId = parameters[HabitIdParameter] ?: return
        val epochDay = parameters[DateEpochDayParameter] ?: return
        val dao = TaskDatabaseProvider.get(context).habitDao()

        withContext(Dispatchers.IO) {
            val alreadyCheckedIn = dao.getAllCompletionsOnce().any {
                it.habitId == habitId && it.dateEpochDay == epochDay
            }

            if (alreadyCheckedIn) {
                dao.deleteCompletion(habitId, epochDay)
            } else {
                dao.insertCompletion(
                    HabitCompletionEntity(
                        habitId = habitId,
                        dateEpochDay = epochDay,
                        completedAt = System.currentTimeMillis()
                    )
                )
            }
        }

        refreshAllWidgets(context)
    }
}

private suspend fun refreshAllWidgets(context: Context) {
    TaskManagerGlanceWidget().updateAll(context)
    HabitOverviewGlanceWidget().updateAll(context)
    WeeklyProgressGlanceWidget().updateAll(context)
}
