package com.grupopulpo.challengearcana.data.repository

import com.grupopulpo.challengearcana.data.model.Character
import com.grupopulpo.challengearcana.data.model.CharactersPage
import com.grupopulpo.challengearcana.data.model.Episode
import com.grupopulpo.challengearcana.data.remote.RickAndMortyApi

class CharactersRepository(
    private val api: RickAndMortyApi,
) {

    suspend fun getCharactersPage(page: Int): CharactersPage {
        val response = api.getCharacters(page)
        return CharactersPage(
            characters = response.results,
            hasMore = response.info.next != null,
        )
    }

    suspend fun getCharacterById(id: Int): Character =
        api.getCharacterById(id)

    /**
     * Obtienes episodios de una lista de URL de API (con la estructura de Character.episode).
     * La API de R&M devuelve un único objeto para /episode/{id} y una lista para
     * episode/{id1},{id2}, por lo que la bifurcación se basa en la cantidad.
     */
    suspend fun getEpisodesFromUrls(episodeUrls: List<String>): List<Episode> {
        val ids = episodeUrls.map { it.substringAfterLast("/").toInt() }
        return when {
            ids.isEmpty() -> emptyList()
            ids.size == 1 -> listOf(api.getEpisode(ids.first()))
            else -> api.getEpisodesByIds(ids.joinToString(","))
        }
    }
}