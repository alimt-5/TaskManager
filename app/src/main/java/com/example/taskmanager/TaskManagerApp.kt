package com.example.taskmanager

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.taskmanager.tasks.presentation.screen.BackupScreen
import com.example.taskmanager.tasks.presentation.screen.DashboardScreen
import com.example.taskmanager.tasks.presentation.screen.HabitScreen
import com.example.taskmanager.tasks.presentation.screen.StatsScreen
import com.example.taskmanager.tasks.presentation.screen.TaskListRoute

private data class AppDestination(
    val label: String,
    val icon: ImageVector
)

@Composable
fun TaskManagerApp() {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val destinations = listOf(
        AppDestination("Today", Icons.Default.Home),
        AppDestination("Tasks", Icons.AutoMirrored.Filled.ListAlt),
        AppDestination("Habits", Icons.Default.CheckCircle),
        AppDestination("Insights", Icons.Default.Assessment),
        AppDestination("Backup", Icons.Default.Backup)
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                destinations.forEachIndexed { index, destination ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = destination.label
                            )
                        },
                        label = { Text(destination.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (selectedTab) {
                    0 -> DashboardScreen(
                        onOpenTasks = { selectedTab = 1 },
                        onOpenHabits = { selectedTab = 2 },
                        onOpenInsights = { selectedTab = 3 }
                    )
                    1 -> TaskListRoute()
                    2 -> HabitScreen()
                    3 -> StatsScreen()
                else -> BackupScreen()
            }
        }
    }
}
