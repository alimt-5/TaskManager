package com.example.taskmanager.core.di

import com.example.taskmanager.tasks.data.reminder.WorkManagerReminderScheduler
import com.example.taskmanager.tasks.data.repository.HabitRepositoryImpl
import com.example.taskmanager.tasks.data.repository.TaskRepositoryImpl
import com.example.taskmanager.tasks.data.widget.GlanceTaskWidgetUpdater
import com.example.taskmanager.tasks.domain.repository.HabitRepository
import com.example.taskmanager.tasks.domain.repository.ReminderScheduler
import com.example.taskmanager.tasks.domain.repository.TaskRepository
import com.example.taskmanager.tasks.domain.repository.TaskWidgetUpdater
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindTaskRepository(implementation: TaskRepositoryImpl): TaskRepository

    @Binds
    @Singleton
    abstract fun bindHabitRepository(implementation: HabitRepositoryImpl): HabitRepository

    @Binds
    @Singleton
    abstract fun bindReminderScheduler(implementation: WorkManagerReminderScheduler): ReminderScheduler

    @Binds
    @Singleton
    abstract fun bindTaskWidgetUpdater(implementation: GlanceTaskWidgetUpdater): TaskWidgetUpdater
}
