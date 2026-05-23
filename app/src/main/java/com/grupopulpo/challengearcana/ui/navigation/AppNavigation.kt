package com.grupopulpo.challengearcana.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.grupopulpo.challengearcana.ui.characters.CharactersScreen
import com.grupopulpo.challengearcana.ui.detail.CharacterDetailScreen
import kotlinx.serialization.Serializable

@Serializable
object CharactersListRoute

@Serializable
data class CharacterDetailRoute(val id: Int)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = CharactersListRoute,
        modifier = Modifier.fillMaxSize(),
    ) {
        composable<CharactersListRoute> {
            CharactersScreen(
                onCharacterClick = { id ->
                    navController.navigate(CharacterDetailRoute(id))
                },
            )
        }
        composable<CharacterDetailRoute> { backStackEntry ->
            val route: CharacterDetailRoute = backStackEntry.toRoute()
            CharacterDetailScreen(
                characterId = route.id,
                onBack = { navController.popBackStack() },
            )
        }
    }
}