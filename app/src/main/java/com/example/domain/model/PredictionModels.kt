package com.example.domain.model

enum class MarketDataSource {
    MODEL_GENERATED,
    LIVE_DATA_DERIVED,
    HISTORICAL_DATA_DERIVED,
    UNAVAILABLE
}

enum class ConfidenceLevel(val label: String) {
    HIGH("High Reliability"),
    MODERATE("Moderate Reliability"),
    LOW("Low Reliability"),
    EXPERIMENTAL("Experimental")
}

data class ThreeWayProbability(
    val homeWin: Double,
    val draw: Double,
    val awayWin: Double,
    val source: MarketDataSource
) {
    val sum: Double get() = homeWin + draw + awayWin
    val isConsistent: Boolean get() = kotlin.math.abs(sum - 1.0) <= 0.015
}

data class DoubleChanceProbability(
    val homeOrDraw: Double,
    val drawOrAway: Double,
    val homeOrAway: Double,
    val source: MarketDataSource
)

data class OverUnderLine(
    val line: Double,
    val overProb: Double,
    val underProb: Double,
    val source: MarketDataSource
)

data class ScorelineProbability(
    val homeGoals: Int,
    val awayGoals: Int,
    val probability: Double
) {
    val label: String get() = "$homeGoals - $awayGoals"
}

data class CornersPrediction(
    val expectedTotal: Double?,
    val expectedHome: Double?,
    val expectedAway: Double?,
    val over85Prob: Double?,
    val over95Prob: Double?,
    val over105Prob: Double?,
    val source: MarketDataSource
)

data class CardsPrediction(
    val expectedTotal: Double?,
    val expectedHome: Double?,
    val expectedAway: Double?,
    val over35Prob: Double?,
    val over45Prob: Double?,
    val source: MarketDataSource
)

data class AdditionalMarketsPrediction(
    val halfTimeHomeProb: Double?,
    val halfTimeDrawProb: Double?,
    val halfTimeAwayProb: Double?,
    val halfTimeExpectedGoals: Double?,
    val secondHalfExpectedGoals: Double?,
    val expectedHomeShots: Double?,
    val expectedAwayShots: Double?,
    val expectedHomeShotsOnTarget: Double?,
    val expectedAwayShotsOnTarget: Double?,
    val expectedTotalFouls: Double?,
    val expectedTotalOffsides: Double?,
    val expectedTotalGoalKicks: Double?,
    val source: MarketDataSource
)

data class ModelComponentBreakdown(
    val modelName: String,
    val weight: Double,
    val homeWin: Double,
    val draw: Double,
    val awayWin: Double,
    val expectedHomeGoals: Double,
    val expectedAwayGoals: Double
)

data class DataQualityReport(
    val completenessPct: Int,
    val lastUpdatedEpochMs: Long,
    val historicalMatchesAnalyzed: Int,
    val modelVersion: String,
    val generatedAtEpochMs: Long,
    val confidenceLevel: ConfidenceLevel,
    val calibrationScore: Double, // 0.0 - 1.0
    val isExperimental: Boolean,
    val missingInformation: List<String>,
    val confidenceExplanation: String
)

data class MatchPrediction(
    val matchId: String,
    val expectedHomeGoals: Double,
    val expectedAwayGoals: Double,
    val matchResult: ThreeWayProbability,
    val doubleChance: DoubleChanceProbability,
    val overUnderLines: List<OverUnderLine>,
    val bttsYesProb: Double,
    val bttsNoProb: Double,
    val bttsSource: MarketDataSource,
    val topScorelines: List<ScorelineProbability>,
    val otherScorelinesProb: Double,
    val corners: CornersPrediction,
    val cards: CardsPrediction,
    val additionalMarkets: AdditionalMarketsPrediction,
    val modelBreakdown: List<ModelComponentBreakdown>,
    val dataQuality: DataQualityReport,
    val keyEvidenceFactors: List<String>
)

data class ValueBetEvaluation(
    val marketLabel: String,
    val outcomeLabel: String,
    val bookmakerName: String,
    val decimalOdds: Double,
    val rawImpliedProb: Double,
    val normalizedImpliedProb: Double,
    val bookmakerMarginPct: Double,
    val modelProb: Double,
    val expectedValuePct: Double,
    val hasPositiveEv: Boolean,
    val cautionNote: String
)

data class GoalCountBucket(
    val goals: Int,
    val frequencyPct: Double
)

data class SimulationResult(
    val matchId: String,
    val iterations: Int,
    val seed: Long,
    val homeWinFreq: Double,
    val drawFreq: Double,
    val awayFreq: Double,
    val avgHomeGoals: Double,
    val avgAwayGoals: Double,
    val topScorelines: List<ScorelineProbability>,
    val otherScorelinesFreq: Double,
    val totalGoalsDistribution: List<GoalCountBucket>,
    val homeGoalsDistribution: List<GoalCountBucket>,
    val awayGoalsDistribution: List<GoalCountBucket>,
    val avgSimulatedCorners: Double?,
    val avgSimulatedCards: Double?
)

data class ModelVersionEvaluation(
    val versionId: String,
    val description: String,
    val trainWindow: String,
    val validationWindow: String,
    val testWindow: String,
    val testMatchesCount: Int,
    val logLoss: Double,
    val brierScore: Double,
    val expectedCalibrationError: Double,
    val accuracyPct: Double,
    val historicalRoiPct: Double,
    val isActive: Boolean
)

data class CalibrationBin(
    val binLabel: String,
    val predictedMeanProb: Double,
    val observedFrequency: Double,
    val sampleCount: Int
)

data class HistoricalPredictionRecord(
    val id: String,
    val matchTitle: String,
    val leagueName: String,
    val kickoffLabel: String,
    val modelVersion: String,
    val predHome: Double,
    val predDraw: Double,
    val predAway: Double,
    val confidenceLabel: String,
    val actualResult: String?, // "HOME", "DRAW", "AWAY", or null if unresolved
    val actualScore: String?,
    val brierContribution: Double?,
    val logLossContribution: Double?,
    val createdAtEpochMs: Long
)
