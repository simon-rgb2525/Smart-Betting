package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_matches")
data class CachedMatchEntity(
    @PrimaryKey val id: String,
    val leagueName: String,
    val homeTeamName: String,
    val awayTeamName: String,
    val kickoffEpochMs: Long,
    val status: String,
    val sourceKind: String,
    val payloadJson: String,
    val cachedAtEpochMs: Long
)

@Entity(tableName = "prediction_records")
data class PredictionRecordEntity(
    @PrimaryKey val id: String,
    val matchId: String,
    val matchTitle: String,
    val leagueName: String,
    val kickoffLabel: String,
    val modelVersion: String,
    val predHome: Double,
    val predDraw: Double,
    val predAway: Double,
    val expectedHomeGoals: Double,
    val expectedAwayGoals: Double,
    val confidenceLabel: String,
    val actualResult: String?,
    val actualScore: String?,
    val brierContribution: Double?,
    val logLossContribution: Double?,
    val createdAtEpochMs: Long
)

@Entity(tableName = "favorite_teams")
data class FavoriteTeamEntity(
    @PrimaryKey val teamId: String,
    val teamName: String,
    val leagueName: String,
    val addedAtEpochMs: Long
)

@Entity(tableName = "ai_chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val matchId: String?,
    val sender: String, // "USER" or "ASSISTANT"
    val content: String,
    val isPlaceholderNotice: Boolean,
    val timestampEpochMs: Long
)
