package com.example.taskmanager.tasks.domain.usecases

import com.example.taskmanager.tasks.domain.repository.HabitRepository
import javax.inject.Inject

class SetHabitCompletionUseCase @Inject constructor(
    private val repository: HabitRepository
) {
    suspend operator fun invoke(
        habitId: Long,
        dateEpochDay: Long,
        completed: Boolean
    ) = repository.setCompletion(habitId, dateEpochDay, completed)
}
