package com.grupopulpo.challengearcana.ui.detail

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.grupopulpo.challengearcana.data.model.Character
import com.grupopulpo.challengearcana.data.model.Episode
import com.grupopulpo.challengearcana.ui.common.ChipStatus
import com.grupopulpo.challengearcana.ui.common.sampleCharacter
import com.grupopulpo.challengearcana.ui.common.sampleEpisode
import com.grupopulpo.challengearcana.ui.common.sampleEpisodes
import com.grupopulpo.challengearcana.ui.theme.ChallengeArcanaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterDetailScreen(
    characterId: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CharacterDetailViewModel = viewModel(
        factory = CharacterDetailViewModel.provideFactory(characterId)
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = (uiState as? CharacterDetailUiState.Success)
                            ?.character?.name ?: "Personaje",
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Atrás",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            when (val state = uiState) {
                is CharacterDetailUiState.Loading -> CenterLoading()
                is CharacterDetailUiState.Success -> DetailContent(
                    character = state.character,
                    episodes = state.episodes,
                )
                is CharacterDetailUiState.Error -> CenterError(
                    message = state.message,
                    onRetry = viewModel::load,
                )
            }
        }
    }
}

@Composable
private fun CenterLoading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun CenterError(message: String, onRetry: () -> Unit) {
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
            Button(onClick = onRetry) { Text("Reintentar") }
        }
    }
}

@Composable
private fun DetailContent(character: Character, episodes: List<Episode>) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            HeroHeader(character)
        }
        item {
            Spacer(Modifier.height(16.dp))
            InfoCard(character)
        }
        item {
            Spacer(Modifier.height(24.dp))
            SectionTitle("Episodios (${episodes.size})")
        }
        items(items = episodes, key = { it.id }) { episode ->
            EpisodeRow(episode)
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        }
    }
}

@Composable
private fun HeroHeader(character: Character) {
    val context = LocalContext.current
    val placeholderColor = MaterialTheme.colorScheme.surfaceVariant
    val errorColor = MaterialTheme.colorScheme.errorContainer

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(character.image)
                .crossfade(true)
                .build(),
            contentDescription = character.name,
            contentScale = ContentScale.Crop,
            placeholder = ColorPainter(placeholderColor),
            error = ColorPainter(errorColor),
            modifier = Modifier
                .size(180.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(placeholderColor),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = character.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            ChipStatus(character.status)
            Text(
                text = " · ${character.species}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun InfoCard(character: Character) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            InfoRow("Género", character.gender)
            if (character.type.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                InfoRow("Tipo", character.type)
            }
            Spacer(Modifier.height(12.dp))
            InfoRow("Origen", character.origin.name)
            Spacer(Modifier.height(12.dp))
            InfoRow("Última ubicación", character.location.name)
            Spacer(Modifier.height(12.dp))
            InfoRow("Creado", character.created.substringBefore('T'))
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(120.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
    )
}

@Composable
private fun EpisodeRow(episode: Episode) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = episode.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = episode.airDate,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(16.dp))
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Text(
                text = episode.episode,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

// region Previews

@Preview(showBackground = true, name = "Detail — Contenido")
@Composable
private fun DetailContentPreview() {
    ChallengeArcanaTheme {
        DetailContent(
            character = sampleCharacter(
                name = "Rick Sanchez",
                status = "Alive",
                type = "Genius",
            ),
            episodes = sampleEpisodes(),
        )
    }
}

@Preview(showBackground = true, name = "Hero header")
@Composable
private fun HeroHeaderPreview() {
    ChallengeArcanaTheme {
        HeroHeader(
            character = sampleCharacter(name = "Morty Smith", status = "Alive"),
        )
    }
}

@Preview(showBackground = true, name = "Info card")
@Composable
private fun InfoCardPreview() {
    ChallengeArcanaTheme {
        InfoCard(
            character = sampleCharacter(
                name = "Birdperson",
                gender = "Male",
                type = "Bird-Person",
                origin = "Bird World",
                location = "Bird World",
            ),
        )
    }
}

@Preview(showBackground = true, name = "Episode row")
@Composable
private fun EpisodeRowPreview() {
    ChallengeArcanaTheme {
        EpisodeRow(episode = sampleEpisode())
    }
}

@Preview(showBackground = true, name = "Detail — Cargando")
@Composable
private fun CenterLoadingPreview() {
    ChallengeArcanaTheme {
        CenterLoading()
    }
}

@Preview(showBackground = true, name = "Detail — Error")
@Composable
private fun CenterErrorPreview() {
    ChallengeArcanaTheme {
        CenterError(
            message = "No hay conexión a internet",
            onRetry = {},
        )
    }
}

// endregion