package com.grupopulpo.challengearcana.data.model

import kotlinx.serialization.Serializable

@Serializable
data class LocationRef(
    val name: String,
    val url: String,
)