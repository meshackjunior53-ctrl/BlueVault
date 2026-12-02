package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BudgetEntity
import com.example.data.CurrencyOption
import com.example.ui.BudgetProgressUi
import com.example.ui.CategorySpendUi
import com.example.ui.MoneyUiState
import com.example.ui.components.EmptyVaultState
import com.example.ui.components.MonthSwitcherBar
import com.example.ui.components.SpendingDonutChart
import com.example.ui.components.WeeklyCashflowChart
import com.example.ui.theme.AbyssalNavy
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.ExpenseCoralContainer
import com.example.ui.theme.HairlineBlue
import com.example.ui.theme.IceCyan
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.SteelBlueText
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.util.MoneyFormatter
import com.example.util.accentColor
import com.example.util.icon
import kotlin.math.roundToInt

@Composable
fun InsightsScreen(
    state: MoneyUiState,
    onShiftMonth: (Int) -> Unit,
    onOpenBudgetSheet: (BudgetEntity?) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onNavigateBack)

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .testTag("insights_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "insights_month_bar") {
            MonthSwitcherBar(
                monthLabel = state.selectedMonthLabel,
                onPreviousMonth = { onShiftMonth(-1) },
                onNextMonth = { onShiftMonth(1) },
            )
        }

        item(key = "spending_donut_card") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MidnightSurface,
                border = BorderStroke(1.dp, HairlineBlue),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Spending Breakdown",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${state.categorySpending.size} categories",
                            style = MaterialTheme.typography.labelMedium,
                            color = SteelBlueText,
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (state.categorySpending.isEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.PieChart,
                            contentDescription = null,
                            tint = ElectricCobalt.copy(alpha = 0.65f),
                            modifier = Modifier.size(44.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No expenses logged for ${state.selectedMonthLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SteelBlueText,
                        )
                    } else {
                        SpendingDonutChart(
                            categories = state.categorySpending,
                            totalExpenseCents = state.monthlyExpenseCents,
                            currency = state.currency,
                            hideBalances = state.hideBalances,
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            state.categorySpending.forEach { catSpend ->
                                CategorySpendRow(
                                    item = catSpend,
                                    currency = state.currency,
                                    hideBalances = state.hideBalances,
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "weekly_cashflow_card") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MidnightSurface,
                border = BorderStroke(1.dp, HairlineBlue),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                ) {
                    Text(
                        text = "7-Day Cashflow Pulse",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    WeeklyCashflowChart(points = state.dailyCashflow)
                }
            }
        }

        item(key = "budgets_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Monthly Category Budgets",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                TextButton(
                    onClick = { onOpenBudgetSheet(null) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("add_budget_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = IceCyan,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Set Budget",
                        style = MaterialTheme.typography.labelLarge,
                        color = IceCyan,
                    )
                }
            }
        }

        if (state.budgets.isEmpty()) {
            item(key = "empty_budgets") {
                EmptyVaultState(
                    icon = Icons.Rounded.TrackChanges,
                    title = stringResource(id = R.string.empty_budgets_title),
                    subtitle = stringResource(id = R.string.empty_budgets_subtitle),
                    ctaLabel = "Create First Budget",
                    onCtaClick = { onOpenBudgetSheet(null) },
                )
            }
        } else {
            items(state.budgets, key = { it.entity.id }) { budgetModel ->
                BudgetProgressCard(
                    model = budgetModel,
                    currency = state.currency,
                    hideBalances = state.hideBalances,
                    onClick = { onOpenBudgetSheet(budgetModel.entity) },
                )
            }
        }
    }
}

@Composable
private fun CategorySpendRow(
    item: CategorySpendUi,
    currency: CurrencyOption,
    hideBalances: Boolean,
) {
    val accent = item.category.accentColor()
    val pct = (item.sharePercent * 100f).roundToInt()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(accent),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Icon(
            imageVector = item.category.icon(),
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = item.category.label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "$pct%",
            style = MaterialTheme.typography.labelMedium,
            color = SteelBlueText,
            modifier = Modifier.padding(end = 10.dp),
        )
        Text(
            text = MoneyFormatter.formatCents(
                cents = item.spentCents,
                currency = currency,
                masked = hideBalances,
            ),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun BudgetProgressCard(
    model: BudgetProgressUi,
    currency: CurrencyOption,
    hideBalances: Boolean,
    onClick: () -> Unit,
) {
    val isOver = model.progress > 1f
    val isWarning = !isOver && model.progress >= 0.8f
    val barColor = when {
        isOver -> ExpenseCoral
        isWarning -> WarningAmber
        else -> ElectricCobalt
    }
    val animatedProgress by animateFloatAsState(
        targetValue = model.progress.coerceIn(0f, 1f),
        animationSpec = tween(550),
        label = "budget_progress",
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("budget_card_${model.entity.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MidnightSurface,
        border = BorderStroke(
            1.dp,
            if (isOver) ExpenseCoral.copy(alpha = 0.5f) else HairlineBlue,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(model.entity.category.accentColor().copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = model.entity.category.icon(),
                            contentDescription = model.entity.category.label,
                            tint = model.entity.category.accentColor(),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = model.entity.category.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (isOver) {
                                "Over by ${MoneyFormatter.formatCents(-model.remainingCents, currency, masked = hideBalances)}"
                            } else {
                                "${MoneyFormatter.formatCents(model.remainingCents, currency, masked = hideBalances)} left"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isOver) ExpenseCoral else SteelBlueText,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = when {
                        isOver -> ExpenseCoralContainer
                        isWarning -> WarningAmberContainer
                        else -> AbyssalNavy
                    },
                ) {
                    Text(
                        text = "${(model.progress * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isOver -> ExpenseCoral
                            isWarning -> WarningAmber
                            else -> IncomeEmerald
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = barColor,
                trackColor = AbyssalNavy,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${MoneyFormatter.formatCents(model.spentCents, currency, masked = hideBalances)} spent",
                    style = MaterialTheme.typography.labelMedium,
                    color = SteelBlueText,
                )
                Text(
                    text = "Limit ${MoneyFormatter.formatCents(model.entity.monthlyLimitCents, currency, masked = hideBalances)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SteelBlueText,
                )
            }
        }
    }
}
