package com.example.domain.engine

import com.example.domain.model.*
import java.util.Locale
import kotlin.math.roundToInt

object OddsValueEvaluator {

    fun formatOdds(decimalOdds: Double?, format: OddsFormat): String {
        if (decimalOdds == null || decimalOdds <= 1.0) return "N/A"
        return when (format) {
            OddsFormat.DECIMAL -> String.format(Locale.US, "%.2f", decimalOdds)
            OddsFormat.AMERICAN -> {
                if (decimalOdds >= 2.0) {
                    val plus = ((decimalOdds - 1.0) * 100.0).roundToInt()
                    "+$plus"
                } else {
                    val minus = (-100.0 / (decimalOdds - 1.0)).roundToInt()
                    "$minus"
                }
            }
            OddsFormat.FRACTIONAL -> {
                val frac = decimalOdds - 1.0
                val denom = 20
                val num = (frac * denom).roundToInt().coerceAtLeast(1)
                val g = gcd(num, denom)
                "${num / g}/${denom / g}"
            }
        }
    }

    private fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)

    fun evaluateFixtureOdds(
        fixture: MatchFixture,
        prediction: MatchPrediction
    ): List<ValueBetEvaluation> {
        if (fixture.bookmakerOdds.isEmpty()) return emptyList()
        val results = mutableListOf<ValueBetEvaluation>()
        val isStale = (System.currentTimeMillis() - fixture.dataFetchedAtEpochMs) > 3600_000L * 6

        fixture.bookmakerOdds.forEach { bm ->
            val h = bm.homeWinDecimal
            val d = bm.drawDecimal
            val a = bm.awayWinDecimal
            if (h != null && d != null && a != null && h > 1.0 && d > 1.0 && a > 1.0) {
                val rawH = 1.0 / h
                val rawD = 1.0 / d
                val rawA = 1.0 / a
                val sumRaw = rawH + rawD + rawA
                val marginPct = (sumRaw - 1.0) * 100.0

                results.add(
                    buildEvaluation(
                        marketLabel = "Match Result (1X2)",
                        outcomeLabel = "${fixture.homeTeam.shortName} Win",
                        bookmaker = bm.bookmakerName,
                        decimalOdds = h,
                        rawImplied = rawH,
                        normalizedImplied = rawH / sumRaw,
                        marginPct = marginPct,
                        modelProb = prediction.matchResult.homeWin,
                        dataQuality = prediction.dataQuality,
                        isStale = isStale
                    )
                )
                results.add(
                    buildEvaluation(
                        marketLabel = "Match Result (1X2)",
                        outcomeLabel = "Draw",
                        bookmaker = bm.bookmakerName,
                        decimalOdds = d,
                        rawImplied = rawD,
                        normalizedImplied = rawD / sumRaw,
                        marginPct = marginPct,
                        modelProb = prediction.matchResult.draw,
                        dataQuality = prediction.dataQuality,
                        isStale = isStale
                    )
                )
                results.add(
                    buildEvaluation(
                        marketLabel = "Match Result (1X2)",
                        outcomeLabel = "${fixture.awayTeam.shortName} Win",
                        bookmaker = bm.bookmakerName,
                        decimalOdds = a,
                        rawImplied = rawA,
                        normalizedImplied = rawA / sumRaw,
                        marginPct = marginPct,
                        modelProb = prediction.matchResult.awayWin,
                        dataQuality = prediction.dataQuality,
                        isStale = isStale
                    )
                )
            }

            val o25 = bm.over25Decimal
            val u25 = bm.under25Decimal
            val modelOver25 = prediction.overUnderLines.firstOrNull { it.line == 2.5 }
            if (o25 != null && u25 != null && modelOver25 != null && o25 > 1.0 && u25 > 1.0) {
                val rawO = 1.0 / o25
                val rawU = 1.0 / u25
                val sumRaw = rawO + rawU
                val marginPct = (sumRaw - 1.0) * 100.0

                results.add(
                    buildEvaluation(
                        marketLabel = "Total Goals 2.5",
                        outcomeLabel = "Over 2.5",
                        bookmaker = bm.bookmakerName,
                        decimalOdds = o25,
                        rawImplied = rawO,
                        normalizedImplied = rawO / sumRaw,
                        marginPct = marginPct,
                        modelProb = modelOver25.overProb,
                        dataQuality = prediction.dataQuality,
                        isStale = isStale
                    )
                )
                results.add(
                    buildEvaluation(
                        marketLabel = "Total Goals 2.5",
                        outcomeLabel = "Under 2.5",
                        bookmaker = bm.bookmakerName,
                        decimalOdds = u25,
                        rawImplied = rawU,
                        normalizedImplied = rawU / sumRaw,
                        marginPct = marginPct,
                        modelProb = modelOver25.underProb,
                        dataQuality = prediction.dataQuality,
                        isStale = isStale
                    )
                )
            }
        }
        return results.sortedByDescending { it.expectedValuePct }
    }

    private fun buildEvaluation(
        marketLabel: String,
        outcomeLabel: String,
        bookmaker: String,
        decimalOdds: Double,
        rawImplied: Double,
        normalizedImplied: Double,
        marginPct: Double,
        modelProb: Double,
        dataQuality: DataQualityReport,
        isStale: Boolean
    ): ValueBetEvaluation {
        val evPct = ((modelProb * decimalOdds) - 1.0) * 100.0
        val positive = evPct > 0.0
        val caution = when {
            dataQuality.isExperimental ->
                "Experimental model (${dataQuality.completenessPct}% completeness): high variance, do not treat EV as actionable."
            isStale && positive ->
                "Odds snapshot is benchmark/cached; verify live market liquidity before interpreting EV."
            positive && evPct > 8.0 ->
                "Large edge (+${String.format(Locale.US, "%.1f%%", evPct)}): check missing lineup/injury info before assuming market mispricing."
            positive ->
                "Mathematical estimate only (+EV is not a profit guarantee; outcome uncertainty remains)."
            else ->
                "Negative expected value after ${String.format(Locale.US, "%.1f%%", marginPct)} bookmaker overround."
        }
        return ValueBetEvaluation(
            marketLabel = marketLabel,
            outcomeLabel = outcomeLabel,
            bookmakerName = bookmaker,
            decimalOdds = decimalOdds,
            rawImpliedProb = rawImplied,
            normalizedImpliedProb = normalizedImplied,
            bookmakerMarginPct = marginPct,
            modelProb = modelProb,
            expectedValuePct = evPct,
            hasPositiveEv = positive,
            cautionNote = caution
        )
    }
}
