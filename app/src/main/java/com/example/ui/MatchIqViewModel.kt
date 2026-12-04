package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiBriefingResult
import com.example.data.ai.AiChatMessage
import com.example.data.ai.AiRepository
import com.example.data.ai.AiStreamEvent
import com.example.data.local.ChatMessageEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.remote.SportsDataRepository
import com.example.domain.engine.MatchPredictionEngine
import com.example.domain.engine.ModelEvaluationService
import com.example.domain.engine.MonteCarloSimulator
import com.example.domain.engine.OddsValueEvaluator
import com.example.domain.model.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

data class MatchIqUiState(
    val matches: List<MatchFixture> = emptyList(),
    val predictions: Map<String, MatchPrediction> = emptyMap(),
    val simulations: Map<String, SimulationResult> = emptyMap(),
    val valueEvaluations: Map<String, List<ValueBetEvaluation>> = emptyMap(),
    val aiBriefings: Map<String, AiBriefingResult> = emptyMap(),
    val providerHealth: List<ProviderHealth> = emptyList(),
    val favoriteTeamIds: Set<String> = emptySet(),
    val predictionRecords: List<HistoricalPredictionRecord> = emptyList(),
    val modelVersions: List<ModelVersionEvaluation> = emptyList(),
    val calibrationBins: List<CalibrationBin> = emptyList(),
    val chatMessages: List<ChatMessageEntity> = emptyList(),
    val userPrefs: UserPreferences = UserPreferences(),
    val searchQuery: String = "",
    val selectedLeagueFilter: String = "ALL",
    val selectedStatusFilter: MatchStatus? = null,
    val favoritesOnlyFilter: Boolean = false,
    val minHomeWinProbPct: Int = 0,
    val activeAssistantMatchId: String? = null,
    val streamingReplyText: String? = null,
    val isAssistantStreaming: Boolean = false,
    val isSyncing: Boolean = false,
    val syncStatusBanner: String? = null,
    val requiresFirebaseForAi: Boolean = true
)

class MatchIqViewModel(
    private val sportsRepository: SportsDataRepository,
    private val prefsRepository: UserPreferencesRepository,
    private val aiRepository: AiRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val leagueFilter = MutableStateFlow("ALL")
    private val statusFilter = MutableStateFlow<MatchStatus?>(null)
    private val favoritesOnlyFilter = MutableStateFlow(false)
    private val minProbFilter = MutableStateFlow(0)
    private val activeAssistantMatchId = MutableStateFlow<String?>(null)
    private val streamingReplyText = MutableStateFlow<String?>(null)
    private val isAssistantStreaming = MutableStateFlow(false)
    private val isSyncing = MutableStateFlow(false)
    private val syncBanner = MutableStateFlow<String?>(null)
    private val simulationsCache = MutableStateFlow<Map<String, SimulationResult>>(emptyMap())
    private val aiBriefingsCache = MutableStateFlow<Map<String, AiBriefingResult>>(emptyMap())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val matchesFlow: Flow<List<MatchFixture>> = prefsRepository.preferencesFlow
        .flatMapLatest { prefs ->
            sportsRepository.observeMatches(showBenchmarks = prefs.showBenchmarkDataset)
        }

    private val computedAnalyticsFlow = combine(
        matchesFlow,
        prefsRepository.preferencesFlow,
        simulationsCache
    ) { matches, prefs, customSims ->
        val preds = HashMap<String, MatchPrediction>(matches.size)
        val sims = HashMap<String, SimulationResult>(matches.size)
        val evs = HashMap<String, List<ValueBetEvaluation>>(matches.size)

        matches.forEach { match ->
            val pred = MatchPredictionEngine.predict(match)
            preds[match.id] = pred
            sims[match.id] = customSims[match.id] ?: MonteCarloSimulator.simulate(
                prediction = pred,
                iterations = prefs.simulationIterations
            )
            evs[match.id] = OddsValueEvaluator.evaluateFixtureOdds(match, pred)
        }
        Triple(preds, sims, evs)
    }

    private val filtersFlow = combine(
        searchQuery,
        leagueFilter,
        statusFilter,
        favoritesOnlyFilter,
        minProbFilter
    ) { q, league, status, favOnly, minProb ->
        FilterBundle(q, league, status, favOnly, minProb)
    }

    private val assistantFlow = combine(
        sportsRepository.observeChatMessages(),
        activeAssistantMatchId,
        streamingReplyText,
        isAssistantStreaming
    ) { msgs, matchId, streaming, isBusy ->
        AssistantBundle(msgs, matchId, streaming, isBusy)
    }

    val uiState: StateFlow<MatchIqUiState> = combine(
        matchesFlow,
        computedAnalyticsFlow,
        sportsRepository.healthRegistry.healthList,
        sportsRepository.observeFavoriteTeams(),
        sportsRepository.observePredictionRecords(),
        prefsRepository.preferencesFlow,
        filtersFlow,
        assistantFlow,
        aiBriefingsCache,
        isSyncing,
        syncBanner
    ) { args ->
        @Suppress("UNCHECKED_CAST")
        val matches = args[0] as List<MatchFixture>
        @Suppress("UNCHECKED_CAST")
        val analytics = args[1] as Triple<Map<String, MatchPrediction>, Map<String, SimulationResult>, Map<String, List<ValueBetEvaluation>>>
        @Suppress("UNCHECKED_CAST")
        val health = args[2] as List<ProviderHealth>
        @Suppress("UNCHECKED_CAST")
        val favs = args[3] as List<com.example.data.local.FavoriteTeamEntity>
        @Suppress("UNCHECKED_CAST")
        val records = args[4] as List<HistoricalPredictionRecord>
        val prefs = args[5] as UserPreferences
        val filters = args[6] as FilterBundle
        val assistant = args[7] as AssistantBundle
        @Suppress("UNCHECKED_CAST")
        val briefings = args[8] as Map<String, AiBriefingResult>
        val syncing = args[9] as Boolean
        val banner = args[10] as String?

        val defaultMatchId = assistant.matchId ?: matches.firstOrNull()?.id

        MatchIqUiState(
            matches = matches,
            predictions = analytics.first,
            simulations = analytics.second,
            valueEvaluations = analytics.third,
            aiBriefings = briefings,
            providerHealth = health,
            favoriteTeamIds = favs.map { it.teamId }.toSet(),
            predictionRecords = records,
            modelVersions = ModelEvaluationService.getModelVersions(records),
            calibrationBins = ModelEvaluationService.computeCalibrationBins(records),
            chatMessages = assistant.messages,
            userPrefs = prefs,
            searchQuery = filters.query,
            selectedLeagueFilter = filters.league,
            selectedStatusFilter = filters.status,
            favoritesOnlyFilter = filters.favOnly,
            minHomeWinProbPct = filters.minProb,
            activeAssistantMatchId = defaultMatchId,
            streamingReplyText = assistant.streamingText,
            isAssistantStreaming = assistant.isBusy,
            isSyncing = syncing,
            syncStatusBanner = banner,
            requiresFirebaseForAi = aiRepository.requiresFirebaseSetup
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = MatchIqUiState(requiresFirebaseForAi = aiRepository.requiresFirebaseSetup)
    )

    init {
        seedInitialPredictionRecords()
    }

    private fun seedInitialPredictionRecords() {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = sportsRepository.observePredictionRecords().first()
            if (existing.isEmpty()) {
                val benchmarks = com.example.data.remote.HistoricalBenchmarkCatalog.loadBenchmarkFixtures()
                benchmarks.filter { it.status == MatchStatus.FINISHED }.forEach { match ->
                    val pred = MatchPredictionEngine.predict(match)
                    sportsRepository.savePredictionSnapshot(match, pred)
                }
            }
        }
    }

    fun syncProviders() {
        if (isSyncing.value) return
        viewModelScope.launch {
            isSyncing.value = true
            try {
                val outcome = sportsRepository.syncLiveProviders()
                syncBanner.value = if (!outcome.anyProviderConfigured) {
                    "No live sports API keys configured in Secrets panel. Showing Historical Benchmark & Custom Lab datasets."
                } else {
                    outcome.messages.joinToString(" • ")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                syncBanner.value = "Sync failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                isSyncing.value = false
            }
        }
    }

    fun loadMatchBriefing(matchId: String) {
        viewModelScope.launch {
            val state = uiState.value
            val match = state.matches.firstOrNull { it.id == matchId } ?: return@launch
            val pred = state.predictions[matchId] ?: MatchPredictionEngine.predict(match)
            val evs = state.valueEvaluations[matchId].orEmpty()

            withContext(Dispatchers.IO) {
                sportsRepository.savePredictionSnapshot(match, pred)
            }
            if (!aiBriefingsCache.value.containsKey(matchId)) {
                val briefing = aiRepository.generateMatchBriefing(match, pred, evs)
                aiBriefingsCache.update { it + (matchId to briefing) }
            }
        }
    }

    fun rerunSimulation(matchId: String, iterations: Int) {
        viewModelScope.launch(Dispatchers.Default) {
            val pred = uiState.value.predictions[matchId] ?: return@launch
            val sim = MonteCarloSimulator.simulate(
                prediction = pred,
                iterations = iterations,
                seed = System.currentTimeMillis()
            )
            simulationsCache.update { it + (matchId to sim) }
        }
    }

    fun toggleFavoriteTeam(team: Team, leagueName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val isFav = team.id in uiState.value.favoriteTeamIds
            sportsRepository.toggleFavoriteTeam(team, leagueName, isFav)
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun updateLeagueFilter(league: String) {
        leagueFilter.value = league
    }

    fun updateStatusFilter(status: MatchStatus?) {
        statusFilter.value = status
    }

    fun toggleFavoritesOnly(enabled: Boolean) {
        favoritesOnlyFilter.value = enabled
    }

    fun updateMinProbFilter(minPct: Int) {
        minProbFilter.value = minPct
    }

    fun selectAssistantMatch(matchId: String) {
        activeAssistantMatchId.value = matchId
    }

    fun sendAssistantMessage(question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || isAssistantStreaming.value) return
        val state = uiState.value
        val matchId = state.activeAssistantMatchId
        val match = state.matches.firstOrNull { it.id == matchId }
        val pred = matchId?.let { state.predictions[it] }
        val evs = matchId?.let { state.valueEvaluations[it] }.orEmpty()

        viewModelScope.launch {
            isAssistantStreaming.value = true
            streamingReplyText.value = ""
            try {
                sportsRepository.insertChatMessage(
                    ChatMessageEntity(
                        id = UUID.randomUUID().toString(),
                        matchId = matchId,
                        sender = "USER",
                        content = trimmed,
                        isPlaceholderNotice = false,
                        timestampEpochMs = System.currentTimeMillis()
                    )
                )

                val history = state.chatMessages.takeLast(8).map {
                    AiChatMessage(it.sender, it.content)
                }

                aiRepository.streamAssistantReply(
                    question = trimmed,
                    contextMatch = match,
                    prediction = pred,
                    valueEvaluations = evs,
                    history = history
                ).collect { event ->
                    when (event) {
                        is AiStreamEvent.Chunk -> streamingReplyText.value = event.accumulatedText
                        is AiStreamEvent.Completed -> {
                            sportsRepository.insertChatMessage(
                                ChatMessageEntity(
                                    id = UUID.randomUUID().toString(),
                                    matchId = matchId,
                                    sender = "ASSISTANT",
                                    content = event.fullText,
                                    isPlaceholderNotice = event.isPlaceholderMode,
                                    timestampEpochMs = System.currentTimeMillis()
                                )
                            )
                            streamingReplyText.value = null
                        }
                        is AiStreamEvent.Error -> {
                            streamingReplyText.value = null
                            syncBanner.value = event.message
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                isAssistantStreaming.value = false
                streamingReplyText.value = null
            }
        }
    }

    fun clearAssistantHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            sportsRepository.clearChatMessages()
        }
    }

    fun createCustomScenario(
        homeName: String,
        awayName: String,
        leagueName: String,
        homeElo: Double,
        awayElo: Double,
        homeXgPerMatch: Double,
        awayXgPerMatch: Double,
        homeOdds: Double?,
        drawOdds: Double?,
        awayOdds: Double?,
        includeCornersAndCards: Boolean,
        onCreated: (String) -> Unit
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val id = "custom_${now}"
            val league = League("custom_lg", leagueName.ifBlank { "Custom League" }, "Custom", "LAB")
            val hForm = FormWindow(
                matchesAnalyzed = 10,
                wins = 6,
                draws = 2,
                losses = 2,
                goalsFor = (homeXgPerMatch * 10).toInt(),
                goalsAgainst = (awayXgPerMatch * 8.5).toInt(),
                xGFor = homeXgPerMatch * 10.0,
                xGAgainst = awayXgPerMatch * 8.5,
                cleanSheets = 4
            )
            val aForm = FormWindow(
                matchesAnalyzed = 10,
                wins = 5,
                draws = 3,
                losses = 2,
                goalsFor = (awayXgPerMatch * 10).toInt(),
                goalsAgainst = (homeXgPerMatch * 8.5).toInt(),
                xGFor = awayXgPerMatch * 10.0,
                xGAgainst = homeXgPerMatch * 8.5,
                cleanSheets = 3
            )
            val oddsList = if (homeOdds != null && drawOdds != null && awayOdds != null &&
                homeOdds > 1.0 && drawOdds > 1.0 && awayOdds > 1.0
            ) {
                listOf(
                    BookmakerOdds(
                        bookmakerName = "Custom Scenario Market",
                        homeWinDecimal = homeOdds,
                        drawDecimal = drawOdds,
                        awayWinDecimal = awayOdds,
                        over25Decimal = null,
                        under25Decimal = null,
                        bttsYesDecimal = null,
                        bttsNoDecimal = null,
                        updatedAtEpochMs = now
                    )
                )
            } else {
                emptyList()
            }

            val fixture = MatchFixture(
                id = id,
                providerMatchId = id,
                providerName = "MatchIQ Custom Lab",
                sourceKind = DataSourceKind.CUSTOM_SCENARIO,
                league = league,
                kickoffLabel = "Custom Analytical Scenario",
                kickoffEpochMs = now + 3600_000L,
                status = MatchStatus.UPCOMING,
                homeTeam = Team("${id}_h", homeName.trim(), homeName.trim(), homeName.take(3).uppercase(), league.id, eloRating = homeElo),
                awayTeam = Team("${id}_a", awayName.trim(), awayName.trim(), awayName.take(3).uppercase(), league.id, eloRating = awayElo),
                homeMetrics = TeamPerformanceMetrics(
                    last5 = hForm.copy(matchesAnalyzed = 5, wins = 3, draws = 1, losses = 1, goalsFor = (homeXgPerMatch * 5).toInt(), goalsAgainst = 5, xGFor = homeXgPerMatch * 5, xGAgainst = 5.0),
                    last10 = hForm,
                    last15 = hForm.copy(matchesAnalyzed = 15, wins = 9, draws = 3, losses = 3, goalsFor = (homeXgPerMatch * 15).toInt(), goalsAgainst = 14, xGFor = homeXgPerMatch * 15, xGAgainst = 14.0),
                    homeAttackRating = (homeXgPerMatch / 1.4).coerceIn(0.6, 1.8),
                    homeDefenseRating = 0.85,
                    awayAttackRating = (homeXgPerMatch / 1.5).coerceIn(0.6, 1.7),
                    awayDefenseRating = 0.92,
                    avgPossessionPct = 54.0,
                    avgShotsPerMatch = 14.5,
                    avgShotsOnTargetPerMatch = 5.2,
                    avgCornersFor = if (includeCornersAndCards) 5.9 else null,
                    avgCornersAgainst = if (includeCornersAndCards) 4.3 else null,
                    avgCardsPerMatch = if (includeCornersAndCards) 1.9 else null,
                    avgFoulsPerMatch = if (includeCornersAndCards) 10.8 else null,
                    avgOffsidesPerMatch = if (includeCornersAndCards) 1.8 else null,
                    opponentStrengthIndex = 1.0,
                    restDaysSinceLastMatch = 5,
                    matchesInLast14Days = 3,
                    scoringConsistencyStdDev = 0.8
                ),
                awayMetrics = TeamPerformanceMetrics(
                    last5 = aForm.copy(matchesAnalyzed = 5, wins = 2, draws = 2, losses = 1, goalsFor = (awayXgPerMatch * 5).toInt(), goalsAgainst = 5, xGFor = awayXgPerMatch * 5, xGAgainst = 5.0),
                    last10 = aForm,
                    last15 = aForm.copy(matchesAnalyzed = 15, wins = 7, draws = 4, losses = 4, goalsFor = (awayXgPerMatch * 15).toInt(), goalsAgainst = 16, xGFor = awayXgPerMatch * 15, xGAgainst = 16.0),
                    homeAttackRating = (awayXgPerMatch / 1.4).coerceIn(0.6, 1.8),
                    homeDefenseRating = 0.90,
                    awayAttackRating = (awayXgPerMatch / 1.5).coerceIn(0.6, 1.7),
                    awayDefenseRating = 0.96,
                    avgPossessionPct = 49.0,
                    avgShotsPerMatch = 12.6,
                    avgShotsOnTargetPerMatch = 4.5,
                    avgCornersFor = if (includeCornersAndCards) 4.9 else null,
                    avgCornersAgainst = if (includeCornersAndCards) 5.1 else null,
                    avgCardsPerMatch = if (includeCornersAndCards) 2.2 else null,
                    avgFoulsPerMatch = if (includeCornersAndCards) 11.9 else null,
                    avgOffsidesPerMatch = if (includeCornersAndCards) 2.0 else null,
                    opponentStrengthIndex = 1.0,
                    restDaysSinceLastMatch = 4,
                    matchesInLast14Days = 3,
                    scoringConsistencyStdDev = 0.85
                ),
                homeSquad = SquadAnalysis(false, "Custom XI", 0.85, 0.92, 0.90, emptyList(), if (!includeCornersAndCards) listOf("Corners & cards omitted") else emptyList()),
                awaySquad = SquadAnalysis(false, "Custom XI", 0.83, 0.90, 0.88, emptyList(), emptyList()),
                headToHead = null,
                context = MatchContextFactors(league.name, null, null, null, null),
                liveStats = null,
                bookmakerOdds = oddsList,
                dataFetchedAtEpochMs = now
            )

            sportsRepository.saveCustomMatch(fixture)
            val pred = MatchPredictionEngine.predict(fixture)
            sportsRepository.savePredictionSnapshot(fixture, pred)
            onCreated(id)
        }
    }

    fun setOddsFormat(format: OddsFormat) {
        viewModelScope.launch { prefsRepository.setOddsFormat(format) }
    }

    fun setSimulationIterations(iterations: Int) {
        viewModelScope.launch { prefsRepository.setSimulationIterations(iterations) }
    }

    fun setShowBenchmarkDataset(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setShowBenchmarkDataset(enabled) }
    }

    fun setMatchUpdatesAlerts(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setMatchUpdatesAlerts(enabled) }
    }

    private data class FilterBundle(
        val query: String,
        val league: String,
        val status: MatchStatus?,
        val favOnly: Boolean,
        val minProb: Int
    )

    private data class AssistantBundle(
        val messages: List<ChatMessageEntity>,
        val matchId: String?,
        val streamingText: String?,
        val isBusy: Boolean
    )

    class Factory(
        private val sportsRepository: SportsDataRepository,
        private val prefsRepository: UserPreferencesRepository,
        private val aiRepository: AiRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MatchIqViewModel(sportsRepository, prefsRepository, aiRepository) as T
        }
    }
}
