package com.example.rickandmorty.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.rickandmorty.data.CharacterDto
import com.example.rickandmorty.data.repository.CharacterRepository
import com.example.rickandmorty.RickAndMortyApplication
import kotlinx.coroutines.flow.Flow

data class CharactersListUiState(
    val charactersFlow: Flow<PagingData<CharacterDto>>
)

class CharactersListViewModel(
    repository: CharacterRepository
) : ViewModel() {

    val uiState = CharactersListUiState(
        charactersFlow = repository.getCharactersStream().cachedIn(viewModelScope)
    )

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[APPLICATION_KEY] as RickAndMortyApplication)
                CharactersListViewModel(app.container.characterRepository)
            }
        }
    }
}