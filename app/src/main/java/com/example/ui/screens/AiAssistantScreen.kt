package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.MatchIqUiState
import com.example.ui.components.FirebaseAiRequiredNotice
import com.example.ui.theme.*

@Composable
fun AiAssistantScreen(
    uiState: MatchIqUiState,
    onSelectMatch: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickPrompts = listOf(
        "Which team has the higher win probability?",
        "Explain why the draw probability is at this level.",
        "Analyze the over 2.5 goals market.",
        "Compare the recent form of these two teams.",
        "Show the most probable scorelines.",
        "Evaluate bookmaker odds and EV."
    )

    LaunchedEffect(uiState.chatMessages.size, uiState.streamingReplyText) {
        if (uiState.chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.chatMessages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDeepNavy)
    ) {
        Surface(
            color = SurfaceCharcoal,
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = "AI Assistant", tint = ElectricCyan)
                        Text("MatchIQ AI Assistant", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                    }
                    IconButton(
                        onClick = onClearHistory,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ai_clear_history_btn")
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Clear chat history", tint = TextSecondary)
                    }
                }

                if (uiState.requiresFirebaseForAi) {
                    FirebaseAiRequiredNotice()
                }

                // Match Context Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.matches.forEach { match ->
                        val selected = uiState.activeAssistantMatchId == match.id
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectMatch(match.id) },
                            label = { Text("${match.homeTeam.code} vs ${match.awayTeam.code}") },
                            modifier = Modifier.testTag("ai_context_${match.id}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanContainer,
                                selectedLabelColor = ElectricCyan
                            )
                        )
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (uiState.chatMessages.isEmpty() && uiState.streamingReplyText == null) {
                item {
                    Surface(
                        color = SurfaceCharcoal,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Evidence-Grounded Football Q&A",
                                style = MaterialTheme.typography.titleSmall,
                                color = EmeraldSignal
                            )
                            Text(
                                text = "Select a fixture context above and ask about probabilities, xG differentials, draw likelihood, Over/Under markets, or bookmaker EV. Tap a starter prompt below:",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                quickPrompts.forEachIndexed { idx, prompt ->
                                    OutlinedButton(
                                        onClick = { onSendMessage(prompt) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("ai_quick_prompt_$idx"),
                                        border = BorderStroke(1.dp, BorderSubtle)
                                    ) {
                                        Text(
                                            text = prompt,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextPrimary,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            items(uiState.chatMessages, key = { it.id }) { msg ->
                val isUser = msg.sender == "USER"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (isUser) EmeraldContainer else SurfaceCharcoal,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, if (isUser) EmeraldSignal.copy(alpha = 0.4f) else BorderSubtle),
                        modifier = Modifier.widthIn(max = 330.dp)
                    ) {
                        Text(
                            text = msg.content,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            if (uiState.streamingReplyText != null) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                        Surface(
                            color = SurfaceCharcoal,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                            modifier = Modifier.widthIn(max = 330.dp)
                        ) {
                            Text(
                                text = uiState.streamingReplyText.ifEmpty { "Analyzing model telemetry..." },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        // Quick horizontal chips when conversation already exists
        if (uiState.chatMessages.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickPrompts.take(4).forEachIndexed { idx, prompt ->
                    AssistChip(
                        onClick = { onSendMessage(prompt) },
                        label = { Text(prompt.take(28), style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("ai_chip_prompt_$idx")
                    )
                }
            }
        }

        // Input Composer
        Surface(
            color = SurfaceCharcoal,
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask about this match...") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_input"),
                    shape = MaterialTheme.shapes.medium
                )
                FilledIconButton(
                    onClick = {
                        val toSend = inputText
                        inputText = ""
                        onSendMessage(toSend)
                    },
                    enabled = inputText.isNotBlank() && !uiState.isAssistantStreaming,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ai_send_btn"),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = EmeraldSignal,
                        contentColor = BackgroundDeepNavy
                    )
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send question")
                }
            }
        }
    }
}
