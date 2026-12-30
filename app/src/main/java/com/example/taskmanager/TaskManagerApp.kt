package com.example.taskmanager

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import com.example.taskmanager.tasks.presentation.screen.BackupScreen
import com.example.taskmanager.tasks.presentation.screen.HabitScreen
import com.example.taskmanager.tasks.presentation.screen.StatsScreen
import com.example.taskmanager.tasks.presentation.screen.TaskListRoute

@Composable
fun TaskManagerApp() {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val labels = listOf("Tasks", "Habits", "Stats", "Backup")
    val icons = listOf(Icons.Default.List, Icons.Default.CheckCircle, Icons.Default.Assessment, Icons.Default.Backup)

    Scaffold(
        bottomBar = {
            NavigationBar {
                labels.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icons[index], contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { padding ->
        androidx.compose.foundation.layout.Box(Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> TaskListRoute()
                1 -> HabitScreen()
                2 -> StatsScreen()
                else -> BackupScreen()
            }
        }
    }
}
