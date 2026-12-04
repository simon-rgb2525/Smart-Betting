package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.MatchStatus
import com.example.domain.model.ProviderAvailability
import com.example.ui.MatchIqUiState
import com.example.ui.components.*
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun HomeScreen(
    uiState: MatchIqUiState,
    onSyncProviders: () -> Unit,
    onSelectLeague: (String) -> Unit,
    onOpenMatch: (String) -> Unit,
    onToggleFavorite: (com.example.domain.model.Team, String) -> Unit,
    onOpenCustomLab: () -> Unit,
    onOpenAssistant: (String?) -> Unit,
    onOpenEvaluation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val leagues = listOf("ALL") + uiState.matches.map { it.league.name }.distinct()
    val filteredMatches = uiState.matches.filter {
        uiState.selectedLeagueFilter == "ALL" || it.league.name == uiState.selectedLeagueFilter
    }
    val liveMatches = filteredMatches.filter { it.status == MatchStatus.LIVE }
    val upcomingMatches = filteredMatches.filter { it.status == MatchStatus.UPCOMING }
    val completedMatches = filteredMatches.filter { it.status == MatchStatus.FINISHED }
    val activeModel = uiState.modelVersions.firstOrNull { it.isActive }
    val readyProvidersCount = uiState.providerHealth.count { it.availability == ProviderAvailability.READY }

    val featuredMatch = upcomingMatches.firstOrNull() ?: filteredMatches.firstOrNull()
    val featuredPrediction = featuredMatch?.let { uiState.predictions[it.id] }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDeepNavy),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Analytics Banner
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, BorderSubtle),
                color = SurfaceCharcoal
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_analytics_hero_1796370450099),
                        contentDescription = "Tactical football analytics pitch background",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(196.dp),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(196.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        BackgroundDeepNavy.copy(alpha = 0.45f),
                                        BackgroundDeepNavy.copy(alpha = 0.94f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = EmeraldContainer.copy(alpha = 0.9f),
                                shape = MaterialTheme.shapes.small,
                                border = BorderStroke(1.dp, EmeraldSignal.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "MATCHIQ ENGINE v2.4",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSignal,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            FilledTonalButton(
                                onClick = onSyncProviders,
                                enabled = !uiState.isSyncing,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("sync_providers_button"),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = SurfaceElevated.copy(alpha = 0.9f),
                                    contentColor = ElectricCyan
                                )
                            ) {
                                if (uiState.isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = ElectricCyan
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.Sync,
                                        contentDescription = "Sync live feeds",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (uiState.isSyncing) "Syncing" else "Sync APIs",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "Quantitative Football Intelligence",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Dixon-Coles Poisson • Elo • xG Logistic • Monte Carlo",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HeroMetricPill(
                                label = "Fixtures",
                                value = "${uiState.matches.size}",
                                accent = ElectricCyan,
                                modifier = Modifier.weight(1f)
                            )
                            HeroMetricPill(
                                label = "Live APIs",
                                value = "$readyProvidersCount/3",
                                accent = if (readyProvidersCount > 0) EmeraldSignal else AmberCaution,
                                modifier = Modifier.weight(1f)
                            )
                            HeroMetricPill(
                                label = "Brier Score",
                                value = activeModel?.let { String.format(Locale.US, "%.3f", it.brierScore) } ?: "0.194",
                                accent = EmeraldSignal,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Sync / Provider Status Banner
        if (uiState.syncStatusBanner != null) {
            item {
                InfoTipBanner(text = uiState.syncStatusBanner)
            }
        } else if (readyProvidersCount == 0) {
            item {
                InfoTipBanner(
                    text = "Live sports APIs await keys in AI Studio Secrets. Currently displaying the Historical Benchmark Dataset and Custom Match Lab."
                )
            }
        }

        // Quick Actions Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenCustomLab,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("open_custom_lab_btn"),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan)
                ) {
                    Icon(Icons.Outlined.Tune, contentDescription = "Custom Match Lab", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Custom Lab", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onOpenEvaluation,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("open_evaluation_btn"),
                    border = BorderStroke(1.dp, EmeraldSignal.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldSignal)
                ) {
                    Icon(Icons.Outlined.QueryStats, contentDescription = "Model validation", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Calibration", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Compact AI Insights Snapshot
        if (featuredMatch != null && featuredPrediction != null) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceCharcoal,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = "AI Insight",
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Compact AI Insight • ${featuredMatch.homeTeam.code} vs ${featuredMatch.awayTeam.code}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                            }
                            TextButton(
                                onClick = { onOpenAssistant(featuredMatch.id) },
                                modifier = Modifier.testTag("ask_ai_home_btn")
                            ) {
                                Text("Ask AI", color = ElectricCyan)
                            }
                        }
                        if (uiState.requiresFirebaseForAi) {
                            FirebaseAiRequiredNotice()
                        }
                        Text(
                            text = featuredPrediction.keyEvidenceFactors.take(2).joinToString(" "),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // League Filter Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                leagues.forEach { league ->
                    val selected = uiState.selectedLeagueFilter == league
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectLeague(league) },
                        label = { Text(if (league == "ALL") "All Leagues" else league) },
                        modifier = Modifier.testTag("league_chip_${league.lowercase().replace(" ", "_")}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldContainer,
                            selectedLabelColor = EmeraldSignal
                        )
                    )
                }
            }
        }

        // Live Matches Section (Honest empty state when none live)
        item {
            SectionHeader(
                title = "Live Matches",
                subtitle = if (liveMatches.isEmpty()) "No live matches currently active" else "${liveMatches.size} live"
            )
        }
        if (liveMatches.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceCharcoal,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SensorsOff,
                            contentDescription = "No live matches",
                            tint = TextMuted
                        )
                        Text(
                            text = "No live fixtures detected. MatchIQ AI never fabricates live scores—configure API-Football or football-data.org keys to stream live matches.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(liveMatches, key = { "live_${it.id}" }) { match ->
                MatchPredictionCard(
                    match = match,
                    prediction = uiState.predictions[match.id],
                    valueEvaluations = uiState.valueEvaluations[match.id].orEmpty(),
                    oddsFormat = uiState.userPrefs.oddsFormat,
                    isHomeFavorite = match.homeTeam.id in uiState.favoriteTeamIds,
                    onToggleFavoriteHome = { onToggleFavorite(match.homeTeam, match.league.name) },
                    onClick = { onOpenMatch(match.id) }
                )
            }
        }

        // Upcoming & Benchmark Analysis Fixtures
        if (upcomingMatches.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Analytical Queue",
                    subtitle = "${upcomingMatches.size} fixtures modeled"
                )
            }
            items(upcomingMatches, key = { "up_${it.id}" }) { match ->
                MatchPredictionCard(
                    match = match,
                    prediction = uiState.predictions[match.id],
                    valueEvaluations = uiState.valueEvaluations[match.id].orEmpty(),
                    oddsFormat = uiState.userPrefs.oddsFormat,
                    isHomeFavorite = match.homeTeam.id in uiState.favoriteTeamIds,
                    onToggleFavoriteHome = { onToggleFavorite(match.homeTeam, match.league.name) },
                    onClick = { onOpenMatch(match.id) }
                )
            }
        }

        // Completed / Recently Evaluated Matches
        if (completedMatches.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Completed Out-of-Sample",
                    subtitle = "Actual results tracked for calibration"
                )
            }
            items(completedMatches, key = { "done_${it.id}" }) { match ->
                MatchPredictionCard(
                    match = match,
                    prediction = uiState.predictions[match.id],
                    valueEvaluations = uiState.valueEvaluations[match.id].orEmpty(),
                    oddsFormat = uiState.userPrefs.oddsFormat,
                    isHomeFavorite = match.homeTeam.id in uiState.favoriteTeamIds,
                    onToggleFavoriteHome = { onToggleFavorite(match.homeTeam, match.league.name) },
                    onClick = { onOpenMatch(match.id) }
                )
            }
        }

        item {
            ResponsibleAnalysisBanner()
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun HeroMetricPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clip(MaterialTheme.shapes.small),
        color = SurfaceCharcoal.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}
