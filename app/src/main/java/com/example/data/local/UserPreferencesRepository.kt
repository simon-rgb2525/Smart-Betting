package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.OddsFormat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "matchiq_prefs")

data class UserPreferences(
    val oddsFormat: OddsFormat = OddsFormat.DECIMAL,
    val simulationIterations: Int = 5000,
    val showBenchmarkDataset: Boolean = true,
    val selectedLeagueFilter: String = "ALL",
    val responsibleAlertsEnabled: Boolean = true,
    val matchUpdatesAlertsEnabled: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val ODDS_FORMAT = stringPreferencesKey("odds_format")
        val SIM_ITERATIONS = intPreferencesKey("sim_iterations")
        val SHOW_BENCHMARK = booleanPreferencesKey("show_benchmark")
        val LEAGUE_FILTER = stringPreferencesKey("league_filter")
        val RESPONSIBLE_ALERTS = booleanPreferencesKey("responsible_alerts")
        val MATCH_UPDATES_ALERTS = booleanPreferencesKey("match_updates_alerts")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val oddsFormatRaw = prefs[Keys.ODDS_FORMAT] ?: OddsFormat.DECIMAL.name
        val format = OddsFormat.entries.firstOrNull { it.name == oddsFormatRaw } ?: OddsFormat.DECIMAL
        UserPreferences(
            oddsFormat = format,
            simulationIterations = prefs[Keys.SIM_ITERATIONS] ?: 5000,
            showBenchmarkDataset = prefs[Keys.SHOW_BENCHMARK] ?: true,
            selectedLeagueFilter = prefs[Keys.LEAGUE_FILTER] ?: "ALL",
            responsibleAlertsEnabled = prefs[Keys.RESPONSIBLE_ALERTS] ?: true,
            matchUpdatesAlertsEnabled = prefs[Keys.MATCH_UPDATES_ALERTS] ?: false
        )
    }

    suspend fun setOddsFormat(format: OddsFormat) {
        context.dataStore.edit { it[Keys.ODDS_FORMAT] = format.name }
    }

    suspend fun setSimulationIterations(iterations: Int) {
        context.dataStore.edit { it[Keys.SIM_ITERATIONS] = iterations.coerceIn(1000, 20000) }
    }

    suspend fun setShowBenchmarkDataset(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_BENCHMARK] = enabled }
    }

    suspend fun setSelectedLeagueFilter(league: String) {
        context.dataStore.edit { it[Keys.LEAGUE_FILTER] = league }
    }

    suspend fun setMatchUpdatesAlerts(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MATCH_UPDATES_ALERTS] = enabled }
    }
}
