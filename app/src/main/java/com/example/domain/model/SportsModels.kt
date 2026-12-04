package com.example.domain.model

enum class MatchStatus {
    UPCOMING,
    LIVE,
    FINISHED,
    POSTPONED
}

enum class DataSourceKind {
    LIVE_PROVIDER,
    HISTORICAL_BENCHMARK,
    CUSTOM_SCENARIO
}

enum class OddsFormat {
    DECIMAL,
    FRACTIONAL,
    AMERICAN
}

data class League(
    val id: String,
    val name: String,
    val country: String,
    val code: String,
    val importanceWeight: Double = 1.0
)

data class Team(
    val id: String,
    val name: String,
    val shortName: String,
    val code: String,
    val leagueId: String,
    val crestUrl: String? = null,
    val leaguePosition: Int? = null,
    val eloRating: Double = 1500.0
)

data class FormWindow(
    val matchesAnalyzed: Int,
    val wins: Int,
    val draws: Int,
    val losses: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val xGFor: Double?,
    val xGAgainst: Double?,
    val cleanSheets: Int
) {
    val pointsPerGame: Double
        get() = if (matchesAnalyzed > 0) (wins * 3.0 + draws) / matchesAnalyzed else 0.0
    val avgGoalsFor: Double
        get() = if (matchesAnalyzed > 0) goalsFor.toDouble() / matchesAnalyzed else 0.0
    val avgGoalsAgainst: Double
        get() = if (matchesAnalyzed > 0) goalsAgainst.toDouble() / matchesAnalyzed else 0.0
    val avgXgFor: Double?
        get() = if (matchesAnalyzed > 0 && xGFor != null) xGFor / matchesAnalyzed else null
    val avgXgAgainst: Double?
        get() = if (matchesAnalyzed > 0 && xGAgainst != null) xGAgainst / matchesAnalyzed else null
}

data class TeamPerformanceMetrics(
    val last5: FormWindow,
    val last10: FormWindow,
    val last15: FormWindow,
    val homeAttackRating: Double,
    val homeDefenseRating: Double,
    val awayAttackRating: Double,
    val awayDefenseRating: Double,
    val avgPossessionPct: Double?,
    val avgShotsPerMatch: Double?,
    val avgShotsOnTargetPerMatch: Double?,
    val avgCornersFor: Double?,
    val avgCornersAgainst: Double?,
    val avgCardsPerMatch: Double?,
    val avgFoulsPerMatch: Double?,
    val avgOffsidesPerMatch: Double?,
    val opponentStrengthIndex: Double, // 1.0 = league average
    val restDaysSinceLastMatch: Int,
    val matchesInLast14Days: Int,
    val scoringConsistencyStdDev: Double?
)

data class PlayerAvailabilityEntry(
    val name: String,
    val position: String,
    val status: String, // "CONFIRMED_XI", "PREDICTED_XI", "INJURED", "SUSPENDED", "DOUBTFUL"
    val isConfirmed: Boolean,
    val impactRating: Double // 0.0 - 1.0 importance weight
)

data class SquadAnalysis(
    val lineupConfirmed: Boolean,
    val tacticalFormation: String?,
    val goalkeeperRating: Double?,
    val attackingAvailabilityPct: Double,
    val defensiveAvailabilityPct: Double,
    val keyPlayers: List<PlayerAvailabilityEntry>,
    val missingInfoNotes: List<String>
)

data class HeadToHeadSummary(
    val totalMeetings: Int,
    val homeTeamWins: Int,
    val draws: Int,
    val awayTeamWins: Int,
    val avgTotalGoals: Double,
    val bttsRate: Double?
)

data class MatchContextFactors(
    val competitionImportance: String,
    val homePressureNote: String?,
    val awayPressureNote: String?,
    val weatherSummary: String?,
    val travelDistanceKm: Int?
)

data class MatchEvent(
    val minute: Int,
    val type: String, // "GOAL", "YELLOW_CARD", "RED_CARD", "SUBSTITUTION", "PENALTY"
    val teamName: String,
    val playerName: String,
    val detail: String? = null
)

data class LiveMatchStats(
    val homeScore: Int,
    val awayScore: Int,
    val elapsedMinute: Int?,
    val homePossessionPct: Double?,
    val awayPossessionPct: Double?,
    val homeShots: Int?,
    val awayShots: Int?,
    val homeShotsOnTarget: Int?,
    val awayShotsOnTarget: Int?,
    val homeCorners: Int?,
    val awayCorners: Int?,
    val homeCards: Int?,
    val awayCards: Int?,
    val events: List<MatchEvent>
)

data class OddsSnapshot(
    val timestampLabel: String,
    val homeDecimal: Double,
    val drawDecimal: Double,
    val awayDecimal: Double
)

data class BookmakerOdds(
    val bookmakerName: String,
    val homeWinDecimal: Double?,
    val drawDecimal: Double?,
    val awayWinDecimal: Double?,
    val over25Decimal: Double?,
    val under25Decimal: Double?,
    val bttsYesDecimal: Double?,
    val bttsNoDecimal: Double?,
    val updatedAtEpochMs: Long,
    val movementHistory: List<OddsSnapshot> = emptyList()
)

data class MatchFixture(
    val id: String,
    val providerMatchId: String,
    val providerName: String,
    val sourceKind: DataSourceKind,
    val league: League,
    val kickoffLabel: String,
    val kickoffEpochMs: Long,
    val status: MatchStatus,
    val homeTeam: Team,
    val awayTeam: Team,
    val homeMetrics: TeamPerformanceMetrics,
    val awayMetrics: TeamPerformanceMetrics,
    val homeSquad: SquadAnalysis,
    val awaySquad: SquadAnalysis,
    val headToHead: HeadToHeadSummary?,
    val context: MatchContextFactors,
    val liveStats: LiveMatchStats?,
    val bookmakerOdds: List<BookmakerOdds>,
    val actualHomeGoals: Int? = null,
    val actualAwayGoals: Int? = null,
    val dataFetchedAtEpochMs: Long,
    val isLiveScoreAvailable: Boolean = liveStats != null
)

enum class ProviderAvailability {
    READY,
    KEY_MISSING,
    RATE_LIMITED,
    ERROR
}

data class ProviderHealth(
    val providerId: String,
    val displayName: String,
    val baseUrl: String,
    val availability: ProviderAvailability,
    val remainingQuota: Int?,
    val lastSyncedEpochMs: Long?,
    val statusNote: String
)
