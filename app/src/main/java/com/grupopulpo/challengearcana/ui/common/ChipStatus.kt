package com.grupopulpo.challengearcana.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.grupopulpo.challengearcana.ui.theme.ChallengeArcanaTheme

@Composable
fun ChipStatus(
    status: String,
    modifier: Modifier = Modifier,
) {
    val color = remember(status) { statusColor(status) }
    val label = remember(status) { statusLabel(status) }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private fun statusColor(status: String): Color = when (status.lowercase()) {
    "alive" -> Color(0xFF4CAF50)
    "dead" -> Color(0xFFE53935)
    else -> Color(0xFF9E9E9E)
}

// El status viene fijo desde la API ("Alive" / "Dead" / "unknown"), así que
// lo mapeamos a una etiqueta legible en español al mostrarlo en pantalla.
private fun statusLabel(status: String): String = when (status.lowercase()) {
    "alive" -> "Vivo"
    "dead" -> "Muerto"
    "unknown" -> "Desconocido"
    else -> status
}

@Preview(showBackground = true, backgroundColor = 0xFF152228)
@Composable
private fun ChipStatusPreview() {
    ChallengeArcanaTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(modifier = Modifier.padding(16.dp)) {
                ChipStatus("Alive")
                Spacer(Modifier.width(16.dp))
                ChipStatus("Dead")
                Spacer(Modifier.width(16.dp))
                ChipStatus("unknown")
            }
        }
    }
}
