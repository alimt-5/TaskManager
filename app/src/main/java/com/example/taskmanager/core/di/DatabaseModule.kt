package com.example.taskmanager.core.di

import android.content.Context
import com.example.taskmanager.tasks.data.local.dao.HabitDao
import com.example.taskmanager.tasks.data.local.dao.TaskDao
import com.example.taskmanager.tasks.data.local.database.TaskDatabase
import com.example.taskmanager.tasks.data.local.database.TaskDatabaseProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideTaskDatabase(@ApplicationContext context: Context): TaskDatabase =
        TaskDatabaseProvider.get(context)

    @Provides
    fun provideTaskDao(database: TaskDatabase): TaskDao = database.taskDao()

    @Provides
    fun provideHabitDao(database: TaskDatabase): HabitDao = database.habitDao()
}
