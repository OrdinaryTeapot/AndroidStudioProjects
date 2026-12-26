package com.example.tasks.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.tasks.ui.home.HomeScreen
import com.example.tasks.ui.task.TaskDetailsScreen
import com.example.tasks.ui.task.TaskFormScreen

private const val HOME = "home"
private const val ENTRY = "entry"
private const val DETAILS = "details"
private const val EDIT = "edit"

@Composable
fun TasksNavHost() {
    val nav = rememberNavController()
    val idArg = listOf(navArgument(TASK_ID_ARG) { type = NavType.IntType })

    NavHost(navController = nav, startDestination = HOME) {
        composable(HOME) {
            HomeScreen(
                onAddTask = { nav.navigate(ENTRY) },
                onTaskClick = { nav.navigate("$DETAILS/$it") },
            )
        }
        composable(ENTRY) {
            TaskFormScreen(onNavigateUp = { nav.navigateUp() })
        }
        composable("$DETAILS/{$TASK_ID_ARG}", arguments = idArg) {
            TaskDetailsScreen(
                onNavigateUp = { nav.navigateUp() },
                onEdit = { nav.navigate("$EDIT/$it") },
            )
        }
        composable("$EDIT/{$TASK_ID_ARG}", arguments = idArg) {
            TaskFormScreen(onNavigateUp = { nav.navigateUp() })
        }
    }
}
