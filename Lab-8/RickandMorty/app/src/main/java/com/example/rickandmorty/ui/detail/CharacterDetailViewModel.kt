package com.example.rickandmorty.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.rickandmorty.data.CharacterDto
import com.example.rickandmorty.data.EpisodeDto
import com.example.rickandmorty.data.repository.CharacterRepository
import com.example.rickandmorty.RickAndMortyApplication
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface CharacterDetailUiState {
    data object Loading : CharacterDetailUiState
    data class Success(
        val character: CharacterDto,
        val episodes: List<EpisodeDto>
    ) : CharacterDetailUiState
    data class Error(val message: String) : CharacterDetailUiState
}

class CharacterDetailViewModel(
    private val characterId: Int,
    private val repository: CharacterRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CharacterDetailUiState>(CharacterDetailUiState.Loading)
    val uiState: StateFlow<CharacterDetailUiState> = _uiState.asStateFlow()

    init {
        loadCharacter()
    }

    fun loadCharacter() {
        viewModelScope.launch {
            _uiState.value = CharacterDetailUiState.Loading
            try {
                val (character, episodes) = repository.getCharacterDetails(characterId)
                _uiState.value = CharacterDetailUiState.Success(character, episodes)
            } catch (e: Exception) {
                _uiState.value = CharacterDetailUiState.Error(e.localizedMessage ?: "Ошибка загрузки")
            }
        }
    }

    companion object {
        fun provideFactory(characterId: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[APPLICATION_KEY] as RickAndMortyApplication)
                CharacterDetailViewModel(characterId, app.container.characterRepository)
            }
        }
    }
}