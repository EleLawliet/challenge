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
     * Fetches episodes from a list of API URLs (the shape Character.episode has).
     * The R&M API returns a single object for /episode/{id} and a list for
     * /episode/{id1},{id2}, so we branch on count.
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