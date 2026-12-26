package com.example.shoppinglist.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shoppinglist.data.local.ListSummary
import com.example.shoppinglist.data.repository.ShoppingRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val lists: List<ListSummary> = emptyList(),
    val isLoading: Boolean = true
)

sealed interface HomeEvent {
    data class CreateList(val name: String) : HomeEvent
    data class DeleteList(val id: Long) : HomeEvent
}

class HomeViewModel(private val repository: ShoppingRepository) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = repository.observeLists()
        .map { HomeUiState(lists = it, isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun onEvent(event: HomeEvent) {
        viewModelScope.launch {
            when (event) {
                is HomeEvent.CreateList -> {
                    val name = event.name.trim()
                    if (name.isNotEmpty()) repository.createList(name)
                }
                is HomeEvent.DeleteList -> repository.deleteList(event.id)
            }
        }
    }
}
