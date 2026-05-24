package com.grupopulpo.challengearcana.ui.characters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.grupopulpo.challengearcana.data.remote.NetworkModule
import com.grupopulpo.challengearcana.data.repository.CharactersRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CharactersViewModel(
    private val repository: CharactersRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<CharactersUiState>(CharactersUiState.Loading)
    val uiState: StateFlow<CharactersUiState> = _uiState.asStateFlow()

    private var currentPage = 0

    init {
        loadCharacters()
    }

    /** Initial load and Retry. Resets pagination. */
    fun loadCharacters() {
        viewModelScope.launch {
            _uiState.value = CharactersUiState.Loading
            currentPage = 0
            try {
                val page = repository.getCharactersPage(page = 1)
                currentPage = 1
                _uiState.value = CharactersUiState.Success(
                    characters = page.characters,
                    canLoadMore = page.hasMore,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = CharactersUiState.Error(
                    e.message ?: "Could not load characters"
                )
            }
        }
    }

    /**
     * Appends the next page to the current Success list. No-op if already loading,
     * at the end, or in an error state (use [retryLoadMore] to recover).
     */
    fun loadNextPage() {
        val current = _uiState.value as? CharactersUiState.Success ?: return
        if (current.isLoadingMore || !current.canLoadMore || current.loadMoreError) return

        viewModelScope.launch {
            _uiState.value = current.copy(isLoadingMore = true, loadMoreError = false)
            try {
                val nextPage = repository.getCharactersPage(page = currentPage + 1)
                currentPage += 1
                _uiState.value = CharactersUiState.Success(
                    characters = current.characters + nextPage.characters,
                    isLoadingMore = false,
                    canLoadMore = nextPage.hasMore,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Keep the list, surface the error in a footer so the user can retry
                // explicitly instead of silently chain-failing on every scroll tick.
                _uiState.value = current.copy(
                    isLoadingMore = false,
                    loadMoreError = true,
                )
            }
        }
    }

    /** Clears the pagination error and tries the next page again. */
    fun retryLoadMore() {
        val current = _uiState.value as? CharactersUiState.Success ?: return
        if (current.isLoadingMore || !current.loadMoreError) return
        _uiState.value = current.copy(loadMoreError = false)
        loadNextPage()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CharactersViewModel(
                    repository = CharactersRepository(NetworkModule.rickAndMortyApi)
                )
            }
        }
    }
}