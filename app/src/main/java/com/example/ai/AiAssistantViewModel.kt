package com.example.ai

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ui.MoneyUiState
import com.example.util.MoneyFormatter
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "AiAssistantVM"

data class AiChatMessage(
    val id: Long,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
)

sealed interface AiResponseState {
    data object Idle : AiResponseState
    data object Loading : AiResponseState
    data class Streaming(val text: String) : AiResponseState
    data class Success(val text: String) : AiResponseState
    data class Error(val message: String) : AiResponseState
}

data class AiAssistantUiState(
    val messages: List<AiChatMessage> = emptyList(),
    val responseState: AiResponseState = AiResponseState.Idle,
) {
    val isBusy: Boolean
        get() = responseState is AiResponseState.Loading || responseState is AiResponseState.Streaming
}

class AiAssistantViewModel : ViewModel() {

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    """
                    You are BlueVault AI, a practical, concise personal finance assistant inside a blue-black Kenyan money manager app.
                    - Default currency is Kenyan Shillings (KSh / KES) unless the user's snapshot specifies another currency.
                    - Users can store up to 3 Kenyan mobile numbers (+254 XXX XXX XXX, e.g. M-Pesa, Airtel Money, Telkom T-Kash).
                    - Base your advice directly on the ledger snapshot provided with each message.
                    - Keep answers clear, actionable, structured with short bullet points, and avoid inventing balances or transactions not in the snapshot.
                    """.trimIndent()
                )
            },
        )
    }

    private val _uiState = MutableStateFlow(AiAssistantUiState())
    val uiState: StateFlow<AiAssistantUiState> = _uiState.asStateFlow()

    private var activeJob: Job? = null
    private var nextMessageId = 1L

    fun sendMessage(userPrompt: String, ledgerState: MoneyUiState) {
        val trimmed = userPrompt.trim()
        if (trimmed.isEmpty() || _uiState.value.isBusy) return

        val userMsgId = nextMessageId++
        val assistantMsgId = nextMessageId++
        val priorHistory = _uiState.value.messages.filter { !it.isStreaming && it.text.isNotBlank() }

        _uiState.update { current ->
            current.copy(
                messages = current.messages +
                    AiChatMessage(id = userMsgId, isUser = true, text = trimmed) +
                    AiChatMessage(id = assistantMsgId, isUser = false, text = "", isStreaming = true),
                responseState = AiResponseState.Loading,
            )
        }

        activeJob = viewModelScope.launch {
            val accumulated = StringBuilder()
            try {
                val promptContents: List<Content> = buildList {
                    priorHistory.takeLast(8).forEach { msg ->
                        add(
                            content(if (msg.isUser) "user" else "model") {
                                text(msg.text)
                            }
                        )
                    }
                    add(
                        content("user") {
                            text(
                                """
                                [Current BlueVault Snapshot]
                                ${buildLedgerContext(ledgerState)}

                                User Question: $trimmed
                                """.trimIndent()
                            )
                        }
                    )
                }

                withTimeout(60_000L) {
                    model.generateContentStream(promptContents).collect { chunk ->
                        val chunkText = chunk.text.orEmpty()
                        if (chunkText.isNotEmpty()) {
                            accumulated.append(chunkText)
                            val partial = accumulated.toString()
                            _uiState.update { state ->
                                state.copy(
                                    messages = state.messages.map { m ->
                                        if (m.id == assistantMsgId) m.copy(text = partial) else m
                                    },
                                    responseState = AiResponseState.Streaming(partial),
                                )
                            }
                        }
                    }
                }

                val finalText = accumulated.toString().trim()
                if (finalText.isNotEmpty()) {
                    _uiState.update { state ->
                        state.copy(
                            messages = state.messages.map { m ->
                                if (m.id == assistantMsgId) m.copy(text = finalText, isStreaming = false) else m
                            },
                            responseState = AiResponseState.Success(finalText),
                        )
                    }
                } else {
                    val emptyMsg = "AI returned an empty response. Please try again."
                    _uiState.update { state ->
                        state.copy(
                            messages = state.messages.filterNot { it.id == assistantMsgId },
                            responseState = AiResponseState.Error(emptyMsg),
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out", e)
                _uiState.update { state ->
                    state.copy(
                        messages = state.messages.filterNot { it.id == assistantMsgId && it.text.isBlank() }
                            .map { m -> if (m.id == assistantMsgId) m.copy(isStreaming = false) else m },
                        responseState = AiResponseState.Error("Request timed out after 60 seconds. Please try again."),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI generation failed", e)
                _uiState.update { state ->
                    state.copy(
                        messages = state.messages.filterNot { it.id == assistantMsgId && it.text.isBlank() }
                            .map { m -> if (m.id == assistantMsgId) m.copy(isStreaming = false) else m },
                        responseState = AiResponseState.Error(
                            e.localizedMessage ?: "Unable to reach BlueVault AI. Check your connection and try again."
                        ),
                    )
                }
            }
        }
    }

    fun clearConversation() {
        activeJob?.cancel()
        _uiState.value = AiAssistantUiState()
    }

    fun dismissError() {
        _uiState.update { state ->
            if (state.responseState is AiResponseState.Error) {
                state.copy(responseState = AiResponseState.Idle)
            } else {
                state
            }
        }
    }

    private fun buildLedgerContext(state: MoneyUiState): String {
        val currency = state.currency
        val walletsText = if (state.accounts.isEmpty()) {
            "None"
        } else {
            state.accounts.joinToString("; ") {
                "${it.entity.name} (${it.entity.type.label}): ${MoneyFormatter.formatCents(it.currentBalanceCents, currency)}"
            }
        }
        val numbersText = if (state.kenyanNumbers.isEmpty()) {
            "None linked"
        } else {
            state.kenyanNumbers.joinToString("; ") {
                "${it.label} (${it.phoneNumber}, ${if (it.isPublic) "Public" else "Hidden"})"
            }
        }
        val topCategories = if (state.categorySpending.isEmpty()) {
            "No expenses this month"
        } else {
            state.categorySpending.take(5).joinToString("; ") {
                "${it.category.label}: ${MoneyFormatter.formatCents(it.spentCents, currency)}"
            }
        }
        val budgetsText = if (state.budgets.isEmpty()) {
            "No budgets set"
        } else {
            state.budgets.joinToString("; ") {
                "${it.entity.category.label}: spent ${MoneyFormatter.formatCents(it.spentCents, currency)} / limit ${MoneyFormatter.formatCents(it.entity.monthlyLimitCents, currency)}"
            }
        }
        val recentTxs = if (state.recentTransactions.isEmpty()) {
            "None"
        } else {
            state.recentTransactions.take(6).joinToString("; ") {
                val tx = it.entity
                "${tx.type.label} '${tx.title}' ${MoneyFormatter.formatCents(tx.amountCents, currency)} (${tx.category.label})"
            }
        }

        return """
            Month: ${state.selectedMonthLabel}
            Currency: ${currency.code} (${currency.symbol})
            Public Ledger Mode: ${if (state.isPublicLedger) "Enabled" else "Disabled"}
            Total Net Balance: ${MoneyFormatter.formatCents(state.totalNetBalanceCents, currency)}
            Monthly Inflow: ${MoneyFormatter.formatCents(state.monthlyIncomeCents, currency)}
            Monthly Outflow: ${MoneyFormatter.formatCents(state.monthlyExpenseCents, currency)}
            Monthly Net Cashflow: ${MoneyFormatter.formatCents(state.monthlyNetCashflowCents, currency)}
            Wallets: $walletsText
            Kenyan Numbers (max 3): $numbersText
            Top Expense Categories: $topCategories
            Budgets: $budgetsText
            Recent Entries: $recentTxs
        """.trimIndent()
    }
}
