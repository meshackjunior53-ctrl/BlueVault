package com.example.ui.sheets

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AccountEntity
import com.example.data.AccountType
import com.example.data.BudgetEntity
import com.example.data.CurrencyOption
import com.example.data.KenyanNumberEntity
import com.example.data.MoneyCategory
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.AccountUiModel
import com.example.ui.theme.AbyssalNavy
import com.example.ui.theme.DeepCobaltContainer
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepSlateBlue
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.HairlineBlue
import com.example.ui.theme.IceCyan
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.SteelBlueText
import com.example.ui.theme.TransferCyan
import com.example.util.MoneyFormatter
import com.example.util.accentColor
import com.example.util.icon
import java.util.Calendar

private val walletColorOptions = listOf(
    0xFF2F7BFFL,
    0xFF38BDF8L,
    0xFF2CE5A7L,
    0xFF6366F1L,
    0xFF8B5CF6L,
    0xFFF59E0BL,
    0xFFFF5C7AL,
)

private val kenyanLabelSuggestions = listOf(
    "M-Pesa Primary",
    "Airtel Money",
    "Business Line",
    "Telkom T-Kash",
    "Personal KE",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionSheet(
    initialType: TransactionType,
    existing: TransactionEntity?,
    accounts: List<AccountUiModel>,
    kenyanNumbers: List<KenyanNumberEntity>,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSave: (
        id: Long,
        title: String,
        amountCents: Long,
        type: TransactionType,
        category: MoneyCategory,
        accountId: Long,
        targetAccountId: Long?,
        note: String,
        phoneNumber: String,
        timestampMillis: Long,
    ) -> Unit,
    onDelete: (Long) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current

    var type by remember(existing, initialType) {
        mutableStateOf(existing?.type ?: initialType)
    }
    var amountText by remember(existing) {
        mutableStateOf(existing?.let { MoneyFormatter.formatInputFromCents(it.amountCents) } ?: "")
    }
    var title by remember(existing) {
        mutableStateOf(existing?.title ?: "")
    }
    var phoneInput by remember(existing) {
        mutableStateOf(existing?.phoneNumber ?: "")
    }
    var note by remember(existing) {
        mutableStateOf(existing?.note ?: "")
    }
    var category by remember(existing, initialType) {
        mutableStateOf(
            existing?.category ?: when (initialType) {
                TransactionType.INCOME -> MoneyCategory.SALARY
                else -> MoneyCategory.FOOD
            }
        )
    }
    val defaultAccountId = accounts.firstOrNull()?.entity?.id ?: 1L
    var accountId by remember(existing, accounts) {
        mutableLongStateOf(existing?.accountId ?: defaultAccountId)
    }
    var targetAccountId by remember(existing, accounts) {
        val candidate = existing?.targetAccountId
            ?: accounts.firstOrNull { it.entity.id != defaultAccountId }?.entity?.id
            ?: defaultAccountId
        mutableLongStateOf(candidate)
    }
    var timestampMillis by remember(existing) {
        mutableLongStateOf(existing?.timestampMillis ?: System.currentTimeMillis())
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val availableCategories = when (type) {
        TransactionType.INCOME -> MoneyCategory.incomeCategories
        TransactionType.EXPENSE -> MoneyCategory.expenseCategories
        TransactionType.TRANSFER -> listOf(MoneyCategory.OTHER)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (existing == null) "Log Transaction" else "Edit Transaction",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (existing != null) {
                    IconButton(
                        onClick = { onDelete(existing.id) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("delete_transaction_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete transaction",
                            tint = ExpenseCoral,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TransactionType.entries.forEach { itemType ->
                    val selected = type == itemType
                    val accent = when (itemType) {
                        TransactionType.EXPENSE -> ExpenseCoral
                        TransactionType.INCOME -> IncomeEmerald
                        TransactionType.TRANSFER -> TransferCyan
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                type = itemType
                                if (itemType == TransactionType.INCOME && !category.isIncomeCategory) {
                                    category = MoneyCategory.SALARY
                                } else if (itemType == TransactionType.EXPENSE && category.isIncomeCategory) {
                                    category = MoneyCategory.FOOD
                                }
                                errorMsg = null
                            }
                            .testTag("tx_type_${itemType.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) accent.copy(alpha = 0.18f) else DeepSlateBlue,
                        border = BorderStroke(1.dp, if (selected) accent else HairlineBlue),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = itemType.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) accent else SteelBlueText,
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                        amountText = input
                        errorMsg = null
                    }
                },
                label = { Text("Amount (${currency.code})") },
                prefix = {
                    Text(
                        text = "${currency.symbol} ",
                        style = MaterialTheme.typography.titleLarge,
                        color = IceCyan,
                    )
                },
                placeholder = { Text("0.00") },
                textStyle = MaterialTheme.typography.headlineMedium,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = sheetFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_amount_input"),
            )

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    errorMsg = null
                },
                label = { Text(if (type == TransactionType.TRANSFER) "Transfer Memo" else "Title / Merchant") },
                placeholder = {
                    Text(
                        when (type) {
                            TransactionType.EXPENSE -> "e.g., Naivas, Safaricom, Uber"
                            TransactionType.INCOME -> "e.g., M-Pesa Deposit, Salary"
                            TransactionType.TRANSFER -> "e.g., Move to Savings"
                        }
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = sheetFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_title_input"),
            )

            OutlinedTextField(
                value = phoneInput,
                onValueChange = {
                    phoneInput = it
                    errorMsg = null
                },
                label = { Text("Kenyan Number (optional)") },
                placeholder = { Text("0712 345 678 or +254 712 345 678") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.PhoneAndroid,
                        contentDescription = null,
                        tint = IceCyan,
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = sheetFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_phone_input"),
            )

            if (kenyanNumbers.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(kenyanNumbers, key = { it.id }) { kn ->
                        val selected = phoneInput == kn.phoneNumber
                        FilterChip(
                            selected = selected,
                            onClick = {
                                phoneInput = if (selected) "" else kn.phoneNumber
                                errorMsg = null
                            },
                            label = { Text("${kn.label}: ${kn.phoneNumber}") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = DeepSlateBlue,
                                labelColor = SteelBlueText,
                                selectedContainerColor = DeepCyanContainer,
                                selectedLabelColor = IceCyan,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = HairlineBlue,
                                selectedBorderColor = IceCyan,
                            ),
                            modifier = Modifier.height(38.dp),
                        )
                    }
                }
            }

            if (type != TransactionType.TRANSFER) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelLarge,
                    color = SteelBlueText,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(availableCategories) { cat ->
                        val selected = category == cat
                        val catColor = cat.accentColor()
                        FilterChip(
                            selected = selected,
                            onClick = { category = cat },
                            leadingIcon = {
                                Icon(
                                    imageVector = cat.icon(),
                                    contentDescription = null,
                                    tint = if (selected) catColor else SteelBlueText,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = { Text(cat.label) },
                            shape = RoundedCornerShape(14.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = DeepSlateBlue,
                                labelColor = SteelBlueText,
                                selectedContainerColor = catColor.copy(alpha = 0.2f),
                                selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = HairlineBlue,
                                selectedBorderColor = catColor,
                            ),
                            modifier = Modifier.height(42.dp),
                        )
                    }
                }
            }

            Text(
                text = if (type == TransactionType.TRANSFER) "From Wallet" else "Wallet",
                style = MaterialTheme.typography.labelLarge,
                color = SteelBlueText,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(accounts, key = { it.entity.id }) { acct ->
                    val selected = acct.entity.id == accountId
                    FilterChip(
                        selected = selected,
                        onClick = {
                            accountId = acct.entity.id
                            if (type == TransactionType.TRANSFER && targetAccountId == acct.entity.id) {
                                accounts.firstOrNull { it.entity.id != acct.entity.id }?.let {
                                    targetAccountId = it.entity.id
                                }
                            }
                        },
                        label = { Text(acct.entity.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = DeepSlateBlue,
                            labelColor = SteelBlueText,
                            selectedContainerColor = DeepCobaltContainer,
                            selectedLabelColor = IceCyan,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = HairlineBlue,
                            selectedBorderColor = ElectricCobalt,
                        ),
                        modifier = Modifier.height(42.dp),
                    )
                }
            }

            if (type == TransactionType.TRANSFER) {
                val otherAccounts = accounts.filter { it.entity.id != accountId }
                if (otherAccounts.isEmpty()) {
                    Text(
                        text = "Add a second wallet on the Wallets tab to transfer funds between accounts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ExpenseCoral,
                    )
                } else {
                    if (otherAccounts.none { it.entity.id == targetAccountId }) {
                        targetAccountId = otherAccounts.first().entity.id
                    }
                    Text(
                        text = "To Wallet",
                        style = MaterialTheme.typography.labelLarge,
                        color = SteelBlueText,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(otherAccounts, key = { it.entity.id }) { acct ->
                            val selected = acct.entity.id == targetAccountId
                            FilterChip(
                                selected = selected,
                                onClick = { targetAccountId = acct.entity.id },
                                label = { Text(acct.entity.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = DeepSlateBlue,
                                    labelColor = SteelBlueText,
                                    selectedContainerColor = DeepCobaltContainer,
                                    selectedLabelColor = IceCyan,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = HairlineBlue,
                                    selectedBorderColor = TransferCyan,
                                ),
                                modifier = Modifier.height(42.dp),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Date: ${MoneyFormatter.formatDayHeader(timestampMillis)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = SteelBlueText,
                )
                OutlinedButton(
                    onClick = {
                        val cal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                val updated = Calendar.getInstance().apply {
                                    timeInMillis = timestampMillis
                                    set(Calendar.YEAR, y)
                                    set(Calendar.MONTH, m)
                                    set(Calendar.DAY_OF_MONTH, d)
                                }
                                timestampMillis = updated.timeInMillis
                            },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH),
                        ).show()
                    },
                    border = BorderStroke(1.dp, HairlineBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = IceCyan,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Change Date", color = IceCyan)
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = sheetFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = ExpenseCoral,
                )
            }

            val transferBlocked = type == TransactionType.TRANSFER &&
                accounts.none { it.entity.id != accountId }

            Button(
                onClick = {
                    val cents = MoneyFormatter.parseAmountToCents(amountText)
                    if (cents == null || cents <= 0L) {
                        errorMsg = "Please enter an amount greater than 0."
                        return@Button
                    }
                    val normalizedPhone = if (phoneInput.isBlank()) {
                        ""
                    } else {
                        MoneyFormatter.normalizeKenyanPhone(phoneInput) ?: run {
                            errorMsg = "Enter a valid Kenyan number (e.g. 0712345678 or +254712345678)."
                            return@Button
                        }
                    }
                    val finalCategory = if (type == TransactionType.TRANSFER) MoneyCategory.OTHER else category
                    val finalTitle = title.trim().ifBlank {
                        if (type == TransactionType.TRANSFER) "Wallet Transfer" else finalCategory.label
                    }
                    onSave(
                        existing?.id ?: 0L,
                        finalTitle,
                        cents,
                        type,
                        finalCategory,
                        accountId,
                        if (type == TransactionType.TRANSFER) targetAccountId else null,
                        note,
                        normalizedPhone,
                        timestampMillis,
                    )
                },
                enabled = !transferBlocked,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricCobalt,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_transaction_button"),
            ) {
                Text(
                    text = if (existing == null) "Save Entry" else "Update Entry",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditKenyanNumberSheet(
    slotIndex: Int,
    existing: KenyanNumberEntity?,
    onDismiss: () -> Unit,
    onSave: (slotIndex: Int, label: String, formattedPhone: String, isPublic: Boolean) -> Unit,
    onDelete: (Long) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var phoneRaw by remember(existing, slotIndex) {
        mutableStateOf(existing?.phoneNumber ?: "")
    }
    var label by remember(existing, slotIndex) {
        mutableStateOf(
            existing?.label ?: when (slotIndex) {
                1 -> "M-Pesa Primary"
                2 -> "Airtel Money"
                else -> "Business Line"
            }
        )
    }
    var isPublic by remember(existing) {
        mutableStateOf(existing?.isPublic ?: true)
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val liveFormatted = MoneyFormatter.normalizeKenyanPhone(phoneRaw)
    val liveNetwork = liveFormatted?.let { MoneyFormatter.detectKenyanNetwork(it) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Kenyan Number Slot $slotIndex",
                    style = MaterialTheme.typography.headlineMedium,
                )
                if (existing != null) {
                    IconButton(
                        onClick = { onDelete(existing.id) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("delete_kenyan_number_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Remove Kenyan number",
                            tint = ExpenseCoral,
                        )
                    }
                }
            }

            OutlinedTextField(
                value = phoneRaw,
                onValueChange = {
                    phoneRaw = it
                    errorMsg = null
                },
                label = { Text("Kenyan Mobile Number") },
                placeholder = { Text("0712 345 678 or +254 712 345 678") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.PhoneAndroid,
                        contentDescription = null,
                        tint = IceCyan,
                    )
                },
                supportingText = {
                    if (liveFormatted != null && liveNetwork != null) {
                        Text(
                            text = "Formatted: $liveFormatted · $liveNetwork",
                            color = IncomeEmerald,
                        )
                    } else {
                        Text(
                            text = "Supports 07XX, 01XX, 254..., or +254...",
                            color = SteelBlueText,
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = sheetFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kenyan_number_phone_input"),
            )

            OutlinedTextField(
                value = label,
                onValueChange = {
                    label = it
                    errorMsg = null
                },
                label = { Text("Line Label") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = sheetFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kenyan_number_label_input"),
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(kenyanLabelSuggestions) { suggestion ->
                    val selected = label.equals(suggestion, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { label = suggestion },
                        label = { Text(suggestion) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = DeepSlateBlue,
                            labelColor = SteelBlueText,
                            selectedContainerColor = DeepCobaltContainer,
                            selectedLabelColor = IceCyan,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = HairlineBlue,
                            selectedBorderColor = ElectricCobalt,
                        ),
                        modifier = Modifier.height(38.dp),
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { isPublic = !isPublic },
                shape = RoundedCornerShape(16.dp),
                color = DeepSlateBlue,
                border = BorderStroke(1.dp, HairlineBlue),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Visible in Public Summary",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Include this +254 number when sharing ledger",
                            style = MaterialTheme.typography.bodySmall,
                            color = SteelBlueText,
                        )
                    }
                    Switch(
                        checked = isPublic,
                        onCheckedChange = { isPublic = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = ElectricCobalt,
                            uncheckedTrackColor = AbyssalNavy,
                        ),
                    )
                }
            }

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = ExpenseCoral,
                )
            }

            Button(
                onClick = {
                    val normalized = MoneyFormatter.normalizeKenyanPhone(phoneRaw)
                    if (normalized == null) {
                        errorMsg = "Enter a valid Kenyan mobile number (e.g. 0712345678 or +254712345678)."
                        return@Button
                    }
                    val finalLabel = label.trim().ifBlank { MoneyFormatter.detectKenyanNetwork(normalized) }
                    onSave(slotIndex, finalLabel, normalized, isPublic)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_kenyan_number_button"),
            ) {
                Text(
                    text = "Save Kenyan Number",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditAccountSheet(
    existing: AccountEntity?,
    canDelete: Boolean,
    onDismiss: () -> Unit,
    onSave: (id: Long, name: String, type: AccountType, initialBalanceCents: Long, accentColorHex: Long) -> Unit,
    onDelete: (Long) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var type by remember(existing) { mutableStateOf(existing?.type ?: AccountType.CHECKING) }
    var initialBalanceText by remember(existing) {
        mutableStateOf(existing?.let { MoneyFormatter.formatInputFromCents(it.initialBalanceCents) } ?: "0")
    }
    var selectedColorHex by remember(existing) {
        mutableLongStateOf(existing?.accentColorHex ?: walletColorOptions.first())
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (existing == null) "New Wallet" else "Edit Wallet",
                    style = MaterialTheme.typography.headlineMedium,
                )
                if (existing != null && canDelete) {
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("delete_wallet_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete wallet",
                            tint = ExpenseCoral,
                        )
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    errorMsg = null
                },
                label = { Text("Wallet Name") },
                placeholder = { Text("e.g., M-Pesa, KCB Checking, Cash") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = sheetFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wallet_name_input"),
            )

            Text(
                text = "Account Type",
                style = MaterialTheme.typography.labelLarge,
                color = SteelBlueText,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AccountType.entries) { acctType ->
                    val selected = type == acctType
                    FilterChip(
                        selected = selected,
                        onClick = { type = acctType },
                        label = { Text(acctType.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = DeepSlateBlue,
                            labelColor = SteelBlueText,
                            selectedContainerColor = DeepCobaltContainer,
                            selectedLabelColor = IceCyan,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = HairlineBlue,
                            selectedBorderColor = ElectricCobalt,
                        ),
                        modifier = Modifier.height(42.dp),
                    )
                }
            }

            OutlinedTextField(
                value = initialBalanceText,
                onValueChange = { input ->
                    if (input.isEmpty() || input == "-" || input.matches(Regex("^-?\\d*\\.?\\d{0,2}$"))) {
                        initialBalanceText = input
                        errorMsg = null
                    }
                },
                label = { Text("Starting Balance") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = sheetFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wallet_balance_input"),
            )

            Text(
                text = "Badge Accent",
                style = MaterialTheme.typography.labelLarge,
                color = SteelBlueText,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                walletColorOptions.forEach { hex ->
                    val selected = selectedColorHex == hex
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(
                                width = if (selected) 2.5.dp else 0.dp,
                                color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                shape = CircleShape,
                            )
                            .clickable { selectedColorHex = hex },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected color",
                                tint = MidnightSurface,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = ExpenseCoral,
                )
            }

            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isEmpty()) {
                        errorMsg = "Please enter a wallet name."
                        return@Button
                    }
                    val cents = MoneyFormatter.parseAmountToCents(initialBalanceText) ?: 0L
                    onSave(existing?.id ?: 0L, trimmed, type, cents, selectedColorHex)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_wallet_button"),
            ) {
                Text(
                    text = if (existing == null) "Create Wallet" else "Save Wallet",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showDeleteConfirm && existing != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = DeepSlateBlue,
            title = { Text("Delete ${existing.name}?") },
            text = { Text("Transactions tied to this wallet will also be removed.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDelete(existing.id)
                }) {
                    Text("Delete", color = ExpenseCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = IceCyan)
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditBudgetSheet(
    existing: BudgetEntity?,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSave: (MoneyCategory, Long) -> Unit,
    onDelete: (Long) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var category by remember(existing) { mutableStateOf(existing?.category ?: MoneyCategory.FOOD) }
    var limitText by remember(existing) {
        mutableStateOf(existing?.let { MoneyFormatter.formatInputFromCents(it.monthlyLimitCents) } ?: "")
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (existing == null) "Set Category Budget" else "Edit Budget",
                    style = MaterialTheme.typography.headlineMedium,
                )
                if (existing != null) {
                    IconButton(
                        onClick = { onDelete(existing.id) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("delete_budget_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete budget",
                            tint = ExpenseCoral,
                        )
                    }
                }
            }

            Text(
                text = "Expense Category",
                style = MaterialTheme.typography.labelLarge,
                color = SteelBlueText,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MoneyCategory.expenseCategories) { cat ->
                    val selected = category == cat
                    val accent = cat.accentColor()
                    FilterChip(
                        selected = selected,
                        onClick = { if (existing == null) category = cat },
                        leadingIcon = {
                            Icon(
                                imageVector = cat.icon(),
                                contentDescription = null,
                                tint = if (selected) accent else SteelBlueText,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        label = { Text(cat.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = DeepSlateBlue,
                            labelColor = SteelBlueText,
                            selectedContainerColor = accent.copy(alpha = 0.2f),
                            selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = HairlineBlue,
                            selectedBorderColor = accent,
                        ),
                        modifier = Modifier.height(42.dp),
                    )
                }
            }

            OutlinedTextField(
                value = limitText,
                onValueChange = { input ->
                    if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                        limitText = input
                        errorMsg = null
                    }
                },
                label = { Text("Monthly Limit (${currency.code})") },
                prefix = {
                    Text(
                        text = "${currency.symbol} ",
                        style = MaterialTheme.typography.titleMedium,
                        color = IceCyan,
                    )
                },
                placeholder = { Text("5000.00") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = sheetFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("budget_limit_input"),
            )

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = ExpenseCoral,
                )
            }

            Button(
                onClick = {
                    val cents = MoneyFormatter.parseAmountToCents(limitText)
                    if (cents == null || cents <= 0L) {
                        errorMsg = "Enter a monthly limit greater than 0."
                        return@Button
                    }
                    onSave(category, cents)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_budget_button"),
            ) {
                Text(
                    text = "Save Budget",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyPickerSheet(
    selectedCurrency: CurrencyOption,
    onSelect: (CurrencyOption) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Select Display Currency",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 6.dp),
            )
            CurrencyOption.entries.forEach { option ->
                val isSelected = option == selectedCurrency
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelect(option) }
                        .testTag("currency_option_${option.code}"),
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) DeepCobaltContainer else DeepSlateBlue,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) ElectricCobalt else HairlineBlue,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(AbyssalNavy),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = option.symbol,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = IceCyan,
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = option.code,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SteelBlueText,
                                )
                            }
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = IceCyan,
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun sheetFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = DeepSlateBlue,
    unfocusedContainerColor = DeepSlateBlue,
    focusedBorderColor = ElectricCobalt,
    unfocusedBorderColor = HairlineBlue,
    focusedLabelColor = IceCyan,
    unfocusedLabelColor = SteelBlueText,
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
)
