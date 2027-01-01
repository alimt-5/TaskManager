package com.example.taskmanager.tasks.domain.usecases

import com.example.taskmanager.tasks.domain.repository.HabitRepository
import javax.inject.Inject

class DeleteHabitUseCase @Inject constructor(
    private val repository: HabitRepository
) {
    suspend operator fun invoke(habitId: Long) = repository.deleteHabit(habitId)
}
