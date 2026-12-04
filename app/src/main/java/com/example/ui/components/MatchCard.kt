package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.engine.OddsValueEvaluator
import com.example.domain.model.*
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun MatchPredictionCard(
    match: MatchFixture,
    prediction: MatchPrediction?,
    valueEvaluations: List<ValueBetEvaluation>,
    oddsFormat: OddsFormat,
    isHomeFavorite: Boolean,
    onToggleFavoriteHome: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bestEv = valueEvaluations.firstOrNull { it.hasPositiveEv }
    val primaryOdds = match.bookmakerOdds.firstOrNull()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("match_card_${match.id}")
            .clickable(onClick = onClick),
        color = SurfaceCharcoal,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, BorderSubtle),
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    SourceKindChip(match.sourceKind)
                    Text(
                        text = match.league.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (match.status == MatchStatus.LIVE && match.liveStats != null) {
                        Surface(
                            color = CoralContainer,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = "LIVE ${match.liveStats.elapsedMinute ?: ""}'",
                                style = MaterialTheme.typography.labelSmall,
                                color = CoralAlert,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else if (match.status == MatchStatus.FINISHED) {
                        Text(
                            text = "FT",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    } else {
                        Text(
                            text = match.kickoffLabel.take(18),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                    IconButton(
                        onClick = onToggleFavoriteHome,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("favorite_btn_${match.id}")
                    ) {
                        Icon(
                            imageVector = if (isHomeFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = if (isHomeFavorite) "Remove favorite" else "Favorite home team",
                            tint = if (isHomeFavorite) AmberCaution else TextMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    TeamMonogramBadge(match.homeTeam.code, EmeraldSignal)
                    Column {
                        Text(
                            text = match.homeTeam.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Elo ${match.homeTeam.eloRating.toInt()} • xG ${
                                prediction?.let { String.format(Locale.US, "%.2f", it.expectedHomeGoals) } ?: "-"
                            }",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                if (match.liveStats != null) {
                    Text(
                        text = "${match.liveStats.homeScore} : ${match.liveStats.awayScore}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                } else {
                    Text(
                        text = "VS",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextMuted,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = match.awayTeam.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Elo ${match.awayTeam.eloRating.toInt()} • xG ${
                                prediction?.let { String.format(Locale.US, "%.2f", it.expectedAwayGoals) } ?: "-"
                            }",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    TeamMonogramBadge(match.awayTeam.code, ElectricCyan)
                }
            }

            if (prediction != null) {
                Spacer(modifier = Modifier.height(12.dp))
                ThreeWayProbabilityBar(
                    homeLabel = match.homeTeam.code,
                    awayLabel = match.awayTeam.code,
                    probability = prediction.matchResult
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = BorderSubtle.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (prediction != null) {
                        Surface(
                            color = SurfaceElevated,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = "Conf: ${prediction.dataQuality.completenessPct}% (${prediction.dataQuality.confidenceLevel.label.substringBefore(" ")})",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (primaryOdds != null) {
                        Text(
                            text = "Odds ${OddsValueEvaluator.formatOdds(primaryOdds.homeWinDecimal, oddsFormat)} / ${OddsValueEvaluator.formatOdds(primaryOdds.drawDecimal, oddsFormat)} / ${OddsValueEvaluator.formatOdds(primaryOdds.awayWinDecimal, oddsFormat)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    } else {
                        Text(
                            text = "Odds unavailable",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (bestEv != null) {
                        Surface(
                            color = EmeraldContainer,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = "+${String.format(Locale.US, "%.1f%%", bestEv.expectedValuePct)} EV",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSignal,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = "Open match details",
                        tint = TextSecondary
                    )
                }
            }
        }
    }
}
