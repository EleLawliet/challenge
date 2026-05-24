package com.grupopulpo.challengearcana.ui.characters

import com.grupopulpo.challengearcana.data.model.Character

sealed interface CharactersUiState {
    data object Loading : CharactersUiState
    data class Success(
        val characters: List<Character>,
        val isLoadingMore: Boolean = false,
        val canLoadMore: Boolean = true,
        val loadMoreError: Boolean = false,
    ) : CharactersUiState
    data class Error(val message: String) : CharactersUiState
}