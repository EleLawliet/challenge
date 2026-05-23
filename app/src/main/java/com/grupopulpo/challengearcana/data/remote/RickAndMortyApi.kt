package com.grupopulpo.challengearcana.data.remote

import retrofit2.http.GET

interface RickAndMortyApi {
    @GET("character")
    suspend fun getCharacters(): CharactersResponse
}