package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.*
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun SourceKindChip(sourceKind: DataSourceKind, modifier: Modifier = Modifier) {
    val (label, containerColor, textColor) = when (sourceKind) {
        DataSourceKind.LIVE_PROVIDER -> Triple("LIVE FEED", EmeraldContainer, EmeraldSignal)
        DataSourceKind.HISTORICAL_BENCHMARK -> Triple("BENCHMARK", CyanContainer, ElectricCyan)
        DataSourceKind.CUSTOM_SCENARIO -> Triple("CUSTOM LAB", AmberContainer, AmberCaution)
    }
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.35f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun MarketSourceBadge(source: MarketDataSource, modifier: Modifier = Modifier) {
    val (label, color) = when (source) {
        MarketDataSource.MODEL_GENERATED -> "MODEL" to ElectricCyan
        MarketDataSource.LIVE_DATA_DERIVED -> "LIVE DATA" to EmeraldSignal
        MarketDataSource.HISTORICAL_DATA_DERIVED -> "HISTORICAL" to AmberCaution
        MarketDataSource.UNAVAILABLE -> "UNAVAILABLE" to CoralAlert
    }
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun ThreeWayProbabilityBar(
    homeLabel: String,
    awayLabel: String,
    probability: ThreeWayProbability,
    modifier: Modifier = Modifier
) {
    val hAnim by animateFloatAsState(probability.homeWin.toFloat(), tween(450), label = "hProb")
    val dAnim by animateFloatAsState(probability.draw.toFloat(), tween(450), label = "dProb")
    val aAnim by animateFloatAsState(probability.awayWin.toFloat(), tween(450), label = "aProb")

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$homeLabel ${String.format(Locale.US, "%.0f%%", probability.homeWin * 100)}",
                style = MaterialTheme.typography.labelLarge,
                color = EmeraldSignal
            )
            Text(
                text = "Draw ${String.format(Locale.US, "%.0f%%", probability.draw * 100)}",
                style = MaterialTheme.typography.labelLarge,
                color = AmberCaution
            )
            Text(
                text = "$awayLabel ${String.format(Locale.US, "%.0f%%", probability.awayWin * 100)}",
                style = MaterialTheme.typography.labelLarge,
                color = ElectricCyan
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(SurfaceHigh)
        ) {
            if (hAnim > 0.01f) {
                Box(
                    modifier = Modifier
                        .weight(hAnim.coerceAtLeast(0.01f))
                        .fillMaxHeight()
                        .background(EmeraldSignal)
                )
            }
            if (dAnim > 0.01f) {
                Box(
                    modifier = Modifier
                        .weight(dAnim.coerceAtLeast(0.01f))
                        .fillMaxHeight()
                        .background(AmberCaution)
                )
            }
            if (aAnim > 0.01f) {
                Box(
                    modifier = Modifier
                        .weight(aAnim.coerceAtLeast(0.01f))
                        .fillMaxHeight()
                        .background(ElectricCyan)
                )
            }
        }
    }
}

@Composable
fun CircularConfidenceGauge(
    completenessPct: Int,
    confidenceLevel: ConfidenceLevel,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp
) {
    val color = when (confidenceLevel) {
        ConfidenceLevel.HIGH -> EmeraldSignal
        ConfidenceLevel.MODERATE -> ElectricCyan
        ConfidenceLevel.LOW -> AmberCaution
        ConfidenceLevel.EXPERIMENTAL -> CoralAlert
    }
    val sweep by animateFloatAsState(
        targetValue = (completenessPct / 100f) * 270f,
        animationSpec = tween(600),
        label = "gaugeSweep"
    )
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 7.dp.toPx()
            val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
            drawArc(
                color = BorderSubtle,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = color,
                startAngle = 135f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$completenessPct%",
                style = MaterialTheme.typography.labelLarge,
                color = color,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "DATA",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}

@Composable
fun GoalDistributionChart(
    buckets: List<GoalCountBucket>,
    barColor: Color = ElectricCyan,
    modifier: Modifier = Modifier
) {
    val maxPct = (buckets.maxOfOrNull { it.frequencyPct } ?: 1.0).coerceAtLeast(1.0)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(132.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        buckets.forEach { bucket ->
            val fraction = (bucket.frequencyPct / maxPct).toFloat().coerceIn(0.04f, 1f)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = String.format(Locale.US, "%.0f%%", bucket.frequencyPct),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .weight(1f),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(fraction)
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(barColor.copy(alpha = 0.85f))
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (bucket.goals >= 6) "6+" else "${bucket.goals}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
fun TeamComparisonRow(
    label: String,
    homeValue: String,
    awayValue: String,
    homeRatio: Float,
    modifier: Modifier = Modifier
) {
    val safeRatio = homeRatio.coerceIn(0.05f, 0.95f)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = homeValue, style = MaterialTheme.typography.labelLarge, color = EmeraldSignal)
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(text = awayValue, style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(SurfaceHigh)
        ) {
            Box(
                modifier = Modifier
                    .weight(safeRatio)
                    .fillMaxHeight()
                    .background(EmeraldSignal)
            )
            Box(
                modifier = Modifier
                    .weight(1f - safeRatio)
                    .fillMaxHeight()
                    .background(ElectricCyan)
            )
        }
    }
}

@Composable
fun OddsMovementSparkline(
    history: List<OddsSnapshot>,
    modifier: Modifier = Modifier
) {
    if (history.size < 2) return
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
        ) {
            val allOdds = history.flatMap { listOf(it.homeDecimal, it.drawDecimal, it.awayDecimal) }
            val minO = (allOdds.minOrNull() ?: 1.5) - 0.15
            val maxO = (allOdds.maxOrNull() ?: 4.0) + 0.15
            val range = (maxO - minO).coerceAtLeast(0.5)
            val stepX = size.width / (history.size - 1).coerceAtLeast(1)

            fun drawLineSeries(values: List<Double>, color: Color) {
                val path = Path()
                values.forEachIndexed { idx, v ->
                    val x = idx * stepX
                    val y = size.height - (((v - minO) / range).toFloat() * size.height)
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    drawCircle(color = color, radius = 4.dp.toPx(), center = Offset(x, y))
                }
                drawPath(path = path, color = color, style = Stroke(width = 2.5.dp.toPx()))
            }

            drawLineSeries(history.map { it.homeDecimal }, EmeraldSignal)
            drawLineSeries(history.map { it.drawDecimal }, AmberCaution)
            drawLineSeries(history.map { it.awayDecimal }, ElectricCyan)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            history.forEach { snap ->
                Text(snap.timestampLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
        }
    }
}

@Composable
fun CalibrationReliabilityChart(
    bins: List<CalibrationBin>,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(170.dp)
            .padding(8.dp)
    ) {
        // Grid lines
        for (i in 0..4) {
            val y = size.height * (i / 4f)
            drawLine(BorderSubtle, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
        }
        // Ideal y = x diagonal
        drawLine(
            color = TextMuted.copy(alpha = 0.5f),
            start = Offset(0f, size.height),
            end = Offset(size.width, 0f),
            strokeWidth = 1.5.dp.toPx()
        )

        val validBins = bins.filter { it.sampleCount > 0 }
        if (validBins.size >= 2) {
            val path = Path()
            validBins.forEachIndexed { index, bin ->
                val x = (bin.predictedMeanProb.toFloat().coerceIn(0f, 1f)) * size.width
                val y = size.height - (bin.observedFrequency.toFloat().coerceIn(0f, 1f)) * size.height
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                drawCircle(EmeraldSignal, radius = 5.dp.toPx(), center = Offset(x, y))
            }
            drawPath(path, color = ElectricCyan, style = Stroke(width = 2.5.dp.toPx()))
        }
    }
}

@Composable
fun ResponsibleAnalysisBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceElevated,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = "Responsible analytics notice",
                tint = EmeraldSignal,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Analytical Information Only: Match outcomes are inherently uncertain. Probabilities and positive EV estimates are mathematical model outputs, never a guarantee of profit.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun FirebaseAiRequiredNotice(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = AmberContainer.copy(alpha = 0.65f),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, AmberCaution.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = "Firebase required for Gemini AI",
                tint = AmberCaution,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Sample AI Mode: Live Gemini explanations require Firebase AI Logic. Responses below strictly summarize verified local model outputs.",
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TeamMonogramBadge(
    code: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(accentColor.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = code.take(3).uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = accentColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun InfoTipBanner(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceElevated,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = "Information",
                tint = ElectricCyan,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}
