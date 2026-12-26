package com.example.rickandmorty.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.rickandmorty.data.CharacterDto
import com.example.rickandmorty.data.EpisodeDto
import com.example.rickandmorty.data.network.RickAndMortyApi
import com.example.rickandmorty.data.paging.CharacterPagingSource
import kotlinx.coroutines.flow.Flow

interface CharacterRepository {
    fun getCharactersStream(): Flow<PagingData<CharacterDto>>
    suspend fun getCharacterDetails(id: Int): Pair<CharacterDto, List<EpisodeDto>>
}

class NetworkCharacterRepository(
    private val api: RickAndMortyApi
) : CharacterRepository {

    override fun getCharactersStream(): Flow<PagingData<CharacterDto>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = { CharacterPagingSource(api) }
        ).flow
    }

    override suspend fun getCharacterDetails(id: Int): Pair<CharacterDto, List<EpisodeDto>> {
        val character = api.getCharacterById(id)
        val episodeIds = character.episode.mapNotNull { url ->
            url.substringAfterLast("/").toIntOrNull()
        }

        val episodes = when {
            episodeIds.isEmpty() -> emptyList()
            episodeIds.size == 1 -> listOf(api.getSingleEpisode(episodeIds.first()))
            else -> api.getEpisodesByIds(episodeIds.joinToString(","))
        }
        return character to episodes
    }
}