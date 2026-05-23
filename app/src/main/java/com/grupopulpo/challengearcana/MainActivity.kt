package com.grupopulpo.challengearcana

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.grupopulpo.challengearcana.ui.navigation.AppNavigation
import com.grupopulpo.challengearcana.ui.theme.ChallengeArcanaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChallengeArcanaTheme {
                AppNavigation()
            }
        }
    }
}