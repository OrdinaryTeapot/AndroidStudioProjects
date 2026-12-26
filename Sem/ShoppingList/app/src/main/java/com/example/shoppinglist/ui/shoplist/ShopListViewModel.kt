package com.example.shoppinglist.ui.shoplist

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.shoppinglist.data.local.ShopItemEntity
import com.example.shoppinglist.data.repository.ShoppingRepository
import com.example.shoppinglist.ui.navigation.ShopListRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SortOrder {
    DEFAULT,
    NAME,
    QUANTITY
}

data class ShopListUiState(
    val listName: String = "",
    val items: List<ShopItemEntity> = emptyList(),
    val sortOrder: SortOrder = SortOrder.DEFAULT,
    val isLoading: Boolean = true
)

sealed interface ShopListEvent {
    data class ToggleBought(val item: ShopItemEntity) : ShopListEvent
    data class Delete(val item: ShopItemEntity) : ShopListEvent
    data class ChangeSort(val sortOrder: SortOrder) : ShopListEvent
}

class ShopListViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ShoppingRepository
) : ViewModel() {

    // Типизированный аргумент навигации
    val listId: Long = savedStateHandle.toRoute<ShopListRoute>().listId

    private val sortOrder = MutableStateFlow(SortOrder.DEFAULT)

    val uiState: StateFlow<ShopListUiState> = combine(
        repository.observeList(listId),
        repository.observeItems(listId),
        sortOrder
    ) { list, items, sort ->
        val sortedItems = when (sort) {
            SortOrder.DEFAULT -> items
            SortOrder.NAME -> items.sortedWith(compareBy({ it.bought }, { it.name.lowercase() }))
            SortOrder.QUANTITY -> items.sortedWith(compareBy({ it.bought }, { -it.quantity }))
        }
        ShopListUiState(
            listName = list?.name.orEmpty(),
            items = sortedItems,
            sortOrder = sort,
            isLoading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ShopListUiState())

    fun onEvent(event: ShopListEvent) {
        viewModelScope.launch {
            when (event) {
                is ShopListEvent.ToggleBought -> repository.setBought(event.item.id, !event.item.bought)
                is ShopListEvent.Delete -> repository.deleteItem(event.item)
                is ShopListEvent.ChangeSort -> sortOrder.value = event.sortOrder
            }
        }
    }
}
