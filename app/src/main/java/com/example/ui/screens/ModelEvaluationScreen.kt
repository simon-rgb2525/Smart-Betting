package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.MatchIqUiState
import com.example.ui.components.CalibrationReliabilityChart
import com.example.ui.components.ResponsibleAnalysisBanner
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun ModelEvaluationScreen(
    uiState: MatchIqUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDeepNavy)
    ) {
        Surface(
            color = SurfaceCharcoal,
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("eval_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column {
                    Text("Model Training & Validation", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("Time-Ordered Out-of-Sample Evaluation (No Data Leakage)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionCard(title = "Reliability Calibration Curve", badge = null) {
                    CalibrationReliabilityChart(bins = uiState.calibrationBins)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Diagonal grey line represents ideal calibration (predicted probability = observed empirical frequency). Cyan curve tracks model bins across 0-100%.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            item {
                Text("Model Version Comparison (Unseen Test Split)", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
            }

            items(uiState.modelVersions, key = { it.versionId }) { ver ->
                Surface(
                    color = SurfaceCharcoal,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, if (ver.isActive) EmeraldSignal.copy(alpha = 0.5f) else BorderSubtle)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(ver.versionId, style = MaterialTheme.typography.titleMedium, color = if (ver.isActive) EmeraldSignal else TextPrimary)
                            if (ver.isActive) {
                                Surface(color = EmeraldContainer, shape = MaterialTheme.shapes.small) {
                                    Text("ACTIVE", style = MaterialTheme.typography.labelSmall, color = EmeraldSignal, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                        }
                        Text(ver.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text(
                            text = "Train: ${ver.trainWindow} • Val: ${ver.validationWindow} • Test: ${ver.testWindow}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MetricTile("Log Loss", String.format(Locale.US, "%.3f", ver.logLoss), Modifier.weight(1f))
                            MetricTile("Brier", String.format(Locale.US, "%.3f", ver.brierScore), Modifier.weight(1f))
                            MetricTile("ECE", String.format(Locale.US, "%.3f", ver.expectedCalibrationError), Modifier.weight(1f))
                            MetricTile("Acc", String.format(Locale.US, "%.1f%%", ver.accuracyPct), Modifier.weight(1f))
                        }
                        Text(
                            text = "Supplementary historical flat-stake ROI (unseen split): ${String.format(Locale.US, "%+.1f%%", ver.historicalRoiPct)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }

            item {
                Text("Tracked Prediction Records (${uiState.predictionRecords.size})", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
            }

            items(uiState.predictionRecords, key = { it.id }) { rec ->
                Surface(
                    color = SurfaceCharcoal,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(rec.matchTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                text = rec.actualScore?.let { "Actual: $it (${rec.actualResult})" } ?: "Pending",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (rec.actualScore != null) EmeraldSignal else AmberCaution
                            )
                        }
                        Text(
                            text = "Pred 1X2: ${(rec.predHome * 100).toInt()}% / ${(rec.predDraw * 100).toInt()}% / ${(rec.predAway * 100).toInt()}% • ${rec.confidenceLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        if (rec.brierContribution != null && rec.logLossContribution != null) {
                            Text(
                                text = "Brier: ${String.format(Locale.US, "%.3f", rec.brierContribution)} • LogLoss: ${String.format(Locale.US, "%.3f", rec.logLossContribution)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan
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
}
