package com.example

import com.example.data.ai.PlaceholderAiRepository
import com.example.data.remote.HistoricalBenchmarkCatalog
import com.example.domain.engine.MatchPredictionEngine
import com.example.domain.engine.ModelEvaluationService
import com.example.domain.engine.MonteCarloSimulator
import com.example.domain.engine.OddsValueEvaluator
import com.example.domain.model.MarketDataSource
import com.example.domain.model.OddsFormat
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PredictionEngineTest {

    @Test
    fun `all benchmark fixtures produce consistent probabilities summing to 100 percent`() {
        val fixtures = HistoricalBenchmarkCatalog.loadBenchmarkFixtures()
        assertTrue(fixtures.isNotEmpty())

        fixtures.forEach { fixture ->
            val pred = MatchPredictionEngine.predict(fixture)
            assertTrue("1X2 sum must be ~1.0 for ${fixture.id}", pred.matchResult.isConsistent)
            assertEquals(1.0, pred.matchResult.sum, 0.001)
            assertEquals(1.0, pred.bttsYesProb + pred.bttsNoProb, 0.001)

            val ou = pred.overUnderLines
            assertEquals(4, ou.size)
            for (i in 0 until ou.size - 1) {
                assertTrue(
                    "Over ${ou[i].line} should be >= Over ${ou[i + 1].line}",
                    ou[i].overProb >= ou[i + 1].overProb - 1e-6
                )
            }
            val scoreSum = pred.topScorelines.sumOf { it.probability } + pred.otherScorelinesProb
            assertEquals(1.0, scoreSum, 0.001)
        }
    }

    @Test
    fun `missing corner and card stats report UNAVAILABLE without fabricating numbers`() {
        val partialFixture = HistoricalBenchmarkCatalog.loadBenchmarkFixtures()
            .first { it.id == "bench_bay_bvb" }
        val pred = MatchPredictionEngine.predict(partialFixture)

        assertEquals(MarketDataSource.UNAVAILABLE, pred.corners.source)
        assertNull(pred.corners.expectedTotal)
        assertEquals(MarketDataSource.UNAVAILABLE, pred.cards.source)
        assertNull(pred.cards.expectedTotal)
        assertTrue(pred.dataQuality.missingInformation.isNotEmpty())
    }

    @Test
    fun `monte carlo simulation is reproducible for identical seeds`() {
        val fixture = HistoricalBenchmarkCatalog.loadBenchmarkFixtures().first()
        val pred = MatchPredictionEngine.predict(fixture)

        val sim1 = MonteCarloSimulator.simulate(pred, iterations = 3000, seed = 42L)
        val sim2 = MonteCarloSimulator.simulate(pred, iterations = 3000, seed = 42L)

        assertEquals(sim1.homeWinFreq, sim2.homeWinFreq, 1e-9)
        assertEquals(sim1.drawFreq, sim2.drawFreq, 1e-9)
        assertEquals(sim1.awayFreq, sim2.awayFreq, 1e-9)
        assertEquals(1.0, sim1.homeWinFreq + sim1.drawFreq + sim1.awayFreq, 0.001)
    }

    @Test
    fun `expected value and odds formatting match mathematical definitions`() {
        val fixture = HistoricalBenchmarkCatalog.loadBenchmarkFixtures().first()
        val pred = MatchPredictionEngine.predict(fixture)
        val evals = OddsValueEvaluator.evaluateFixtureOdds(fixture, pred)
        assertTrue(evals.isNotEmpty())
        evals.forEach { ev ->
            val expectedEv = ((ev.modelProb * ev.decimalOdds) - 1.0) * 100.0
            assertEquals(expectedEv, ev.expectedValuePct, 0.001)
        }

        assertEquals("2.50", OddsValueEvaluator.formatOdds(2.50, OddsFormat.DECIMAL))
        assertEquals("+150", OddsValueEvaluator.formatOdds(2.50, OddsFormat.AMERICAN))
        assertEquals("-200", OddsValueEvaluator.formatOdds(1.50, OddsFormat.AMERICAN))
        assertEquals("3/2", OddsValueEvaluator.formatOdds(2.50, OddsFormat.FRACTIONAL))
    }

    @Test
    fun `model evaluation and placeholder AI repository behave deterministically`() = runBlocking {
        val versions = ModelEvaluationService.getModelVersions(emptyList())
        assertEquals(3, versions.size)
        assertTrue(versions.first().isActive)

        val fixture = HistoricalBenchmarkCatalog.loadBenchmarkFixtures().first()
        val pred = MatchPredictionEngine.predict(fixture)
        val evs = OddsValueEvaluator.evaluateFixtureOdds(fixture, pred)
        val ai = PlaceholderAiRepository()
        assertTrue(ai.requiresFirebaseSetup)
        val briefing = ai.generateMatchBriefing(fixture, pred, evs)
        assertTrue(briefing.isPlaceholderMode)
        assertTrue(briefing.summaryHeadline.contains("Firebase Required"))
    }
}
