package com.grupopulpo.challengearcana.data.remote

import com.grupopulpo.challengearcana.data.model.Character
import kotlinx.serialization.Serializable

@Serializable
data class CharactersResponse(
    val info: Info,
    val results: List<Character>,
)

@Serializable
data class Info(
    val next: String? = null,
)