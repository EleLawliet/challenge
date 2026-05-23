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

    init {
        loadCharacters()
    }

    fun loadCharacters() {
        viewModelScope.launch {
            _uiState.value = CharactersUiState.Loading
            try {
                val characters = repository.getCharacters()
                _uiState.value = CharactersUiState.Success(characters)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = CharactersUiState.Error(
                    e.message ?: "Could not load characters"
                )
            }
        }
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