package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

@Composable
fun CustomScenarioScreen(
    onBack: () -> Unit,
    onCreateScenario: (
        homeName: String,
        awayName: String,
        leagueName: String,
        homeElo: Double,
        awayElo: Double,
        homeXg: Double,
        awayXg: Double,
        homeOdds: Double?,
        drawOdds: Double?,
        awayOdds: Double?,
        includeCornersAndCards: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var homeName by remember { mutableStateOf("Atlético Madrid") }
    var awayName by remember { mutableStateOf("Paris Saint-Germain") }
    var leagueName by remember { mutableStateOf("UEFA Champions League") }
    var homeElo by remember { mutableStateOf("1890") }
    var awayElo by remember { mutableStateOf("1915") }
    var homeXg by remember { mutableStateOf("1.65") }
    var awayXg by remember { mutableStateOf("1.55") }
    var homeOdds by remember { mutableStateOf("2.65") }
    var drawOdds by remember { mutableStateOf("3.35") }
    var awayOdds by remember { mutableStateOf("2.60") }
    var includeCornersAndCards by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDeepNavy)
    ) {
        Surface(
            color = SurfaceCharcoal,
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("custom_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column {
                    Text("Custom Match Analytical Lab", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("Run full ensemble + Monte Carlo on your own inputs", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = homeName,
                onValueChange = { homeName = it },
                label = { Text("Home Team") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("custom_home_name")
            )
            OutlinedTextField(
                value = awayName,
                onValueChange = { awayName = it },
                label = { Text("Away Team") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("custom_away_name")
            )
            OutlinedTextField(
                value = leagueName,
                onValueChange = { leagueName = it },
                label = { Text("Competition") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("custom_league_name")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = homeElo,
                    onValueChange = { homeElo = it },
                    label = { Text("Home Elo") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = awayElo,
                    onValueChange = { awayElo = it },
                    label = { Text("Away Elo") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = homeXg,
                    onValueChange = { homeXg = it },
                    label = { Text("Home xG / match") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = awayXg,
                    onValueChange = { awayXg = it },
                    label = { Text("Away xG / match") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Optional Bookmaker Decimal Odds (leave blank for Odds Unavailable)", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = homeOdds,
                    onValueChange = { homeOdds = it },
                    label = { Text("1 (Home)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = drawOdds,
                    onValueChange = { drawOdds = it },
                    label = { Text("X (Draw)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = awayOdds,
                    onValueChange = { awayOdds = it },
                    label = { Text("2 (Away)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Include Corners & Cards Baselines", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text("Disable to verify strict UNAVAILABLE market reporting", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Switch(
                    checked = includeCornersAndCards,
                    onCheckedChange = { includeCornersAndCards = it }
                )
            }

            Button(
                onClick = {
                    if (homeName.isNotBlank() && awayName.isNotBlank()) {
                        onCreateScenario(
                            homeName,
                            awayName,
                            leagueName,
                            homeElo.toDoubleOrNull() ?: 1850.0,
                            awayElo.toDoubleOrNull() ?: 1850.0,
                            (homeXg.toDoubleOrNull() ?: 1.4).coerceIn(0.3, 4.0),
                            (awayXg.toDoubleOrNull() ?: 1.2).coerceIn(0.3, 4.0),
                            homeOdds.toDoubleOrNull(),
                            drawOdds.toDoubleOrNull(),
                            awayOdds.toDoubleOrNull(),
                            includeCornersAndCards
                        )
                    }
                },
                enabled = homeName.isNotBlank() && awayName.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("custom_run_analysis_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldSignal,
                    contentColor = BackgroundDeepNavy
                )
            ) {
                Icon(Icons.Outlined.Science, contentDescription = "Run model")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Compute Probabilities & Simulate Match")
            }
        }
    }
}
