package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.MatchStatus
import com.example.domain.model.Team
import com.example.ui.MatchIqUiState
import com.example.ui.components.MatchPredictionCard
import com.example.ui.theme.*

@Composable
fun MatchesScreen(
    uiState: MatchIqUiState,
    onSearchChange: (String) -> Unit,
    onStatusChange: (MatchStatus?) -> Unit,
    onLeagueChange: (String) -> Unit,
    onFavoritesOnlyChange: (Boolean) -> Unit,
    onMinProbChange: (Int) -> Unit,
    onOpenMatch: (String) -> Unit,
    onToggleFavorite: (Team, String) -> Unit,
    onOpenCustomLab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val leagues = listOf("ALL") + uiState.matches.map { it.league.name }.distinct()
    val q = uiState.searchQuery.trim().lowercase()

    val filtered = uiState.matches.filter { match ->
        val matchesQuery = q.isEmpty() ||
            match.homeTeam.name.lowercase().contains(q) ||
            match.awayTeam.name.lowercase().contains(q) ||
            match.league.name.lowercase().contains(q) ||
            match.league.country.lowercase().contains(q) ||
            match.homeSquad.keyPlayers.any { it.name.lowercase().contains(q) } ||
            match.awaySquad.keyPlayers.any { it.name.lowercase().contains(q) }

        val matchesStatus = uiState.selectedStatusFilter == null || match.status == uiState.selectedStatusFilter
        val matchesLeague = uiState.selectedLeagueFilter == "ALL" || match.league.name == uiState.selectedLeagueFilter
        val matchesFav = !uiState.favoritesOnlyFilter ||
            (match.homeTeam.id in uiState.favoriteTeamIds || match.awayTeam.id in uiState.favoriteTeamIds)
        val pred = uiState.predictions[match.id]
        val maxOutcomePct = if (pred != null) {
            (maxOf(pred.matchResult.homeWin, pred.matchResult.draw, pred.matchResult.awayWin) * 100).toInt()
        } else 0
        val matchesProb = maxOutcomePct >= uiState.minHomeWinProbPct

        matchesQuery && matchesStatus && matchesLeague && matchesFav && matchesProb
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDeepNavy)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search & Filter Header
            Surface(
                color = SurfaceCharcoal,
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Matches & Fixtures Explorer",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Search teams, players, leagues, countries...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search") },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Outlined.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("matches_search_input"),
                        shape = MaterialTheme.shapes.medium
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = uiState.selectedStatusFilter == null,
                            onClick = { onStatusChange(null) },
                            label = { Text("All Status") },
                            modifier = Modifier.testTag("filter_status_all")
                        )
                        FilterChip(
                            selected = uiState.selectedStatusFilter == MatchStatus.UPCOMING,
                            onClick = { onStatusChange(MatchStatus.UPCOMING) },
                            label = { Text("Upcoming") },
                            modifier = Modifier.testTag("filter_status_upcoming")
                        )
                        FilterChip(
                            selected = uiState.selectedStatusFilter == MatchStatus.LIVE,
                            onClick = { onStatusChange(MatchStatus.LIVE) },
                            label = { Text("Live") },
                            modifier = Modifier.testTag("filter_status_live")
                        )
                        FilterChip(
                            selected = uiState.selectedStatusFilter == MatchStatus.FINISHED,
                            onClick = { onStatusChange(MatchStatus.FINISHED) },
                            label = { Text("Completed") },
                            modifier = Modifier.testTag("filter_status_finished")
                        )
                        FilterChip(
                            selected = uiState.favoritesOnlyFilter,
                            onClick = { onFavoritesOnlyChange(!uiState.favoritesOnlyFilter) },
                            label = { Text("Favorites") },
                            modifier = Modifier.testTag("filter_favorites_only")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(0 to "Any Prob", 45 to ">=45%", 55 to ">=55%").forEach { (pct, label) ->
                            FilterChip(
                                selected = uiState.minHomeWinProbPct == pct,
                                onClick = { onMinProbChange(pct) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("filter_prob_$pct")
                            )
                        }
                        leagues.forEach { league ->
                            FilterChip(
                                selected = uiState.selectedLeagueFilter == league,
                                onClick = { onLeagueChange(league) },
                                label = { Text(if (league == "ALL") "All Competitions" else league) }
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SearchOff,
                            contentDescription = "No matching fixtures",
                            tint = TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "No fixtures match your active filters.",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Try clearing the search query or create a custom fixture in Custom Match Lab.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { match ->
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
            }
        }

        FloatingActionButton(
            onClick = onOpenCustomLab,
            containerColor = EmeraldSignal,
            contentColor = BackgroundDeepNavy,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("fab_custom_match")
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Create custom match scenario")
        }
    }
}
