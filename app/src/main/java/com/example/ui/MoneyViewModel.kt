package com.example.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AccountEntity
import com.example.data.AccountType
import com.example.data.BlueVaultDatabase
import com.example.data.BudgetEntity
import com.example.data.CurrencyOption
import com.example.data.KenyanNumberEntity
import com.example.data.MoneyCategory
import com.example.data.MoneyRepository
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.example.util.MoneyFormatter
import com.example.util.ParsedMessageTransaction
import java.util.Calendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val route: String) {
    OVERVIEW("overview"),
    ACTIVITY("activity"),
    AI("ai"),
    INSIGHTS("insights"),
    WALLETS("wallets"),
}

data class AccountUiModel(
    val entity: AccountEntity,
    val currentBalanceCents: Long,
    val transactionCount: Int,
)

data class TransactionUiModel(
    val entity: TransactionEntity,
    val accountName: String,
    val targetAccountName: String?,
)

data class CategorySpendUi(
    val category: MoneyCategory,
    val spentCents: Long,
    val sharePercent: Float,
)

data class DailyCashflowPoint(
    val dayLabel: String,
    val incomeCents: Long,
    val expenseCents: Long,
)

data class BudgetProgressUi(
    val entity: BudgetEntity,
    val spentCents: Long,
    val progress: Float,
    val remainingCents: Long,
)

data class FilterState(
    val selectedYear: Int,
    val selectedMonthZeroBased: Int,
    val searchQuery: String = "",
    val typeFilter: TransactionType? = null,
    val accountFilterId: Long? = null,
) {
    companion object {
        fun current(): FilterState {
            val now = Calendar.getInstance()
            return FilterState(
                selectedYear = now.get(Calendar.YEAR),
                selectedMonthZeroBased = now.get(Calendar.MONTH),
            )
        }
    }
}

data class MoneyUiState(
    val isLoading: Boolean = true,
    val accounts: List<AccountUiModel> = emptyList(),
    val kenyanNumbers: List<KenyanNumberEntity> = emptyList(),
    val totalNetBalanceCents: Long = 0L,
    val totalAssetsCents: Long = 0L,
    val totalLiabilitiesCents: Long = 0L,
    val selectedYear: Int = 2026,
    val selectedMonthZeroBased: Int = 0,
    val selectedMonthLabel: String = "",
    val monthlyIncomeCents: Long = 0L,
    val monthlyExpenseCents: Long = 0L,
    val monthlyNetCashflowCents: Long = 0L,
    val savingsRatePercent: Int = 0,
    val recentTransactions: List<TransactionUiModel> = emptyList(),
    val filteredTransactions: List<TransactionUiModel> = emptyList(),
    val searchQuery: String = "",
    val typeFilter: TransactionType? = null,
    val accountFilterId: Long? = null,
    val categorySpending: List<CategorySpendUi> = emptyList(),
    val dailyCashflow: List<DailyCashflowPoint> = emptyList(),
    val budgets: List<BudgetProgressUi> = emptyList(),
    val currency: CurrencyOption = CurrencyOption.KES,
    val hideBalances: Boolean = false,
    val isPublicLedger: Boolean = true,
    val autoUpdateFromMessages: Boolean = true,
    val autoImportAccountId: Long? = null,
    val existingReferenceCodes: Set<String> = emptySet(),
)

class MoneyViewModel(
    private val repository: MoneyRepository,
    private val prefsRepository: UserPreferencesRepository,
) : ViewModel() {

    private val filterState = MutableStateFlow(FilterState.current())

    init {
        viewModelScope.launch {
            repository.ensureDefaultAccount()
        }
    }

    private val settingsAndFilterFlow = combine(
        prefsRepository.preferencesFlow,
        filterState,
        repository.referenceCodesFlow,
    ) { prefs, filter, refCodes -> Triple(prefs, filter, refCodes.toSet()) }

    val uiState: StateFlow<MoneyUiState> = combine(
        repository.accountsFlow,
        repository.transactionsFlow,
        repository.budgetsFlow,
        repository.kenyanNumbersFlow,
        settingsAndFilterFlow,
    ) { accounts, transactions, budgets, kenyanNumbers, (prefs, filter, refCodes) ->
        buildUiState(accounts, transactions, budgets, kenyanNumbers, prefs, filter, refCodes)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = MoneyUiState(isLoading = true),
    )

    private fun buildUiState(
        accounts: List<AccountEntity>,
        transactions: List<TransactionEntity>,
        budgets: List<BudgetEntity>,
        kenyanNumbers: List<KenyanNumberEntity>,
        prefs: UserPreferences,
        filter: FilterState,
        refCodes: Set<String>,
    ): MoneyUiState {
        val accountMap = accounts.associateBy { it.id }

        val accountModels = accounts.map { account ->
            var delta = 0L
            var txCount = 0
            for (tx in transactions) {
                if (tx.accountId == account.id) {
                    txCount++
                    delta += when (tx.type) {
                        TransactionType.INCOME -> tx.amountCents
                        TransactionType.EXPENSE -> -tx.amountCents
                        TransactionType.TRANSFER -> -tx.amountCents
                    }
                }
                if (tx.type == TransactionType.TRANSFER && tx.targetAccountId == account.id) {
                    txCount++
                    delta += tx.amountCents
                }
            }
            AccountUiModel(
                entity = account,
                currentBalanceCents = account.initialBalanceCents + delta,
                transactionCount = txCount,
            )
        }

        val totalNet = accountModels.sumOf { it.currentBalanceCents }
        val totalAssets = accountModels
            .filter { it.entity.type != AccountType.CREDIT && it.currentBalanceCents > 0 }
            .sumOf { it.currentBalanceCents }
        val totalLiabilities = accountModels
            .filter { it.entity.type == AccountType.CREDIT || it.currentBalanceCents < 0 }
            .sumOf { kotlin.math.abs(it.currentBalanceCents) }

        val txModels = transactions.map { tx ->
            TransactionUiModel(
                entity = tx,
                accountName = accountMap[tx.accountId]?.name ?: "Wallet",
                targetAccountName = tx.targetAccountId?.let { accountMap[it]?.name },
            )
        }

        val cal = Calendar.getInstance()
        val monthTxs = txModels.filter { tx ->
            cal.timeInMillis = tx.entity.timestampMillis
            cal.get(Calendar.YEAR) == filter.selectedYear &&
                cal.get(Calendar.MONTH) == filter.selectedMonthZeroBased
        }

        val monthlyIncome = monthTxs
            .filter { it.entity.type == TransactionType.INCOME }
            .sumOf { it.entity.amountCents }
        val monthlyExpense = monthTxs
            .filter { it.entity.type == TransactionType.EXPENSE }
            .sumOf { it.entity.amountCents }
        val monthlyNet = monthlyIncome - monthlyExpense
        val savingsRate = if (monthlyIncome > 0L) {
            (((monthlyIncome - monthlyExpense).toDouble() / monthlyIncome.toDouble()) * 100.0)
                .toInt()
                .coerceIn(-999, 100)
        } else {
            0
        }

        val query = filter.searchQuery.trim().lowercase()
        val filteredTxs = monthTxs.filter { tx ->
            val matchesQuery = query.isEmpty() ||
                tx.entity.title.lowercase().contains(query) ||
                tx.entity.note.lowercase().contains(query) ||
                tx.entity.phoneNumber.lowercase().contains(query) ||
                tx.entity.category.label.lowercase().contains(query) ||
                tx.accountName.lowercase().contains(query)
            val matchesType = filter.typeFilter == null || tx.entity.type == filter.typeFilter
            val matchesAccount = filter.accountFilterId == null ||
                tx.entity.accountId == filter.accountFilterId ||
                tx.entity.targetAccountId == filter.accountFilterId
            matchesQuery && matchesType && matchesAccount
        }

        val categoryTotals = monthTxs
            .filter { it.entity.type == TransactionType.EXPENSE }
            .groupBy { it.entity.category }
            .mapValues { (_, list) -> list.sumOf { it.entity.amountCents } }

        val categorySpending = categoryTotals.entries
            .sortedByDescending { it.value }
            .map { (cat, spent) ->
                val share = if (monthlyExpense > 0L) spent.toFloat() / monthlyExpense.toFloat() else 0f
                CategorySpendUi(category = cat, spentCents = spent, sharePercent = share)
            }

        val dailyPoints = computeSevenDayPoints(
            transactions = transactions,
            selectedYear = filter.selectedYear,
            selectedMonth = filter.selectedMonthZeroBased,
        )

        val budgetModels = budgets.map { budget ->
            val spent = categoryTotals[budget.category] ?: 0L
            val progress = if (budget.monthlyLimitCents > 0L) {
                spent.toFloat() / budget.monthlyLimitCents.toFloat()
            } else {
                0f
            }
            BudgetProgressUi(
                entity = budget,
                spentCents = spent,
                progress = progress,
                remainingCents = budget.monthlyLimitCents - spent,
            )
        }

        return MoneyUiState(
            isLoading = false,
            accounts = accountModels,
            kenyanNumbers = kenyanNumbers,
            totalNetBalanceCents = totalNet,
            totalAssetsCents = totalAssets,
            totalLiabilitiesCents = totalLiabilities,
            selectedYear = filter.selectedYear,
            selectedMonthZeroBased = filter.selectedMonthZeroBased,
            selectedMonthLabel = MoneyFormatter.formatMonthYear(
                filter.selectedYear,
                filter.selectedMonthZeroBased,
            ),
            monthlyIncomeCents = monthlyIncome,
            monthlyExpenseCents = monthlyExpense,
            monthlyNetCashflowCents = monthlyNet,
            savingsRatePercent = savingsRate,
            recentTransactions = txModels.take(8),
            filteredTransactions = filteredTxs,
            searchQuery = filter.searchQuery,
            typeFilter = filter.typeFilter,
            accountFilterId = filter.accountFilterId,
            categorySpending = categorySpending,
            dailyCashflow = dailyPoints,
            budgets = budgetModels,
            currency = prefs.currency,
            hideBalances = prefs.hideBalances,
            isPublicLedger = prefs.isPublicLedger,
            autoUpdateFromMessages = prefs.autoUpdateFromMessages,
            autoImportAccountId = prefs.autoImportAccountId,
            existingReferenceCodes = refCodes,
        )
    }

    private fun computeSevenDayPoints(
        transactions: List<TransactionEntity>,
        selectedYear: Int,
        selectedMonth: Int,
    ): List<DailyCashflowPoint> {
        val now = Calendar.getInstance()
        val endCal = Calendar.getInstance().apply {
            if (now.get(Calendar.YEAR) == selectedYear && now.get(Calendar.MONTH) == selectedMonth) {
                timeInMillis = now.timeInMillis
            } else {
                set(Calendar.YEAR, selectedYear)
                set(Calendar.MONTH, selectedMonth)
                set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
            }
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val txCal = Calendar.getInstance()
        val points = mutableListOf<DailyCashflowPoint>()
        for (offset in 6 downTo 0) {
            val dayCal = (endCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, -offset)
            }
            val dayStart = dayCal.timeInMillis
            val dayEnd = (dayCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, 1)
            }.timeInMillis

            var income = 0L
            var expense = 0L
            for (tx in transactions) {
                if (tx.timestampMillis in dayStart until dayEnd) {
                    txCal.timeInMillis = tx.timestampMillis
                    when (tx.type) {
                        TransactionType.INCOME -> income += tx.amountCents
                        TransactionType.EXPENSE -> expense += tx.amountCents
                        TransactionType.TRANSFER -> Unit
                    }
                }
            }
            points += DailyCashflowPoint(
                dayLabel = MoneyFormatter.formatShortDayLabel(dayStart),
                incomeCents = income,
                expenseCents = expense,
            )
        }
        return points
    }

    fun shiftMonth(delta: Int) {
        filterState.update { state ->
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, state.selectedYear)
                set(Calendar.MONTH, state.selectedMonthZeroBased)
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, delta)
            }
            state.copy(
                selectedYear = cal.get(Calendar.YEAR),
                selectedMonthZeroBased = cal.get(Calendar.MONTH),
            )
        }
    }

    fun setSearchQuery(query: String) {
        filterState.update { it.copy(searchQuery = query) }
    }

    fun setTypeFilter(type: TransactionType?) {
        filterState.update { it.copy(typeFilter = type) }
    }

    fun setAccountFilter(accountId: Long?) {
        filterState.update {
            it.copy(accountFilterId = if (it.accountFilterId == accountId) null else accountId)
        }
    }

    fun toggleHideBalances() {
        val current = uiState.value.hideBalances
        viewModelScope.launch {
            prefsRepository.setHideBalances(!current)
        }
    }

    fun togglePublicLedger() {
        val current = uiState.value.isPublicLedger
        viewModelScope.launch {
            prefsRepository.setPublicLedger(!current)
        }
    }

    fun setCurrency(currency: CurrencyOption) {
        viewModelScope.launch {
            prefsRepository.setCurrency(currency)
        }
    }

    fun setAutoUpdateFromMessages(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setAutoUpdateFromMessages(enabled)
        }
    }

    fun setAutoImportAccountId(accountId: Long?) {
        viewModelScope.launch {
            prefsRepository.setAutoImportAccountId(accountId)
        }
    }

    fun importParsedMessages(
        items: List<ParsedMessageTransaction>,
        targetAccountId: Long?,
        onComplete: (Int) -> Unit = {},
    ) {
        viewModelScope.launch {
            val inserted = repository.importParsedMessages(items, targetAccountId)
            onComplete(inserted)
        }
    }

    fun saveTransaction(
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
    ) {
        viewModelScope.launch {
            repository.saveTransaction(
                TransactionEntity(
                    id = id,
                    title = title.trim(),
                    amountCents = amountCents,
                    type = type,
                    category = category,
                    accountId = accountId,
                    targetAccountId = if (type == TransactionType.TRANSFER) targetAccountId else null,
                    note = note.trim(),
                    phoneNumber = phoneNumber.trim(),
                    timestampMillis = timestampMillis,
                )
            )
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
        }
    }

    fun saveAccount(
        id: Long,
        name: String,
        type: AccountType,
        initialBalanceCents: Long,
        accentColorHex: Long,
    ) {
        viewModelScope.launch {
            repository.saveAccount(
                AccountEntity(
                    id = id,
                    name = name.trim(),
                    type = type,
                    initialBalanceCents = initialBalanceCents,
                    accentColorHex = accentColorHex,
                )
            )
        }
    }

    fun deleteAccount(accountId: Long) {
        viewModelScope.launch {
            repository.deleteAccount(accountId)
        }
    }

    fun saveBudget(category: MoneyCategory, monthlyLimitCents: Long) {
        viewModelScope.launch {
            repository.upsertBudget(category, monthlyLimitCents)
        }
    }

    fun deleteBudget(budgetId: Long) {
        viewModelScope.launch {
            repository.deleteBudget(budgetId)
        }
    }

    fun saveKenyanNumber(
        slotIndex: Int,
        label: String,
        formattedPhone: String,
        isPublic: Boolean,
    ) {
        viewModelScope.launch {
            repository.saveKenyanNumber(slotIndex, label, formattedPhone, isPublic)
        }
    }

    fun deleteKenyanNumber(id: Long) {
        viewModelScope.launch {
            repository.deleteKenyanNumber(id)
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllData()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) as Application
                val db = BlueVaultDatabase.getInstance(app)
                val repo = MoneyRepository(db)
                val prefs = UserPreferencesRepository(app)
                MoneyViewModel(repo, prefs)
            }
        }
    }
}
