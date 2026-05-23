package com.grupopulpo.challengearcana.ui.characters

import com.grupopulpo.challengearcana.data.model.Character

sealed interface CharactersUiState {
    data object Loading : CharactersUiState
    data class Success(val characters: List<Character>) : CharactersUiState
    data class Error(val message: String) : CharactersUiState
}