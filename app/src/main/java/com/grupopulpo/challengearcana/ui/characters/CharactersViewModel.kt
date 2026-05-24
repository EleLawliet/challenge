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

    /** Carga inicial y reintento. Resetea la paginación. */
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
                    e.message ?: "No se pudieron cargar los personajes"
                )
            }
        }
    }

    /**
     * Anexa la siguiente página a la lista actual. No hace nada si ya está cargando,
     * si llegamos al final, o si hay un error (usar [retryLoadMore] para recuperarse).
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
                // Mantenemos la lista y exponemos el error en un footer para que el usuario
                // reintente a propósito, en vez de fallar en silencio en cada tick del scroll.
                _uiState.value = current.copy(
                    isLoadingMore = false,
                    loadMoreError = true,
                )
            }
        }
    }

    /** Limpia el error de paginación y vuelve a intentar la siguiente página. */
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