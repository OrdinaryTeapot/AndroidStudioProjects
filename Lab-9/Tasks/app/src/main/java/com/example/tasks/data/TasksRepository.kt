package com.example.tasks.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.LocalDate

interface TasksRepository {
    // Room
    fun getTasksForDateStream(date: LocalDate): Flow<List<Task>>
    fun getTaskStream(id: Int): Flow<Task?>
    suspend fun insertTask(task: Task)
    suspend fun updateTask(task: Task)
    suspend fun deleteTask(task: Task)

    // DataStore
    val selectedDate: Flow<LocalDate>
    val sortOrder: Flow<SortOrder>
    suspend fun saveSelectedDate(date: LocalDate)
    suspend fun saveSortOrder(order: SortOrder)
}

/** Экземпляр DataStore передаётся в репозиторий как зависимость. */
class OfflineTasksRepository(
    private val taskDao: TaskDao,
    private val dataStore: DataStore<Preferences>,
) : TasksRepository {

    private companion object {
        val SELECTED_DATE = longPreferencesKey("selected_date_epoch_day")
        val SORT_ORDER = stringPreferencesKey("sort_order")
    }

    private val preferences: Flow<Preferences> = dataStore.data.catch {
        if (it is IOException) emit(emptyPreferences()) else throw it
    }

    override fun getTasksForDateStream(date: LocalDate) = taskDao.getTasksForDate(date.toEpochDay())
    override fun getTaskStream(id: Int) = taskDao.getTask(id)
    override suspend fun insertTask(task: Task) = taskDao.insert(task)
    override suspend fun updateTask(task: Task) = taskDao.update(task)
    override suspend fun deleteTask(task: Task) = taskDao.delete(task)

    override val selectedDate: Flow<LocalDate> = preferences.map { prefs ->
        prefs[SELECTED_DATE]?.let(LocalDate::ofEpochDay) ?: LocalDate.now()
    }

    override val sortOrder: Flow<SortOrder> = preferences.map { prefs ->
        prefs[SORT_ORDER]
            ?.let { name -> SortOrder.entries.firstOrNull { it.name == name } }
            ?: SortOrder.TIME_ASC
    }

    override suspend fun saveSelectedDate(date: LocalDate) {
        dataStore.edit { it[SELECTED_DATE] = date.toEpochDay() }
    }

    override suspend fun saveSortOrder(order: SortOrder) {
        dataStore.edit { it[SORT_ORDER] = order.name }
    }
}
