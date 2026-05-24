package com.grupopulpo.challengearcana.ui.characters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.grupopulpo.challengearcana.data.model.Character
import com.grupopulpo.challengearcana.ui.common.sampleCharacters
import com.grupopulpo.challengearcana.ui.theme.ChallengeArcanaTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharactersScreen(
    onCharacterClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CharactersViewModel = viewModel(factory = CharactersViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(title = { Text("Rick & Morty Challenge — wvera") })
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            when (val state = uiState) {
                is CharactersUiState.Loading -> LoadingState()
                is CharactersUiState.Success -> CharactersList(
                    characters = state.characters,
                    isLoadingMore = state.isLoadingMore,
                    loadMoreError = state.loadMoreError,
                    onCharacterClick = onCharacterClick,
                    onLoadMore = viewModel::loadNextPage,
                    onRetryLoadMore = viewModel::retryLoadMore,
                )
                is CharactersUiState.Error -> ErrorState(
                    message = state.message,
                    onRetry = viewModel::loadCharacters,
                )
            }
        }
    }
}

@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun CharactersList(
    characters: List<Character>,
    isLoadingMore: Boolean,
    loadMoreError: Boolean,
    onCharacterClick: (Int) -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
) {
    val listState = rememberLazyListState()

    // Observamos la posición del scroll y disparamos cuando el usuario está a 3 ítems del final.
    // distinctUntilChanged + filter evitan que se encadenen cargas tras anexar cada página.
    LaunchedEffect(listState) {
        snapshotFlow {
            val info = listState.layoutInfo
            val total = info.totalItemsCount
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            total > 0 && lastVisible >= total - 3
        }
            .distinctUntilChanged()
            .filter { it }
            .collect { onLoadMore() }
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(vertical = 8.dp),
    ) {
        items(
            items = characters,
            key = { it.id },
        ) { character ->
            CharacterItem(
                character = character,
                onClick = { onCharacterClick(character.id) },
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        }
        when {
            loadMoreError -> item(key = "load_more_error_footer") {
                LoadMoreErrorFooter(onRetry = onRetryLoadMore)
            }
            isLoadingMore -> item(key = "loading_more_footer") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
            }
        }
    }
}

@Composable
private fun LoadMoreErrorFooter(onRetry: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "No se pudieron cargar más",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(onClick = onRetry) {
            Text("Reintentar")
        }
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Algo salió mal",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            Button(onClick = onRetry) {
                Text("Reintentar")
            }
        }
    }
}

// region Previews

@Preview(showBackground = true, name = "Lista — Success")
@Composable
private fun CharactersListPreview() {
    ChallengeArcanaTheme {
        CharactersList(
            characters = sampleCharacters(),
            isLoadingMore = false,
            loadMoreError = false,
            onCharacterClick = {},
            onLoadMore = {},
            onRetryLoadMore = {},
        )
    }
}

@Preview(showBackground = true, name = "Lista — Cargando más")
@Composable
private fun CharactersListLoadingMorePreview() {
    ChallengeArcanaTheme {
        CharactersList(
            characters = sampleCharacters().take(3),
            isLoadingMore = true,
            loadMoreError = false,
            onCharacterClick = {},
            onLoadMore = {},
            onRetryLoadMore = {},
        )
    }
}

@Preview(showBackground = true, name = "Lista — Error al paginar")
@Composable
private fun CharactersListLoadMoreErrorPreview() {
    ChallengeArcanaTheme {
        CharactersList(
            characters = sampleCharacters().take(3),
            isLoadingMore = false,
            loadMoreError = true,
            onCharacterClick = {},
            onLoadMore = {},
            onRetryLoadMore = {},
        )
    }
}

@Preview(showBackground = true, name = "Estado de error")
@Composable
private fun ErrorStatePreview() {
    ChallengeArcanaTheme {
        ErrorState(
            message = "No hay conexión a internet",
            onRetry = {},
        )
    }
}

@Preview(showBackground = true, name = "Estado de carga")
@Composable
private fun LoadingStatePreview() {
    ChallengeArcanaTheme {
        LoadingState()
    }
}

// endregion