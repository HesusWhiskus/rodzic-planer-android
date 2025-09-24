package com.rodzicplaner.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rodzicplaner.presentation.screens.*

@Composable
fun RodzicPlanerNavigation() {
    val navController = rememberNavController()
    
    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                navController = navController
            )
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onNavigateToAddTask = {
                        navController.navigate(Screen.AddTask.route)
                    },
                    onNavigateToAddChild = {
                        navController.navigate(Screen.AddChild.route)
                    },
                    onNavigateToTaskList = {
                        navController.navigate(Screen.TaskList.route)
                    },
                    onNavigateToCalendar = {
                        navController.navigate(Screen.Calendar.route)
                    }
                )
            }
            composable(Screen.TaskList.route) {
                TaskListScreen(
                    onNavigateToAddTask = {
                        navController.navigate(Screen.AddTask.route)
                    },
                    onNavigateToEditTask = { taskId ->
                        navController.navigate("${Screen.EditTask.route}/$taskId")
                    }
                )
            }
            composable(Screen.Calendar.route) {
                CalendarScreen(
                    onNavigateToAddNote = {
                        navController.navigate(Screen.AddNote.route)
                    },
                    onNavigateToEditNote = { noteId ->
                        navController.navigate("${Screen.EditNote.route}/$noteId")
                    }
                )
            }
            composable(Screen.ChildProfile.route) {
                ChildProfileScreen(
                    onNavigateToAddChild = {
                        navController.navigate(Screen.AddChild.route)
                    },
                    onNavigateToEditChild = { childId ->
                        navController.navigate("${Screen.EditChild.route}/$childId")
                    }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onNavigateToSync = {
                        navController.navigate(Screen.Sync.route)
                    }
                )
            }
            composable(Screen.AddChild.route) {
                AddChildScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
            composable("${Screen.EditChild.route}/{childId}") { backStackEntry ->
                val childId = backStackEntry.arguments?.getString("childId") ?: ""
                EditChildScreen(
                    childId = childId,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Screen.AddTask.route) {
                AddTaskScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
            composable("${Screen.EditTask.route}/{taskId}") { backStackEntry ->
                val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
                EditTaskScreen(
                    taskId = taskId,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Screen.AddNote.route) {
                AddNoteScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
            composable("${Screen.EditNote.route}/{noteId}") { backStackEntry ->
                val noteId = backStackEntry.arguments?.getString("noteId") ?: ""
                EditNoteScreen(
                    noteId = noteId,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Screen.Sync.route) {
                SyncScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
            composable("${Screen.AddAlarm.route}/{taskId}") { backStackEntry ->
                val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
                AddAlarmScreen(
                    taskId = taskId,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

@Composable
fun BottomNavigationBar(
    navController: androidx.navigation.NavController
) {
    val items = listOf(
        BottomNavItem(
            route = Screen.Dashboard.route,
            label = "Dashboard",
            icon = Icons.Default.Home
        ),
        BottomNavItem(
            route = Screen.TaskList.route,
            label = "Zadania",
            icon = Icons.Default.Assignment
        ),
        BottomNavItem(
            route = Screen.Calendar.route,
            label = "Kalendarz",
            icon = Icons.Default.CalendarToday
        ),
        BottomNavItem(
            route = Screen.ChildProfile.route,
            label = "Dzieci",
            icon = Icons.Default.Person
        ),
        BottomNavItem(
            route = Screen.Settings.route,
            label = "Ustawienia",
            icon = Icons.Default.Settings
        )
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    BottomNavigation {
        items.forEach { item ->
            BottomNavigationItem(
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label) },
                selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object TaskList : Screen("task_list")
    object Calendar : Screen("calendar")
    object ChildProfile : Screen("child_profile")
    object Settings : Screen("settings")
    object AddChild : Screen("add_child")
    object EditChild : Screen("edit_child")
    object AddTask : Screen("add_task")
    object EditTask : Screen("edit_task")
    object AddNote : Screen("add_note")
    object EditNote : Screen("edit_note")
    object Sync : Screen("sync")
    object AddAlarm : Screen("add_alarm")
}

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)
