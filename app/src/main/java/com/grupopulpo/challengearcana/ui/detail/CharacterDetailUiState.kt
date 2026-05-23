package com.grupopulpo.challengearcana.ui.detail

import com.grupopulpo.challengearcana.data.model.Character
import com.grupopulpo.challengearcana.data.model.Episode

sealed interface CharacterDetailUiState {
    data object Loading : CharacterDetailUiState
    data class Success(
        val character: Character,
        val episodes: List<Episode>,
    ) : CharacterDetailUiState
    data class Error(val message: String) : CharacterDetailUiState
}