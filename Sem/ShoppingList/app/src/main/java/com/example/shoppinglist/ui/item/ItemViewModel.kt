package com.example.shoppinglist.ui.item

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.shoppinglist.data.local.ShopItemEntity
import com.example.shoppinglist.data.repository.ShoppingRepository
import com.example.shoppinglist.ui.navigation.ItemRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ItemUiState(
    val name: String = "",
    val quantity: String = "1",
    val description: String = "",
    val isEditing: Boolean = false,
    val nameError: Boolean = false,
    val isSaved: Boolean = false
)

sealed interface ItemEvent {
    data class NameChanged(val value: String) : ItemEvent
    data class QuantityChanged(val value: String) : ItemEvent
    data class DescriptionChanged(val value: String) : ItemEvent
    data class ProductPicked(val title: String, val description: String) : ItemEvent
    data object Save : ItemEvent
}

class ItemViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ShoppingRepository
) : ViewModel() {

    private val route = savedStateHandle.toRoute<ItemRoute>()
    private var bought = false

    private val _uiState = MutableStateFlow(ItemUiState(isEditing = route.itemId != 0L))
    val uiState: StateFlow<ItemUiState> = _uiState.asStateFlow()

    init {
        if (route.itemId != 0L) {
            viewModelScope.launch {
                repository.getItem(route.itemId)?.let { item ->
                    bought = item.bought
                    _uiState.update {
                        it.copy(name = item.name, quantity = item.quantity.toString(), description = item.description)
                    }
                }
            }
        }
    }

    fun onEvent(event: ItemEvent) {
        when (event) {
            is ItemEvent.NameChanged -> _uiState.update { it.copy(name = event.value, nameError = false) }
            is ItemEvent.QuantityChanged ->
                _uiState.update { it.copy(quantity = event.value.filter(Char::isDigit).take(4)) }
            is ItemEvent.DescriptionChanged -> _uiState.update { it.copy(description = event.value) }
            is ItemEvent.ProductPicked -> _uiState.update {
                it.copy(name = event.title, description = event.description, nameError = false)
            }
            ItemEvent.Save -> save()
        }
    }

    private var isSaving = false

    private fun save() {
        val state = _uiState.value
        if (state.name.isBlank() || state.isSaved || isSaving) {
            if (state.name.isBlank()) _uiState.update { it.copy(nameError = true) }
            return
        }
        isSaving = true
        viewModelScope.launch {
            repository.saveItem(
                ShopItemEntity(
                    id = route.itemId,
                    listId = route.listId,
                    name = state.name.trim(),
                    quantity = state.quantity.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                    description = state.description.trim(),
                    bought = bought
                )
            )
            _uiState.update { it.copy(isSaved = true) }
        }
    }
}
