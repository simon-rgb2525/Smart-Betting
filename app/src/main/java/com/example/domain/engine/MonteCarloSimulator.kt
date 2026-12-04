package com.example.domain.engine

import com.example.domain.model.*
import kotlin.math.min
import kotlin.random.Random

object MonteCarloSimulator {

    private const val MAX_GOALS = 8

    fun simulate(
        prediction: MatchPrediction,
        iterations: Int = 5000,
        seed: Long = prediction.matchId.hashCode().toLong()
    ): SimulationResult {
        val safeIterations = iterations.coerceIn(500, 25000)
        val rng = Random(seed)

        val matrix = MatchPredictionEngine.buildDixonColesMatrix(
            lambdaHome = prediction.expectedHomeGoals,
            lambdaAway = prediction.expectedAwayGoals
        )

        // Flatten bivariate CDF for exact inverse-transform sampling
        val cdf = DoubleArray((MAX_GOALS + 1) * (MAX_GOALS + 1))
        var cumulative = 0.0
        var idx = 0
        for (h in 0..MAX_GOALS) {
            for (a in 0..MAX_GOALS) {
                cumulative += matrix[h][a]
                cdf[idx++] = cumulative
            }
        }
        if (cdf.isNotEmpty()) cdf[cdf.lastIndex] = 1.0

        var homeWins = 0
        var draws = 0
        var awayWins = 0
        var sumHomeGoals = 0
        var sumAwayGoals = 0
        val scoreCounts = HashMap<Pair<Int, Int>, Int>()
        val totalGoalCounts = IntArray(10)
        val homeGoalCounts = IntArray(7)
        val awayGoalCounts = IntArray(7)

        var cornerSum = 0.0
        val expCorners = prediction.corners.expectedTotal
        var cardSum = 0.0
        val expCards = prediction.cards.expectedTotal

        for (i in 0 until safeIterations) {
            val u = rng.nextDouble()
            var flatIdx = cdf.binarySearch(u)
            if (flatIdx < 0) flatIdx = (-flatIdx - 1).coerceIn(0, cdf.lastIndex)

            val hGoals = flatIdx / (MAX_GOALS + 1)
            val aGoals = flatIdx % (MAX_GOALS + 1)

            when {
                hGoals > aGoals -> homeWins++
                hGoals == aGoals -> draws++
                else -> awayWins++
            }
            sumHomeGoals += hGoals
            sumAwayGoals += aGoals

            val pair = Pair(hGoals, aGoals)
            scoreCounts[pair] = (scoreCounts[pair] ?: 0) + 1
            totalGoalCounts[min(hGoals + aGoals, 9)]++
            homeGoalCounts[min(hGoals, 6)]++
            awayGoalCounts[min(aGoals, 6)]++

            if (expCorners != null) {
                cornerSum += samplePoissonKnuth(expCorners, rng)
            }
            if (expCards != null) {
                cardSum += samplePoissonKnuth(expCards, rng)
            }
        }

        val n = safeIterations.toDouble()
        val topScores = scoreCounts.entries
            .sortedByDescending { it.value }
            .take(6)
            .map { (score, count) ->
                ScorelineProbability(score.first, score.second, count / n)
            }
        val otherFreq = (1.0 - topScores.sumOf { it.probability }).coerceIn(0.0, 1.0)

        return SimulationResult(
            matchId = prediction.matchId,
            iterations = safeIterations,
            seed = seed,
            homeWinFreq = homeWins / n,
            drawFreq = draws / n,
            awayFreq = awayWins / n,
            avgHomeGoals = sumHomeGoals / n,
            avgAwayGoals = sumAwayGoals / n,
            topScorelines = topScores,
            otherScorelinesFreq = otherFreq,
            totalGoalsDistribution = (0..6).map { g ->
                GoalCountBucket(g, (totalGoalCounts[g] / n) * 100.0)
            },
            homeGoalsDistribution = (0..5).map { g ->
                GoalCountBucket(g, (homeGoalCounts[g] / n) * 100.0)
            },
            awayGoalsDistribution = (0..5).map { g ->
                GoalCountBucket(g, (awayGoalCounts[g] / n) * 100.0)
            },
            avgSimulatedCorners = if (expCorners != null) cornerSum / n else null,
            avgSimulatedCards = if (expCards != null) cardSum / n else null
        )
    }

    private fun samplePoissonKnuth(lambda: Double, rng: Random): Int {
        val l = kotlin.math.exp(-lambda)
        var k = 0
        var p = 1.0
        do {
            k++
            p *= rng.nextDouble()
        } while (p > l && k < 30)
        return k - 1
    }
}
