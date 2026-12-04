package com.example.data.remote

import com.example.data.local.*
import com.example.domain.model.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

interface SportsDataSource {
    val providerId: String
    suspend fun fetchFixturesAndOdds(): Result<List<MatchFixture>>
}

class SportsDataRepository(
    private val dao: MatchIqDao,
    val healthRegistry: ProviderHealthRegistry
) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val fixtureAdapter = moshi.adapter(MatchFixture::class.java)

    private fun buildClient(providerId: String): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(RateLimitRetryInterceptor(providerId, healthRegistry))
            .addInterceptor(logging)
            .build()
    }

    private val footballDataService: FootballDataApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.football-data.org/v4/")
            .client(buildClient("football_data_org"))
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(FootballDataApiService::class.java)
    }

    private val apiFootballService: ApiFootballService by lazy {
        Retrofit.Builder()
            .baseUrl("https://v3.football.api-sports.io/")
            .client(buildClient("api_football"))
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(ApiFootballService::class.java)
    }

    private val theOddsApiService: TheOddsApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.the-odds-api.com/v4/")
            .client(buildClient("the_odds_api"))
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(TheOddsApiService::class.java)
    }

    fun observeMatches(showBenchmarks: Boolean): Flow<List<MatchFixture>> {
        return dao.observeCachedMatches().map { entities ->
            val cached = entities.mapNotNull { entity ->
                runCatching { fixtureAdapter.fromJson(entity.payloadJson) }.getOrNull()
            }
            val benchmarks = if (showBenchmarks) {
                HistoricalBenchmarkCatalog.loadBenchmarkFixtures()
            } else {
                emptyList()
            }
            val liveAndCustom = cached.filter {
                it.sourceKind != DataSourceKind.HISTORICAL_BENCHMARK
            }
            (liveAndCustom + benchmarks).sortedBy { it.kickoffEpochMs }
        }
    }

    suspend fun getMatchById(id: String): MatchFixture? = withContext(Dispatchers.IO) {
        val cached = dao.getCachedMatchById(id)?.let { entity ->
            runCatching { fixtureAdapter.fromJson(entity.payloadJson) }.getOrNull()
        }
        cached ?: HistoricalBenchmarkCatalog.loadBenchmarkFixtures().firstOrNull { it.id == id }
    }

    suspend fun saveCustomMatch(fixture: MatchFixture) = withContext(Dispatchers.IO) {
        val json = fixtureAdapter.toJson(fixture)
        dao.upsertMatches(
            listOf(
                CachedMatchEntity(
                    id = fixture.id,
                    leagueName = fixture.league.name,
                    homeTeamName = fixture.homeTeam.name,
                    awayTeamName = fixture.awayTeam.name,
                    kickoffEpochMs = fixture.kickoffEpochMs,
                    status = fixture.status.name,
                    sourceKind = fixture.sourceKind.name,
                    payloadJson = json,
                    cachedAtEpochMs = System.currentTimeMillis()
                )
            )
        )
    }

    suspend fun syncLiveProviders(): SyncOutcome = withContext(Dispatchers.IO) {
        val syncedFixtures = mutableListOf<MatchFixture>()
        val notes = mutableListOf<String>()

        if (SportsProviderConfig.isFootballDataConfigured) {
            runCatching {
                val resp = footballDataService.getMatches(SportsProviderConfig.footballDataApiKey)
                if (resp.isSuccessful) {
                    val items = resp.body()?.matches.orEmpty().take(25)
                    items.forEach { dto ->
                        syncedFixtures.add(mapFootballDataMatch(dto))
                    }
                    notes.add("football-data.org: synced ${items.size} fixtures")
                } else {
                    notes.add("football-data.org: HTTP ${resp.code()}")
                }
            }.onFailure { e ->
                notes.add("football-data.org error: ${e.localizedMessage ?: "failed"}")
            }
        } else {
            notes.add("football-data.org: key not configured")
        }

        if (SportsProviderConfig.isApiFootballConfigured) {
            runCatching {
                val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val today = dateFmt.format(Date())
                val resp = apiFootballService.getFixtures(
                    apiKey = SportsProviderConfig.apiFootballKey,
                    date = today
                )
                if (resp.isSuccessful) {
                    val items = resp.body()?.response.orEmpty().take(25)
                    items.forEach { dto ->
                        syncedFixtures.add(mapApiFootballMatch(dto))
                    }
                    notes.add("API-Football: synced ${items.size} fixtures")
                } else {
                    notes.add("API-Football: HTTP ${resp.code()}")
                }
            }.onFailure { e ->
                notes.add("API-Football error: ${e.localizedMessage ?: "failed"}")
            }
        } else {
            notes.add("API-Football: key not configured")
        }

        val oddsByMatchName = mutableMapOf<String, List<BookmakerOdds>>()
        if (SportsProviderConfig.isTheOddsApiConfigured) {
            runCatching {
                val resp = theOddsApiService.getOdds(
                    sportKey = "soccer_epl",
                    apiKey = SportsProviderConfig.theOddsApiKey
                )
                if (resp.isSuccessful) {
                    val events = resp.body().orEmpty()
                    events.forEach { event ->
                        val key = "${event.homeTeam.lowercase()}|${event.awayTeam.lowercase()}"
                        oddsByMatchName[key] = event.bookmakers.map { bm ->
                            val h2h = bm.markets.firstOrNull { it.key == "h2h" }?.outcomes.orEmpty()
                            val totals = bm.markets.firstOrNull { it.key == "totals" }?.outcomes.orEmpty()
                            BookmakerOdds(
                                bookmakerName = bm.title,
                                homeWinDecimal = h2h.firstOrNull { it.name.equals(event.homeTeam, true) }?.price,
                                drawDecimal = h2h.firstOrNull { it.name.equals("Draw", true) }?.price,
                                awayWinDecimal = h2h.firstOrNull { it.name.equals(event.awayTeam, true) }?.price,
                                over25Decimal = totals.firstOrNull { it.name.equals("Over", true) && it.point == 2.5 }?.price,
                                under25Decimal = totals.firstOrNull { it.name.equals("Under", true) && it.point == 2.5 }?.price,
                                bttsYesDecimal = null,
                                bttsNoDecimal = null,
                                updatedAtEpochMs = System.currentTimeMillis()
                            )
                        }
                    }
                    notes.add("The Odds API: synced ${events.size} odds markets")
                } else {
                    notes.add("The Odds API: HTTP ${resp.code()}")
                }
            }.onFailure { e ->
                notes.add("The Odds API error: ${e.localizedMessage ?: "failed"}")
            }
        } else {
            notes.add("The Odds API: key not configured")
        }

        if (syncedFixtures.isNotEmpty()) {
            val enriched = syncedFixtures.map { fixture ->
                val oddsKey = "${fixture.homeTeam.name.lowercase()}|${fixture.awayTeam.name.lowercase()}"
                val matchedOdds = oddsByMatchName[oddsKey] ?: fixture.bookmakerOdds
                fixture.copy(bookmakerOdds = matchedOdds)
            }
            val now = System.currentTimeMillis()
            dao.deleteMatchesBySource(DataSourceKind.LIVE_PROVIDER.name)
            dao.upsertMatches(
                enriched.map { fixture ->
                    CachedMatchEntity(
                        id = fixture.id,
                        leagueName = fixture.league.name,
                        homeTeamName = fixture.homeTeam.name,
                        awayTeamName = fixture.awayTeam.name,
                        kickoffEpochMs = fixture.kickoffEpochMs,
                        status = fixture.status.name,
                        sourceKind = fixture.sourceKind.name,
                        payloadJson = fixtureAdapter.toJson(fixture),
                        cachedAtEpochMs = now
                    )
                }
            )
        }

        SyncOutcome(
            syncedCount = syncedFixtures.size,
            anyProviderConfigured = SportsProviderConfig.isFootballDataConfigured ||
                SportsProviderConfig.isApiFootballConfigured ||
                SportsProviderConfig.isTheOddsApiConfigured,
            messages = notes
        )
    }

    private fun mapFootballDataMatch(dto: FootballDataMatchDto): MatchFixture {
        val now = System.currentTimeMillis()
        val status = when (dto.status.uppercase()) {
            "IN_PLAY", "PAUSED", "LIVE" -> MatchStatus.LIVE
            "FINISHED" -> MatchStatus.FINISHED
            "POSTPONED", "CANCELLED", "SUSPENDED" -> MatchStatus.POSTPONED
            else -> MatchStatus.UPCOMING
        }
        val leagueId = dto.competition?.code ?: "FD"
        val league = League(
            id = leagueId,
            name = dto.competition?.name ?: "Competition",
            country = dto.competition?.area?.name ?: "International",
            code = leagueId
        )
        val neutralMetrics = emptyUnavailableMetrics()
        val homeScore = dto.score?.fullTime?.home
        val awayScore = dto.score?.fullTime?.away
        val liveStats = if (homeScore != null && awayScore != null) {
            LiveMatchStats(
                homeScore = homeScore,
                awayScore = awayScore,
                elapsedMinute = null,
                homePossessionPct = null,
                awayPossessionPct = null,
                homeShots = null,
                awayShots = null,
                homeShotsOnTarget = null,
                awayShotsOnTarget = null,
                homeCorners = null,
                awayCorners = null,
                homeCards = null,
                awayCards = null,
                events = emptyList()
            )
        } else {
            null
        }
        return MatchFixture(
            id = "fd_${dto.id}",
            providerMatchId = dto.id.toString(),
            providerName = "football-data.org",
            sourceKind = DataSourceKind.LIVE_PROVIDER,
            league = league,
            kickoffLabel = dto.utcDate.replace("T", " ").removeSuffix("Z") + " UTC",
            kickoffEpochMs = parseIsoUtc(dto.utcDate) ?: now,
            status = status,
            homeTeam = Team(
                id = "fd_t_${dto.homeTeam.id}",
                name = dto.homeTeam.name,
                shortName = dto.homeTeam.shortName ?: dto.homeTeam.name,
                code = dto.homeTeam.tla ?: dto.homeTeam.name.take(3).uppercase(),
                leagueId = leagueId,
                crestUrl = dto.homeTeam.crest
            ),
            awayTeam = Team(
                id = "fd_t_${dto.awayTeam.id}",
                name = dto.awayTeam.name,
                shortName = dto.awayTeam.shortName ?: dto.awayTeam.name,
                code = dto.awayTeam.tla ?: dto.awayTeam.name.take(3).uppercase(),
                leagueId = leagueId,
                crestUrl = dto.awayTeam.crest
            ),
            homeMetrics = neutralMetrics,
            awayMetrics = neutralMetrics,
            homeSquad = unavailableSquad(),
            awaySquad = unavailableSquad(),
            headToHead = null,
            context = MatchContextFactors(
                competitionImportance = league.name,
                homePressureNote = null,
                awayPressureNote = null,
                weatherSummary = null,
                travelDistanceKm = null
            ),
            liveStats = liveStats,
            bookmakerOdds = emptyList(),
            actualHomeGoals = if (status == MatchStatus.FINISHED) homeScore else null,
            actualAwayGoals = if (status == MatchStatus.FINISHED) awayScore else null,
            dataFetchedAtEpochMs = now,
            isLiveScoreAvailable = liveStats != null
        )
    }

    private fun mapApiFootballMatch(dto: ApiFootballFixtureItemDto): MatchFixture {
        val now = System.currentTimeMillis()
        val short = dto.fixture.status.short.uppercase()
        val status = when {
            short in listOf("1H", "HT", "2H", "ET", "P", "LIVE") -> MatchStatus.LIVE
            short in listOf("FT", "AET", "PEN") -> MatchStatus.FINISHED
            short in listOf("PST", "CANC", "ABD") -> MatchStatus.POSTPONED
            else -> MatchStatus.UPCOMING
        }
        val league = League(
            id = "af_${dto.league.id}",
            name = dto.league.name,
            country = dto.league.country,
            code = dto.league.id.toString()
        )
        val homeGoals = dto.goals?.home
        val awayGoals = dto.goals?.away
        val liveStats = if (homeGoals != null && awayGoals != null) {
            LiveMatchStats(
                homeScore = homeGoals,
                awayScore = awayGoals,
                elapsedMinute = dto.fixture.status.elapsed,
                homePossessionPct = null,
                awayPossessionPct = null,
                homeShots = null,
                awayShots = null,
                homeShotsOnTarget = null,
                awayShotsOnTarget = null,
                homeCorners = null,
                awayCorners = null,
                homeCards = null,
                awayCards = null,
                events = emptyList()
            )
        } else {
            null
        }
        return MatchFixture(
            id = "af_${dto.fixture.id}",
            providerMatchId = dto.fixture.id.toString(),
            providerName = "API-Football v3",
            sourceKind = DataSourceKind.LIVE_PROVIDER,
            league = league,
            kickoffLabel = dto.fixture.date.take(16).replace("T", " "),
            kickoffEpochMs = dto.fixture.timestamp * 1000L,
            status = status,
            homeTeam = Team(
                id = "af_t_${dto.teams.home.id}",
                name = dto.teams.home.name,
                shortName = dto.teams.home.name,
                code = dto.teams.home.name.take(3).uppercase(),
                leagueId = league.id,
                crestUrl = dto.teams.home.logo
            ),
            awayTeam = Team(
                id = "af_t_${dto.teams.away.id}",
                name = dto.teams.away.name,
                shortName = dto.teams.away.name,
                code = dto.teams.away.name.take(3).uppercase(),
                leagueId = league.id,
                crestUrl = dto.teams.away.logo
            ),
            homeMetrics = emptyUnavailableMetrics(),
            awayMetrics = emptyUnavailableMetrics(),
            homeSquad = unavailableSquad(),
            awaySquad = unavailableSquad(),
            headToHead = null,
            context = MatchContextFactors(league.name, null, null, null, null),
            liveStats = liveStats,
            bookmakerOdds = emptyList(),
            actualHomeGoals = if (status == MatchStatus.FINISHED) homeGoals else null,
            actualAwayGoals = if (status == MatchStatus.FINISHED) awayGoals else null,
            dataFetchedAtEpochMs = now,
            isLiveScoreAvailable = liveStats != null
        )
    }

    private fun emptyUnavailableMetrics(): TeamPerformanceMetrics {
        val emptyForm = FormWindow(0, 0, 0, 0, 0, 0, null, null, 0)
        return TeamPerformanceMetrics(
            last5 = emptyForm,
            last10 = emptyForm,
            last15 = emptyForm,
            homeAttackRating = 1.0,
            homeDefenseRating = 1.0,
            awayAttackRating = 1.0,
            awayDefenseRating = 1.0,
            avgPossessionPct = null,
            avgShotsPerMatch = null,
            avgShotsOnTargetPerMatch = null,
            avgCornersFor = null,
            avgCornersAgainst = null,
            avgCardsPerMatch = null,
            avgFoulsPerMatch = null,
            avgOffsidesPerMatch = null,
            opponentStrengthIndex = 1.0,
            restDaysSinceLastMatch = 5,
            matchesInLast14Days = 2,
            scoringConsistencyStdDev = null
        )
    }

    private fun unavailableSquad(): SquadAnalysis = SquadAnalysis(
        lineupConfirmed = false,
        tacticalFormation = null,
        goalkeeperRating = null,
        attackingAvailabilityPct = 1.0,
        defensiveAvailabilityPct = 1.0,
        keyPlayers = emptyList(),
        missingInfoNotes = listOf("Provider fixture feed did not include detailed team form/xG/lineups; baseline prior applied")
    )

    private fun parseIsoUtc(iso: String): Long? = runCatching {
        val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        fmt.parse(iso)?.time
    }.getOrNull()

    fun observeFavoriteTeams(): Flow<List<FavoriteTeamEntity>> = dao.observeFavoriteTeams()

    suspend fun toggleFavoriteTeam(team: Team, leagueName: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            dao.removeFavoriteTeam(team.id)
        } else {
            dao.addFavoriteTeam(
                FavoriteTeamEntity(
                    teamId = team.id,
                    teamName = team.name,
                    leagueName = leagueName,
                    addedAtEpochMs = System.currentTimeMillis()
                )
            )
        }
    }

    fun observePredictionRecords(): Flow<List<HistoricalPredictionRecord>> {
        return dao.observePredictionRecords().map { list ->
            list.map {
                HistoricalPredictionRecord(
                    id = it.id,
                    matchTitle = it.matchTitle,
                    leagueName = it.leagueName,
                    kickoffLabel = it.kickoffLabel,
                    modelVersion = it.modelVersion,
                    predHome = it.predHome,
                    predDraw = it.predDraw,
                    predAway = it.predAway,
                    confidenceLabel = it.confidenceLabel,
                    actualResult = it.actualResult,
                    actualScore = it.actualScore,
                    brierContribution = it.brierContribution,
                    logLossContribution = it.logLossContribution,
                    createdAtEpochMs = it.createdAtEpochMs
                )
            }
        }
    }

    suspend fun savePredictionSnapshot(match: MatchFixture, prediction: MatchPrediction) {
        val actualResult = if (match.actualHomeGoals != null && match.actualAwayGoals != null) {
            when {
                match.actualHomeGoals > match.actualAwayGoals -> "HOME"
                match.actualHomeGoals < match.actualAwayGoals -> "AWAY"
                else -> "DRAW"
            }
        } else null
        val actualScore = if (match.actualHomeGoals != null && match.actualAwayGoals != null) {
            "${match.actualHomeGoals} - ${match.actualAwayGoals}"
        } else null

        val yHome = if (actualResult == "HOME") 1.0 else 0.0
        val yDraw = if (actualResult == "DRAW") 1.0 else 0.0
        val yAway = if (actualResult == "AWAY") 1.0 else 0.0
        val brier = if (actualResult != null) {
            val dh = prediction.matchResult.homeWin - yHome
            val dd = prediction.matchResult.draw - yDraw
            val da = prediction.matchResult.awayWin - yAway
            (dh * dh + dd * dd + da * da) / 3.0
        } else null
        val logLoss = if (actualResult != null) {
            val p = when (actualResult) {
                "HOME" -> prediction.matchResult.homeWin
                "DRAW" -> prediction.matchResult.draw
                else -> prediction.matchResult.awayWin
            }.coerceIn(1e-6, 1.0 - 1e-6)
            -kotlin.math.ln(p)
        } else null

        dao.upsertPredictionRecord(
            PredictionRecordEntity(
                id = "pred_${match.id}",
                matchId = match.id,
                matchTitle = "${match.homeTeam.shortName} vs ${match.awayTeam.shortName}",
                leagueName = match.league.name,
                kickoffLabel = match.kickoffLabel,
                modelVersion = prediction.dataQuality.modelVersion,
                predHome = prediction.matchResult.homeWin,
                predDraw = prediction.matchResult.draw,
                predAway = prediction.matchResult.awayWin,
                expectedHomeGoals = prediction.expectedHomeGoals,
                expectedAwayGoals = prediction.expectedAwayGoals,
                confidenceLabel = prediction.dataQuality.confidenceLevel.label,
                actualResult = actualResult,
                actualScore = actualScore,
                brierContribution = brier,
                logLossContribution = logLoss,
                createdAtEpochMs = System.currentTimeMillis()
            )
        )
    }

    fun observeChatMessages(): Flow<List<ChatMessageEntity>> = dao.observeChatMessages()

    suspend fun insertChatMessage(message: ChatMessageEntity) = dao.insertChatMessage(message)

    suspend fun clearChatMessages() = dao.clearChatMessages()
}

data class SyncOutcome(
    val syncedCount: Int,
    val anyProviderConfigured: Boolean,
    val messages: List<String>
)
