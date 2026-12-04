package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.MatchStatus
import com.example.domain.model.Team
import com.example.ui.MatchIqUiState
import com.example.ui.components.ResponsibleAnalysisBanner
import com.example.ui.components.SourceKindChip
import com.example.ui.components.TeamMonogramBadge
import com.example.ui.theme.*

@Composable
fun MatchDetailScreen(
    matchId: String,
    uiState: MatchIqUiState,
    onBack: () -> Unit,
    onLoadBriefing: (String) -> Unit,
    onRerunSimulation: (String, Int) -> Unit,
    onToggleFavorite: (Team, String) -> Unit,
    onOpenAssistantForMatch: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val match = uiState.matches.firstOrNull { it.id == matchId }
    val prediction = uiState.predictions[matchId]
    val simulation = uiState.simulations[matchId]
    val valueEvaluations = uiState.valueEvaluations[matchId].orEmpty()
    val briefing = uiState.aiBriefings[matchId]

    LaunchedEffect(matchId) {
        onLoadBriefing(matchId)
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Probabilities", "Performance", "Markets & EV", "Simulation", "AI Briefing")

    if (match == null || prediction == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(BackgroundDeepNavy),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Match record not found", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onBack) { Text("Back") }
            }
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDeepNavy)
    ) {
        // Top App Bar + Match Scoreboard Header
        Surface(
            color = SurfaceCharcoal,
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("detail_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back",
                            tint = TextPrimary
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(match.league.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(match.kickoffLabel, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    val isFav = match.homeTeam.id in uiState.favoriteTeamIds
                    IconButton(
                        onClick = { onToggleFavorite(match.homeTeam, match.league.name) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("detail_fav_btn")
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = "Favorite team",
                            tint = if (isFav) AmberCaution else TextMuted
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        TeamMonogramBadge(match.homeTeam.code, EmeraldSignal)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(match.homeTeam.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("Elo ${match.homeTeam.eloRating.toInt()}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        SourceKindChip(match.sourceKind)
                        Spacer(modifier = Modifier.height(6.dp))
                        if (match.liveStats != null) {
                            Text(
                                text = "${match.liveStats.homeScore} : ${match.liveStats.awayScore}",
                                style = MaterialTheme.typography.displaySmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text("VS", style = MaterialTheme.typography.headlineMedium, color = TextMuted)
                        }
                        if (match.status == MatchStatus.FINISHED) {
                            Text("FULL TIME", style = MaterialTheme.typography.labelSmall, color = EmeraldSignal)
                        }
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        TeamMonogramBadge(match.awayTeam.code, ElectricCyan)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(match.awayTeam.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("Elo ${match.awayTeam.eloRating.toInt()}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                }
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = SurfaceCharcoal,
            contentColor = EmeraldSignal,
            edgePadding = 12.dp
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier.testTag("detail_tab_${title.lowercase().replace(" ", "_")}")
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> ProbabilitiesTabContent(match = match, prediction = prediction)
                1 -> PerformanceSquadTabContent(match = match)
                2 -> MarketsEvTabContent(
                    match = match,
                    prediction = prediction,
                    valueEvaluations = valueEvaluations,
                    oddsFormat = uiState.userPrefs.oddsFormat
                )
                3 -> SimulationTabContent(
                    match = match,
                    simulation = simulation,
                    iterations = uiState.userPrefs.simulationIterations,
                    onRerunSimulation = { runs -> onRerunSimulation(match.id, runs) }
                )
                4 -> AiBriefingTabContent(
                    briefing = briefing,
                    requiresFirebase = uiState.requiresFirebaseForAi,
                    onAskAssistant = { onOpenAssistantForMatch(match.id) }
                )
            }
            ResponsibleAnalysisBanner()
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
