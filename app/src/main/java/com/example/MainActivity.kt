package com.example

import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.AiAssistantViewModel
import com.example.ai.configureAppCheck
import com.example.data.AccountEntity
import com.example.data.BudgetEntity
import com.example.data.KenyanNumberEntity
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.AppTab
import com.example.ui.MoneyUiState
import com.example.ui.MoneyViewModel
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.WalletsScreen
import com.example.ui.sheets.AddEditAccountSheet
import com.example.ui.sheets.AddEditBudgetSheet
import com.example.ui.sheets.AddEditKenyanNumberSheet
import com.example.ui.sheets.AddEditTransactionSheet
import com.example.ui.sheets.CurrencyPickerSheet
import com.example.ui.sheets.MessageImportSheet
import com.example.ui.theme.BlueVaultTheme
import com.example.ui.theme.DeepCobaltContainer
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepSlateBlue
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.HairlineBlue
import com.example.ui.theme.IceCyan
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SteelBlueText
import com.example.util.MoneyFormatter
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var sharedTextState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        extractSharedText(intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setContent {
            BlueVaultTheme {
                BlueVaultApp(
                    sharedIncomingText = sharedTextState.value,
                    onConsumeSharedText = { sharedTextState.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractSharedText(intent)
    }

    private fun extractSharedText(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val shared = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!shared.isNullOrBlank()) {
                sharedTextState.value = shared
            }
        }
    }
}

private sealed interface ActiveSheet {
    data class Transaction(
        val initialType: TransactionType = TransactionType.EXPENSE,
        val existing: TransactionEntity? = null,
    ) : ActiveSheet

    data class Account(val existing: AccountEntity? = null) : ActiveSheet
    data class Budget(val existing: BudgetEntity? = null) : ActiveSheet
    data class KenyanNumber(
        val slotIndex: Int,
        val existing: KenyanNumberEntity? = null,
    ) : ActiveSheet

    data object CurrencyPicker : ActiveSheet
    data class MessageImport(val initialMessage: String = "") : ActiveSheet
}

@Composable
fun BlueVaultApp(
    viewModel: MoneyViewModel = viewModel(factory = MoneyViewModel.Factory),
    aiViewModel: AiAssistantViewModel = viewModel(),
    sharedIncomingText: String? = null,
    onConsumeSharedText: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val aiState by aiViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var currentTab by remember { mutableStateOf(AppTab.OVERVIEW) }
    var activeSheet by remember { mutableStateOf<ActiveSheet?>(null) }

    LaunchedEffect(sharedIncomingText) {
        if (!sharedIncomingText.isNullOrBlank()) {
            activeSheet = ActiveSheet.MessageImport(initialMessage = sharedIncomingText)
            onConsumeSharedText()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
    ) {
        val isWideScreen = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isWideScreen) {
                NavigationRail(
                    containerColor = MidnightSurface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxHeight(),
                ) {
                    Spacer(modifier = Modifier.size(16.dp))
                    AppTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    imageVector = tabIcon(tab, selected),
                                    contentDescription = tabLabel(tab),
                                )
                            },
                            label = { Text(tabLabel(tab)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = IceCyan,
                                selectedTextColor = IceCyan,
                                indicatorColor = DeepCobaltContainer,
                                unselectedIconColor = SteelBlueText,
                                unselectedTextColor = SteelBlueText,
                            ),
                            modifier = Modifier.testTag("nav_${tab.route}"),
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = ObsidianVoid,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    BlueVaultTopBar(
                        currencyCode = state.currency.code,
                        isPublicLedger = state.isPublicLedger,
                        onCurrencyClick = { activeSheet = ActiveSheet.CurrencyPicker },
                    )
                },
                bottomBar = {
                    if (!isWideScreen) {
                        NavigationBar(
                            containerColor = MidnightSurface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            windowInsets = WindowInsets.navigationBars,
                            tonalElevation = 0.dp,
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tabLabel(tab),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tabLabel(tab),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = IceCyan,
                                        selectedTextColor = IceCyan,
                                        indicatorColor = DeepCobaltContainer,
                                        unselectedIconColor = SteelBlueText,
                                        unselectedTextColor = SteelBlueText,
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.route}"),
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (currentTab != AppTab.AI) {
                        FloatingActionButton(
                            onClick = {
                                activeSheet = ActiveSheet.Transaction(
                                    initialType = TransactionType.EXPENSE,
                                    existing = null,
                                )
                            },
                            containerColor = ElectricCobalt,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.testTag("fab_new_transaction"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(id = R.string.action_new_transaction),
                            )
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 840.dp)

                    when (currentTab) {
                        AppTab.OVERVIEW -> OverviewScreen(
                            state = state,
                            onToggleHideBalances = viewModel::toggleHideBalances,
                            onSharePublicSummary = { sharePublicLedgerSummary(context, state) },
                            onQuickAddTransaction = { type ->
                                activeSheet = ActiveSheet.Transaction(initialType = type)
                            },
                            onEditTransaction = { tx ->
                                activeSheet = ActiveSheet.Transaction(
                                    initialType = tx.type,
                                    existing = tx,
                                )
                            },
                            onSeeAllActivity = { currentTab = AppTab.ACTIVITY },
                            onOpenAccountSheet = { acct ->
                                activeSheet = ActiveSheet.Account(acct)
                            },
                            onAccountClick = { accountId ->
                                viewModel.setAccountFilter(accountId)
                                currentTab = AppTab.ACTIVITY
                            },
                            onEditKenyanNumber = { slotIndex, existing ->
                                activeSheet = ActiveSheet.KenyanNumber(slotIndex, existing)
                            },
                            onOpenMessageImport = {
                                activeSheet = ActiveSheet.MessageImport()
                            },
                            modifier = contentModifier,
                        )

                        AppTab.ACTIVITY -> ActivityScreen(
                            state = state,
                            onSearchQueryChange = viewModel::setSearchQuery,
                            onTypeFilterChange = viewModel::setTypeFilter,
                            onClearAccountFilter = { viewModel.setAccountFilter(null) },
                            onShiftMonth = viewModel::shiftMonth,
                            onEditTransaction = { tx ->
                                activeSheet = ActiveSheet.Transaction(
                                    initialType = tx.type,
                                    existing = tx,
                                )
                            },
                            onAddTransaction = {
                                activeSheet = ActiveSheet.Transaction(TransactionType.EXPENSE)
                            },
                            onNavigateBack = { currentTab = AppTab.OVERVIEW },
                            modifier = contentModifier,
                        )

                        AppTab.AI -> AiAssistantScreen(
                            ledgerState = state,
                            aiState = aiState,
                            onSendMessage = { prompt ->
                                aiViewModel.sendMessage(prompt, state)
                            },
                            onClearConversation = aiViewModel::clearConversation,
                            onDismissError = aiViewModel::dismissError,
                            onNavigateBack = { currentTab = AppTab.OVERVIEW },
                            modifier = contentModifier,
                        )

                        AppTab.INSIGHTS -> InsightsScreen(
                            state = state,
                            onShiftMonth = viewModel::shiftMonth,
                            onOpenBudgetSheet = { budget ->
                                activeSheet = ActiveSheet.Budget(budget)
                            },
                            onNavigateBack = { currentTab = AppTab.OVERVIEW },
                            modifier = contentModifier,
                        )

                        AppTab.WALLETS -> WalletsScreen(
                            state = state,
                            onOpenAccountSheet = { acct ->
                                activeSheet = ActiveSheet.Account(acct)
                            },
                            onEditKenyanNumber = { slotIndex, existing ->
                                activeSheet = ActiveSheet.KenyanNumber(slotIndex, existing)
                            },
                            onOpenCurrencyPicker = {
                                activeSheet = ActiveSheet.CurrencyPicker
                            },
                            onToggleHideBalances = viewModel::toggleHideBalances,
                            onTogglePublicLedger = viewModel::togglePublicLedger,
                            onSharePublicSummary = { sharePublicLedgerSummary(context, state) },
                            onOpenMessageImport = {
                                activeSheet = ActiveSheet.MessageImport()
                            },
                            onResetAllData = viewModel::resetAllData,
                            onNavigateBack = { currentTab = AppTab.OVERVIEW },
                            modifier = contentModifier,
                        )
                    }
                }
            }
        }
    }

    when (val sheet = activeSheet) {
        is ActiveSheet.Transaction -> {
            AddEditTransactionSheet(
                initialType = sheet.initialType,
                existing = sheet.existing,
                accounts = state.accounts,
                kenyanNumbers = state.kenyanNumbers,
                currency = state.currency,
                onDismiss = { activeSheet = null },
                onSave = { id, title, amountCents, type, category, accountId, targetId, note, phone, ts ->
                    viewModel.saveTransaction(
                        id = id,
                        title = title,
                        amountCents = amountCents,
                        type = type,
                        category = category,
                        accountId = accountId,
                        targetAccountId = targetId,
                        note = note,
                        phoneNumber = phone,
                        timestampMillis = ts,
                    )
                    activeSheet = null
                },
                onDelete = { txId ->
                    viewModel.deleteTransaction(txId)
                    activeSheet = null
                },
            )
        }

        is ActiveSheet.Account -> {
            AddEditAccountSheet(
                existing = sheet.existing,
                canDelete = state.accounts.size > 1,
                onDismiss = { activeSheet = null },
                onSave = { id, name, type, balanceCents, colorHex ->
                    viewModel.saveAccount(id, name, type, balanceCents, colorHex)
                    activeSheet = null
                },
                onDelete = { acctId ->
                    viewModel.deleteAccount(acctId)
                    activeSheet = null
                },
            )
        }

        is ActiveSheet.Budget -> {
            AddEditBudgetSheet(
                existing = sheet.existing,
                currency = state.currency,
                onDismiss = { activeSheet = null },
                onSave = { category, limitCents ->
                    viewModel.saveBudget(category, limitCents)
                    activeSheet = null
                },
                onDelete = { budgetId ->
                    viewModel.deleteBudget(budgetId)
                    activeSheet = null
                },
            )
        }

        is ActiveSheet.KenyanNumber -> {
            AddEditKenyanNumberSheet(
                slotIndex = sheet.slotIndex,
                existing = sheet.existing,
                onDismiss = { activeSheet = null },
                onSave = { slotIndex, label, formattedPhone, isPublic ->
                    viewModel.saveKenyanNumber(slotIndex, label, formattedPhone, isPublic)
                    activeSheet = null
                },
                onDelete = { id ->
                    viewModel.deleteKenyanNumber(id)
                    activeSheet = null
                },
            )
        }

        ActiveSheet.CurrencyPicker -> {
            CurrencyPickerSheet(
                selectedCurrency = state.currency,
                onSelect = { option ->
                    viewModel.setCurrency(option)
                    activeSheet = null
                },
                onDismiss = { activeSheet = null },
            )
        }

        is ActiveSheet.MessageImport -> {
            MessageImportSheet(
                initialMessage = sheet.initialMessage,
                accounts = state.accounts,
                currency = state.currency,
                autoUpdateEnabled = state.autoUpdateFromMessages,
                autoImportAccountId = state.autoImportAccountId,
                existingReferenceCodes = state.existingReferenceCodes,
                onToggleAutoUpdate = viewModel::setAutoUpdateFromMessages,
                onSelectAutoImportAccount = viewModel::setAutoImportAccountId,
                onImportMessages = { items, targetAccountId ->
                    viewModel.importParsedMessages(items, targetAccountId) { count ->
                        coroutineScope.launch {
                            val msg = if (count > 0) {
                                "Imported $count transaction${if (count == 1) "" else "s"} from messages"
                            } else {
                                "All detected messages were already logged"
                            }
                            snackbarHostState.showSnackbar(msg)
                        }
                    }
                    activeSheet = null
                },
                onDismiss = { activeSheet = null },
            )
        }

        null -> Unit
    }
}

private fun sharePublicLedgerSummary(context: Context, state: MoneyUiState) {
    val publicNumbers = state.kenyanNumbers.filter { it.isPublic }
    val numbersSection = if (publicNumbers.isEmpty()) {
        "Kenyan Numbers: None linked yet"
    } else {
        publicNumbers.joinToString("\n") { "• ${it.label}: ${it.phoneNumber}" }
    }

    val summary = buildString {
        appendLine("BlueVault Public Ledger (${state.selectedMonthLabel})")
        appendLine("Net Balance: ${MoneyFormatter.formatCents(state.totalNetBalanceCents, state.currency)}")
        appendLine("Monthly Inflow: ${MoneyFormatter.formatCents(state.monthlyIncomeCents, state.currency, includePlusSign = true)}")
        appendLine("Monthly Outflow: ${MoneyFormatter.formatCents(-state.monthlyExpenseCents, state.currency)}")
        appendLine()
        appendLine("Public Kenyan Numbers:")
        append(numbersSection)
    }

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "BlueVault Public Ledger Summary")
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    context.startActivity(Intent.createChooser(sendIntent, "Share Public Ledger"))
}

@Composable
private fun BlueVaultTopBar(
    currencyCode: String,
    isPublicLedger: Boolean,
    onCurrencyClick: () -> Unit,
) {
    Surface(
        color = ObsidianVoid,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_vault_art),
                    contentDescription = stringResource(id = R.string.cd_app_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp)),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(id = R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (isPublicLedger) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = DeepCyanContainer,
                        border = BorderStroke(1.dp, IceCyan.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = "Public ledger active",
                                tint = IceCyan,
                                modifier = Modifier.size(12.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "KE Public",
                                style = MaterialTheme.typography.labelSmall,
                                color = IceCyan,
                            )
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onCurrencyClick)
                    .testTag("top_bar_currency_button"),
                shape = RoundedCornerShape(50),
                color = DeepSlateBlue,
                border = BorderStroke(1.dp, HairlineBlue),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = currencyCode,
                        style = MaterialTheme.typography.labelLarge,
                        color = IceCyan,
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Select currency",
                        tint = IceCyan,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun tabLabel(tab: AppTab): String = when (tab) {
    AppTab.OVERVIEW -> stringResource(id = R.string.nav_overview)
    AppTab.ACTIVITY -> stringResource(id = R.string.nav_activity)
    AppTab.AI -> stringResource(id = R.string.nav_ai)
    AppTab.INSIGHTS -> stringResource(id = R.string.nav_insights)
    AppTab.WALLETS -> stringResource(id = R.string.nav_wallets)
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.OVERVIEW -> if (selected) Icons.Rounded.Dashboard else Icons.Outlined.Dashboard
    AppTab.ACTIVITY -> if (selected) Icons.Rounded.ReceiptLong else Icons.Outlined.ReceiptLong
    AppTab.AI -> if (selected) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome
    AppTab.INSIGHTS -> if (selected) Icons.Rounded.Insights else Icons.Outlined.Insights
    AppTab.WALLETS -> if (selected) Icons.Rounded.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
}
