package com.example.taskmanager.tasks.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanager.tasks.domain.model.Task
import com.example.taskmanager.tasks.domain.model.TaskMoveDirection
import com.example.taskmanager.tasks.domain.repository.TaskWidgetUpdater
import com.example.taskmanager.tasks.domain.usecases.AddTaskUseCase
import com.example.taskmanager.tasks.domain.usecases.DeleteTaskUseCase
import com.example.taskmanager.tasks.domain.usecases.GetTasksUseCase
import com.example.taskmanager.tasks.domain.usecases.MoveTaskUseCase
import com.example.taskmanager.tasks.domain.usecases.UpdateTaskUseCase
import com.example.taskmanager.tasks.presentation.state.TaskEditorData
import com.example.taskmanager.tasks.presentation.state.TaskUiEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskViewModel @Inject constructor(
    getTasksUseCase: GetTasksUseCase,
    private val addTaskUseCase: AddTaskUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase,
    private val moveTaskUseCase: MoveTaskUseCase,
    private val widgetUpdater: TaskWidgetUpdater
) : ViewModel() {
    val tasks = getTasksUseCase().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _events = MutableSharedFlow<TaskUiEvent>(extraBufferCapacity = 1)
    val events = _events.asSharedFlow()

    fun addTask(data: TaskEditorData) {
        if (data.title.isBlank()) return
        launchAction {
            addTaskUseCase(
                title = data.title,
                category = data.category,
                priority = data.priority,
                dueDate = data.dueDate,
                reminderAt = data.reminderAt
            )
        }
    }

    fun updateTask(task: Task, data: TaskEditorData) {
        if (data.title.isBlank()) return
        launchAction {
            updateTaskUseCase(
                task.copy(
                    title = data.title.trim(),
                    category = data.category,
                    priority = data.priority,
                    dueDate = data.dueDate,
                    reminderAt = data.reminderAt
                )
            )
        }
    }

    fun toggleTask(task: Task) {
        val completing = !task.isCompleted
        launchAction {
            updateTaskUseCase(
                task.copy(
                    isCompleted = completing,
                    completedAt = if (completing) System.currentTimeMillis() else null
                )
            )
        }
    }

    fun deleteTask(taskId: Long) {
        launchAction { deleteTaskUseCase(taskId) }
    }

    fun moveTask(taskId: Long, direction: TaskMoveDirection) {
        launchAction { moveTaskUseCase(taskId, direction) }
    }

    private fun launchAction(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
                runCatching { widgetUpdater.refresh() }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _events.emit(TaskUiEvent.ShowMessage("Something went wrong. Please try again."))
            }
        }
    }
}
