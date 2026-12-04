package com.example.data.remote

import com.example.domain.model.*

/**
 * Curated historical football benchmark & unseen validation split fixtures.
 * Explicitly tagged DataSourceKind.HISTORICAL_BENCHMARK — never disguised as live scores.
 * Allows immediate out-of-sample testing of Poisson, Dixon-Coles, Elo, xG models,
 * Monte Carlo simulation, EV calculations, and calibration metrics even before live API keys are added.
 */
object HistoricalBenchmarkCatalog {

    private val epl = League("epl", "Premier League", "England", "PL", importanceWeight = 1.15)
    private val laLiga = League("laliga", "La Liga", "Spain", "PD", importanceWeight = 1.15)
    private val ucl = League("ucl", "UEFA Champions League", "Europe", "CL", importanceWeight = 1.30)
    private val bundesliga = League("bundesliga", "Bundesliga", "Germany", "BL1", importanceWeight = 1.10)
    private val serieA = League("seriea", "Serie A", "Italy", "SA", importanceWeight = 1.10)

    fun loadBenchmarkFixtures(referenceEpochMs: Long = 1796370000000L): List<MatchFixture> = listOf(
        MatchFixture(
            id = "bench_ars_liv",
            providerMatchId = "BENCH-EPL-001",
            providerName = "Historical Benchmark Dataset",
            sourceKind = DataSourceKind.HISTORICAL_BENCHMARK,
            league = epl,
            kickoffLabel = "Historical Benchmark • Test Split",
            kickoffEpochMs = referenceEpochMs + 3600_000L,
            status = MatchStatus.UPCOMING,
            homeTeam = Team("ars", "Arsenal", "Arsenal", "ARS", epl.id, leaguePosition = 2, eloRating = 1945.0),
            awayTeam = Team("liv", "Liverpool", "Liverpool", "LIV", epl.id, leaguePosition = 1, eloRating = 1962.0),
            homeMetrics = TeamPerformanceMetrics(
                last5 = FormWindow(5, 3, 2, 0, 10, 4, 9.4, 4.1, 2),
                last10 = FormWindow(10, 7, 2, 1, 21, 8, 19.8, 7.6, 5),
                last15 = FormWindow(15, 10, 3, 2, 31, 13, 29.2, 12.1, 7),
                homeAttackRating = 1.34,
                homeDefenseRating = 0.72,
                awayAttackRating = 1.15,
                awayDefenseRating = 0.88,
                avgPossessionPct = 58.4,
                avgShotsPerMatch = 15.8,
                avgShotsOnTargetPerMatch = 5.9,
                avgCornersFor = 6.7,
                avgCornersAgainst = 3.8,
                avgCardsPerMatch = 1.8,
                avgFoulsPerMatch = 10.4,
                avgOffsidesPerMatch = 1.9,
                opponentStrengthIndex = 1.06,
                restDaysSinceLastMatch = 5,
                matchesInLast14Days = 3,
                scoringConsistencyStdDev = 0.82
            ),
            awayMetrics = TeamPerformanceMetrics(
                last5 = FormWindow(5, 4, 1, 0, 12, 4, 11.1, 4.5, 2),
                last10 = FormWindow(10, 8, 1, 1, 23, 8, 22.0, 8.2, 5),
                last15 = FormWindow(15, 11, 3, 1, 34, 12, 32.5, 12.6, 7),
                homeAttackRating = 1.38,
                homeDefenseRating = 0.75,
                awayAttackRating = 1.28,
                awayDefenseRating = 0.82,
                avgPossessionPct = 56.9,
                avgShotsPerMatch = 16.4,
                avgShotsOnTargetPerMatch = 6.2,
                avgCornersFor = 6.4,
                avgCornersAgainst = 4.1,
                avgCardsPerMatch = 1.9,
                avgFoulsPerMatch = 11.1,
                avgOffsidesPerMatch = 2.1,
                opponentStrengthIndex = 1.05,
                restDaysSinceLastMatch = 4,
                matchesInLast14Days = 4,
                scoringConsistencyStdDev = 0.79
            ),
            homeSquad = SquadAnalysis(
                lineupConfirmed = false,
                tacticalFormation = "4-3-3 (Projected)",
                goalkeeperRating = 0.86,
                attackingAvailabilityPct = 0.92,
                defensiveAvailabilityPct = 0.88,
                keyPlayers = listOf(
                    PlayerAvailabilityEntry("B. Saka", "RW", "PREDICTED_XI", false, 0.94),
                    PlayerAvailabilityEntry("M. Odegaard", "AM", "PREDICTED_XI", false, 0.91),
                    PlayerAvailabilityEntry("W. Saliba", "CB", "PREDICTED_XI", false, 0.90),
                    PlayerAvailabilityEntry("R. Calafiori", "LB", "DOUBTFUL", false, 0.72)
                ),
                missingInfoNotes = listOf("Starting XIs unconfirmed until 60m prior to kickoff")
            ),
            awaySquad = SquadAnalysis(
                lineupConfirmed = false,
                tacticalFormation = "4-2-3-1 (Projected)",
                goalkeeperRating = 0.88,
                attackingAvailabilityPct = 0.95,
                defensiveAvailabilityPct = 0.90,
                keyPlayers = listOf(
                    PlayerAvailabilityEntry("M. Salah", "RW", "PREDICTED_XI", false, 0.96),
                    PlayerAvailabilityEntry("V. van Dijk", "CB", "PREDICTED_XI", false, 0.93),
                    PlayerAvailabilityEntry("A. Mac Allister", "CM", "PREDICTED_XI", false, 0.86)
                ),
                missingInfoNotes = listOf("Official matchday squad sheet pending")
            ),
            headToHead = HeadToHeadSummary(10, 3, 4, 3, 2.9, 0.70),
            context = MatchContextFactors(
                competitionImportance = "Title-race six-pointer",
                homePressureNote = "Strong home unbeaten run in top-6 clashes",
                awayPressureNote = "High away transition efficiency",
                weatherSummary = "Historical: 12°C Dry",
                travelDistanceKm = 340
            ),
            liveStats = null,
            bookmakerOdds = listOf(
                BookmakerOdds(
                    bookmakerName = "Market Consensus (Benchmark)",
                    homeWinDecimal = 2.45,
                    drawDecimal = 3.45,
                    awayWinDecimal = 2.85,
                    over25Decimal = 1.76,
                    under25Decimal = 2.08,
                    bttsYesDecimal = 1.66,
                    bttsNoDecimal = 2.20,
                    updatedAtEpochMs = referenceEpochMs,
                    movementHistory = listOf(
                        OddsSnapshot("-48h", 2.55, 3.40, 2.75),
                        OddsSnapshot("-24h", 2.50, 3.45, 2.80),
                        OddsSnapshot("-6h", 2.45, 3.45, 2.85)
                    )
                ),
                BookmakerOdds(
                    bookmakerName = "Exchange Reference (Benchmark)",
                    homeWinDecimal = 2.48,
                    drawDecimal = 3.50,
                    awayWinDecimal = 2.90,
                    over25Decimal = 1.79,
                    under25Decimal = 2.12,
                    bttsYesDecimal = 1.68,
                    bttsNoDecimal = 2.24,
                    updatedAtEpochMs = referenceEpochMs
                )
            ),
            dataFetchedAtEpochMs = referenceEpochMs
        ),
        MatchFixture(
            id = "bench_rma_fcb",
            providerMatchId = "BENCH-LALIGA-002",
            providerName = "Historical Benchmark Dataset",
            sourceKind = DataSourceKind.HISTORICAL_BENCHMARK,
            league = laLiga,
            kickoffLabel = "Historical Benchmark • Test Split",
            kickoffEpochMs = referenceEpochMs + 10800_000L,
            status = MatchStatus.UPCOMING,
            homeTeam = Team("rma", "Real Madrid", "Real Madrid", "RMA", laLiga.id, leaguePosition = 2, eloRating = 1978.0),
            awayTeam = Team("fcb", "FC Barcelona", "Barcelona", "FCB", laLiga.id, leaguePosition = 1, eloRating = 1964.0),
            homeMetrics = TeamPerformanceMetrics(
                last5 = FormWindow(5, 4, 1, 0, 13, 5, 11.4, 4.9, 2),
                last10 = FormWindow(10, 7, 2, 1, 24, 10, 21.6, 9.5, 4),
                last15 = FormWindow(15, 11, 3, 1, 36, 14, 32.1, 13.8, 6),
                homeAttackRating = 1.42,
                homeDefenseRating = 0.80,
                awayAttackRating = 1.24,
                awayDefenseRating = 0.89,
                avgPossessionPct = 59.8,
                avgShotsPerMatch = 17.2,
                avgShotsOnTargetPerMatch = 6.7,
                avgCornersFor = 6.9,
                avgCornersAgainst = 3.9,
                avgCardsPerMatch = 2.1,
                avgFoulsPerMatch = 10.8,
                avgOffsidesPerMatch = 2.3,
                opponentStrengthIndex = 1.07,
                restDaysSinceLastMatch = 4,
                matchesInLast14Days = 4,
                scoringConsistencyStdDev = 0.91
            ),
            awayMetrics = TeamPerformanceMetrics(
                last5 = FormWindow(5, 4, 0, 1, 15, 6, 13.8, 5.7, 1),
                last10 = FormWindow(10, 8, 1, 1, 29, 11, 25.4, 10.6, 3),
                last15 = FormWindow(15, 12, 1, 2, 42, 16, 36.8, 15.2, 5),
                homeAttackRating = 1.48,
                homeDefenseRating = 0.84,
                awayAttackRating = 1.35,
                awayDefenseRating = 0.94,
                avgPossessionPct = 64.2,
                avgShotsPerMatch = 16.9,
                avgShotsOnTargetPerMatch = 6.9,
                avgCornersFor = 6.8,
                avgCornersAgainst = 4.2,
                avgCardsPerMatch = 2.2,
                avgFoulsPerMatch = 11.4,
                avgOffsidesPerMatch = 2.7,
                opponentStrengthIndex = 1.06,
                restDaysSinceLastMatch = 4,
                matchesInLast14Days = 4,
                scoringConsistencyStdDev = 1.05
            ),
            homeSquad = SquadAnalysis(
                lineupConfirmed = true,
                tacticalFormation = "4-3-1-2 (Confirmed)",
                goalkeeperRating = 0.89,
                attackingAvailabilityPct = 0.90,
                defensiveAvailabilityPct = 0.82,
                keyPlayers = listOf(
                    PlayerAvailabilityEntry("Vinicius Jr", "LW", "CONFIRMED_XI", true, 0.95),
                    PlayerAvailabilityEntry("J. Bellingham", "AM", "CONFIRMED_XI", true, 0.93),
                    PlayerAvailabilityEntry("K. Mbappe", "ST", "CONFIRMED_XI", true, 0.94),
                    PlayerAvailabilityEntry("D. Carvajal", "RB", "INJURED", true, 0.81)
                ),
                missingInfoNotes = emptyList()
            ),
            awaySquad = SquadAnalysis(
                lineupConfirmed = true,
                tacticalFormation = "4-2-3-1 (Confirmed)",
                goalkeeperRating = 0.83,
                attackingAvailabilityPct = 0.94,
                defensiveAvailabilityPct = 0.85,
                keyPlayers = listOf(
                    PlayerAvailabilityEntry("L. Yamal", "RW", "CONFIRMED_XI", true, 0.94),
                    PlayerAvailabilityEntry("R. Lewandowski", "ST", "CONFIRMED_XI", true, 0.91),
                    PlayerAvailabilityEntry("Pedri", "CM", "CONFIRMED_XI", true, 0.90)
                ),
                missingInfoNotes = emptyList()
            ),
            headToHead = HeadToHeadSummary(10, 5, 1, 4, 3.4, 0.80),
            context = MatchContextFactors(
                competitionImportance = "El Clasico — Championship direct duel",
                homePressureNote = "Confirmed Bernabeu starting XI",
                awayPressureNote = "High defensive line generates elevated offside & transition volume",
                weatherSummary = "Historical: 18°C Clear",
                travelDistanceKm = 620
            ),
            liveStats = null,
            bookmakerOdds = listOf(
                BookmakerOdds(
                    bookmakerName = "Market Consensus (Benchmark)",
                    homeWinDecimal = 2.05,
                    drawDecimal = 3.85,
                    awayWinDecimal = 3.30,
                    over25Decimal = 1.52,
                    under25Decimal = 2.55,
                    bttsYesDecimal = 1.48,
                    bttsNoDecimal = 2.60,
                    updatedAtEpochMs = referenceEpochMs,
                    movementHistory = listOf(
                        OddsSnapshot("-48h", 2.15, 3.75, 3.15),
                        OddsSnapshot("-24h", 2.10, 3.80, 3.25),
                        OddsSnapshot("-1h", 2.05, 3.85, 3.30)
                    )
                )
            ),
            dataFetchedAtEpochMs = referenceEpochMs
        ),
        MatchFixture(
            id = "bench_mci_int",
            providerMatchId = "BENCH-UCL-003",
            providerName = "Historical Benchmark Dataset",
            sourceKind = DataSourceKind.HISTORICAL_BENCHMARK,
            league = ucl,
            kickoffLabel = "Completed Benchmark • Out-of-Sample",
            kickoffEpochMs = referenceEpochMs - 86400_000L,
            status = MatchStatus.FINISHED,
            homeTeam = Team("mci", "Manchester City", "Man City", "MCI", ucl.id, leaguePosition = 3, eloRating = 1985.0),
            awayTeam = Team("int", "Inter Milan", "Inter", "INT", ucl.id, leaguePosition = 2, eloRating = 1922.0),
            homeMetrics = TeamPerformanceMetrics(
                last5 = FormWindow(5, 3, 2, 0, 11, 4, 10.8, 3.9, 2),
                last10 = FormWindow(10, 7, 3, 0, 22, 8, 21.4, 7.8, 4),
                last15 = FormWindow(15, 11, 3, 1, 34, 12, 31.8, 11.4, 7),
                homeAttackRating = 1.44,
                homeDefenseRating = 0.71,
                awayAttackRating = 1.25,
                awayDefenseRating = 0.83,
                avgPossessionPct = 66.1,
                avgShotsPerMatch = 18.2,
                avgShotsOnTargetPerMatch = 6.4,
                avgCornersFor = 7.4,
                avgCornersAgainst = 3.1,
                avgCardsPerMatch = 1.4,
                avgFoulsPerMatch = 8.9,
                avgOffsidesPerMatch = 1.6,
                opponentStrengthIndex = 1.11,
                restDaysSinceLastMatch = 4,
                matchesInLast14Days = 4,
                scoringConsistencyStdDev = 0.85
            ),
            awayMetrics = TeamPerformanceMetrics(
                last5 = FormWindow(5, 3, 2, 0, 9, 3, 8.7, 3.6, 3),
                last10 = FormWindow(10, 6, 3, 1, 18, 7, 17.5, 7.2, 5),
                last15 = FormWindow(15, 10, 4, 1, 28, 10, 26.8, 10.8, 8),
                homeAttackRating = 1.30,
                homeDefenseRating = 0.70,
                awayAttackRating = 1.16,
                awayDefenseRating = 0.78,
                avgPossessionPct = 54.6,
                avgShotsPerMatch = 14.3,
                avgShotsOnTargetPerMatch = 5.1,
                avgCornersFor = 5.6,
                avgCornersAgainst = 4.5,
                avgCardsPerMatch = 2.0,
                avgFoulsPerMatch = 11.8,
                avgOffsidesPerMatch = 2.0,
                opponentStrengthIndex = 1.09,
                restDaysSinceLastMatch = 4,
                matchesInLast14Days = 4,
                scoringConsistencyStdDev = 0.71
            ),
            homeSquad = SquadAnalysis(
                lineupConfirmed = true,
                tacticalFormation = "3-2-4-1 (Confirmed)",
                goalkeeperRating = 0.87,
                attackingAvailabilityPct = 0.94,
                defensiveAvailabilityPct = 0.91,
                keyPlayers = listOf(
                    PlayerAvailabilityEntry("E. Haaland", "ST", "CONFIRMED_XI", true, 0.96),
                    PlayerAvailabilityEntry("Rodri", "DM", "CONFIRMED_XI", true, 0.95)
                ),
                missingInfoNotes = emptyList()
            ),
            awaySquad = SquadAnalysis(
                lineupConfirmed = true,
                tacticalFormation = "3-5-2 (Confirmed)",
                goalkeeperRating = 0.87,
                attackingAvailabilityPct = 0.92,
                defensiveAvailabilityPct = 0.93,
                keyPlayers = listOf(
                    PlayerAvailabilityEntry("L. Martinez", "ST", "CONFIRMED_XI", true, 0.93),
                    PlayerAvailabilityEntry("N. Barella", "CM", "CONFIRMED_XI", true, 0.91)
                ),
                missingInfoNotes = emptyList()
            ),
            headToHead = HeadToHeadSummary(2, 1, 1, 0, 0.5, 0.0),
            context = MatchContextFactors(
                competitionImportance = "UEFA Champions League League Phase",
                homePressureNote = "Compact 3-5-2 low block opponent",
                awayPressureNote = "Strong defensive transition discipline",
                weatherSummary = "Historical: 14°C Light Wind",
                travelDistanceKm = 1200
            ),
            liveStats = LiveMatchStats(
                homeScore = 0,
                awayScore = 0,
                elapsedMinute = 90,
                homePossessionPct = 60.0,
                awayPossessionPct = 40.0,
                homeShots = 22,
                awayShots = 13,
                homeShotsOnTarget = 5,
                awayShotsOnTarget = 4,
                homeCorners = 5,
                awayCorners = 3,
                homeCards = 1,
                awayCards = 0,
                events = emptyList()
            ),
            bookmakerOdds = listOf(
                BookmakerOdds(
                    bookmakerName = "Closing Market (Benchmark)",
                    homeWinDecimal = 1.53,
                    drawDecimal = 4.40,
                    awayWinDecimal = 6.00,
                    over25Decimal = 1.72,
                    under25Decimal = 2.15,
                    bttsYesDecimal = 1.80,
                    bttsNoDecimal = 2.00,
                    updatedAtEpochMs = referenceEpochMs - 86400_000L
                )
            ),
            actualHomeGoals = 0,
            actualAwayGoals = 0,
            dataFetchedAtEpochMs = referenceEpochMs - 86400_000L
        ),
        MatchFixture(
            id = "bench_bay_bvb",
            providerMatchId = "BENCH-BL1-004",
            providerName = "Historical Benchmark Dataset",
            sourceKind = DataSourceKind.HISTORICAL_BENCHMARK,
            league = bundesliga,
            kickoffLabel = "Historical Benchmark • Partial Data Test",
            kickoffEpochMs = referenceEpochMs + 21600_000L,
            status = MatchStatus.UPCOMING,
            homeTeam = Team("bay", "Bayern Munich", "Bayern", "BAY", bundesliga.id, leaguePosition = 1, eloRating = 1940.0),
            awayTeam = Team("bvb", "Borussia Dortmund", "Dortmund", "BVB", bundesliga.id, leaguePosition = 4, eloRating = 1848.0),
            homeMetrics = TeamPerformanceMetrics(
                last5 = FormWindow(5, 4, 1, 0, 14, 4, 12.6, 3.8, 3),
                last10 = FormWindow(10, 8, 1, 1, 27, 9, 24.8, 8.2, 5),
                last15 = FormWindow(15, 11, 2, 2, 39, 14, 35.1, 12.7, 7),
                homeAttackRating = 1.49,
                homeDefenseRating = 0.78,
                awayAttackRating = 1.28,
                awayDefenseRating = 0.90,
                avgPossessionPct = 63.5,
                avgShotsPerMatch = 18.6,
                avgShotsOnTargetPerMatch = 7.1,
                avgCornersFor = null, // Intentionally omitted to demonstrate honest UNAVAILABLE handling
                avgCornersAgainst = null,
                avgCardsPerMatch = null,
                avgFoulsPerMatch = null,
                avgOffsidesPerMatch = null,
                opponentStrengthIndex = 1.03,
                restDaysSinceLastMatch = 6,
                matchesInLast14Days = 3,
                scoringConsistencyStdDev = 0.94
            ),
            awayMetrics = TeamPerformanceMetrics(
                last5 = FormWindow(5, 3, 1, 1, 10, 7, 8.9, 6.4, 1),
                last10 = FormWindow(10, 6, 2, 2, 19, 13, 17.6, 12.1, 3),
                last15 = FormWindow(15, 9, 3, 3, 28, 19, 25.9, 17.8, 4),
                homeAttackRating = 1.32,
                homeDefenseRating = 0.92,
                awayAttackRating = 1.08,
                awayDefenseRating = 1.09,
                avgPossessionPct = 55.4,
                avgShotsPerMatch = 13.7,
                avgShotsOnTargetPerMatch = 4.9,
                avgCornersFor = null,
                avgCornersAgainst = null,
                avgCardsPerMatch = null,
                avgFoulsPerMatch = null,
                avgOffsidesPerMatch = null,
                opponentStrengthIndex = 1.01,
                restDaysSinceLastMatch = 3,
                matchesInLast14Days = 4,
                scoringConsistencyStdDev = 0.98
            ),
            homeSquad = SquadAnalysis(
                lineupConfirmed = false,
                tacticalFormation = "4-2-3-1 (Projected)",
                goalkeeperRating = 0.85,
                attackingAvailabilityPct = 0.93,
                defensiveAvailabilityPct = 0.86,
                keyPlayers = listOf(
                    PlayerAvailabilityEntry("H. Kane", "ST", "PREDICTED_XI", false, 0.96),
                    PlayerAvailabilityEntry("J. Musiala", "AM", "PREDICTED_XI", false, 0.94)
                ),
                missingInfoNotes = listOf(
                    "Corners & disciplinary sample unavailable for this benchmark slice",
                    "Lineups unconfirmed"
                )
            ),
            awaySquad = SquadAnalysis(
                lineupConfirmed = false,
                tacticalFormation = "4-2-3-1 (Projected)",
                goalkeeperRating = 0.84,
                attackingAvailabilityPct = 0.85,
                defensiveAvailabilityPct = 0.82,
                keyPlayers = listOf(
                    PlayerAvailabilityEntry("S. Guirassy", "ST", "PREDICTED_XI", false, 0.88),
                    PlayerAvailabilityEntry("N. Schlotterbeck", "CB", "SUSPENDED", true, 0.85)
                ),
                missingInfoNotes = listOf("Away travel recovery only 3 days")
            ),
            headToHead = HeadToHeadSummary(10, 7, 2, 1, 3.6, 0.70),
            context = MatchContextFactors(
                competitionImportance = "Der Klassiker",
                homePressureNote = "6 days rest advantage",
                awayPressureNote = "Key center-back suspended",
                weatherSummary = null,
                travelDistanceKm = 590
            ),
            liveStats = null,
            bookmakerOdds = emptyList(), // Intentionally empty to verify "Odds unavailable" state
            dataFetchedAtEpochMs = referenceEpochMs
        ),
        MatchFixture(
            id = "bench_nap_juv",
            providerMatchId = "BENCH-SA-005",
            providerName = "Historical Benchmark Dataset",
            sourceKind = DataSourceKind.HISTORICAL_BENCHMARK,
            league = serieA,
            kickoffLabel = "Completed Benchmark • Out-of-Sample",
            kickoffEpochMs = referenceEpochMs - 172800_000L,
            status = MatchStatus.FINISHED,
            homeTeam = Team("nap", "Napoli", "Napoli", "NAP", serieA.id, leaguePosition = 1, eloRating = 1872.0),
            awayTeam = Team("juv", "Juventus", "Juventus", "JUV", serieA.id, leaguePosition = 3, eloRating = 1858.0),
            homeMetrics = TeamPerformanceMetrics(
                last5 = FormWindow(5, 4, 1, 0, 9, 2, 8.4, 3.1, 3),
                last10 = FormWindow(10, 7, 2, 1, 17, 6, 16.5, 6.8, 5),
                last15 = FormWindow(15, 10, 3, 2, 25, 10, 24.0, 10.5, 7),
                homeAttackRating = 1.24,
                homeDefenseRating = 0.74,
                awayAttackRating = 1.09,
                awayDefenseRating = 0.86,
                avgPossessionPct = 53.8,
                avgShotsPerMatch = 14.1,
                avgShotsOnTargetPerMatch = 5.0,
                avgCornersFor = 5.8,
                avgCornersAgainst = 3.9,
                avgCardsPerMatch = 2.0,
                avgFoulsPerMatch = 12.1,
                avgOffsidesPerMatch = 1.7,
                opponentStrengthIndex = 1.02,
                restDaysSinceLastMatch = 6,
                matchesInLast14Days = 2,
                scoringConsistencyStdDev = 0.74
            ),
            awayMetrics = TeamPerformanceMetrics(
                last5 = FormWindow(5, 2, 3, 0, 7, 3, 6.8, 3.4, 3),
                last10 = FormWindow(10, 5, 5, 0, 15, 6, 13.9, 6.9, 6),
                last15 = FormWindow(15, 7, 7, 1, 21, 9, 20.4, 10.3, 8),
                homeAttackRating = 1.15,
                homeDefenseRating = 0.68,
                awayAttackRating = 1.02,
                awayDefenseRating = 0.76,
                avgPossessionPct = 56.2,
                avgShotsPerMatch = 12.5,
                avgShotsOnTargetPerMatch = 4.3,
                avgCornersFor = 5.1,
                avgCornersAgainst = 4.2,
                avgCardsPerMatch = 2.3,
                avgFoulsPerMatch = 12.7,
                avgOffsidesPerMatch = 1.5,
                opponentStrengthIndex = 1.03,
                restDaysSinceLastMatch = 4,
                matchesInLast14Days = 3,
                scoringConsistencyStdDev = 0.68
            ),
            homeSquad = SquadAnalysis(
                lineupConfirmed = true,
                tacticalFormation = "4-3-3 (Confirmed)",
                goalkeeperRating = 0.83,
                attackingAvailabilityPct = 0.94,
                defensiveAvailabilityPct = 0.92,
                keyPlayers = listOf(
                    PlayerAvailabilityEntry("R. Lukaku", "ST", "CONFIRMED_XI", true, 0.89),
                    PlayerAvailabilityEntry("K. Kvaratskhelia", "LW", "CONFIRMED_XI", true, 0.93)
                ),
                missingInfoNotes = emptyList()
            ),
            awaySquad = SquadAnalysis(
                lineupConfirmed = true,
                tacticalFormation = "4-2-3-1 (Confirmed)",
                goalkeeperRating = 0.85,
                attackingAvailabilityPct = 0.88,
                defensiveAvailabilityPct = 0.91,
                keyPlayers = listOf(
                    PlayerAvailabilityEntry("D. Vlahovic", "ST", "CONFIRMED_XI", true, 0.88),
                    PlayerAvailabilityEntry("G. Bremer", "CB", "CONFIRMED_XI", true, 0.92)
                ),
                missingInfoNotes = emptyList()
            ),
            headToHead = HeadToHeadSummary(10, 5, 2, 3, 2.3, 0.50),
            context = MatchContextFactors(
                competitionImportance = "Serie A Top-3 Clash",
                homePressureNote = "Lighter schedule (2 matches in 14d)",
                awayPressureNote = "High draw frequency in away tactical setups",
                weatherSummary = "Historical: 16°C Clear",
                travelDistanceKm = 710
            ),
            liveStats = LiveMatchStats(
                homeScore = 2,
                awayScore = 1,
                elapsedMinute = 90,
                homePossessionPct = 49.0,
                awayPossessionPct = 51.0,
                homeShots = 14,
                awayShots = 11,
                homeShotsOnTarget = 5,
                awayShotsOnTarget = 3,
                homeCorners = 5,
                awayCorners = 4,
                homeCards = 2,
                awayCards = 3,
                events = emptyList()
            ),
            bookmakerOdds = listOf(
                BookmakerOdds(
                    bookmakerName = "Closing Market (Benchmark)",
                    homeWinDecimal = 2.25,
                    drawDecimal = 3.20,
                    awayWinDecimal = 3.40,
                    over25Decimal = 2.15,
                    under25Decimal = 1.72,
                    bttsYesDecimal = 1.95,
                    bttsNoDecimal = 1.85,
                    updatedAtEpochMs = referenceEpochMs - 172800_000L
                )
            ),
            actualHomeGoals = 2,
            actualAwayGoals = 1,
            dataFetchedAtEpochMs = referenceEpochMs - 172800_000L
        )
    )
}
