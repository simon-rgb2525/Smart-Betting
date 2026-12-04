package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchIqDao {
    @Query("SELECT * FROM cached_matches ORDER BY kickoffEpochMs ASC")
    fun observeCachedMatches(): Flow<List<CachedMatchEntity>>

    @Query("SELECT * FROM cached_matches WHERE id = :id LIMIT 1")
    suspend fun getCachedMatchById(id: String): CachedMatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMatches(matches: List<CachedMatchEntity>)

    @Query("DELETE FROM cached_matches WHERE sourceKind = :sourceKind")
    suspend fun deleteMatchesBySource(sourceKind: String)

    @Query("SELECT * FROM prediction_records ORDER BY createdAtEpochMs DESC")
    fun observePredictionRecords(): Flow<List<PredictionRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPredictionRecord(record: PredictionRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPredictionRecords(records: List<PredictionRecordEntity>)

    @Query("SELECT * FROM favorite_teams ORDER BY addedAtEpochMs DESC")
    fun observeFavoriteTeams(): Flow<List<FavoriteTeamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteTeam(team: FavoriteTeamEntity)

    @Query("DELETE FROM favorite_teams WHERE teamId = :teamId")
    suspend fun removeFavoriteTeam(teamId: String)

    @Query("SELECT * FROM ai_chat_messages ORDER BY timestampEpochMs ASC")
    fun observeChatMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity)

    @Query("DELETE FROM ai_chat_messages")
    suspend fun clearChatMessages()
}
