package com.example.taskmanager.tasks.presentation.screen

import androidx.compose.material3.AlertDialog
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.taskmanager.tasks.presentation.state.todayFlow
import com.example.taskmanager.tasks.presentation.viewmodel.TaskViewModel
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun TaskListRoute(viewModel: TaskViewModel = hiltViewModel()) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var selectedFilter by rememberSaveable { mutableStateOf(TaskFilter.ALL) }
    var selectedCategory by rememberSaveable { mutableStateOf(TaskCategoryFilter.ALL) }
    var selectedSort by rememberSaveable { mutableStateOf(TaskSortOption.MANUAL) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var editingTaskId by rememberSaveable { mutableStateOf<Long?>(null) }
    val editingTask = tasks.firstOrNull { it.id == editingTaskId }
    var taskToDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) scope.launch {
            snackBarHostState.showSnackbar("Notifications are disabled. You can enable them in Settings.")
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is TaskUiEvent.ShowMessage -> snackBarHostState.showSnackbar(event.message)
            }
        }
    }

    TaskListScreen(
        tasks = tasks,
        selectedFilter = selectedFilter,
        selectedCategory = selectedCategory,
        selectedSort = selectedSort,
        searchQuery = searchQuery,
        snackBarHostState = snackBarHostState,
        onSearchChange = { searchQuery = it },
        onFilterChange = { selectedFilter = it },
        onCategoryChange = { selectedCategory = it },
        onSortChange = { selectedSort = it },
        onAddClick = { editingTaskId = null; showDialog = true },
        onToggleTask = viewModel::toggleTask,
        onEditTask = { editingTaskId = it.id; showDialog = true },
        onDeleteTask = { taskToDeleteId = it.id },
        onMoveUp = { viewModel.moveTask(it.id, TaskMoveDirection.UP) },
        onMoveDown = { viewModel.moveTask(it.id, TaskMoveDirection.DOWN) }
    )

    if (showDialog) {
        AddEditTaskDialog(
            task = editingTask,
            onDismiss = { showDialog = false; editingTaskId = null },
            onSave = { data ->
                if (data.reminderAt != null && Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                val current = editingTask
                if (current == null) viewModel.addTask(data) else viewModel.updateTask(current, data)
                showDialog = false
                editingTaskId = null
            }
        )
    }
    taskToDeleteId?.let { id ->
        AlertDialog(
            onDismissRequest = { taskToDeleteId = null },
            title = { Text("Delete task?") },
            text = { Text("This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteTask(id)
                    taskToDeleteId = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { taskToDeleteId = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TaskListScreen(
    tasks: List<Task>,
    selectedFilter: TaskFilter,
    selectedCategory: TaskCategoryFilter,
    selectedSort: TaskSortOption,
    searchQuery: String,
    snackBarHostState: SnackbarHostState,
    onSearchChange: (String) -> Unit,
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
    var sortMenuExpanded by rememberSaveable { mutableStateOf(false) }
    val zone = remember { ZoneId.systemDefault() }
    val today by remember { todayFlow() }.collectAsStateWithLifecycle(LocalDate.now())
    val activeCount = tasks.count { !it.isCompleted }
    val doneCount = tasks.count { it.isCompleted }

    val visibleTasks = remember(tasks, selectedFilter, selectedCategory, selectedSort, searchQuery) {
        val filtered = tasks.filter { task ->
            val statusMatches = when (selectedFilter) {
                TaskFilter.ALL -> true
                TaskFilter.ACTIVE -> !task.isCompleted
                TaskFilter.COMPLETED -> task.isCompleted
            }
            val categoryMatches = selectedCategory.value == null || task.category == selectedCategory.value
            val queryMatches = searchQuery.isBlank() || task.title.contains(searchQuery.trim(), ignoreCase = true)
            statusMatches && categoryMatches && queryMatches
        }
        when (selectedSort) {
            TaskSortOption.MANUAL -> filtered
            TaskSortOption.NEWEST -> filtered.sortedByDescending { it.createdAt }
            TaskSortOption.DUE_DATE -> filtered.sortedWith(
                compareBy<Task> { it.dueDate == null }.thenBy { it.dueDate ?: Long.MAX_VALUE }
            )
            TaskSortOption.PRIORITY -> filtered.sortedWith(
                compareBy<Task> { when (it.priority) { "High" -> 0; "Medium" -> 1; else -> 2 } }
                    .thenBy { it.dueDate ?: Long.MAX_VALUE }
            )
        }
    }

    val manualReorderEnabled = selectedSort == TaskSortOption.MANUAL &&
        selectedFilter == TaskFilter.ALL && selectedCategory == TaskCategoryFilter.ALL && searchQuery.isBlank()

    Scaffold(
        snackbarHost = { SnackbarHost(snackBarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("New task") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Tasks", style = MaterialTheme.typography.headlineLarge)
                    Text("Keep your priorities clear and your momentum going.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    SummaryTile("Active", activeCount.toString(), Modifier.weight(1f), MaterialTheme.colorScheme.primaryContainer)
                    SummaryTile("Completed", doneCount.toString(), Modifier.weight(1f), MaterialTheme.colorScheme.secondaryContainer)
                    SummaryTile("Total", tasks.size.toString(), Modifier.weight(1f), MaterialTheme.colorScheme.tertiaryContainer)
                }
            }
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = { Text("Search tasks") },
                    shape = MaterialTheme.shapes.large
                )
            }
            item {
                TabRow(selectedTabIndex = TaskFilter.entries.indexOf(selectedFilter)) {
                    TaskFilter.entries.forEach { filter ->
                        Tab(selected = selectedFilter == filter, onClick = { onFilterChange(filter) }, text = { Text(filter.label) })
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Categories", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TaskCategoryFilter.entries.forEach { category ->
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = { onCategoryChange(category) },
                                label = { Text(category.label) }
                            )
                        }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Your list", style = MaterialTheme.typography.titleLarge)
                        Text("${visibleTasks.size} tasks shown", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    androidx.compose.foundation.layout.Box {
                        TextButton(onClick = { sortMenuExpanded = true }) { Text("Sort: ${selectedSort.label}") }
                        DropdownMenu(expanded = sortMenuExpanded, onDismissRequest = { sortMenuExpanded = false }) {
                            TaskSortOption.entries.forEach { option ->
                                DropdownMenuItem(text = { Text(option.label) }, onClick = { onSortChange(option); sortMenuExpanded = false })
                            }
                        }
                    }
                }
            }
            if (visibleTasks.isEmpty()) {
                item {
                    EmptyTasksState(
                        title = if (searchQuery.isNotBlank()) "No matching tasks" else "Nothing here yet",
                        message = if (searchQuery.isNotBlank()) "Try another search term or change your filters." else "Add a task to start building your day."
                    )
                }
            } else {
                itemsIndexed(visibleTasks, key = { _, task -> task.id }) { index, task ->
                    TaskItem(
                        task = task,
                        onToggle = onToggleTask,
                        onEdit = onEditTask,
                        onDelete = onDeleteTask,
                        onMoveUp = onMoveUp,
                        onMoveDown = onMoveDown,
                        showMoveControls = manualReorderEnabled,
                        canMoveUp = index > 0,
                        canMoveDown = index < visibleTasks.lastIndex,
                        isOverdue = !task.isCompleted && task.dueDate?.let {
                            Instant.ofEpochMilli(it).atZone(zone).toLocalDate().isBefore(today)
                        } == true
                    )
                }
            }
            if (visibleTasks.isNotEmpty()) {
                item {
                    Text(
                        if (manualReorderEnabled) "Tip: use the arrows to arrange your list." else "Switch to Manual + All to reorder tasks.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryTile(title: String, value: String, modifier: Modifier, color: androidx.compose.ui.graphics.Color) {
    androidx.compose.material3.Surface(modifier, shape = MaterialTheme.shapes.large, color = color) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun EmptyTasksState(title: String, message: String) {
    androidx.compose.material3.Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(Modifier.padding(26.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
