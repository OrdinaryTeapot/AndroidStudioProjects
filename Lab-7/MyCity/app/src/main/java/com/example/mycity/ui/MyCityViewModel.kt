package com.example.mycity.ui

import androidx.lifecycle.ViewModel
import com.example.mycity.data.LocalPlacesDataProvider
import com.example.mycity.model.CategoryType
import com.example.mycity.model.Place
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MyCityUiState(
    val categories: List<CategoryType> = CategoryType.entries,
    val currentCategory: CategoryType = CategoryType.CoffeeShops,
    val currentPlacesList: List<Place> = LocalPlacesDataProvider.getPlacesByCategory(CategoryType.CoffeeShops),
    val currentSelectedPlace: Place = LocalPlacesDataProvider.getPlacesByCategory(CategoryType.CoffeeShops).first()
)

class MyCityViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(MyCityUiState())
    val uiState: StateFlow<MyCityUiState> = _uiState.asStateFlow()

    fun updateCurrentCategory(category: CategoryType) {
        val places = LocalPlacesDataProvider.getPlacesByCategory(category)
        _uiState.update {
            it.copy(
                currentCategory = category,
                currentPlacesList = places,
                currentSelectedPlace = places.first()
            )
        }
    }

    fun updateSelectedPlace(place: Place) {
        _uiState.update {
            it.copy(currentSelectedPlace = place)
        }
    }
}
