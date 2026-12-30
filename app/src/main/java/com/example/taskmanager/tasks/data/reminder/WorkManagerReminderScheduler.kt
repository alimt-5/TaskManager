package com.example.taskmanager.tasks.data.reminder

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.taskmanager.tasks.domain.model.Task
import com.example.taskmanager.tasks.domain.repository.ReminderScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkManagerReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) : ReminderScheduler {
    private val workManager: WorkManager
        get() = WorkManager.getInstance(context)

    override fun schedule(task: Task) {
        val reminderAt = task.reminderAt
        if (task.isCompleted || reminderAt == null) {
            cancel(task.id)
            return
        }

        val delay = reminderAt - System.currentTimeMillis()
        if (delay <= 0L) {
            cancel(task.id)
            return
        }

        val data = Data.Builder()
            .putLong(KEY_TASK_ID, task.id)
            .putString(KEY_TASK_TITLE, task.title)
            .build()

        val request = OneTimeWorkRequestBuilder<TaskReminderWorker>()
            .setInputData(data)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()

        workManager.enqueueUniqueWork(
            workName(task.id),
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    override fun cancel(taskId: Long) {
        workManager.cancelUniqueWork(workName(taskId))
    }

    private fun workName(taskId: Long) = "task_reminder_$taskId"

    companion object {
        const val KEY_TASK_ID = "task_id"
        const val KEY_TASK_TITLE = "task_title"
    }
}
