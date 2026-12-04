package com.example.data.ai

import com.example.domain.model.MatchFixture
import com.example.domain.model.MatchPrediction
import com.example.domain.model.ValueBetEvaluation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.Locale

/**
 * Sample / placeholder implementation of AiRepository used when Firebase setup is declined.
 * Never invents statistics: every figure quoted comes strictly from the local statistical
 * prediction engine's verified outputs, and outputs are clearly labeled as placeholder mode
 * requiring Firebase AI Logic (Gemini) for live generative reasoning.
 */
class PlaceholderAiRepository : AiRepository {
    override val requiresFirebaseSetup: Boolean = true

    override suspend fun generateMatchBriefing(
        match: MatchFixture,
        prediction: MatchPrediction,
        valueEvaluations: List<ValueBetEvaluation>
    ): AiBriefingResult {
        val hPct = (prediction.matchResult.homeWin * 100).toInt()
        val dPct = (prediction.matchResult.draw * 100).toInt()
        val aPct = (prediction.matchResult.awayWin * 100).toInt()
        val over25 = prediction.overUnderLines.firstOrNull { it.line == 2.5 }
        val over25Pct = ((over25?.overProb ?: 0.0) * 100).toInt()
        val topScore = prediction.topScorelines.firstOrNull()?.label ?: "N/A"
        val missingText = if (prediction.dataQuality.missingInformation.isEmpty()) {
            "No critical data gaps detected in the current fixture inputs."
        } else {
            prediction.dataQuality.missingInformation.joinToString("; ")
        }
        val evSummary = valueEvaluations.firstOrNull { it.hasPositiveEv }?.let {
            " Positive mathematical EV (${String.format(Locale.US, "%+.1f%%", it.expectedValuePct)}) flagged on ${it.outcomeLabel} at ${it.decimalOdds} — treat strictly as a model estimate, not a profit guarantee."
        } ?: ""

        return AiBriefingResult(
            summaryHeadline = "[Sample AI Mode — Firebase Required for Gemini] ${match.homeTeam.shortName} ($hPct%) vs ${match.awayTeam.shortName} ($aPct%) | Draw $dPct%",
            homeAdvantageAnalysis = "Statistical evidence: ${match.homeTeam.name} holds Elo ${match.homeTeam.eloRating.toInt()} with home attack rating ${String.format(Locale.US, "%.2f", match.homeMetrics.homeAttackRating)} and projected xG ${String.format(Locale.US, "%.2f", prediction.expectedHomeGoals)}. Rest: ${match.homeMetrics.restDaysSinceLastMatch} days.",
            awayAdvantageAnalysis = "Statistical evidence: ${match.awayTeam.name} holds Elo ${match.awayTeam.eloRating.toInt()} with away attack rating ${String.format(Locale.US, "%.2f", match.awayMetrics.awayAttackRating)} and projected xG ${String.format(Locale.US, "%.2f", prediction.expectedAwayGoals)}. Rest: ${match.awayMetrics.restDaysSinceLastMatch} days.",
            drawOutlook = "Model interpretation: Dixon-Coles low-score correlation estimates Draw at $dPct%, with $topScore as the single highest-probability exact scoreline and Over 2.5 Goals at $over25Pct%.",
            tacticalAndLineupNotes = "Lineup status — Home: ${if (match.homeSquad.lineupConfirmed) "Confirmed" else "Projected"} (${match.homeSquad.tacticalFormation ?: "Formation unavailable"}); Away: ${if (match.awaySquad.lineupConfirmed) "Confirmed" else "Projected"} (${match.awaySquad.tacticalFormation ?: "Formation unavailable"})." + evSummary,
            risksAndMissingData = "Missing or unverified information: $missingText",
            reliabilityAssessment = "Model Confidence: ${prediction.dataQuality.confidenceLevel.label} (${prediction.dataQuality.completenessPct}% data completeness across ${prediction.dataQuality.historicalMatchesAnalyzed} historical matches). Note: Outcome probability ($hPct%/$dPct%/$aPct%) and model confidence are independent metrics.",
            isPlaceholderMode = true
        )
    }

    override fun streamAssistantReply(
        question: String,
        contextMatch: MatchFixture?,
        prediction: MatchPrediction?,
        valueEvaluations: List<ValueBetEvaluation>,
        history: List<AiChatMessage>
    ): Flow<AiStreamEvent> = flow {
        val responseText = buildPlaceholderResponse(question, contextMatch, prediction, valueEvaluations)
        val words = responseText.split(" ")
        val sb = StringBuilder()
        for ((idx, word) in words.withIndex()) {
            if (idx > 0) sb.append(' ')
            sb.append(word)
            if (idx % 4 == 0 || idx == words.lastIndex) {
                emit(AiStreamEvent.Chunk(sb.toString()))
                delay(18L)
            }
        }
        emit(AiStreamEvent.Completed(sb.toString(), isPlaceholderMode = true))
    }

    private fun buildPlaceholderResponse(
        question: String,
        match: MatchFixture?,
        prediction: MatchPrediction?,
        valueEvaluations: List<ValueBetEvaluation>
    ): String {
        if (match == null || prediction == null) {
            return "[Sample AI Placeholder — Enable Firebase for Gemini]\n\n" +
                "Please select a match context above so I can ground the explanation in verified statistical model outputs. " +
                "MatchIQ AI never invents probabilities or live match statistics."
        }
        val q = question.lowercase()
        val hPct = String.format(Locale.US, "%.1f%%", prediction.matchResult.homeWin * 100)
        val dPct = String.format(Locale.US, "%.1f%%", prediction.matchResult.draw * 100)
        val aPct = String.format(Locale.US, "%.1f%%", prediction.matchResult.awayWin * 100)
        val over25 = prediction.overUnderLines.firstOrNull { it.line == 2.5 }
        val over25Pct = String.format(Locale.US, "%.1f%%", (over25?.overProb ?: 0.0) * 100)
        val under25Pct = String.format(Locale.US, "%.1f%%", (over25?.underProb ?: 0.0) * 100)
        val bttsPct = String.format(Locale.US, "%.1f%%", prediction.bttsYesProb * 100)
        val header = "[Sample AI Placeholder — Firebase Required for Gemini]\nMatch Context: ${match.homeTeam.name} vs ${match.awayTeam.name}\n\n"

        return when {
            "draw" in q -> header +
                "• Model Prediction (Draw): $dPct\n" +
                "• Statistical Evidence: Expected goals are ${String.format(Locale.US, "%.2f", prediction.expectedHomeGoals)} vs ${String.format(Locale.US, "%.2f", prediction.expectedAwayGoals)} with Elo ratings ${match.homeTeam.eloRating.toInt()} vs ${match.awayTeam.eloRating.toInt()}.\n" +
                "• Dixon-Coles Correlation: Adjusts low-scoring scorelines (0-0, 1-1) upward when defensive ratings are tight.\n" +
                "• Reliability: ${prediction.dataQuality.confidenceLevel.label} (${prediction.dataQuality.completenessPct}% data completeness)."

            "2.5" in q || "over" in q || "goal" in q -> header +
                "• Model Prediction (Goals): Over 2.5 = $over25Pct | Under 2.5 = $under25Pct | BTTS Yes = $bttsPct\n" +
                "• Statistical Evidence: Combined projected xG = ${String.format(Locale.US, "%.2f", prediction.expectedHomeGoals + prediction.expectedAwayGoals)} goals.\n" +
                "• Most Probable Scorelines: ${prediction.topScorelines.take(3).joinToString(", ") { "${it.label} (${String.format(Locale.US, "%.1f%%", it.probability * 100)})" }}\n" +
                "• Disclaimer: Statistical distributions indicate likelihood, not certainty."

            "score" in q -> header +
                "• Top Projected Scorelines (Dixon-Coles Matrix):\n" +
                prediction.topScorelines.take(5).joinToString("\n") {
                    "  - ${it.label}: ${String.format(Locale.US, "%.1f%%", it.probability * 100)}"
                } +
                "\n  - Other Scorelines: ${String.format(Locale.US, "%.1f%%", prediction.otherScorelinesProb * 100)}"

            "form" in q || "compare" in q -> header +
                "• ${match.homeTeam.shortName} Last 5: ${match.homeMetrics.last5.wins}W-${match.homeMetrics.last5.draws}D-${match.homeMetrics.last5.losses}L (${match.homeMetrics.last5.goalsFor}:${match.homeMetrics.last5.goalsAgainst}), Elo ${match.homeTeam.eloRating.toInt()}\n" +
                "• ${match.awayTeam.shortName} Last 5: ${match.awayMetrics.last5.wins}W-${match.awayMetrics.last5.draws}D-${match.awayMetrics.last5.losses}L (${match.awayMetrics.last5.goalsFor}:${match.awayMetrics.last5.goalsAgainst}), Elo ${match.awayTeam.eloRating.toInt()}\n" +
                "• Win Probabilities: Home $hPct | Draw $dPct | Away $aPct"

            "odds" in q || "value" in q || "ev" in q -> {
                val evBody = if (valueEvaluations.isEmpty()) {
                    "Bookmaker odds are currently unavailable for this fixture. Statistical modeling continues without market comparison."
                } else {
                    valueEvaluations.take(4).joinToString("\n") {
                        "• ${it.marketLabel} (${it.outcomeLabel}) @ ${it.decimalOdds}: Model ${String.format(Locale.US, "%.1f%%", it.modelProb * 100)} vs Fair Implied ${String.format(Locale.US, "%.1f%%", it.normalizedImpliedProb * 100)} -> EV ${String.format(Locale.US, "%+.1f%%", it.expectedValuePct)}"
                    }
                }
                header + evBody + "\n\nNote: Positive EV is a mathematical estimate conditional on model accuracy and odds freshness, not a guarantee of profit."
            }

            else -> header +
                "• 1X2 Probabilities: ${match.homeTeam.shortName} $hPct | Draw $dPct | ${match.awayTeam.shortName} $aPct\n" +
                "• Projected xG: ${String.format(Locale.US, "%.2f", prediction.expectedHomeGoals)} - ${String.format(Locale.US, "%.2f", prediction.expectedAwayGoals)} (Over 2.5: $over25Pct)\n" +
                "• Supporting Evidence: ${prediction.keyEvidenceFactors.take(3).joinToString("; ")}\n" +
                "• Missing Information: ${prediction.dataQuality.missingInformation.ifEmpty { listOf("None flagged") }.joinToString("; ")}\n" +
                "• Confidence: ${prediction.dataQuality.confidenceLevel.label} (${prediction.dataQuality.completenessPct}% completeness)."
        }
    }
}
