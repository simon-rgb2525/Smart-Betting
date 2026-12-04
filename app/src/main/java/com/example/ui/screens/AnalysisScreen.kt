package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.MatchIqUiState
import com.example.ui.components.ResponsibleAnalysisBanner
import com.example.ui.components.SourceKindChip
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun AnalysisScreen(
    uiState: MatchIqUiState,
    onOpenMatch: (String) -> Unit,
    onOpenEvaluation: () -> Unit,
    onOpenCustomLab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeModel = uiState.modelVersions.firstOrNull { it.isActive }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDeepNavy),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Quantitative Analysis Workspace",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Text(
                text = "Multi-model probability ensemble, market EV scanner, and calibration diagnostics",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        // Model Architecture & Validation Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceCharcoal,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = activeModel?.versionId ?: "MatchIQ-Ensemble-v2.4",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldSignal
                        )
                        TextButton(
                            onClick = onOpenEvaluation,
                            modifier = Modifier.testTag("analysis_open_eval_btn")
                        ) {
                            Icon(Icons.Outlined.Assessment, contentDescription = "View evaluation", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Full Evaluation")
                        }
                    }
                    Text(
                        text = activeModel?.description ?: "Dixon-Coles + Elo + xG Logistic + GBDT Interaction",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricTile("Log Loss", activeModel?.let { String.format(Locale.US, "%.3f", it.logLoss) } ?: "0.962", Modifier.weight(1f))
                        MetricTile("Brier", activeModel?.let { String.format(Locale.US, "%.3f", it.brierScore) } ?: "0.194", Modifier.weight(1f))
                        MetricTile("ECE", activeModel?.let { String.format(Locale.US, "%.3f", it.expectedCalibrationError) } ?: "0.031", Modifier.weight(1f))
                        MetricTile("Acc", activeModel?.let { String.format(Locale.US, "%.1f%%", it.accuracyPct) } ?: "54.8%", Modifier.weight(1f))
                    }
                }
            }
        }

        // Custom Match Lab CTA
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("analysis_custom_lab_card")
                    .clickable(onClick = onOpenCustomLab),
                color = SurfaceElevated,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Science,
                        contentDescription = "Custom Match Lab",
                        tint = ElectricCyan,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Custom Match Analytical Lab", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(
                            "Input team Elo, xG/xGA, and optional odds to run Poisson + Dixon-Coles + Monte Carlo simulation.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Cross-Match Value & Data Quality Scanner
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Match Probability & EV Matrix", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                Icon(Icons.Outlined.TrendingUp, contentDescription = "Probability Matrix", tint = EmeraldSignal)
            }
        }

        items(uiState.matches, key = { "scan_${it.id}" }) { match ->
            val pred = uiState.predictions[match.id]
            val topEv = uiState.valueEvaluations[match.id]?.firstOrNull { it.hasPositiveEv }
            if (pred != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("analysis_row_${match.id}")
                        .clickable { onOpenMatch(match.id) },
                    color = SurfaceCharcoal,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${match.homeTeam.shortName} vs ${match.awayTeam.shortName}",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            SourceKindChip(match.sourceKind)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "1X2: ${(pred.matchResult.homeWin * 100).toInt()}% / ${(pred.matchResult.draw * 100).toInt()}% / ${(pred.matchResult.awayWin * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan
                            )
                            Text(
                                text = "O2.5: ${((pred.overUnderLines.firstOrNull { it.line == 2.5 }?.overProb ?: 0.0) * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = "Conf: ${pred.dataQuality.completenessPct}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldSignal
                            )
                        }
                        if (topEv != null) {
                            Text(
                                text = "Market Edge Estimate: ${topEv.outcomeLabel} @ ${topEv.decimalOdds} (${String.format(Locale.US, "%+.1f%%", topEv.expectedValuePct)} EV)",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSignal,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        item {
            ResponsibleAnalysisBanner()
        }
    }
}
