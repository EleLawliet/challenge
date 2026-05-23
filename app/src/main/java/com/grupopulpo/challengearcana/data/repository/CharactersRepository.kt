package com.grupopulpo.challengearcana.data.repository

import com.grupopulpo.challengearcana.data.model.Character
import com.grupopulpo.challengearcana.data.remote.RickAndMortyApi

class CharactersRepository(
    private val api: RickAndMortyApi,
) {
    suspend fun getCharacters(): List<Character> = api.getCharacters().results
}