package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AccountEntity
import com.example.data.KenyanNumberEntity
import com.example.ui.AccountUiModel
import com.example.ui.MoneyUiState
import com.example.ui.components.KenyanNumbersCard
import com.example.ui.theme.AbyssalNavy
import com.example.ui.theme.DeepSlateBlue
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.HairlineBlue
import com.example.ui.theme.IceCyan
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.SteelBlueText
import com.example.util.MoneyFormatter
import com.example.util.icon

@Composable
fun WalletsScreen(
    state: MoneyUiState,
    onOpenAccountSheet: (AccountEntity?) -> Unit,
    onEditKenyanNumber: (slotIndex: Int, existing: KenyanNumberEntity?) -> Unit,
    onOpenCurrencyPicker: () -> Unit,
    onToggleHideBalances: () -> Unit,
    onTogglePublicLedger: () -> Unit,
    onSharePublicSummary: () -> Unit,
    onOpenMessageImport: () -> Unit,
    onResetAllData: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onNavigateBack)
    var showResetConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("wallets_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "net_worth_card") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MidnightSurface,
                border = BorderStroke(1.dp, ElectricCobalt.copy(alpha = 0.35f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                ) {
                    Text(
                        text = "Net Worth Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = MoneyFormatter.formatCents(
                            cents = state.totalNetBalanceCents,
                            currency = state.currency,
                            masked = state.hideBalances,
                        ),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = IceCyan,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = DeepSlateBlue,
                            border = BorderStroke(1.dp, HairlineBlue),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Assets",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SteelBlueText,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = MoneyFormatter.formatCents(
                                        cents = state.totalAssetsCents,
                                        currency = state.currency,
                                        masked = state.hideBalances,
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = IncomeEmerald,
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = DeepSlateBlue,
                            border = BorderStroke(1.dp, HairlineBlue),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Credit / Debt",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SteelBlueText,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = MoneyFormatter.formatCents(
                                        cents = state.totalLiabilitiesCents,
                                        currency = state.currency,
                                        masked = state.hideBalances,
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ExpenseCoral,
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "kenyan_numbers_wallets") {
            KenyanNumbersCard(
                numbers = state.kenyanNumbers,
                onSlotClick = onEditKenyanNumber,
            )
        }

        item(key = "accounts_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Your Wallets (${state.accounts.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                TextButton(
                    onClick = { onOpenAccountSheet(null) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("wallets_add_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = IceCyan,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "New Wallet",
                        style = MaterialTheme.typography.labelLarge,
                        color = IceCyan,
                    )
                }
            }
        }

        items(state.accounts, key = { it.entity.id }) { model ->
            WalletDetailRow(
                model = model,
                state = state,
                onEdit = { onOpenAccountSheet(model.entity) },
            )
        }

        item(key = "preferences_header") {
            Text(
                text = "Public Access & Preferences",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        item(key = "auto_update_messages_row") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenMessageImport)
                    .testTag("wallets_auto_update_row"),
                shape = RoundedCornerShape(18.dp),
                color = MidnightSurface,
                border = BorderStroke(1.dp, HairlineBlue),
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
                            .background(AbyssalNavy),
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
                            text = if (state.autoUpdateFromMessages) {
                                "M-Pesa, Airtel & bank alert listener ON · Tap to import SMS"
                            } else {
                                "Automatic message capture paused · Tap to configure"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = SteelBlueText,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = SteelBlueText,
                    )
                }
            }
        }

        item(key = "public_ledger_row") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onTogglePublicLedger)
                    .testTag("public_ledger_toggle_row"),
                shape = RoundedCornerShape(18.dp),
                color = MidnightSurface,
                border = BorderStroke(1.dp, HairlineBlue),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AbyssalNavy),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = "Public ledger mode",
                            tint = IceCyan,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Public Ledger Mode",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Open access & shareable Kenyan numbers summary",
                            style = MaterialTheme.typography.bodySmall,
                            color = SteelBlueText,
                        )
                    }
                    Switch(
                        checked = state.isPublicLedger,
                        onCheckedChange = { onTogglePublicLedger() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = ElectricCobalt,
                            uncheckedTrackColor = AbyssalNavy,
                        ),
                    )
                }
            }
        }

        if (state.isPublicLedger) {
            item(key = "share_public_summary_row") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onSharePublicSummary)
                        .testTag("wallets_share_public_row"),
                    shape = RoundedCornerShape(18.dp),
                    color = MidnightSurface,
                    border = BorderStroke(1.dp, IceCyan.copy(alpha = 0.35f)),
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
                                .background(IceCyan.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share public summary",
                                tint = IceCyan,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Share Public Summary",
                                style = MaterialTheme.typography.titleSmall,
                                color = IceCyan,
                            )
                            Text(
                                text = "Export balances and public +254 numbers",
                                style = MaterialTheme.typography.bodySmall,
                                color = SteelBlueText,
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = IceCyan,
                        )
                    }
                }
            }
        }

        item(key = "currency_row") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenCurrencyPicker)
                    .testTag("currency_preference_row"),
                shape = RoundedCornerShape(18.dp),
                color = MidnightSurface,
                border = BorderStroke(1.dp, HairlineBlue),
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
                            .background(AbyssalNavy),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CurrencyExchange,
                            contentDescription = "Currency",
                            tint = IceCyan,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Display Currency",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${state.currency.code} (${state.currency.symbol}) · ${state.currency.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SteelBlueText,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = SteelBlueText,
                    )
                }
            }
        }

        item(key = "privacy_row") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onToggleHideBalances)
                    .testTag("privacy_preference_row"),
                shape = RoundedCornerShape(18.dp),
                color = MidnightSurface,
                border = BorderStroke(1.dp, HairlineBlue),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AbyssalNavy),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VisibilityOff,
                            contentDescription = "Hide balances",
                            tint = ElectricCobalt,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mask Balances",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Hide monetary amounts across dashboard",
                            style = MaterialTheme.typography.bodySmall,
                            color = SteelBlueText,
                        )
                    }
                    Switch(
                        checked = state.hideBalances,
                        onCheckedChange = { onToggleHideBalances() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = ElectricCobalt,
                            uncheckedTrackColor = AbyssalNavy,
                        ),
                    )
                }
            }
        }

        item(key = "reset_data_row") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { showResetConfirm = true }
                    .testTag("reset_ledger_row"),
                shape = RoundedCornerShape(18.dp),
                color = MidnightSurface,
                border = BorderStroke(1.dp, ExpenseCoral.copy(alpha = 0.35f)),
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
                            .background(ExpenseCoral.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Reset ledger",
                            tint = ExpenseCoral,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Reset Local Ledger",
                            style = MaterialTheme.typography.titleSmall,
                            color = ExpenseCoral,
                        )
                        Text(
                            text = "Clear all transactions, budgets, Kenyan numbers, and extra wallets",
                            style = MaterialTheme.typography.bodySmall,
                            color = SteelBlueText,
                        )
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = DeepSlateBlue,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = SteelBlueText,
            title = { Text("Reset BlueVault Ledger?") },
            text = {
                Text("This permanently clears all transactions, category budgets, Kenyan numbers, and custom wallets on this device.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetAllData()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = ExpenseCoral),
                ) {
                    Text("Reset All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = IceCyan)
                }
            },
        )
    }
}

@Composable
private fun WalletDetailRow(
    model: AccountUiModel,
    state: MoneyUiState,
    onEdit: () -> Unit,
) {
    val accent = Color(model.entity.accentColorHex)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onEdit)
            .testTag("wallet_detail_${model.entity.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MidnightSurface,
        border = BorderStroke(1.dp, HairlineBlue),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = model.entity.type.icon(),
                    contentDescription = model.entity.type.label,
                    tint = accent,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = model.entity.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${model.entity.type.label} · ${model.transactionCount} entries",
                    style = MaterialTheme.typography.bodySmall,
                    color = SteelBlueText,
                )
            }
            Text(
                text = MoneyFormatter.formatCents(
                    cents = model.currentBalanceCents,
                    currency = state.currency,
                    masked = state.hideBalances,
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            IconButton(
                onClick = onEdit,
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit wallet",
                    tint = SteelBlueText,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
