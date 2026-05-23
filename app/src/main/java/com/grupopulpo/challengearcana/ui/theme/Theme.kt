package com.grupopulpo.challengearcana.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = PortalGreen,
    onPrimary = OnPortalGreen,
    primaryContainer = PortalGreenContainer,
    onPrimaryContainer = OnPortalGreenContainer,
    secondary = RickBlue,
    onSecondary = OnRickBlue,
    background = SpaceBlack,
    onBackground = OnSpaceLight,
    surface = SpaceSurface,
    onSurface = OnSpaceLight,
    surfaceVariant = SpaceSurfaceVariant,
    onSurfaceVariant = OnSpaceMuted,
    error = ErrorRed,
    onError = OnErrorRed,
    errorContainer = ErrorContainerRed,
    onErrorContainer = OnErrorContainerRed,
)

@Composable
fun ChallengeArcanaTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content,
    )
}