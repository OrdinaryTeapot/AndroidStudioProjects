package com.example.rickandmorty.data.network

import com.example.rickandmorty.data.CharacterDto
import com.example.rickandmorty.data.CharacterResponse
import com.example.rickandmorty.data.EpisodeDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RickAndMortyApi {
    @GET("character")
    suspend fun getCharacters(@Query("page") page: Int): CharacterResponse

    @GET("character/{id}")
    suspend fun getCharacterById(@Path("id") id: Int): CharacterDto

    @GET("episode/{ids}")
    suspend fun getEpisodesByIds(@Path("ids") ids: String): List<EpisodeDto>

    @GET("episode/{id}")
    suspend fun getSingleEpisode(@Path("id") id: Int): EpisodeDto
}