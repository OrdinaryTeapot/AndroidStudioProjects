package com.example.tasks.ui.task

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasks.data.Task
import com.example.tasks.data.TasksRepository
import com.example.tasks.data.toMinutes
import com.example.tasks.ui.TASK_ID_ARG
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

data class TaskFormUiState(
    val title: String = "",
    val description: String = "",
    val date: LocalDate = LocalDate.now(),
    val time: LocalTime = LocalTime.now().withSecond(0).withNano(0),
) {
    val isValid: Boolean get() = title.isNotBlank()
}

/** Один ViewModel для создания (taskId == null) и редактирования задачи. */
class TaskFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: TasksRepository,
) : ViewModel() {

    private val taskId: Int? = savedStateHandle[TASK_ID_ARG]

    val isEditing: Boolean get() = taskId != null

    var uiState by mutableStateOf(TaskFormUiState())
        private set

    init {
        viewModelScope.launch {
            if (taskId != null) {
                val task = repository.getTaskStream(taskId).filterNotNull().first()
                uiState = TaskFormUiState(task.title, task.description, task.date, task.time)
            } else {
                // Новая задача по умолчанию создаётся на выбранную на главном экране дату
                uiState = uiState.copy(date = repository.selectedDate.first())
            }
        }
    }

    fun onTitleChange(value: String) { uiState = uiState.copy(title = value) }
    fun onDescriptionChange(value: String) { uiState = uiState.copy(description = value) }
    fun onDateChange(value: LocalDate) { uiState = uiState.copy(date = value) }
    fun onTimeChange(value: LocalTime) { uiState = uiState.copy(time = value) }

    suspend fun save() {
        val s = uiState
        if (!s.isValid) return
        val task = Task(
            id = taskId ?: 0,
            title = s.title.trim(),
            description = s.description.trim(),
            dateEpochDay = s.date.toEpochDay(),
            timeMinutes = s.time.toMinutes(),
        )
        if (taskId == null) repository.insertTask(task) else repository.updateTask(task)
    }
}
