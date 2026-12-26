package com.example.artspaceapp.ui

import androidx.lifecycle.ViewModel
import com.example.artspaceapp.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ArtSpaceViewModel : ViewModel() {

    private val totalArtworks = 3

    private val _uiState = MutableStateFlow(ArtSpaceUiState())
    val uiState: StateFlow<ArtSpaceUiState> = _uiState.asStateFlow()

    fun showNextArtwork() {
        val nextIndex = if (_uiState.value.currentArtworkIndex == totalArtworks) {
            1
        } else {
            _uiState.value.currentArtworkIndex + 1
        }
        updateArtworkState(nextIndex)
    }

    fun showPreviousArtwork() {
        val prevIndex = if (_uiState.value.currentArtworkIndex == 1) {
            totalArtworks
        } else {
            _uiState.value.currentArtworkIndex - 1
        }
        updateArtworkState(prevIndex)
    }

    private fun updateArtworkState(index: Int) {
        _uiState.update { currentState ->
            when (index) {
                1 -> currentState.copy(
                    currentArtworkIndex = 1,
                    imageRes = R.drawable.impression__sunrise,
                    titleRes = R.string.artwork_1_title,
                    artistRes = R.string.artwork_1_artist,
                    yearRes = R.string.artwork_1_year
                )
                2 -> currentState.copy(
                    currentArtworkIndex = 2,
                    imageRes = R.drawable.the_starry_night,
                    titleRes = R.string.artwork_2_title,
                    artistRes = R.string.artwork_2_artist,
                    yearRes = R.string.artwork_2_year
                )
                else -> currentState.copy(
                    currentArtworkIndex = 3,
                    imageRes = R.drawable.the_persistence_of_memory,
                    titleRes = R.string.artwork_3_title,
                    artistRes = R.string.artwork_3_artist,
                    yearRes = R.string.artwork_3_year
                )
            }
        }
    }
}