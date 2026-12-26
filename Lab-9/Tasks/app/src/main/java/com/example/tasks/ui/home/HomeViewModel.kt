package com.example.tasks.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasks.data.SortOrder
import com.example.tasks.data.Task
import com.example.tasks.data.TasksRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HomeUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val sortOrder: SortOrder = SortOrder.TIME_ASC,
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = true,
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(private val repository: TasksRepository) : ViewModel() {

    val uiState: StateFlow<HomeUiState> =
        combine(repository.selectedDate, repository.sortOrder) { date, order -> date to order }
            .flatMapLatest { (date, order) ->
                repository.getTasksForDateStream(date).map { tasks ->
                    HomeUiState(date, order, tasks.sortedWith(order.comparator()), isLoading = false)
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun selectDate(date: LocalDate) {
        viewModelScope.launch { repository.saveSelectedDate(date) }
    }

    fun setSortOrder(order: SortOrder) {
        viewModelScope.launch { repository.saveSortOrder(order) }
    }
}

private fun SortOrder.comparator(): Comparator<Task> = when (this) {
    SortOrder.TIME_ASC -> compareBy<Task> { it.timeMinutes }.thenBy(String.CASE_INSENSITIVE_ORDER) { it.title }
    SortOrder.TIME_DESC -> compareByDescending<Task> { it.timeMinutes }.thenBy(String.CASE_INSENSITIVE_ORDER) { it.title }
    SortOrder.TITLE_ASC -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }
    SortOrder.TITLE_DESC -> compareByDescending(String.CASE_INSENSITIVE_ORDER) { it.title }
}
