package com.example.tasks.data

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

interface AppContainer {
    val tasksRepository: TasksRepository
}

class AppDataContainer(private val context: Context) : AppContainer {
    override val tasksRepository: TasksRepository by lazy {
        OfflineTasksRepository(
            taskDao = TasksDatabase.getDatabase(context).taskDao(),
            dataStore = context.settingsDataStore,
        )
    }
}
