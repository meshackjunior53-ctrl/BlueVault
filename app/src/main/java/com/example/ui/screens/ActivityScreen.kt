package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.MoneyUiState
import com.example.ui.components.EmptyVaultState
import com.example.ui.components.MonthSwitcherBar
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.AbyssalNavy
import com.example.ui.theme.DeepCobaltContainer
import com.example.ui.theme.DeepSlateBlue
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.HairlineBlue
import com.example.ui.theme.IceCyan
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.SteelBlueText
import com.example.util.MoneyFormatter

@Composable
fun ActivityScreen(
    state: MoneyUiState,
    onSearchQueryChange: (String) -> Unit,
    onTypeFilterChange: (TransactionType?) -> Unit,
    onClearAccountFilter: () -> Unit,
    onShiftMonth: (Int) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onAddTransaction: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onNavigateBack)

    val grouped = remember(state.filteredTransactions) {
        state.filteredTransactions.groupBy { MoneyFormatter.formatDayHeader(it.entity.timestampMillis) }
    }
    val activeAccountName = remember(state.accountFilterId, state.accounts) {
        state.accounts.firstOrNull { it.entity.id == state.accountFilterId }?.entity?.name
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("activity_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "month_bar") {
            MonthSwitcherBar(
                monthLabel = state.selectedMonthLabel,
                onPreviousMonth = { onShiftMonth(-1) },
                onNextMonth = { onShiftMonth(1) },
            )
        }

        item(key = "search_bar") {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("activity_search_input"),
                placeholder = {
                    Text(
                        text = "Search merchant, category, or note",
                        color = SteelBlueText,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = SteelBlueText,
                    )
                },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = SteelBlueText,
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MidnightSurface,
                    unfocusedContainerColor = MidnightSurface,
                    focusedBorderColor = ElectricCobalt,
                    unfocusedBorderColor = HairlineBlue,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        }

        item(key = "filter_chips") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    TypeChip(
                        label = "All",
                        selected = state.typeFilter == null,
                        onClick = { onTypeFilterChange(null) },
                        testTag = "filter_all_chip",
                    )
                }
                items(TransactionType.entries) { type ->
                    TypeChip(
                        label = type.label,
                        selected = state.typeFilter == type,
                        onClick = {
                            onTypeFilterChange(if (state.typeFilter == type) null else type)
                        },
                        testTag = "filter_${type.name.lowercase()}_chip",
                    )
                }
                if (activeAccountName != null) {
                    item {
                        FilterChip(
                            selected = true,
                            onClick = onClearAccountFilter,
                            label = { Text("Wallet: $activeAccountName") },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear wallet filter",
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepCobaltContainer,
                                selectedLabelColor = IceCyan,
                                selectedTrailingIconColor = IceCyan,
                            ),
                            modifier = Modifier.height(40.dp),
                        )
                    }
                }
            }
        }

        item(key = "month_summary_strip") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = DeepSlateBlue,
                border = BorderStroke(1.dp, HairlineBlue),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    SummaryMetric(
                        label = "Inflow",
                        value = MoneyFormatter.formatCents(
                            state.monthlyIncomeCents,
                            state.currency,
                            includePlusSign = true,
                            masked = state.hideBalances,
                        ),
                        color = IncomeEmerald,
                    )
                    SummaryMetric(
                        label = "Outflow",
                        value = MoneyFormatter.formatCents(
                            -state.monthlyExpenseCents,
                            state.currency,
                            masked = state.hideBalances,
                        ),
                        color = ExpenseCoral,
                    )
                    SummaryMetric(
                        label = "Net",
                        value = MoneyFormatter.formatCents(
                            state.monthlyNetCashflowCents,
                            state.currency,
                            includePlusSign = state.monthlyNetCashflowCents > 0,
                            masked = state.hideBalances,
                        ),
                        color = if (state.monthlyNetCashflowCents >= 0) IceCyan else ExpenseCoral,
                    )
                }
            }
        }

        if (grouped.isEmpty()) {
            item(key = "empty_activity") {
                EmptyVaultState(
                    icon = Icons.Rounded.SearchOff,
                    title = "No matching entries",
                    subtitle = "Try another month or filter, or add a new transaction to this period.",
                    ctaLabel = "Add Entry",
                    onCtaClick = onAddTransaction,
                )
            }
        } else {
            grouped.forEach { (dayLabel, itemsForDay) ->
                item(key = "header_$dayLabel") {
                    Text(
                        text = dayLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = SteelBlueText,
                        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
                    )
                }
                items(itemsForDay, key = { it.entity.id }) { tx ->
                    TransactionRowCard(
                        item = tx,
                        currency = state.currency,
                        hideBalances = state.hideBalances,
                        onClick = { onEditTransaction(tx.entity) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TypeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = label, style = MaterialTheme.typography.labelLarge) },
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = AbyssalNavy,
            labelColor = SteelBlueText,
            selectedContainerColor = ElectricCobalt,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = HairlineBlue,
            selectedBorderColor = ElectricCobalt,
        ),
        modifier = Modifier
            .height(40.dp)
            .testTag(testTag),
    )
}

@Composable
private fun SummaryMetric(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SteelBlueText,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = color,
        )
    }
}
