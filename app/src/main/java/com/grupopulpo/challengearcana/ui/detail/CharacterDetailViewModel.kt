package com.grupopulpo.challengearcana.ui.detail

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

class CharacterDetailViewModel(
    private val characterId: Int,
    private val repository: CharactersRepository,
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<CharacterDetailUiState>(CharacterDetailUiState.Loading)
    val uiState: StateFlow<CharacterDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = CharacterDetailUiState.Loading
            try {
                val character = repository.getCharacterById(characterId)
                val episodes = repository.getEpisodesFromUrls(character.episode)
                _uiState.value = CharacterDetailUiState.Success(character, episodes)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = CharacterDetailUiState.Error(
                    e.message ?: "No se pudieron cargar los detalles del personaje"
                )
            }
        }
    }

    companion object {
        fun provideFactory(characterId: Int): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    CharacterDetailViewModel(
                        characterId = characterId,
                        repository = CharactersRepository(NetworkModule.rickAndMortyApi),
                    )
                }
            }
    }
}