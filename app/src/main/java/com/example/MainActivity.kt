package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.MatchIqDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.remote.ProviderHealthRegistry
import com.example.data.remote.SportsDataRepository
import com.example.ui.MatchIqViewModel
import com.example.ui.navigation.MatchIqApp
import com.example.ui.theme.MatchIqTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val db = MatchIqDatabase.getInstance(applicationContext)
        val sportsRepo = SportsDataRepository(
            dao = db.matchIqDao(),
            healthRegistry = ProviderHealthRegistry()
        )
        val prefsRepo = UserPreferencesRepository(applicationContext)
        val aiRepo = PlaceholderAiRepository()

        val viewModel = ViewModelProvider(
            this,
            MatchIqViewModel.Factory(sportsRepo, prefsRepo, aiRepo)
        )[MatchIqViewModel::class.java]

        setContent {
            MatchIqTheme {
                MatchIqApp(viewModel = viewModel)
            }
        }
    }
}
