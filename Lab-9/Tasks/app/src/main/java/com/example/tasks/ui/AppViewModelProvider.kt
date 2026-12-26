package com.example.tasks.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.createSavedStateHandle
import com.example.tasks.TasksApplication
import com.example.tasks.ui.home.HomeViewModel
import com.example.tasks.ui.task.TaskDetailsViewModel
import com.example.tasks.ui.task.TaskFormViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { HomeViewModel(tasksApplication().container.tasksRepository) }
        initializer {
            TaskFormViewModel(createSavedStateHandle(), tasksApplication().container.tasksRepository)
        }
        initializer {
            TaskDetailsViewModel(createSavedStateHandle(), tasksApplication().container.tasksRepository)
        }
    }
}

private fun CreationExtras.tasksApplication(): TasksApplication =
    this[APPLICATION_KEY] as TasksApplication

const val TASK_ID_ARG = "taskId"
