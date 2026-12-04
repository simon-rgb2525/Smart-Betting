package com.example.data.remote

import com.example.BuildConfig
import com.example.domain.model.ProviderAvailability
import com.example.domain.model.ProviderHealth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object SportsProviderConfig {
    val footballDataApiKey: String
        get() = BuildConfig.FOOTBALL_DATA_API_KEY

    val apiFootballKey: String
        get() = BuildConfig.API_FOOTBALL_KEY

    val theOddsApiKey: String
        get() = BuildConfig.THE_ODDS_API_KEY

    fun isKeyConfigured(key: String): Boolean {
        return key.isNotBlank() && !key.startsWith("YOUR_")
    }

    val isFootballDataConfigured: Boolean get() = isKeyConfigured(footballDataApiKey)
    val isApiFootballConfigured: Boolean get() = isKeyConfigured(apiFootballKey)
    val isTheOddsApiConfigured: Boolean get() = isKeyConfigured(theOddsApiKey)
}

class ProviderHealthRegistry {
    private val _healthList = MutableStateFlow(initialHealth())
    val healthList: StateFlow<List<ProviderHealth>> = _healthList.asStateFlow()

    private fun initialHealth(): List<ProviderHealth> = listOf(
        ProviderHealth(
            providerId = "football_data_org",
            displayName = "football-data.org v4",
            baseUrl = "https://api.football-data.org/v4/",
            availability = if (SportsProviderConfig.isFootballDataConfigured) {
                ProviderAvailability.READY
            } else {
                ProviderAvailability.KEY_MISSING
            },
            remainingQuota = null,
            lastSyncedEpochMs = null,
            statusNote = if (SportsProviderConfig.isFootballDataConfigured) {
                "API key detected — ready to sync fixtures & standings"
            } else {
                "Key not configured (set FOOTBALL_DATA_API_KEY in AI Studio Secrets)"
            }
        ),
        ProviderHealth(
            providerId = "api_football",
            displayName = "API-Football v3",
            baseUrl = "https://v3.football.api-sports.io/",
            availability = if (SportsProviderConfig.isApiFootballConfigured) {
                ProviderAvailability.READY
            } else {
                ProviderAvailability.KEY_MISSING
            },
            remainingQuota = null,
            lastSyncedEpochMs = null,
            statusNote = if (SportsProviderConfig.isApiFootballConfigured) {
                "API key detected — lineups, injuries & live match stats enabled"
            } else {
                "Key not configured (set API_FOOTBALL_KEY in AI Studio Secrets)"
            }
        ),
        ProviderHealth(
            providerId = "the_odds_api",
            displayName = "The Odds API v4",
            baseUrl = "https://api.the-odds-api.com/v4/",
            availability = if (SportsProviderConfig.isTheOddsApiConfigured) {
                ProviderAvailability.READY
            } else {
                ProviderAvailability.KEY_MISSING
            },
            remainingQuota = null,
            lastSyncedEpochMs = null,
            statusNote = if (SportsProviderConfig.isTheOddsApiConfigured) {
                "API key detected — multi-bookmaker decimal odds enabled"
            } else {
                "Key not configured (set THE_ODDS_API_KEY in AI Studio Secrets)"
            }
        )
    )

    fun updateProvider(
        providerId: String,
        availability: ProviderAvailability,
        remainingQuota: Int? = null,
        lastSyncedEpochMs: Long? = null,
        statusNote: String
    ) {
        _healthList.update { list ->
            list.map { item ->
                if (item.providerId == providerId) {
                    item.copy(
                        availability = availability,
                        remainingQuota = remainingQuota ?: item.remainingQuota,
                        lastSyncedEpochMs = lastSyncedEpochMs ?: item.lastSyncedEpochMs,
                        statusNote = statusNote
                    )
                } else {
                    item
                }
            }
        }
    }
}
