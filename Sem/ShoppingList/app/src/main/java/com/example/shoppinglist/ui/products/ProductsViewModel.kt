package com.example.shoppinglist.ui.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shoppinglist.data.local.ProductEntity
import com.example.shoppinglist.data.repository.ProductRepository
import com.example.shoppinglist.domain.ErrorType
import com.example.shoppinglist.domain.Result
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProductsUiState(
    val products: List<ProductEntity> = emptyList(),
    val isLoading: Boolean = false,
    val error: ErrorType? = null,
    val errorCode: Int? = null
)

sealed interface ProductsEvent {
    data object Refresh : ProductsEvent
    data object ErrorShown : ProductsEvent
}

class ProductsViewModel(private val repository: ProductRepository) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<Pair<ErrorType, Int?>?>(null)
    private var refreshJob: Job? = null

    // Кэш (Room) отображается сразу; сеть лишь обновляет его.
    val uiState: StateFlow<ProductsUiState> = combine(
        repository.products,
        _isLoading,
        _error
    ) { products, isLoading, error ->
        ProductsUiState(
            products = products,
            isLoading = isLoading,
            error = error?.first,
            errorCode = error?.second
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProductsUiState(isLoading = true))

    init {
        refresh(force = false)
    }

    fun onEvent(event: ProductsEvent) {
        when (event) {
            ProductsEvent.Refresh -> refresh(force = true)
            ProductsEvent.ErrorShown -> _error.value = null
        }
    }

    private fun refresh(force: Boolean) {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                when (val result = repository.refresh(force)) {
                    is Result.Success -> {
                        _isLoading.value = false
                    }
                    is Result.Error -> {
                        _isLoading.value = false
                        _error.value = result.type to result.code
                    }
                }
            } catch (_: Exception) {
                _isLoading.value = false
                _error.value = ErrorType.NETWORK to null
            } finally {
                _isLoading.value = false
            }
        }
    }
}
