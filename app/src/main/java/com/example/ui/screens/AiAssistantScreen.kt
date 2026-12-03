package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ai.AiAssistantUiState
import com.example.ai.AiChatMessage
import com.example.ai.AiResponseState
import com.example.ui.MoneyUiState
import com.example.ui.theme.AbyssalNavy
import com.example.ui.theme.CrispIce
import com.example.ui.theme.DeepCobaltContainer
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepSlateBlue
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.ExpenseCoralContainer
import com.example.ui.theme.HairlineBlue
import com.example.ui.theme.IceCyan
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MutedBlueSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SteelBlueText
import com.example.util.MoneyFormatter

private val StarterPrompts = listOf(
    "Analyze my monthly cashflow",
    "Suggest a KSh savings plan",
    "Check my category budgets",
    "Review my M-Pesa & wallet split",
)

@Composable
fun AiAssistantScreen(
    ledgerState: MoneyUiState,
    aiState: AiAssistantUiState,
    onSendMessage: (String) -> Unit,
    onClearConversation: () -> Unit,
    onDismissError: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onNavigateBack)

    var promptDraft by rememberSaveable { mutableStateOf("") }
    var lastSentPrompt by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    val lastMessageText = aiState.messages.lastOrNull()?.text.orEmpty()
    LaunchedEffect(aiState.messages.size, lastMessageText.length) {
        if (aiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(aiState.messages.lastIndex)
        }
    }

    val submitPrompt: (String) -> Unit = { raw ->
        val cleaned = raw.trim()
        if (cleaned.isNotEmpty() && !aiState.isBusy) {
            lastSentPrompt = cleaned
            promptDraft = ""
            onSendMessage(cleaned)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .imePadding(),
    ) {
        AiCoachHeaderCard(
            ledgerState = ledgerState,
            hasMessages = aiState.messages.isNotEmpty(),
            isBusy = aiState.isBusy,
            onClearConversation = onClearConversation,
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            if (aiState.messages.isEmpty()) {
                AiEmptyWelcomeState(
                    isBusy = aiState.isBusy,
                    onSelectPrompt = submitPrompt,
                )
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("ai_chat_list"),
                ) {
                    items(aiState.messages, key = { it.id }) { msg ->
                        AiMessageBubble(message = msg)
                    }
                }
            }
        }

        val errorState = aiState.responseState as? AiResponseState.Error
        if (errorState != null) {
            AiErrorBanner(
                message = errorState.message,
                canRetry = lastSentPrompt.isNotBlank() && !aiState.isBusy,
                onRetry = {
                    onDismissError()
                    submitPrompt(lastSentPrompt)
                },
                onDismiss = onDismissError,
            )
        }

        AiPromptInputBar(
            value = promptDraft,
            isBusy = aiState.isBusy,
            onValueChange = { promptDraft = it },
            onSend = { submitPrompt(promptDraft) },
        )
    }
}

@Composable
private fun AiCoachHeaderCard(
    ledgerState: MoneyUiState,
    hasMessages: Boolean,
    isBusy: Boolean,
    onClearConversation: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(18.dp),
        color = MidnightSurface,
        border = BorderStroke(1.dp, HairlineBlue),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DeepCobaltContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = stringResource(id = R.string.cd_ai_coach),
                            tint = IceCyan,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(id = R.string.ai_coach_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispIce,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = stringResource(id = R.string.ai_coach_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = SteelBlueText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (hasMessages) {
                    IconButton(
                        onClick = onClearConversation,
                        enabled = !isBusy,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_clear_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = stringResource(id = R.string.cd_ai_clear),
                            tint = if (isBusy) MutedBlueSlate else SteelBlueText,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = HairlineBlue)
            Spacer(modifier = Modifier.height(10.dp))

            val masked = ledgerState.hideBalances
            val balanceText = if (masked) {
                "${ledgerState.currency.symbol} ••••••"
            } else {
                MoneyFormatter.formatCents(ledgerState.totalNetBalanceCents, ledgerState.currency)
            }
            val inflowText = if (masked) {
                "••••"
            } else {
                MoneyFormatter.formatCents(ledgerState.monthlyIncomeCents, ledgerState.currency)
            }
            val outflowText = if (masked) {
                "••••"
            } else {
                MoneyFormatter.formatCents(ledgerState.monthlyExpenseCents, ledgerState.currency)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                SnapshotMetric(
                    label = "Net Balance",
                    value = balanceText,
                    valueColor = CrispIce,
                )
                SnapshotMetric(
                    label = "${ledgerState.selectedMonthLabel} In",
                    value = inflowText,
                    valueColor = IncomeEmerald,
                )
                SnapshotMetric(
                    label = "${ledgerState.selectedMonthLabel} Out",
                    value = outflowText,
                    valueColor = ExpenseCoral,
                )
            }
        }
    }
}

@Composable
private fun SnapshotMetric(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SteelBlueText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = valueColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiEmptyWelcomeState(
    isBusy: Boolean,
    onSelectPrompt: (String) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DeepSlateBlue,
                border = BorderStroke(1.dp, HairlineBlue),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Ask BlueVault AI anything about your money",
                        style = MaterialTheme.typography.titleMedium,
                        color = CrispIce,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Your assistant reads your live wallets, monthly cashflow, category budgets, and linked Kenyan numbers to give tailored KSh insights.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SteelBlueText,
                    )
                }
            }
        }

        item {
            Text(
                text = "Suggested Prompts",
                style = MaterialTheme.typography.labelLarge,
                color = IceCyan,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StarterPrompts.forEachIndexed { idx, prompt ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DeepCyanContainer,
                        border = BorderStroke(1.dp, IceCyan.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !isBusy) { onSelectPrompt(prompt) }
                            .testTag("ai_starter_chip_$idx"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = IceCyan,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CrispIce,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiMessageBubble(message: AiChatMessage) {
    val isUser = message.isUser
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp,
            ),
            color = if (isUser) DeepCobaltContainer else MidnightSurface,
            border = BorderStroke(
                1.dp,
                if (isUser) ElectricCobalt.copy(alpha = 0.55f) else HairlineBlue,
            ),
            modifier = Modifier.widthIn(max = 560.dp),
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                if (!isUser) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = IceCyan,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "BlueVault AI",
                            style = MaterialTheme.typography.labelMedium,
                            color = IceCyan,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (message.isStreaming) {
                            Spacer(modifier = Modifier.width(8.dp))
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                strokeWidth = 1.8.dp,
                                color = IceCyan,
                            )
                        }
                    }
                }

                if (!isUser && message.isStreaming && message.text.isBlank()) {
                    Text(
                        text = "Analyzing your BlueVault ledger...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SteelBlueText,
                    )
                } else {
                    SelectionContainer {
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CrispIce,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiErrorBanner(
    message: String,
    canRetry: Boolean,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("ai_error_banner"),
        shape = RoundedCornerShape(14.dp),
        color = ExpenseCoralContainer,
        border = BorderStroke(1.dp, ExpenseCoral.copy(alpha = 0.5f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = ExpenseCoral,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = CrispIce,
                modifier = Modifier.weight(1f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            if (canRetry) {
                TextButton(
                    onClick = onRetry,
                    modifier = Modifier.testTag("ai_retry_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = IceCyan,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Retry", color = IceCyan)
                }
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("ai_dismiss_error_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss error",
                    tint = SteelBlueText,
                )
            }
        }
    }
}

@Composable
private fun AiPromptInputBar(
    value: String,
    isBusy: Boolean,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
) {
    Surface(
        color = MidnightSurface,
        border = BorderStroke(1.dp, HairlineBlue),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = {
                    Text(
                        text = stringResource(id = R.string.ai_prompt_hint),
                        color = MutedBlueSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                enabled = !isBusy,
                maxLines = 4,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() }),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = AbyssalNavy,
                    unfocusedContainerColor = DeepSlateBlue,
                    disabledContainerColor = DeepSlateBlue,
                    focusedBorderColor = ElectricCobalt,
                    unfocusedBorderColor = HairlineBlue,
                    focusedTextColor = CrispIce,
                    unfocusedTextColor = CrispIce,
                    cursorColor = IceCyan,
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_prompt_input"),
            )

            Spacer(modifier = Modifier.width(8.dp))

            val canSend = value.isNotBlank() && !isBusy
            IconButton(
                onClick = onSend,
                enabled = canSend,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = if (canSend) ElectricCobalt else DeepSlateBlue,
                    contentColor = CrispIce,
                    disabledContainerColor = DeepSlateBlue,
                    disabledContentColor = MutedBlueSlate,
                ),
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .testTag("ai_send_button"),
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = IceCyan,
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = stringResource(id = R.string.cd_ai_send),
                    )
                }
            }
        }
    }
}
