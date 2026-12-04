package com.example.data.ai

import com.example.domain.model.MatchFixture
import com.example.domain.model.MatchPrediction
import com.example.domain.model.ValueBetEvaluation
import kotlinx.coroutines.flow.Flow

data class AiChatMessage(
    val sender: String,
    val content: String
)

data class AiBriefingResult(
    val summaryHeadline: String,
    val homeAdvantageAnalysis: String,
    val awayAdvantageAnalysis: String,
    val drawOutlook: String,
    val tacticalAndLineupNotes: String,
    val risksAndMissingData: String,
    val reliabilityAssessment: String,
    val isPlaceholderMode: Boolean
)

sealed interface AiStreamEvent {
    data class Chunk(val accumulatedText: String) : AiStreamEvent
    data class Completed(val fullText: String, val isPlaceholderMode: Boolean) : AiStreamEvent
    data class Error(val message: String) : AiStreamEvent
}

interface AiRepository {
    val requiresFirebaseSetup: Boolean

    suspend fun generateMatchBriefing(
        match: MatchFixture,
        prediction: MatchPrediction,
        valueEvaluations: List<ValueBetEvaluation>
    ): AiBriefingResult

    fun streamAssistantReply(
        question: String,
        contextMatch: MatchFixture?,
        prediction: MatchPrediction?,
        valueEvaluations: List<ValueBetEvaluation>,
        history: List<AiChatMessage>
    ): Flow<AiStreamEvent>
}
