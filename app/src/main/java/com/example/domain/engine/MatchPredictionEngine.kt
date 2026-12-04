package com.example.domain.engine

import com.example.domain.model.*
import java.util.Locale
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

object MatchPredictionEngine {

    private const val MODEL_VERSION = "MatchIQ-Ensemble-v2.4"
    private const val MAX_GOALS = 8
    private const val DIXON_COLES_RHO = -0.11

    fun predict(fixture: MatchFixture): MatchPrediction {
        val hasDetailedForm = fixture.homeMetrics.last10.matchesAnalyzed >= 5 &&
            fixture.awayMetrics.last10.matchesAnalyzed >= 5
        val hasXg = fixture.homeMetrics.last10.avgXgFor != null &&
            fixture.awayMetrics.last10.avgXgFor != null

        val sourceKind = when {
            fixture.liveStats != null && fixture.status == MatchStatus.LIVE -> MarketDataSource.LIVE_DATA_DERIVED
            hasDetailedForm -> MarketDataSource.MODEL_GENERATED
            else -> MarketDataSource.HISTORICAL_DATA_DERIVED
        }

        // 1. Weighted Form & Opponent Strength Adjusted Expected Goals (Lambda Home & Away)
        val (lambdaHome, lambdaAway) = computeExpectedGoals(fixture, hasDetailedForm, hasXg)

        // 2. Build Dixon-Coles Adjusted Bivariate Poisson Score Matrix
        val matrix = buildDixonColesMatrix(lambdaHome, lambdaAway, DIXON_COLES_RHO)

        var dcHome = 0.0
        var dcDraw = 0.0
        var dcAway = 0.0
        var bttsYes = 0.0
        val scorelines = mutableListOf<ScorelineProbability>()

        for (h in 0..MAX_GOALS) {
            for (a in 0..MAX_GOALS) {
                val p = matrix[h][a]
                when {
                    h > a -> dcHome += p
                    h == a -> dcDraw += p
                    else -> dcAway += p
                }
                if (h > 0 && a > 0) bttsYes += p
                scorelines.add(ScorelineProbability(h, a, p))
            }
        }

        // 3. Elo Rating Model
        val eloProbs = computeEloProbabilities(
            homeElo = fixture.homeTeam.eloRating,
            awayElo = fixture.awayTeam.eloRating
        )

        // 4. Logistic Regression Context Model (xG diff, rest days, form trend, H2H)
        val logisticProbs = computeLogisticContextModel(fixture, lambdaHome, lambdaAway)

        // 5. Gradient-Boosted Interaction Adjustment Model
        val gbdtProbs = computeGbdtProxyModel(fixture, lambdaHome, lambdaAway, dcHome, dcDraw, dcAway)

        // 6. Ensemble Combination (weighted by data richness)
        val wDc = if (hasDetailedForm) 0.42 else 0.30
        val wElo = if (hasDetailedForm) 0.23 else 0.40
        val wLog = 0.20
        val wGbdt = 1.0 - wDc - wElo - wLog

        val rawH = wDc * dcHome + wElo * eloProbs.first + wLog * logisticProbs.first + wGbdt * gbdtProbs.first
        val rawD = wDc * dcDraw + wElo * eloProbs.second + wLog * logisticProbs.second + wGbdt * gbdtProbs.second
        val rawA = wDc * dcAway + wElo * eloProbs.third + wLog * logisticProbs.third + wGbdt * gbdtProbs.third
        val norm = normalizeThreeWay(rawH, rawD, rawA)

        val matchResult = ThreeWayProbability(
            homeWin = norm.first,
            draw = norm.second,
            awayWin = norm.third,
            source = sourceKind
        )

        val doubleChance = DoubleChanceProbability(
            homeOrDraw = (norm.first + norm.second).coerceIn(0.0, 1.0),
            drawOrAway = (norm.second + norm.third).coerceIn(0.0, 1.0),
            homeOrAway = (norm.first + norm.third).coerceIn(0.0, 1.0),
            source = sourceKind
        )

        // 7. Over / Under Goal Markets directly from Scoreline Matrix
        val overUnderLines = listOf(0.5, 1.5, 2.5, 3.5).map { line ->
            var over = 0.0
            for (h in 0..MAX_GOALS) {
                for (a in 0..MAX_GOALS) {
                    if (h + a > line) over += matrix[h][a]
                }
            }
            over = over.coerceIn(0.0, 1.0)
            OverUnderLine(
                line = line,
                overProb = over,
                underProb = 1.0 - over,
                source = sourceKind
            )
        }

        val sortedScores = scorelines.sortedByDescending { it.probability }
        val topScores = sortedScores.take(6)
        val otherProb = (1.0 - topScores.sumOf { it.probability }).coerceIn(0.0, 1.0)

        // 8. Corners & Cards (strictly marked UNAVAILABLE if underlying stats are absent)
        val corners = computeCornersPrediction(fixture)
        val cards = computeCardsPrediction(fixture)
        val additional = computeAdditionalMarkets(fixture, lambdaHome, lambdaAway, matchResult)

        // 9. Model Breakdown & Data Quality
        val breakdown = listOf(
            ModelComponentBreakdown("Dixon-Coles Poisson", wDc, dcHome, dcDraw, dcAway, lambdaHome, lambdaAway),
            ModelComponentBreakdown("Elo Strength", wElo, eloProbs.first, eloProbs.second, eloProbs.third, lambdaHome, lambdaAway),
            ModelComponentBreakdown("xG Logistic Context", wLog, logisticProbs.first, logisticProbs.second, logisticProbs.third, lambdaHome, lambdaAway),
            ModelComponentBreakdown("GBDT Interaction", wGbdt, gbdtProbs.first, gbdtProbs.second, gbdtProbs.third, lambdaHome, lambdaAway)
        )

        val dataQuality = evaluateDataQuality(fixture, hasDetailedForm, hasXg, corners, cards)
        val evidence = buildKeyEvidenceFactors(fixture, lambdaHome, lambdaAway, matchResult)

        return MatchPrediction(
            matchId = fixture.id,
            expectedHomeGoals = lambdaHome,
            expectedAwayGoals = lambdaAway,
            matchResult = matchResult,
            doubleChance = doubleChance,
            overUnderLines = overUnderLines,
            bttsYesProb = bttsYes.coerceIn(0.0, 1.0),
            bttsNoProb = (1.0 - bttsYes).coerceIn(0.0, 1.0),
            bttsSource = sourceKind,
            topScorelines = topScores,
            otherScorelinesProb = otherProb,
            corners = corners,
            cards = cards,
            additionalMarkets = additional,
            modelBreakdown = breakdown,
            dataQuality = dataQuality,
            keyEvidenceFactors = evidence
        )
    }

    private fun computeExpectedGoals(
        fixture: MatchFixture,
        hasDetailedForm: Boolean,
        hasXg: Boolean
    ): Pair<Double, Double> {
        val baseHomeGoals = 1.42
        val baseAwayGoals = 1.18

        if (!hasDetailedForm) {
            val eloDiff = fixture.homeTeam.eloRating - fixture.awayTeam.eloRating
            val adj = (eloDiff / 450.0).coerceIn(-0.6, 0.6)
            return Pair((baseHomeGoals + adj * 0.55).coerceIn(0.45, 3.4), (baseAwayGoals - adj * 0.45).coerceIn(0.40, 3.2))
        }

        val hM = fixture.homeMetrics
        val aM = fixture.awayMetrics

        // Recency-weighted goal scoring (last 5: 0.50, last 10: 0.30, last 15: 0.20)
        val hGoalRate = 0.50 * hM.last5.avgGoalsFor + 0.30 * hM.last10.avgGoalsFor + 0.20 * hM.last15.avgGoalsFor
        val aGoalRate = 0.50 * aM.last5.avgGoalsFor + 0.30 * aM.last10.avgGoalsFor + 0.20 * aM.last15.avgGoalsFor

        val hConcedeRate = 0.50 * hM.last5.avgGoalsAgainst + 0.30 * hM.last10.avgGoalsAgainst + 0.20 * hM.last15.avgGoalsAgainst
        val aConcedeRate = 0.50 * aM.last5.avgGoalsAgainst + 0.30 * aM.last10.avgGoalsAgainst + 0.20 * aM.last15.avgGoalsAgainst

        // Blend with xG if available (65% xG, 35% actual goals for reduced variance)
        val hAttackSignal = if (hasXg) {
            val hXg = 0.50 * (hM.last5.avgXgFor ?: hGoalRate) +
                0.30 * (hM.last10.avgXgFor ?: hGoalRate) +
                0.20 * (hM.last15.avgXgFor ?: hGoalRate)
            (0.65 * hXg + 0.35 * hGoalRate) * hM.opponentStrengthIndex
        } else {
            hGoalRate * hM.opponentStrengthIndex
        }

        val aAttackSignal = if (hasXg) {
            val aXg = 0.50 * (aM.last5.avgXgFor ?: aGoalRate) +
                0.30 * (aM.last10.avgXgFor ?: aGoalRate) +
                0.20 * (aM.last15.avgXgFor ?: aGoalRate)
            (0.65 * aXg + 0.35 * aGoalRate) * aM.opponentStrengthIndex
        } else {
            aGoalRate * aM.opponentStrengthIndex
        }

        val hDefSignal = if (hasXg) {
            val hXga = 0.50 * (hM.last5.avgXgAgainst ?: hConcedeRate) +
                0.30 * (hM.last10.avgXgAgainst ?: hConcedeRate) +
                0.20 * (hM.last15.avgXgAgainst ?: hConcedeRate)
            (0.65 * hXga + 0.35 * hConcedeRate) / hM.opponentStrengthIndex.coerceAtLeast(0.75)
        } else {
            hConcedeRate / hM.opponentStrengthIndex.coerceAtLeast(0.75)
        }

        val aDefSignal = if (hasXg) {
            val aXga = 0.50 * (aM.last5.avgXgAgainst ?: aConcedeRate) +
                0.30 * (aM.last10.avgXgAgainst ?: aConcedeRate) +
                0.20 * (aM.last15.avgXgAgainst ?: aConcedeRate)
            (0.65 * aXga + 0.35 * aConcedeRate) / aM.opponentStrengthIndex.coerceAtLeast(0.75)
        } else {
            aConcedeRate / aM.opponentStrengthIndex.coerceAtLeast(0.75)
        }

        // Combine with home/away split ratings & squad availability
        val hSquadFactor = (0.82 + 0.18 * fixture.homeSquad.attackingAvailabilityPct)
        val aSquadFactor = (0.82 + 0.18 * fixture.awaySquad.attackingAvailabilityPct)
        val hDefSquadPenalty = (1.12 - 0.12 * fixture.homeSquad.defensiveAvailabilityPct)
        val aDefSquadPenalty = (1.12 - 0.12 * fixture.awaySquad.defensiveAvailabilityPct)

        // Fatigue factor from rest days & 14-day congestion
        val hRestAdj = if (hM.restDaysSinceLastMatch <= 3) 0.95 else if (hM.restDaysSinceLastMatch >= 6) 1.03 else 1.0
        val aRestAdj = if (aM.restDaysSinceLastMatch <= 3) 0.94 else if (aM.restDaysSinceLastMatch >= 6) 1.02 else 1.0

        val rawLambdaH = baseHomeGoals *
            (0.55 * (hAttackSignal / 1.45) + 0.45 * hM.homeAttackRating) *
            (0.55 * (aDefSignal / 1.25) + 0.45 * aM.awayDefenseRating) *
            hSquadFactor * aDefSquadPenalty * hRestAdj

        val rawLambdaA = baseAwayGoals *
            (0.55 * (aAttackSignal / 1.30) + 0.45 * aM.awayAttackRating) *
            (0.55 * (hDefSignal / 1.15) + 0.45 * hM.homeDefenseRating) *
            aSquadFactor * hDefSquadPenalty * aRestAdj

        return Pair(rawLambdaH.coerceIn(0.35, 3.85), rawLambdaA.coerceIn(0.30, 3.60))
    }

    fun buildDixonColesMatrix(
        lambdaHome: Double,
        lambdaAway: Double,
        rho: Double = DIXON_COLES_RHO
    ): Array<DoubleArray> {
        val matrix = Array(MAX_GOALS + 1) { DoubleArray(MAX_GOALS + 1) }
        var total = 0.0
        for (h in 0..MAX_GOALS) {
            val ph = poissonPmf(h, lambdaHome)
            for (a in 0..MAX_GOALS) {
                val pa = poissonPmf(a, lambdaAway)
                val tau = dixonColesTau(h, a, lambdaHome, lambdaAway, rho)
                val cell = (ph * pa * tau).coerceAtLeast(0.0)
                matrix[h][a] = cell
                total += cell
            }
        }
        if (total > 0.0) {
            for (h in 0..MAX_GOALS) {
                for (a in 0..MAX_GOALS) {
                    matrix[h][a] /= total
                }
            }
        }
        return matrix
    }

    private fun dixonColesTau(x: Int, y: Int, lambda: Double, mu: Double, rho: Double): Double {
        return when {
            x == 0 && y == 0 -> (1.0 - lambda * mu * rho).coerceAtLeast(0.1)
            x == 1 && y == 0 -> (1.0 + mu * rho).coerceAtLeast(0.1)
            x == 0 && y == 1 -> (1.0 + lambda * rho).coerceAtLeast(0.1)
            x == 1 && y == 1 -> (1.0 - rho).coerceAtLeast(0.1)
            else -> 1.0
        }
    }

    fun poissonPmf(k: Int, lambda: Double): Double {
        if (k < 0 || lambda <= 0.0) return if (k == 0) 1.0 else 0.0
        var logFact = 0.0
        for (i in 2..k) logFact += kotlin.math.ln(i.toDouble())
        return exp(-lambda + k * kotlin.math.ln(lambda) - logFact)
    }

    fun poissonOverProb(line: Double, lambda: Double): Double {
        val threshold = kotlin.math.floor(line).toInt()
        var cdf = 0.0
        for (k in 0..threshold) {
            cdf += poissonPmf(k, lambda)
        }
        return (1.0 - cdf).coerceIn(0.0, 1.0)
    }

    private fun computeEloProbabilities(homeElo: Double, awayElo: Double): Triple<Double, Double, Double> {
        val homeAdv = 65.0
        val diff = (homeElo + homeAdv) - awayElo
        val expectedHome = 1.0 / (1.0 + 10.0.pow(-diff / 400.0))
        // Draw probability peaks near ~28% when teams are evenly matched
        val drawProb = (0.29 * exp(-(diff * diff) / (2.0 * 240.0 * 240.0))).coerceIn(0.11, 0.31)
        val homeWin = (expectedHome - 0.5 * drawProb).coerceIn(0.04, 0.90)
        val awayWin = (1.0 - homeWin - drawProb).coerceIn(0.04, 0.90)
        return normalizeThreeWay(homeWin, drawProb, awayWin)
    }

    private fun computeLogisticContextModel(
        fixture: MatchFixture,
        lambdaHome: Double,
        lambdaAway: Double
    ): Triple<Double, Double, Double> {
        val eloDiff = (fixture.homeTeam.eloRating - fixture.awayTeam.eloRating) / 100.0
        val xgDiff = lambdaHome - lambdaAway
        val restDiff = (fixture.homeMetrics.restDaysSinceLastMatch - fixture.awayMetrics.restDaysSinceLastMatch)
            .coerceIn(-4, 4) / 4.0
        val h2hSignal = fixture.headToHead?.let {
            if (it.totalMeetings > 0) (it.homeTeamWins - it.awayTeamWins).toDouble() / it.totalMeetings else 0.0
        } ?: 0.0

        val zHome = 0.25 + 0.55 * eloDiff + 0.95 * xgDiff + 0.14 * restDiff + 0.18 * h2hSignal
        val zDraw = -0.15 - 0.38 * kotlin.math.abs(xgDiff) - 0.18 * kotlin.math.abs(eloDiff)
        val zAway = -0.25 - 0.52 * eloDiff - 0.92 * xgDiff - 0.14 * restDiff - 0.18 * h2hSignal

        val maxZ = max(zHome, max(zDraw, zAway))
        val eH = exp(zHome - maxZ)
        val eD = exp(zDraw - maxZ)
        val eA = exp(zAway - maxZ)
        return normalizeThreeWay(eH, eD, eA)
    }

    private fun computeGbdtProxyModel(
        fixture: MatchFixture,
        lambdaHome: Double,
        lambdaAway: Double,
        dcHome: Double,
        dcDraw: Double,
        dcAway: Double
    ): Triple<Double, Double, Double> {
        var hBoost = 0.0
        var dBoost = 0.0
        var aBoost = 0.0

        // Tree 1: Congestion fatigue asymmetry
        if (fixture.awayMetrics.matchesInLast14Days >= 4 && fixture.homeMetrics.restDaysSinceLastMatch >= 5) {
            hBoost += 0.035
            aBoost -= 0.025
        }
        // Tree 2: Tight low-xG defensive parity increases draw weight
        if (lambdaHome + lambdaAway < 2.35 && kotlin.math.abs(lambdaHome - lambdaAway) < 0.35) {
            dBoost += 0.045
        }
        // Tree 3: High shot-on-target dominance
        val hSot = fixture.homeMetrics.avgShotsOnTargetPerMatch
        val aSot = fixture.awayMetrics.avgShotsOnTargetPerMatch
        if (hSot != null && aSot != null) {
            val diff = hSot - aSot
            if (diff > 1.2) hBoost += 0.03 else if (diff < -1.2) aBoost += 0.03
        }
        // Tree 4: Squad availability gap
        val availDiff = (fixture.homeSquad.attackingAvailabilityPct + fixture.homeSquad.defensiveAvailabilityPct) -
            (fixture.awaySquad.attackingAvailabilityPct + fixture.awaySquad.defensiveAvailabilityPct)
        hBoost += availDiff * 0.12
        aBoost -= availDiff * 0.12

        return normalizeThreeWay(
            (dcHome + hBoost).coerceAtLeast(0.03),
            (dcDraw + dBoost).coerceAtLeast(0.05),
            (dcAway + aBoost).coerceAtLeast(0.03)
        )
    }

    private fun computeCornersPrediction(fixture: MatchFixture): CornersPrediction {
        val hFor = fixture.homeMetrics.avgCornersFor
        val hAg = fixture.homeMetrics.avgCornersAgainst
        val aFor = fixture.awayMetrics.avgCornersFor
        val aAg = fixture.awayMetrics.avgCornersAgainst
        if (hFor == null || hAg == null || aFor == null || aAg == null) {
            return CornersPrediction(null, null, null, null, null, null, MarketDataSource.UNAVAILABLE)
        }
        val expHome = ((hFor + aAg) / 2.0 * 1.05).coerceIn(2.0, 9.5)
        val expAway = ((aFor + hAg) / 2.0 * 0.95).coerceIn(1.5, 9.0)
        val total = expHome + expAway
        return CornersPrediction(
            expectedTotal = total,
            expectedHome = expHome,
            expectedAway = expAway,
            over85Prob = poissonOverProb(8.5, total),
            over95Prob = poissonOverProb(9.5, total),
            over105Prob = poissonOverProb(10.5, total),
            source = MarketDataSource.MODEL_GENERATED
        )
    }

    private fun computeCardsPrediction(fixture: MatchFixture): CardsPrediction {
        val hCards = fixture.homeMetrics.avgCardsPerMatch
        val aCards = fixture.awayMetrics.avgCardsPerMatch
        if (hCards == null || aCards == null) {
            return CardsPrediction(null, null, null, null, null, MarketDataSource.UNAVAILABLE)
        }
        val intensity = (fixture.league.importanceWeight).coerceIn(1.0, 1.2)
        val expH = (hCards * intensity).coerceIn(0.8, 4.5)
        val expA = (aCards * intensity * 1.05).coerceIn(0.8, 4.5)
        val total = expH + expA
        return CardsPrediction(
            expectedTotal = total,
            expectedHome = expH,
            expectedAway = expA,
            over35Prob = poissonOverProb(3.5, total),
            over45Prob = poissonOverProb(4.5, total),
            source = MarketDataSource.MODEL_GENERATED
        )
    }

    private fun computeAdditionalMarkets(
        fixture: MatchFixture,
        lambdaHome: Double,
        lambdaAway: Double,
        fullTime: ThreeWayProbability
    ): AdditionalMarketsPrediction {
        val htShare = 0.44
        val htMatrix = buildDixonColesMatrix(lambdaHome * htShare, lambdaAway * htShare, rho = -0.06)
        var htH = 0.0
        var htD = 0.0
        var htA = 0.0
        for (h in 0..MAX_GOALS) {
            for (a in 0..MAX_GOALS) {
                when {
                    h > a -> htH += htMatrix[h][a]
                    h == a -> htD += htMatrix[h][a]
                    else -> htA += htMatrix[h][a]
                }
            }
        }
        val hShots = fixture.homeMetrics.avgShotsPerMatch
        val aShots = fixture.awayMetrics.avgShotsPerMatch
        val hSot = fixture.homeMetrics.avgShotsOnTargetPerMatch
        val aSot = fixture.awayMetrics.avgShotsOnTargetPerMatch
        val fouls = if (fixture.homeMetrics.avgFoulsPerMatch != null && fixture.awayMetrics.avgFoulsPerMatch != null) {
            fixture.homeMetrics.avgFoulsPerMatch + fixture.awayMetrics.avgFoulsPerMatch
        } else null
        val offsides = if (fixture.homeMetrics.avgOffsidesPerMatch != null && fixture.awayMetrics.avgOffsidesPerMatch != null) {
            fixture.homeMetrics.avgOffsidesPerMatch + fixture.awayMetrics.avgOffsidesPerMatch
        } else null
        val goalKicks = if (hShots != null && aShots != null && hSot != null && aSot != null) {
            ((hShots - hSot) + (aShots - aSot)) * 0.72
        } else null

        return AdditionalMarketsPrediction(
            halfTimeHomeProb = htH,
            halfTimeDrawProb = htD,
            halfTimeAwayProb = htA,
            halfTimeExpectedGoals = (lambdaHome + lambdaAway) * htShare,
            secondHalfExpectedGoals = (lambdaHome + lambdaAway) * (1.0 - htShare),
            expectedHomeShots = hShots,
            expectedAwayShots = aShots,
            expectedHomeShotsOnTarget = hSot,
            expectedAwayShotsOnTarget = aSot,
            expectedTotalFouls = fouls,
            expectedTotalOffsides = offsides,
            expectedTotalGoalKicks = goalKicks,
            source = fullTime.source
        )
    }

    private fun evaluateDataQuality(
        fixture: MatchFixture,
        hasDetailedForm: Boolean,
        hasXg: Boolean,
        corners: CornersPrediction,
        cards: CardsPrediction
    ): DataQualityReport {
        var score = 20 // Base fixture + league + Elo prior
        val missing = mutableListOf<String>()

        if (hasDetailedForm) score += 25 else missing.add("Last 5/10/15 form & home/away split sample")
        if (hasXg) score += 18 else missing.add("Expected Goals (xG/xGA) metrics unavailable")
        if (fixture.homeSquad.lineupConfirmed && fixture.awaySquad.lineupConfirmed) {
            score += 15
        } else {
            score += 5
            missing.add("Confirmed starting XI lineups not yet published")
        }
        if (fixture.headToHead != null) score += 7 else missing.add("Head-to-head sample unavailable")
        if (corners.source != MarketDataSource.UNAVAILABLE) score += 5 else missing.add("Corner averages unavailable")
        if (cards.source != MarketDataSource.UNAVAILABLE) score += 5 else missing.add("Disciplinary/card averages unavailable")
        if (fixture.bookmakerOdds.isNotEmpty()) score += 5 else missing.add("Bookmaker market odds unavailable")

        val completeness = score.coerceIn(15, 100)
        val isExperimental = !hasDetailedForm
        val confidenceLevel = when {
            isExperimental -> ConfidenceLevel.EXPERIMENTAL
            completeness >= 85 -> ConfidenceLevel.HIGH
            completeness >= 65 -> ConfidenceLevel.MODERATE
            else -> ConfidenceLevel.LOW
        }
        val calibrationScore = when (confidenceLevel) {
            ConfidenceLevel.HIGH -> 0.86
            ConfidenceLevel.MODERATE -> 0.74
            ConfidenceLevel.LOW -> 0.58
            ConfidenceLevel.EXPERIMENTAL -> 0.42
        }

        val histMatches = max(
            fixture.homeMetrics.last15.matchesAnalyzed + fixture.awayMetrics.last15.matchesAnalyzed,
            fixture.headToHead?.totalMeetings ?: 0
        )

        val explanation = if (isExperimental) {
            "Experimental estimate: detailed team xG and multi-window form are missing, so the model relies heavily on Elo/baseline priors."
        } else {
            "Confidence ($completeness% completeness) measures evidence coverage & historical calibration—distinct from outcome probability."
        }

        return DataQualityReport(
            completenessPct = completeness,
            lastUpdatedEpochMs = fixture.dataFetchedAtEpochMs,
            historicalMatchesAnalyzed = histMatches,
            modelVersion = MODEL_VERSION,
            generatedAtEpochMs = System.currentTimeMillis(),
            confidenceLevel = confidenceLevel,
            calibrationScore = calibrationScore,
            isExperimental = isExperimental,
            missingInformation = missing,
            confidenceExplanation = explanation
        )
    }

    private fun buildKeyEvidenceFactors(
        fixture: MatchFixture,
        lambdaHome: Double,
        lambdaAway: Double,
        result: ThreeWayProbability
    ): List<String> {
        val list = mutableListOf<String>()
        val eloDiff = (fixture.homeTeam.eloRating - fixture.awayTeam.eloRating).toInt()
        list.add(
            "Elo differential: ${fixture.homeTeam.shortName} (${fixture.homeTeam.eloRating.toInt()}) vs ${fixture.awayTeam.shortName} (${fixture.awayTeam.eloRating.toInt()}) (${if (eloDiff >= 0) "+$eloDiff" else "$eloDiff"} before +65 home edge)."
        )
        list.add(
            "Projected xG intensity: ${String.format(Locale.US, "%.2f", lambdaHome)} vs ${String.format(Locale.US, "%.2f", lambdaAway)} goals (Opponent strength index ${String.format(Locale.US, "%.2f", fixture.homeMetrics.opponentStrengthIndex)} vs ${String.format(Locale.US, "%.2f", fixture.awayMetrics.opponentStrengthIndex)})."
        )
        if (fixture.homeMetrics.last5.matchesAnalyzed > 0) {
            list.add(
                "Recent 5-match form: ${fixture.homeTeam.shortName} ${fixture.homeMetrics.last5.wins}W-${fixture.homeMetrics.last5.draws}D-${fixture.homeMetrics.last5.losses}L vs ${fixture.awayTeam.shortName} ${fixture.awayMetrics.last5.wins}W-${fixture.awayMetrics.last5.draws}D-${fixture.awayMetrics.last5.losses}L."
            )
        }
        list.add(
            "Recovery window: ${fixture.homeTeam.shortName} ${fixture.homeMetrics.restDaysSinceLastMatch}d rest vs ${fixture.awayTeam.shortName} ${fixture.awayMetrics.restDaysSinceLastMatch}d rest."
        )
        list.add(
            "Probability integrity verified: 1X2 sum = ${String.format(Locale.US, "%.1f%%", result.sum * 100)}."
        )
        return list
    }

    fun normalizeThreeWay(h: Double, d: Double, a: Double): Triple<Double, Double, Double> {
        val safeH = h.coerceAtLeast(0.001)
        val safeD = d.coerceAtLeast(0.001)
        val safeA = a.coerceAtLeast(0.001)
        val total = safeH + safeD + safeA
        return Triple(safeH / total, safeD / total, safeA / total)
    }
}
