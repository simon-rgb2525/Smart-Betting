package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.OddsFormat
import com.example.domain.model.ProviderAvailability
import com.example.ui.MatchIqUiState
import com.example.ui.components.ResponsibleAnalysisBanner
import com.example.ui.theme.*

@Composable
fun ProfileScreen(
    uiState: MatchIqUiState,
    onSetOddsFormat: (OddsFormat) -> Unit,
    onSetSimIterations: (Int) -> Unit,
    onToggleBenchmarks: (Boolean) -> Unit,
    onToggleMatchAlerts: (Boolean) -> Unit,
    onSyncProviders: () -> Unit,
    onOpenEvaluation: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDeepNavy),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Platform Settings & Providers", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Text(
                "Configure odds presentation, Monte Carlo depth, and monitor authorized data feeds",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        // Provider Health Monitor
        item {
            SectionCard(title = "Sports Data Providers & API Health", badge = null) {
                uiState.providerHealth.forEach { provider ->
                    val statusColor = when (provider.availability) {
                        ProviderAvailability.READY -> EmeraldSignal
                        ProviderAvailability.KEY_MISSING -> AmberCaution
                        ProviderAvailability.RATE_LIMITED, ProviderAvailability.ERROR -> CoralAlert
                    }
                    Surface(
                        color = SurfaceElevated,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(provider.displayName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(provider.availability.name, style = MaterialTheme.typography.labelSmall, color = statusColor)
                            }
                            Text(provider.statusNote, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "To connect live providers, add FOOTBALL_DATA_API_KEY, API_FOOTBALL_KEY, or THE_ODDS_API_KEY in the AI Studio Secrets panel.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onSyncProviders,
                    enabled = !uiState.isSyncing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("profile_sync_btn")
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = "Refresh providers")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (uiState.isSyncing) "Syncing Providers..." else "Test & Sync Authorized Feeds")
                }
            }
        }

        // Odds Format & Simulation Depth
        item {
            SectionCard(title = "Analytics Preferences", badge = null) {
                Text("Odds Display Format", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OddsFormat.entries.forEach { format ->
                        FilterChip(
                            selected = uiState.userPrefs.oddsFormat == format,
                            onClick = { onSetOddsFormat(format) },
                            label = { Text(format.name) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("odds_format_${format.name.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Default Monte Carlo Iterations", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1000, 5000, 10000).forEach { count ->
                        FilterChip(
                            selected = uiState.userPrefs.simulationIterations == count,
                            onClick = { onSetSimIterations(count) },
                            label = { Text("${count / 1000}k") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pref_sim_$count")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Historical Benchmark Dataset", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("Include verified out-of-sample benchmark fixtures", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Switch(
                        checked = uiState.userPrefs.showBenchmarkDataset,
                        onCheckedChange = onToggleBenchmarks,
                        modifier = Modifier.testTag("toggle_benchmarks_switch")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Lineup & Odds Freshness Alerts", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("Informational updates only — never betting prompts", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Switch(
                        checked = uiState.userPrefs.matchUpdatesAlertsEnabled,
                        onCheckedChange = onToggleMatchAlerts,
                        modifier = Modifier.testTag("toggle_alerts_switch")
                    )
                }
            }
        }

        // Model Evaluation Admin Dashboard Link
        item {
            Button(
                onClick = onOpenEvaluation,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("profile_open_eval_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SurfaceElevated,
                    contentColor = ElectricCyan
                ),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f))
            ) {
                Icon(Icons.Outlined.Analytics, contentDescription = "Model evaluation dashboard")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open Model Training & Validation Dashboard")
            }
        }

        // Firebase Cloud Sync & Gemini Note
        item {
            Surface(
                color = SurfaceCharcoal,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Outlined.CloudOff, contentDescription = "Local mode", tint = AmberCaution)
                    Column {
                        Text("Local Room Persistence Active", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(
                            "Firebase setup was declined, so favorites, custom match scenarios, chat history, and prediction logs are stored locally in Room. Gemini AI features currently use clearly labeled sample responses.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        item {
            ResponsibleAnalysisBanner()
        }
    }
}
