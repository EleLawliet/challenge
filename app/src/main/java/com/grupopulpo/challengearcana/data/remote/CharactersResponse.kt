package com.grupopulpo.challengearcana.data.remote

import com.grupopulpo.challengearcana.data.model.Character
import com.grupopulpo.challengearcana.data.model.Info
import kotlinx.serialization.Serializable

@Serializable
data class CharactersResponse(
    val info: Info,
    val results: List<Character>,
)
