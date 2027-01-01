package com.example.taskmanager.tasks.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanager.tasks.domain.model.Habit
import com.example.taskmanager.tasks.domain.repository.TaskWidgetUpdater
import com.example.taskmanager.tasks.domain.usecases.DeleteHabitUseCase
import com.example.taskmanager.tasks.domain.usecases.ObserveHabitCompletionsUseCase
import com.example.taskmanager.tasks.domain.usecases.ObserveHabitsUseCase
import com.example.taskmanager.tasks.domain.usecases.SaveHabitUseCase
import com.example.taskmanager.tasks.domain.usecases.SetHabitCompletionUseCase
import com.example.taskmanager.tasks.presentation.state.HabitUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HabitViewModel @Inject constructor(
    observeHabits: ObserveHabitsUseCase,
    observeCompletions: ObserveHabitCompletionsUseCase,
    private val saveHabit: SaveHabitUseCase,
    private val deleteHabit: DeleteHabitUseCase,
    private val setCompletion: SetHabitCompletionUseCase,
    private val widgetUpdater: TaskWidgetUpdater
) : ViewModel() {

    val uiState = combine(observeHabits(), observeCompletions()) { habits, completions ->
        HabitUiState(habits, completions)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HabitUiState())

    fun save(id: Long?, title: String, description: String, colorArgb: Long? = null) {
        if (title.isBlank()) return
        viewModelScope.launch {
            try {
                val existing = uiState.value.habits.firstOrNull { it.id == id }
                saveHabit(
                    Habit(
                        id = id ?: 0L,
                        title = title.trim(),
                        description = description.trim(),
                        createdAt = existing?.createdAt ?: System.currentTimeMillis(),
                        colorArgb = colorArgb ?: existing?.colorArgb ?: 0xFF4F46E5
                    )
                )
                refreshWidgets()
            } catch (exception: CancellationException) {
                throw exception
            }
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            deleteHabit(id)
            refreshWidgets()
        }
    }

    fun setDoneToday(habitId: Long, done: Boolean, todayEpochDay: Long) {
        viewModelScope.launch {
            setCompletion(habitId, todayEpochDay, done)
            refreshWidgets()
        }
    }

    private suspend fun refreshWidgets() {
        runCatching { widgetUpdater.refresh() }
    }
}
