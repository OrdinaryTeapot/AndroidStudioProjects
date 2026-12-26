package com.example.rickandmorty.di

import com.example.rickandmorty.data.network.RickAndMortyApi
import com.example.rickandmorty.data.repository.CharacterRepository
import com.example.rickandmorty.data.repository.NetworkCharacterRepository
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

interface AppContainer {
    val characterRepository: CharacterRepository
}

class DefaultAppContainer : AppContainer {

    private val baseUrl = "https://rickandmortyapi.com/api/"

    private val retrofit: Retrofit = Retrofit.Builder()
        .addConverterFactory(GsonConverterFactory.create())
        .baseUrl(baseUrl)
        .build()

    private val retrofitService: RickAndMortyApi by lazy {
        retrofit.create(RickAndMortyApi::class.java)
    }

    override val characterRepository: CharacterRepository by lazy {
        NetworkCharacterRepository(retrofitService)
    }
}
