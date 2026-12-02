package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CurrencyOption
import com.example.data.KenyanNumberEntity
import com.example.data.MoneyRepository
import com.example.data.TransactionType
import com.example.ui.TransactionUiModel
import com.example.ui.theme.AbyssalNavy
import com.example.ui.theme.DeepCobaltContainer
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepSlateBlue
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.ExpenseCoralContainer
import com.example.ui.theme.HairlineBlue
import com.example.ui.theme.IceCyan
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.IncomeEmeraldContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SteelBlueText
import com.example.ui.theme.TransferCyan
import com.example.util.MoneyFormatter
import com.example.util.accentColor
import com.example.util.icon

@Composable
fun VaultHeroCard(
    totalBalanceCents: Long,
    monthlyIncomeCents: Long,
    monthlyExpenseCents: Long,
    savingsRatePercent: Int,
    monthLabel: String,
    currency: CurrencyOption,
    hideBalances: Boolean,
    isPublicLedger: Boolean,
    onToggleHideBalances: () -> Unit,
    onSharePublicSummary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("vault_hero_card"),
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.dp, ElectricCobalt.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(containerColor = MidnightSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_vault_bg),
                contentDescription = stringResource(id = R.string.cd_vault_bg),
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
                alpha = 0.55f,
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                ObsidianVoid.copy(alpha = 0.88f),
                                MidnightSurface.copy(alpha = 0.65f),
                                DeepCobaltContainer.copy(alpha = 0.50f),
                            )
                        )
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(id = R.string.total_net_balance),
                                style = MaterialTheme.typography.labelLarge,
                                color = SteelBlueText,
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isPublicLedger) DeepCyanContainer.copy(alpha = 0.85f)
                                else AbyssalNavy.copy(alpha = 0.85f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isPublicLedger) IceCyan.copy(alpha = 0.45f) else HairlineBlue,
                                ),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = if (isPublicLedger) Icons.Rounded.Public else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = if (isPublicLedger) IceCyan else SteelBlueText,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isPublicLedger) "Public" else "Private",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isPublicLedger) IceCyan else SteelBlueText,
                                    )
                                }
                            }
                        }
                        Text(
                            text = monthLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = IceCyan.copy(alpha = 0.85f),
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isPublicLedger) {
                            IconButton(
                                onClick = onSharePublicSummary,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("share_public_ledger_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "Share public ledger",
                                    tint = IceCyan,
                                )
                            }
                        }

                        IconButton(
                            onClick = onToggleHideBalances,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("toggle_hide_balance_button"),
                        ) {
                            Icon(
                                imageVector = if (hideBalances) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = stringResource(id = R.string.toggle_balance_visibility),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = MoneyFormatter.formatCents(
                            cents = totalBalanceCents,
                            currency = currency,
                            masked = hideBalances,
                        ),
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .testTag("total_balance_text"),
                    )

                    if (monthlyIncomeCents > 0L) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (savingsRatePercent >= 0) IncomeEmeraldContainer.copy(alpha = 0.85f)
                            else ExpenseCoralContainer.copy(alpha = 0.85f),
                            border = BorderStroke(
                                1.dp,
                                if (savingsRatePercent >= 0) IncomeEmerald.copy(alpha = 0.35f)
                                else ExpenseCoral.copy(alpha = 0.35f),
                            ),
                        ) {
                            Text(
                                text = "${if (savingsRatePercent >= 0) "+" else ""}$savingsRatePercent% saved",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (savingsRatePercent >= 0) IncomeEmerald else ExpenseCoral,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CashflowPill(
                        label = stringResource(id = R.string.monthly_income),
                        amountText = MoneyFormatter.formatCents(
                            cents = monthlyIncomeCents,
                            currency = currency,
                            includePlusSign = true,
                            masked = hideBalances,
                        ),
                        accent = IncomeEmerald,
                        containerColor = ObsidianVoid.copy(alpha = 0.72f),
                        icon = Icons.Rounded.ArrowDownward,
                        modifier = Modifier.weight(1f),
                    )
                    CashflowPill(
                        label = stringResource(id = R.string.monthly_expense),
                        amountText = MoneyFormatter.formatCents(
                            cents = -monthlyExpenseCents,
                            currency = currency,
                            masked = hideBalances,
                        ),
                        accent = ExpenseCoral,
                        containerColor = ObsidianVoid.copy(alpha = 0.72f),
                        icon = Icons.Rounded.ArrowUpward,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
fun KenyanNumbersCard(
    numbers: List<KenyanNumberEntity>,
    onSlotClick: (slotIndex: Int, existing: KenyanNumberEntity?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bySlot = numbers.associateBy { it.slotIndex }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("kenyan_numbers_card"),
        shape = RoundedCornerShape(22.dp),
        color = MidnightSurface,
        border = BorderStroke(1.dp, HairlineBlue),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Kenyan Numbers (+254)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Accommodates up to 3 public Kenyan mobile money lines",
                        style = MaterialTheme.typography.bodySmall,
                        color = SteelBlueText,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = DeepCobaltContainer,
                ) {
                    Text(
                        text = "${numbers.size}/3",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = IceCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            for (slot in 1..MoneyRepository.MAX_KENYAN_NUMBERS) {
                val item = bySlot[slot]
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSlotClick(slot, item) }
                        .testTag("kenyan_number_slot_$slot"),
                    shape = RoundedCornerShape(16.dp),
                    color = if (item != null) DeepSlateBlue else DeepSlateBlue.copy(alpha = 0.45f),
                    border = BorderStroke(
                        1.dp,
                        if (item != null) ElectricCobalt.copy(alpha = 0.4f) else HairlineBlue,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (item != null) ElectricCobalt.copy(alpha = 0.16f)
                                    else AbyssalNavy
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (item != null) Icons.Rounded.PhoneAndroid else Icons.Rounded.Add,
                                contentDescription = if (item != null) "Kenyan number slot $slot" else "Add Kenyan number $slot",
                                tint = if (item != null) IceCyan else SteelBlueText,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        if (item != null) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = item.phoneNumber,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (item.isPublic) DeepCyanContainer else AbyssalNavy,
                                    ) {
                                        Text(
                                            text = if (item.isPublic) "Public" else "Hidden",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (item.isPublic) IceCyan else SteelBlueText,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = "${item.label} · ${MoneyFormatter.detectKenyanNetwork(item.phoneNumber)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SteelBlueText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit Kenyan number $slot",
                                tint = SteelBlueText,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Number Slot $slot",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SteelBlueText,
                                )
                                Text(
                                    text = "Tap to add +254 7XX XXX XXX",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SteelBlueText.copy(alpha = 0.75f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CashflowPill(
    label: String,
    amountText: String,
    accent: Color,
    containerColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, HairlineBlue.copy(alpha = 0.8f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = SteelBlueText,
                )
                Text(
                    text = amountText,
                    style = MaterialTheme.typography.titleSmall,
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
fun QuickActionRow(
    onAddExpense: () -> Unit,
    onAddIncome: () -> Unit,
    onAddTransfer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        QuickActionChip(
            label = stringResource(id = R.string.action_add_expense),
            icon = Icons.Rounded.ArrowUpward,
            accent = ExpenseCoral,
            onClick = onAddExpense,
            testTag = "quick_add_expense_button",
            modifier = Modifier.weight(1f),
        )
        QuickActionChip(
            label = stringResource(id = R.string.action_add_income),
            icon = Icons.Rounded.ArrowDownward,
            accent = IncomeEmerald,
            onClick = onAddIncome,
            testTag = "quick_add_income_button",
            modifier = Modifier.weight(1f),
        )
        QuickActionChip(
            label = stringResource(id = R.string.action_transfer),
            icon = Icons.Rounded.SwapHoriz,
            accent = TransferCyan,
            onClick = onAddTransfer,
            testTag = "quick_add_transfer_button",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun QuickActionChip(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = DeepSlateBlue,
        border = BorderStroke(1.dp, HairlineBlue),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(15.dp),
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun TransactionRowCard(
    item: TransactionUiModel,
    currency: CurrencyOption,
    hideBalances: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tx = item.entity
    val isTransfer = tx.type == TransactionType.TRANSFER
    val catColor = if (isTransfer) TransferCyan else tx.category.accentColor()
    val amountColor = when (tx.type) {
        TransactionType.INCOME -> IncomeEmerald
        TransactionType.EXPENSE -> ExpenseCoral
        TransactionType.TRANSFER -> TransferCyan
    }
    val signedCents = when (tx.type) {
        TransactionType.INCOME -> tx.amountCents
        TransactionType.EXPENSE -> -tx.amountCents
        TransactionType.TRANSFER -> tx.amountCents
    }
    val subtitle = if (isTransfer && item.targetAccountName != null) {
        "${item.accountName} → ${item.targetAccountName}"
    } else {
        "${tx.category.label} · ${item.accountName}"
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("transaction_item_${tx.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MidnightSurface,
        border = BorderStroke(1.dp, HairlineBlue.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(catColor.copy(alpha = 0.15f))
                    .border(1.dp, catColor.copy(alpha = 0.28f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isTransfer) Icons.Rounded.SwapHoriz else tx.category.icon(),
                    contentDescription = tx.category.label,
                    tint = catColor,
                    modifier = Modifier.size(21.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.title.ifBlank { tx.category.label },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SteelBlueText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (tx.phoneNumber.isNotBlank()) {
                    Text(
                        text = tx.phoneNumber,
                        style = MaterialTheme.typography.labelSmall,
                        color = IceCyan.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (tx.note.isNotBlank()) {
                    Text(
                        text = tx.note,
                        style = MaterialTheme.typography.labelSmall,
                        color = SteelBlueText.copy(alpha = 0.75f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = MoneyFormatter.formatCents(
                        cents = signedCents,
                        currency = currency,
                        includePlusSign = tx.type == TransactionType.INCOME,
                        masked = hideBalances,
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = amountColor,
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = MoneyFormatter.formatShortDateTime(tx.timestampMillis),
                    style = MaterialTheme.typography.labelSmall,
                    color = SteelBlueText,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun MonthSwitcherBar(
    monthLabel: String,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = DeepSlateBlue,
        border = BorderStroke(1.dp, HairlineBlue),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = onPreviousMonth,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("previous_month_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Previous month",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }

            Text(
                text = monthLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            IconButton(
                onClick = onNextMonth,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("next_month_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Next month",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
fun EmptyVaultState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    ctaLabel: String? = null,
    onCtaClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MidnightSurface,
        border = BorderStroke(1.dp, HairlineBlue),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(AbyssalNavy)
                    .border(1.dp, ElectricCobalt.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = IceCyan,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = SteelBlueText,
            )
            if (ctaLabel != null && onCtaClick != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onCtaClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCobalt,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("empty_state_cta_button"),
                ) {
                    Text(text = ctaLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
