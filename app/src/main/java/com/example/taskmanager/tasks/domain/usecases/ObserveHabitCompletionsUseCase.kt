package com.example.taskmanager.tasks.domain.usecase

import com.example.taskmanager.tasks.domain.repository.HabitRepository
import javax.inject.Inject

class ObserveHabitCompletionsUseCase @Inject constructor(
    private val repository: HabitRepository
) {
    operator fun invoke() = repository.observeCompletions()
}
