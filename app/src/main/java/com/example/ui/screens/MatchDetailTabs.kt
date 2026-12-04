package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ai.AiBriefingResult
import com.example.domain.engine.OddsValueEvaluator
import com.example.domain.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun ProbabilitiesTabContent(
    match: MatchFixture,
    prediction: MatchPrediction
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1X2 & Double Chance
        SectionCard(title = "Match Result & Double Chance", badge = prediction.matchResult.source) {
            ThreeWayProbabilityBar(
                homeLabel = match.homeTeam.code,
                awayLabel = match.awayTeam.code,
                probability = prediction.matchResult
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricTile("1X (Home/Draw)", pct(prediction.doubleChance.homeOrDraw), Modifier.weight(1f))
                MetricTile("X2 (Draw/Away)", pct(prediction.doubleChance.drawOrAway), Modifier.weight(1f))
                MetricTile("12 (Either)", pct(prediction.doubleChance.homeOrAway), Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Sum check: ${String.format(Locale.US, "%.1f%%", prediction.matchResult.sum * 100)} • Projected xG: ${String.format(Locale.US, "%.2f", prediction.expectedHomeGoals)} - ${String.format(Locale.US, "%.2f", prediction.expectedAwayGoals)}",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }

        // Goals & BTTS
        SectionCard(title = "Goals & Both Teams to Score", badge = prediction.bttsSource) {
            prediction.overUnderLines.forEach { ou ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Over / Under ${ou.line}", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("O: ${pct(ou.overProb)}", style = MaterialTheme.typography.labelLarge, color = EmeraldSignal)
                        Text("U: ${pct(ou.underProb)}", style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
                    }
                }
            }
            HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Both Teams to Score", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Yes: ${pct(prediction.bttsYesProb)}", style = MaterialTheme.typography.labelLarge, color = EmeraldSignal)
                    Text("No: ${pct(prediction.bttsNoProb)}", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                }
            }
        }

        // Correct Score Matrix
        SectionCard(title = "Dixon-Coles Correct Score Matrix", badge = prediction.matchResult.source) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                prediction.topScorelines.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { score ->
                            MetricTile(score.label, pct(score.probability), Modifier.weight(1f))
                        }
                    }
                }
                Text(
                    text = "All other scorelines combined: ${pct(prediction.otherScorelinesProb)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Ensemble Component Breakdown
        SectionCard(title = "Independent Model Components", badge = MarketDataSource.MODEL_GENERATED) {
            prediction.modelBreakdown.forEach { comp ->
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${comp.modelName} (${(comp.weight * 100).toInt()}%)",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "${pct(comp.homeWin)} / ${pct(comp.draw)} / ${pct(comp.awayWin)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan
                        )
                    }
                }
            }
        }

        // Data Quality & Model Confidence
        SectionCard(title = "Data Quality vs Model Confidence", badge = null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularConfidenceGauge(
                    completenessPct = prediction.dataQuality.completenessPct,
                    confidenceLevel = prediction.dataQuality.confidenceLevel
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = prediction.dataQuality.confidenceLevel.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "Model: ${prediction.dataQuality.modelVersion} • ${prediction.dataQuality.historicalMatchesAnalyzed} historical matches analyzed",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = prediction.dataQuality.confidenceExplanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
            if (prediction.dataQuality.missingInformation.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Missing Information:", style = MaterialTheme.typography.labelMedium, color = AmberCaution)
                prediction.dataQuality.missingInformation.forEach { miss ->
                    Text("• $miss", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }
    }
}

@Composable
fun PerformanceSquadTabContent(match: MatchFixture) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionCard(title = "Team Performance Comparison (Adjusted)", badge = null) {
            val h = match.homeMetrics
            val a = match.awayMetrics
            val hXg = h.last10.avgXgFor ?: h.last10.avgGoalsFor
            val aXg = a.last10.avgXgFor ?: a.last10.avgGoalsFor
            val totalXg = (hXg + aXg).coerceAtLeast(0.1)

            TeamComparisonRow(
                label = "Avg xG / Goals (L10)",
                homeValue = String.format(Locale.US, "%.2f", hXg),
                awayValue = String.format(Locale.US, "%.2f", aXg),
                homeRatio = (hXg / totalXg).toFloat()
            )
            Spacer(modifier = Modifier.height(8.dp))
            TeamComparisonRow(
                label = "Points Per Game (L5)",
                homeValue = String.format(Locale.US, "%.2f", h.last5.pointsPerGame),
                awayValue = String.format(Locale.US, "%.2f", a.last5.pointsPerGame),
                homeRatio = (h.last5.pointsPerGame / (h.last5.pointsPerGame + a.last5.pointsPerGame).coerceAtLeast(0.1)).toFloat()
            )
            Spacer(modifier = Modifier.height(8.dp))
            TeamComparisonRow(
                label = "Possession %",
                homeValue = h.avgPossessionPct?.let { "${it.toInt()}%" } ?: "N/A",
                awayValue = a.avgPossessionPct?.let { "${it.toInt()}%" } ?: "N/A",
                homeRatio = ((h.avgPossessionPct ?: 50.0) / ((h.avgPossessionPct ?: 50.0) + (a.avgPossessionPct ?: 50.0))).toFloat()
            )
            Spacer(modifier = Modifier.height(8.dp))
            TeamComparisonRow(
                label = "Shots on Target / Match",
                homeValue = h.avgShotsOnTargetPerMatch?.let { String.format(Locale.US, "%.1f", it) } ?: "N/A",
                awayValue = a.avgShotsOnTargetPerMatch?.let { String.format(Locale.US, "%.1f", it) } ?: "N/A",
                homeRatio = (((h.avgShotsOnTargetPerMatch ?: 4.0)) / (((h.avgShotsOnTargetPerMatch ?: 4.0) + (a.avgShotsOnTargetPerMatch ?: 4.0)))).toFloat()
            )
            Spacer(modifier = Modifier.height(8.dp))
            TeamComparisonRow(
                label = "Rest Days Before Match",
                homeValue = "${h.restDaysSinceLastMatch}d",
                awayValue = "${a.restDaysSinceLastMatch}d",
                homeRatio = h.restDaysSinceLastMatch.toFloat() / (h.restDaysSinceLastMatch + a.restDaysSinceLastMatch).coerceAtLeast(1)
            )
        }

        SectionCard(title = "Form Windows (Last 5 / 10 / 15)", badge = null) {
            Text(
                text = "${match.homeTeam.name}: L5 ${match.homeMetrics.last5.wins}W-${match.homeMetrics.last5.draws}D-${match.homeMetrics.last5.losses}L (${match.homeMetrics.last5.goalsFor}:${match.homeMetrics.last5.goalsAgainst}) • L10 ${match.homeMetrics.last10.wins}W-${match.homeMetrics.last10.draws}D-${match.homeMetrics.last10.losses}L • L15 ${match.homeMetrics.last15.wins}W-${match.homeMetrics.last15.draws}D-${match.homeMetrics.last15.losses}L",
                style = MaterialTheme.typography.bodySmall,
                color = EmeraldSignal
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${match.awayTeam.name}: L5 ${match.awayMetrics.last5.wins}W-${match.awayMetrics.last5.draws}D-${match.awayMetrics.last5.losses}L (${match.awayMetrics.last5.goalsFor}:${match.awayMetrics.last5.goalsAgainst}) • L10 ${match.awayMetrics.last10.wins}W-${match.awayMetrics.last10.draws}D-${match.awayMetrics.last10.losses}L • L15 ${match.awayMetrics.last15.wins}W-${match.awayMetrics.last15.draws}D-${match.awayMetrics.last15.losses}L",
                style = MaterialTheme.typography.bodySmall,
                color = ElectricCyan
            )
        }

        SectionCard(title = "Squad, Lineups & Availability", badge = null) {
            SquadSummaryBlock(match.homeTeam.name, match.homeSquad, EmeraldSignal)
            HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 10.dp))
            SquadSummaryBlock(match.awayTeam.name, match.awaySquad, ElectricCyan)
        }

        if (match.headToHead != null) {
            SectionCard(title = "Head-to-Head & Match Context", badge = null) {
                Text(
                    text = "Last ${match.headToHead.totalMeetings} meetings: ${match.homeTeam.shortName} ${match.headToHead.homeTeamWins}W • ${match.headToHead.draws}D • ${match.awayTeam.shortName} ${match.headToHead.awayTeamWins}W | Avg Goals: ${String.format(Locale.US, "%.2f", match.headToHead.avgTotalGoals)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Context: ${match.context.competitionImportance}" +
                        (match.context.weatherSummary?.let { " • $it" } ?: "") +
                        (match.context.travelDistanceKm?.let { " • Away travel ${it}km" } ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun MarketsEvTabContent(
    match: MatchFixture,
    prediction: MatchPrediction,
    valueEvaluations: List<ValueBetEvaluation>,
    oddsFormat: OddsFormat
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Bookmaker Odds & Expected Value
        SectionCard(title = "Bookmaker Odds & Expected Value (EV)", badge = null) {
            if (match.bookmakerOdds.isEmpty()) {
                Text(
                    text = "Odds unavailable — no authorized bookmaker feed returned quotes for this fixture. Statistical modeling continues independently.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AmberCaution
                )
            } else {
                match.bookmakerOdds.forEach { bm ->
                    Text(
                        text = bm.bookmakerName,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricTile(match.homeTeam.code, OddsValueEvaluator.formatOdds(bm.homeWinDecimal, oddsFormat), Modifier.weight(1f))
                        MetricTile("Draw", OddsValueEvaluator.formatOdds(bm.drawDecimal, oddsFormat), Modifier.weight(1f))
                        MetricTile(match.awayTeam.code, OddsValueEvaluator.formatOdds(bm.awayWinDecimal, oddsFormat), Modifier.weight(1f))
                    }
                    if (bm.movementHistory.size >= 2) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Odds Movement History", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        OddsMovementSparkline(bm.movementHistory)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 6.dp))
                valueEvaluations.forEach { ev ->
                    Surface(
                        color = if (ev.hasPositiveEv) EmeraldContainer.copy(alpha = 0.4f) else SurfaceElevated,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, if (ev.hasPositiveEv) EmeraldSignal.copy(alpha = 0.45f) else BorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${ev.outcomeLabel} @ ${OddsValueEvaluator.formatOdds(ev.decimalOdds, oddsFormat)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "EV ${String.format(Locale.US, "%+.1f%%", ev.expectedValuePct)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (ev.hasPositiveEv) EmeraldSignal else CoralAlert
                                )
                            }
                            Text(
                                text = "Model ${pct(ev.modelProb)} vs Fair Implied ${pct(ev.normalizedImpliedProb)} (Margin ${String.format(Locale.US, "%.1f%%", ev.bookmakerMarginPct)})",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = ev.cautionNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }

        // Corners Market
        SectionCard(title = "Corners Market", badge = prediction.corners.source) {
            if (prediction.corners.source == MarketDataSource.UNAVAILABLE) {
                Text(
                    text = "Unavailable because of insufficient team corner statistics.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricTile("Exp Total", String.format(Locale.US, "%.1f", prediction.corners.expectedTotal ?: 0.0), Modifier.weight(1f))
                    MetricTile("Home", String.format(Locale.US, "%.1f", prediction.corners.expectedHome ?: 0.0), Modifier.weight(1f))
                    MetricTile("Away", String.format(Locale.US, "%.1f", prediction.corners.expectedAway ?: 0.0), Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Over 8.5: ${pct(prediction.corners.over85Prob ?: 0.0)} • Over 9.5: ${pct(prediction.corners.over95Prob ?: 0.0)} • Over 10.5: ${pct(prediction.corners.over105Prob ?: 0.0)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElectricCyan
                )
            }
        }

        // Cards Market
        SectionCard(title = "Cards & Disciplinary Market", badge = prediction.cards.source) {
            if (prediction.cards.source == MarketDataSource.UNAVAILABLE) {
                Text(
                    text = "Unavailable because of insufficient disciplinary data.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricTile("Exp Total", String.format(Locale.US, "%.1f", prediction.cards.expectedTotal ?: 0.0), Modifier.weight(1f))
                    MetricTile("Over 3.5", pct(prediction.cards.over35Prob ?: 0.0), Modifier.weight(1f))
                    MetricTile("Over 4.5", pct(prediction.cards.over45Prob ?: 0.0), Modifier.weight(1f))
                }
            }
        }

        // Additional Markets (Half-Time, Shots, Fouls, Offsides, Goal Kicks)
        val add = prediction.additionalMarkets
        SectionCard(title = "Half-Time & Match Telemetry Markets", badge = add.source) {
            Text(
                text = "Half-Time 1X2: ${pct(add.halfTimeHomeProb ?: 0.0)} / ${pct(add.halfTimeDrawProb ?: 0.0)} / ${pct(add.halfTimeAwayProb ?: 0.0)} • 1H xG ${String.format(Locale.US, "%.2f", add.halfTimeExpectedGoals ?: 0.0)} | 2H xG ${String.format(Locale.US, "%.2f", add.secondHalfExpectedGoals ?: 0.0)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Shots: ${add.expectedHomeShots?.let { String.format(Locale.US, "%.1f", it) } ?: "N/A"} vs ${add.expectedAwayShots?.let { String.format(Locale.US, "%.1f", it) } ?: "N/A"} • Fouls: ${add.expectedTotalFouls?.let { String.format(Locale.US, "%.1f", it) } ?: "Unavailable"} • Offsides: ${add.expectedTotalOffsides?.let { String.format(Locale.US, "%.1f", it) } ?: "Unavailable"}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun SimulationTabContent(
    match: MatchFixture,
    simulation: SimulationResult?,
    iterations: Int,
    onRerunSimulation: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (simulation == null) {
            Text("Preparing Monte Carlo simulation...", color = TextSecondary)
            return
        }
        SectionCard(title = "Monte Carlo Simulation (${simulation.iterations} Runs)", badge = MarketDataSource.MODEL_GENERATED) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricTile("${match.homeTeam.code} Freq", pct(simulation.homeWinFreq), Modifier.weight(1f))
                MetricTile("Draw Freq", pct(simulation.drawFreq), Modifier.weight(1f))
                MetricTile("${match.awayTeam.code} Freq", pct(simulation.awayFreq), Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(1000, 5000, 10000).forEach { count ->
                    OutlinedButton(
                        onClick = { onRerunSimulation(count) },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("sim_run_$count")
                    ) {
                        Text("${count / 1000}k Runs", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Reproducible Seed: ${simulation.seed} • Avg Simulated Goals: ${String.format(Locale.US, "%.2f", simulation.avgHomeGoals)} - ${String.format(Locale.US, "%.2f", simulation.avgAwayGoals)}" +
                    (simulation.avgSimulatedCorners?.let { " • Corners: ${String.format(Locale.US, "%.1f", it)}" } ?: "") +
                    (simulation.avgSimulatedCards?.let { " • Cards: ${String.format(Locale.US, "%.1f", it)}" } ?: ""),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        SectionCard(title = "Simulated Total Goals Distribution", badge = null) {
            GoalDistributionChart(buckets = simulation.totalGoalsDistribution, barColor = ElectricCyan)
        }

        SectionCard(title = "Most Frequent Simulated Scorelines", badge = null) {
            simulation.topScorelines.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { score ->
                        MetricTile(score.label, pct(score.probability), Modifier.weight(1f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Simulation frequencies show distribution spread under the statistical model and do not guarantee actual match results.",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}

@Composable
fun AiBriefingTabContent(
    briefing: AiBriefingResult?,
    requiresFirebase: Boolean,
    onAskAssistant: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (requiresFirebase) {
            FirebaseAiRequiredNotice()
        }
        if (briefing == null) {
            CircularProgressIndicator(color = ElectricCyan)
        } else {
            SectionCard(title = briefing.summaryHeadline, badge = null) {
                BriefingSection("Home Team Advantage (Statistical Evidence)", briefing.homeAdvantageAnalysis)
                BriefingSection("Away Team Advantage (Statistical Evidence)", briefing.awayAdvantageAnalysis)
                BriefingSection("Draw Probability & Scoreline Outlook", briefing.drawOutlook)
                BriefingSection("Tactical & Lineup Considerations", briefing.tacticalAndLineupNotes)
                BriefingSection("Risks & Missing Information", briefing.risksAndMissingData)
                BriefingSection("Model Reliability Assessment", briefing.reliabilityAssessment)
            }
        }
        Button(
            onClick = onAskAssistant,
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("detail_ask_ai_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = ElectricCyan,
                contentColor = BackgroundDeepNavy
            )
        ) {
            Icon(Icons.Outlined.AutoAwesome, contentDescription = "Open AI Assistant")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Ask Follow-Up Questions in AI Assistant")
        }
    }
}

@Composable
private fun BriefingSection(title: String, body: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleSmall, color = EmeraldSignal)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = body, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
    }
}

@Composable
private fun SquadSummaryBlock(teamName: String, squad: SquadAnalysis, accent: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(teamName, style = MaterialTheme.typography.titleSmall, color = accent)
            Text(
                text = if (squad.lineupConfirmed) "CONFIRMED XI" else "PROJECTED XI",
                style = MaterialTheme.typography.labelSmall,
                color = if (squad.lineupConfirmed) EmeraldSignal else AmberCaution
            )
        }
        Text(
            text = "Formation: ${squad.tacticalFormation ?: "Unavailable"} • Attack Avail: ${(squad.attackingAvailabilityPct * 100).toInt()}% • Defense Avail: ${(squad.defensiveAvailabilityPct * 100).toInt()}%",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        squad.keyPlayers.forEach { p ->
            val statusColor = when (p.status) {
                "INJURED", "SUSPENDED" -> CoralAlert
                "DOUBTFUL" -> AmberCaution
                else -> EmeraldSignal
            }
            Text(
                text = "• ${p.name} (${p.position}) — ${p.status}",
                style = MaterialTheme.typography.labelMedium,
                color = statusColor
            )
        }
    }
}

@Composable
fun SectionCard(
    title: String,
    badge: MarketDataSource?,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceCharcoal,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                if (badge != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    MarketSourceBadge(badge)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
fun MetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = SurfaceElevated,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun pct(value: Double): String = String.format(Locale.US, "%.1f%%", value * 100.0)
