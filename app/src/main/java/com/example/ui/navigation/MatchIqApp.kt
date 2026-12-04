package com.example.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.MatchIqViewModel
import com.example.ui.screens.*
import com.example.ui.theme.*

object MatchIqRoutes {
    const val HOME = "home"
    const val MATCHES = "matches"
    const val ANALYSIS = "analysis"
    const val ASSISTANT = "assistant"
    const val PROFILE = "profile"
    const val MATCH_DETAIL = "match_detail/{matchId}"
    const val CUSTOM_SCENARIO = "custom_scenario"
    const val MODEL_EVALUATION = "model_evaluation"

    fun matchDetail(matchId: String) = "match_detail/$matchId"
}

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topLevelDestinations = listOf(
    TopLevelDestination(MatchIqRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    TopLevelDestination(MatchIqRoutes.MATCHES, "Matches", Icons.Filled.SportsSoccer, Icons.Outlined.SportsSoccer),
    TopLevelDestination(MatchIqRoutes.ANALYSIS, "Analysis", Icons.Filled.Analytics, Icons.Outlined.Analytics),
    TopLevelDestination(MatchIqRoutes.ASSISTANT, "AI", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    TopLevelDestination(MatchIqRoutes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun MatchIqApp(viewModel: MatchIqViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelChrome = currentRoute in topLevelDestinations.map { it.route }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = BackgroundDeepNavy,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showTopLevelChrome && !useNavRail) {
                    NavigationBar(
                        containerColor = SurfaceCharcoal,
                        contentColor = TextPrimary
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("nav_tab_${dest.route}"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = EmeraldSignal,
                                    selectedTextColor = EmeraldSignal,
                                    indicatorColor = EmeraldContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelChrome && useNavRail) {
                    NavigationRail(
                        containerColor = SurfaceCharcoal,
                        contentColor = TextPrimary
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("rail_tab_${dest.route}"),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = EmeraldSignal,
                                    selectedTextColor = EmeraldSignal,
                                    indicatorColor = EmeraldContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = MatchIqRoutes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(MatchIqRoutes.HOME) {
                        HomeScreen(
                            uiState = uiState,
                            onSyncProviders = viewModel::syncProviders,
                            onSelectLeague = viewModel::updateLeagueFilter,
                            onOpenMatch = { id -> navController.navigate(MatchIqRoutes.matchDetail(id)) },
                            onToggleFavorite = viewModel::toggleFavoriteTeam,
                            onOpenCustomLab = { navController.navigate(MatchIqRoutes.CUSTOM_SCENARIO) },
                            onOpenAssistant = { matchId ->
                                if (matchId != null) viewModel.selectAssistantMatch(matchId)
                                navigateTopLevel(MatchIqRoutes.ASSISTANT)
                            },
                            onOpenEvaluation = { navController.navigate(MatchIqRoutes.MODEL_EVALUATION) }
                        )
                    }

                    composable(MatchIqRoutes.MATCHES) {
                        MatchesScreen(
                            uiState = uiState,
                            onSearchChange = viewModel::updateSearchQuery,
                            onStatusChange = viewModel::updateStatusFilter,
                            onLeagueChange = viewModel::updateLeagueFilter,
                            onFavoritesOnlyChange = viewModel::toggleFavoritesOnly,
                            onMinProbChange = viewModel::updateMinProbFilter,
                            onOpenMatch = { id -> navController.navigate(MatchIqRoutes.matchDetail(id)) },
                            onToggleFavorite = viewModel::toggleFavoriteTeam,
                            onOpenCustomLab = { navController.navigate(MatchIqRoutes.CUSTOM_SCENARIO) }
                        )
                    }

                    composable(MatchIqRoutes.ANALYSIS) {
                        AnalysisScreen(
                            uiState = uiState,
                            onOpenMatch = { id -> navController.navigate(MatchIqRoutes.matchDetail(id)) },
                            onOpenEvaluation = { navController.navigate(MatchIqRoutes.MODEL_EVALUATION) },
                            onOpenCustomLab = { navController.navigate(MatchIqRoutes.CUSTOM_SCENARIO) }
                        )
                    }

                    composable(MatchIqRoutes.ASSISTANT) {
                        AiAssistantScreen(
                            uiState = uiState,
                            onSelectMatch = viewModel::selectAssistantMatch,
                            onSendMessage = viewModel::sendAssistantMessage,
                            onClearHistory = viewModel::clearAssistantHistory
                        )
                    }

                    composable(MatchIqRoutes.PROFILE) {
                        ProfileScreen(
                            uiState = uiState,
                            onSetOddsFormat = viewModel::setOddsFormat,
                            onSetSimIterations = viewModel::setSimulationIterations,
                            onToggleBenchmarks = viewModel::setShowBenchmarkDataset,
                            onToggleMatchAlerts = viewModel::setMatchUpdatesAlerts,
                            onSyncProviders = viewModel::syncProviders,
                            onOpenEvaluation = { navController.navigate(MatchIqRoutes.MODEL_EVALUATION) }
                        )
                    }

                    composable(
                        route = MatchIqRoutes.MATCH_DETAIL,
                        arguments = listOf(navArgument("matchId") { type = NavType.StringType })
                    ) { entry ->
                        val matchId = entry.arguments?.getString("matchId").orEmpty()
                        MatchDetailScreen(
                            matchId = matchId,
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onLoadBriefing = viewModel::loadMatchBriefing,
                            onRerunSimulation = viewModel::rerunSimulation,
                            onToggleFavorite = viewModel::toggleFavoriteTeam,
                            onOpenAssistantForMatch = { id ->
                                viewModel.selectAssistantMatch(id)
                                navigateTopLevel(MatchIqRoutes.ASSISTANT)
                            }
                        )
                    }

                    composable(MatchIqRoutes.CUSTOM_SCENARIO) {
                        CustomScenarioScreen(
                            onBack = { navController.popBackStack() },
                            onCreateScenario = { hName, aName, lg, hElo, aElo, hXg, aXg, hOdds, dOdds, aOdds, corners ->
                                viewModel.createCustomScenario(
                                    homeName = hName,
                                    awayName = aName,
                                    leagueName = lg,
                                    homeElo = hElo,
                                    awayElo = aElo,
                                    homeXgPerMatch = hXg,
                                    awayXgPerMatch = aXg,
                                    homeOdds = hOdds,
                                    drawOdds = dOdds,
                                    awayOdds = aOdds,
                                    includeCornersAndCards = corners,
                                    onCreated = { createdId ->
                                        navController.popBackStack()
                                        navController.navigate(MatchIqRoutes.matchDetail(createdId))
                                    }
                                )
                            }
                        )
                    }

                    composable(MatchIqRoutes.MODEL_EVALUATION) {
                        ModelEvaluationScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
