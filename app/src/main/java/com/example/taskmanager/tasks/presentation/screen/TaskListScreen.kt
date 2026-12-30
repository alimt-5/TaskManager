package com.example.taskmanager.tasks.presentation.screen

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanager.tasks.domain.model.Task
import com.example.taskmanager.tasks.domain.model.TaskMoveDirection
import com.example.taskmanager.tasks.presentation.component.AddEditTaskDialog
import com.example.taskmanager.tasks.presentation.component.TaskItem
import com.example.taskmanager.tasks.presentation.state.TaskCategoryFilter
import com.example.taskmanager.tasks.presentation.state.TaskFilter
import com.example.taskmanager.tasks.presentation.state.TaskSortOption
import com.example.taskmanager.tasks.presentation.state.TaskUiEvent
import com.example.taskmanager.tasks.presentation.viewmodel.TaskViewModel
import kotlinx.coroutines.launch

@Composable
fun TaskListRoute(
    viewModel: TaskViewModel = hiltViewModel()
) {

    val tasks by viewModel.tasks.collectAsStateWithLifecycle()

    val context = LocalContext.current

    val snackBarHostState = remember {
        SnackbarHostState()
    }

    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()

    var selectedFilter by rememberSaveable {
        mutableStateOf(TaskFilter.ALL)
    }

    var selectedCategory by rememberSaveable {
        mutableStateOf(TaskCategoryFilter.ALL)
    }

    var selectedSort by rememberSaveable {
        mutableStateOf(TaskSortOption.MANUAL)
    }

    var showDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var editingTask by remember {
        mutableStateOf<Task?>(null)
    }

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (!granted) {

                coroutineScope.launch {

                    snackBarHostState.showSnackbar(
                        "Notifications are disabled. Enable them in Settings to receive reminders."
                    )
                }
            }
        }

    LaunchedEffect(viewModel) {

        viewModel.events.collect { event ->

            when (event) {

                is TaskUiEvent.ShowMessage -> {

                    snackBarHostState.showSnackbar(
                        event.message
                    )
                }
            }
        }
    }

    TaskListScreen(
        tasks = tasks,
        selectedFilter = selectedFilter,
        selectedCategory = selectedCategory,
        selectedSort = selectedSort,
        snackBarHostState = snackBarHostState,

        onFilterChange = {
            selectedFilter = it
        },

        onCategoryChange = {
            selectedCategory = it
        },

        onSortChange = {
            selectedSort = it
        },

        onAddClick = {

            editingTask = null
            showDialog = true
        },

        onToggleTask = viewModel::toggleTask,

        onEditTask = { task ->

            editingTask = task
            showDialog = true
        },

        onDeleteTask = { task ->

            viewModel.deleteTask(task.id)
        },

        onMoveUp = { task ->

            viewModel.moveTask(
                task.id,
                TaskMoveDirection.UP
            )
        },

        onMoveDown = { task ->

            viewModel.moveTask(
                task.id,
                TaskMoveDirection.DOWN
            )
        }
    )

    if (showDialog) {

        AddEditTaskDialog(

            task = editingTask,

            onDismiss = {

                showDialog = false
                editingTask = null
            },

            onSave = { data ->

                if (
                    data.reminderAt != null &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {

                    notificationPermissionLauncher.launch(
                        Manifest.permission.POST_NOTIFICATIONS
                    )
                }

                val currentTask = editingTask

                if (currentTask == null) {

                    viewModel.addTask(data)

                } else {

                    viewModel.updateTask(
                        currentTask,
                        data
                    )
                }

                showDialog = false
                editingTask = null
            }
        )
    }
}

@Composable
fun TaskListScreen(
    tasks: List<Task>,
    selectedFilter: TaskFilter,
    selectedCategory: TaskCategoryFilter,
    selectedSort: TaskSortOption,
    snackBarHostState: SnackbarHostState,

    onFilterChange: (TaskFilter) -> Unit,
    onCategoryChange: (TaskCategoryFilter) -> Unit,
    onSortChange: (TaskSortOption) -> Unit,

    onAddClick: () -> Unit,
    onToggleTask: (Task) -> Unit,
    onEditTask: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit,
    onMoveUp: (Task) -> Unit,
    onMoveDown: (Task) -> Unit
) {

    var sortMenuExpanded by rememberSaveable {
        mutableStateOf(false)
    }

    val visibleTasks = remember(
        tasks,
        selectedFilter,
        selectedCategory,
        selectedSort
    ) {

        val filtered = tasks.filter { task ->

            val matchesStatus = when (selectedFilter) {

                TaskFilter.ALL -> true

                TaskFilter.ACTIVE -> !task.isCompleted

                TaskFilter.COMPLETED -> task.isCompleted
            }

            val matchesCategory =
                selectedCategory.value == null ||
                        task.category == selectedCategory.value

            matchesStatus && matchesCategory
        }

        when (selectedSort) {

            TaskSortOption.MANUAL -> filtered

            TaskSortOption.NEWEST -> {

                filtered.sortedByDescending {
                    it.createdAt
                }
            }

            TaskSortOption.DUE_DATE -> {

                filtered.sortedWith(
                    compareBy<Task> {
                        it.dueDate == null
                    }.thenBy {
                        it.dueDate ?: Long.MAX_VALUE
                    }.thenByDescending {
                        it.createdAt
                    }
                )
            }

            TaskSortOption.PRIORITY -> {

                filtered.sortedWith(
                    compareBy<Task> {

                        when (it.priority) {

                            "High" -> 0

                            "Medium" -> 1

                            else -> 2
                        }

                    }.thenBy {
                        it.dueDate ?: Long.MAX_VALUE
                    }.thenByDescending {
                        it.createdAt
                    }
                )
            }
        }
    }

    val canManuallyReorder =
        selectedSort == TaskSortOption.MANUAL &&
                selectedFilter == TaskFilter.ALL &&
                selectedCategory == TaskCategoryFilter.ALL

    val activeCount = tasks.count {
        !it.isCompleted
    }

    val completedCount = tasks.count {
        it.isCompleted
    }

    Scaffold(

        modifier = Modifier.fillMaxSize(),

        snackbarHost = {
            SnackbarHost(snackBarHostState)
        },

        floatingActionButton = {

            ExtendedFloatingActionButton(

                onClick = onAddClick,

                icon = {

                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )
                },

                text = {
                    Text("Add Task")
                }
            )
        }

    ) { innerPadding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Text(
                text = "My Tasks",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = "$activeCount active • $completedCount completed",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            TabRow(
                selectedTabIndex = TaskFilter.entries.indexOf(
                    selectedFilter
                )
            ) {

                TaskFilter.entries.forEach { filter ->

                    Tab(

                        selected = selectedFilter == filter,

                        onClick = {
                            onFilterChange(filter)
                        },

                        text = {
                            Text(filter.label)
                        }
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text = "Categories",
                style = MaterialTheme.typography.titleSmall
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Row(

                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(
                        rememberScrollState()
                    ),

                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                TaskCategoryFilter.entries.forEach { category ->

                    FilterChip(

                        selected = selectedCategory == category,

                        onClick = {
                            onCategoryChange(category)
                        },

                        label = {
                            Text(category.label)
                        }
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    text = "Sort by",
                    style = MaterialTheme.typography.titleSmall
                )

                Box {

                    TextButton(
                        onClick = {
                            sortMenuExpanded = true
                        }
                    ) {

                        Text(selectedSort.label)
                    }

                    DropdownMenu(

                        expanded = sortMenuExpanded,

                        onDismissRequest = {
                            sortMenuExpanded = false
                        }

                    ) {

                        TaskSortOption.entries.forEach { option ->

                            DropdownMenuItem(

                                text = {
                                    Text(option.label)
                                },

                                onClick = {

                                    onSortChange(option)
                                    sortMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            if (
                selectedSort == TaskSortOption.MANUAL &&
                !canManuallyReorder
            ) {

                Text(
                    text = "Switch to All tasks and All categories to reorder tasks manually.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (visibleTasks.isEmpty()) {

                Box(

                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),

                    contentAlignment = Alignment.Center
                ) {

                    Text(

                        text = when {

                            selectedFilter == TaskFilter.ACTIVE &&
                                    selectedCategory == TaskCategoryFilter.ALL -> {
                                "No active tasks"
                            }

                            selectedFilter == TaskFilter.COMPLETED &&
                                    selectedCategory == TaskCategoryFilter.ALL -> {
                                "No completed tasks"
                            }

                            selectedCategory != TaskCategoryFilter.ALL -> {
                                "No tasks in this category"
                            }

                            else -> {
                                "No tasks yet. Add your first task!"
                            }
                        },

                        style = MaterialTheme.typography.bodyLarge,

                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

            } else {

                LazyColumn(

                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),

                    contentPadding = PaddingValues(
                        vertical = 12.dp
                    ),

                    verticalArrangement = Arrangement.spacedBy(8.dp)

                ) {

                    itemsIndexed(

                        items = visibleTasks,

                        key = { _, task ->
                            task.id
                        }

                    ) { index, task ->

                        TaskItem(

                            task = task,

                            onToggle = onToggleTask,

                            onEdit = onEditTask,

                            onDelete = onDeleteTask,

                            onMoveUp = onMoveUp,

                            onMoveDown = onMoveDown,

                            showMoveControls = canManuallyReorder,

                            canMoveUp = index > 0,

                            canMoveDown = index < visibleTasks.lastIndex
                        )
                    }
                }
            }
        }
    }
}