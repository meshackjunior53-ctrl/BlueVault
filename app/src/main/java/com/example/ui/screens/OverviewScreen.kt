package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.AccountEntity
import com.example.data.CurrencyOption
import com.example.data.KenyanNumberEntity
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.AccountUiModel
import com.example.ui.MoneyUiState
import com.example.ui.components.EmptyVaultState
import com.example.ui.components.KenyanNumbersCard
import com.example.ui.components.QuickActionRow
import com.example.ui.components.TransactionRowCard
import com.example.ui.components.VaultHeroCard
import com.example.messages.MessageNotificationListenerService
import com.example.ui.theme.AbyssalNavy
import com.example.ui.theme.DeepCobaltContainer
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepSlateBlue
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.HairlineBlue
import com.example.ui.theme.IceCyan
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.IncomeEmeraldContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.SteelBlueText
import com.example.util.MoneyFormatter
import com.example.util.icon

@Composable
fun OverviewScreen(
    state: MoneyUiState,
    onToggleHideBalances: () -> Unit,
    onSharePublicSummary: () -> Unit,
    onQuickAddTransaction: (TransactionType) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onSeeAllActivity: () -> Unit,
    onOpenAccountSheet: (AccountEntity?) -> Unit,
    onAccountClick: (Long) -> Unit,
    onEditKenyanNumber: (slotIndex: Int, existing: KenyanNumberEntity?) -> Unit,
    onOpenMessageImport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("overview_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item(key = "hero_card") {
            VaultHeroCard(
                totalBalanceCents = state.totalNetBalanceCents,
                monthlyIncomeCents = state.monthlyIncomeCents,
                monthlyExpenseCents = state.monthlyExpenseCents,
                savingsRatePercent = state.savingsRatePercent,
                monthLabel = state.selectedMonthLabel,
                currency = state.currency,
                hideBalances = state.hideBalances,
                isPublicLedger = state.isPublicLedger,
                onToggleHideBalances = onToggleHideBalances,
                onSharePublicSummary = onSharePublicSummary,
            )
        }

        item(key = "quick_actions") {
            QuickActionRow(
                onAddExpense = { onQuickAddTransaction(TransactionType.EXPENSE) },
                onAddIncome = { onQuickAddTransaction(TransactionType.INCOME) },
                onAddTransfer = { onQuickAddTransaction(TransactionType.TRANSFER) },
            )
        }

        item(key = "kenyan_numbers") {
            KenyanNumbersCard(
                numbers = state.kenyanNumbers,
                onSlotClick = onEditKenyanNumber,
            )
        }

        item(key = "auto_update_messages_card") {
            AutoUpdateMessagesCard(
                autoUpdateEnabled = state.autoUpdateFromMessages,
                onClick = onOpenMessageImport,
            )
        }

        item(key = "wallets_section") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(id = R.string.your_wallets),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    TextButton(
                        onClick = { onOpenAccountSheet(null) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("overview_add_wallet_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = IceCyan,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Add Wallet",
                            style = MaterialTheme.typography.labelLarge,
                            color = IceCyan,
                        )
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.accounts, key = { it.entity.id }) { accountModel ->
                        CompactWalletCard(
                            model = accountModel,
                            currency = state.currency,
                            hideBalances = state.hideBalances,
                            onClick = { onAccountClick(accountModel.entity.id) },
                        )
                    }
                    item(key = "new_wallet_tile") {
                        Surface(
                            modifier = Modifier
                                .width(120.dp)
                                .height(112.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onOpenAccountSheet(null) }
                                .testTag("overview_new_wallet_card"),
                            shape = RoundedCornerShape(20.dp),
                            color = DeepSlateBlue.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, HairlineBlue),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(AbyssalNavy),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Create new wallet",
                                        tint = ElectricCobalt,
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "New Wallet",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SteelBlueText,
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "recent_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = R.string.recent_activity),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (state.recentTransactions.isNotEmpty()) {
                    TextButton(
                        onClick = onSeeAllActivity,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("see_all_activity_button"),
                    ) {
                        Text(
                            text = stringResource(id = R.string.see_all),
                            style = MaterialTheme.typography.labelLarge,
                            color = IceCyan,
                        )
                    }
                }
            }
        }

        if (state.recentTransactions.isEmpty()) {
            item(key = "empty_recent") {
                EmptyVaultState(
                    icon = Icons.Rounded.ReceiptLong,
                    title = stringResource(id = R.string.empty_transactions_title),
                    subtitle = stringResource(id = R.string.empty_transactions_subtitle),
                    ctaLabel = "Log First Expense",
                    onCtaClick = { onQuickAddTransaction(TransactionType.EXPENSE) },
                )
            }
        } else {
            items(state.recentTransactions, key = { it.entity.id }) { tx ->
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

@Composable
private fun CompactWalletCard(
    model: AccountUiModel,
    currency: CurrencyOption,
    hideBalances: Boolean,
    onClick: () -> Unit,
) {
    val accent = Color(model.entity.accentColorHex)
    Surface(
        modifier = Modifier
            .width(168.dp)
            .height(112.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("overview_wallet_card_${model.entity.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MidnightSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = model.entity.type.icon(),
                        contentDescription = model.entity.type.label,
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = model.entity.type.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = SteelBlueText,
                )
            }

            Column {
                Text(
                    text = model.entity.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = MoneyFormatter.formatCents(
                        cents = model.currentBalanceCents,
                        currency = currency,
                        masked = hideBalances,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AutoUpdateMessagesCard(
    autoUpdateEnabled: Boolean,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var listenerEnabled by remember {
        mutableStateOf(MessageNotificationListenerService.isNotificationAccessEnabled(context))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                listenerEnabled = MessageNotificationListenerService.isNotificationAccessEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val isLive = listenerEnabled && autoUpdateEnabled
    val badgeText = when {
        isLive -> "Live"
        listenerEnabled -> "Paused"
        else -> "Setup"
    }
    val badgeBg = if (isLive) IncomeEmeraldContainer else DeepCyanContainer
    val badgeColor = if (isLive) IncomeEmerald else IceCyan

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("overview_auto_update_card"),
        shape = RoundedCornerShape(20.dp),
        color = MidnightSurface,
        border = BorderStroke(
            1.dp,
            if (isLive) IncomeEmerald.copy(alpha = 0.4f) else HairlineBlue,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DeepCobaltContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoMode,
                    contentDescription = "Auto-update from messages",
                    tint = IceCyan,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Auto-Update from Messages",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (isLive) {
                        "Listening for M-Pesa, Airtel & bank alerts · Tap to paste SMS"
                    } else {
                        "Enable live alert capture or paste M-Pesa messages"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = SteelBlueText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = badgeBg,
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = SteelBlueText,
            )
        }
    }
}
