package com.example.ui.sheets

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.CurrencyOption
import com.example.data.TransactionType
import com.example.messages.MessageNotificationListenerService
import com.example.ui.AccountUiModel
import com.example.ui.theme.AbyssalNavy
import com.example.ui.theme.CrispIce
import com.example.ui.theme.DeepCobaltContainer
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepSlateBlue
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.HairlineBlue
import com.example.ui.theme.IceCyan
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.IncomeEmeraldContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MutedBlueSlate
import com.example.ui.theme.SteelBlueText
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.util.KenyanMessageParser
import com.example.util.MoneyFormatter
import com.example.util.ParsedMessageTransaction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageImportSheet(
    initialMessage: String,
    accounts: List<AccountUiModel>,
    currency: CurrencyOption,
    autoUpdateEnabled: Boolean,
    autoImportAccountId: Long?,
    existingReferenceCodes: Set<String>,
    onToggleAutoUpdate: (Boolean) -> Unit,
    onSelectAutoImportAccount: (Long?) -> Unit,
    onImportMessages: (items: List<ParsedMessageTransaction>, targetAccountId: Long?) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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

    var rawText by remember(initialMessage) { mutableStateOf(initialMessage) }
    var selectedTargetAccountId by remember(autoImportAccountId) { mutableStateOf(autoImportAccountId) }

    val parsedItems = remember(rawText) { KenyanMessageParser.parseBatch(rawText) }
    val newItems = remember(parsedItems, existingReferenceCodes) {
        parsedItems.filter { it.referenceCode !in existingReferenceCodes }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurface,
        contentColor = CrispIce,
        modifier = Modifier.testTag("message_import_sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                        contentDescription = null,
                        tint = IceCyan,
                    )
                }
                Column {
                    Text(
                        text = "Auto-Update from Messages",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = CrispIce,
                    )
                    Text(
                        text = "Capture M-Pesa, Airtel Money, T-Kash & bank alerts",
                        style = MaterialTheme.typography.bodySmall,
                        color = SteelBlueText,
                    )
                }
            }

            // Real-time Notification Listener status card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = DeepSlateBlue,
                border = BorderStroke(
                    1.dp,
                    if (listenerEnabled && autoUpdateEnabled) {
                        IncomeEmerald.copy(alpha = 0.45f)
                    } else {
                        HairlineBlue
                    },
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = if (listenerEnabled && autoUpdateEnabled) IncomeEmerald else IceCyan,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    listenerEnabled && autoUpdateEnabled -> "Live Message Capture Active"
                                    listenerEnabled -> "Live Message Capture Paused"
                                    else -> "Enable Automatic Capture"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = CrispIce,
                            )
                            Text(
                                text = "Reads incoming transaction notifications on-device with zero SMS permissions.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SteelBlueText,
                            )
                        }
                        Switch(
                            checked = autoUpdateEnabled,
                            onCheckedChange = onToggleAutoUpdate,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CrispIce,
                                checkedTrackColor = ElectricCobalt,
                                uncheckedTrackColor = AbyssalNavy,
                            ),
                            modifier = Modifier.testTag("auto_update_switch"),
                        )
                    }

                    if (!listenerEnabled) {
                        OutlinedButton(
                            onClick = {
                                MessageNotificationListenerService.openNotificationAccessSettings(context)
                            },
                            border = BorderStroke(1.dp, IceCyan.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("grant_notification_access_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = IceCyan,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Grant Notification Access",
                                color = IceCyan,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    if (accounts.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Default Wallet for Auto-Captured Messages",
                                style = MaterialTheme.typography.labelMedium,
                                color = SteelBlueText,
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item(key = "auto_match") {
                                    FilterChip(
                                        selected = selectedTargetAccountId == null,
                                        onClick = {
                                            selectedTargetAccountId = null
                                            onSelectAutoImportAccount(null)
                                        },
                                        label = { Text("Auto-match") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DeepCobaltContainer,
                                            selectedLabelColor = IceCyan,
                                            containerColor = AbyssalNavy,
                                            labelColor = SteelBlueText,
                                        ),
                                    )
                                }
                                items(accounts, key = { it.entity.id }) { acct ->
                                    FilterChip(
                                        selected = selectedTargetAccountId == acct.entity.id,
                                        onClick = {
                                            selectedTargetAccountId = acct.entity.id
                                            onSelectAutoImportAccount(acct.entity.id)
                                        },
                                        label = { Text(acct.entity.name) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DeepCobaltContainer,
                                            selectedLabelColor = IceCyan,
                                            containerColor = AbyssalNavy,
                                            labelColor = SteelBlueText,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Paste / Share Message section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Paste or Share SMS",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrispIce,
                )
                TextButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        val clipText = clipboard?.primaryClip?.getItemAt(0)
                            ?.coerceToText(context)?.toString().orEmpty()
                        if (clipText.isNotBlank()) {
                            rawText = clipText
                        }
                    },
                    modifier = Modifier.testTag("paste_clipboard_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentPaste,
                        contentDescription = null,
                        tint = IceCyan,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Paste Clipboard", color = IceCyan)
                }
            }

            OutlinedTextField(
                value = rawText,
                onValueChange = { rawText = it },
                placeholder = {
                    Text(
                        text = "Paste one or more M-Pesa, Airtel Money, or bank messages here...",
                        color = MutedBlueSlate,
                    )
                },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = AbyssalNavy,
                    unfocusedContainerColor = DeepSlateBlue,
                    focusedBorderColor = ElectricCobalt,
                    unfocusedBorderColor = HairlineBlue,
                    focusedTextColor = CrispIce,
                    unfocusedTextColor = CrispIce,
                    cursorColor = IceCyan,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("message_paste_input"),
            )

            if (rawText.isNotBlank()) {
                if (parsedItems.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = WarningAmberContainer,
                        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sms,
                                contentDescription = null,
                                tint = WarningAmber,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "No KES/Ksh mobile money transaction detected yet. Ensure the message includes an amount (e.g. Ksh1,500.00) and confirmation text.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrispIce,
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Detected Entries (${parsedItems.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = IceCyan,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        parsedItems.forEach { item ->
                            val isDuplicate = item.referenceCode in existingReferenceCodes
                            ParsedMessagePreviewCard(
                                item = item,
                                currency = currency,
                                isDuplicate = isDuplicate,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, HairlineBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Text("Close", color = SteelBlueText)
                }
                Button(
                    onClick = { onImportMessages(newItems, selectedTargetAccountId) },
                    enabled = newItems.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCobalt,
                        contentColor = CrispIce,
                        disabledContainerColor = DeepSlateBlue,
                        disabledContentColor = MutedBlueSlate,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.6f)
                        .heightIn(min = 48.dp)
                        .testTag("import_parsed_messages_button"),
                ) {
                    Text(
                        text = if (newItems.isEmpty()) {
                            "Nothing New to Import"
                        } else if (newItems.size == 1) {
                            "Import Transaction"
                        } else {
                            "Import ${newItems.size} Entries"
                        },
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ParsedMessagePreviewCard(
    item: ParsedMessageTransaction,
    currency: CurrencyOption,
    isDuplicate: Boolean,
) {
    val isIncome = item.type == TransactionType.INCOME
    val amountColor = if (isIncome) IncomeEmerald else ExpenseCoral
    val signedPrefix = if (isIncome) "+" else "-"

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AbyssalNavy,
        border = BorderStroke(
            1.dp,
            if (isDuplicate) HairlineBlue else ElectricCobalt.copy(alpha = 0.4f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = CrispIce,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = buildString {
                        append(item.category.label)
                        if (item.phoneNumber.isNotBlank()) {
                            append(" · ")
                            append(item.phoneNumber)
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = SteelBlueText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (isDuplicate) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = IncomeEmerald,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Already logged (${item.referenceCode})",
                            style = MaterialTheme.typography.labelSmall,
                            color = IncomeEmerald,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isIncome) IncomeEmeraldContainer else DeepCyanContainer,
            ) {
                Text(
                    text = "$signedPrefix${MoneyFormatter.formatCents(item.amountCents, currency)}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = amountColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}
