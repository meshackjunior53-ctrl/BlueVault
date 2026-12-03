package com.example.data

import androidx.room.withTransaction
import com.example.util.ParsedMessageTransaction
import kotlinx.coroutines.flow.Flow

class MoneyRepository(
    private val database: BlueVaultDatabase,
    private val dao: MoneyDao = database.moneyDao(),
) {
    val accountsFlow: Flow<List<AccountEntity>> = dao.observeAccounts()
    val transactionsFlow: Flow<List<TransactionEntity>> = dao.observeTransactions()
    val budgetsFlow: Flow<List<BudgetEntity>> = dao.observeBudgets()
    val kenyanNumbersFlow: Flow<List<KenyanNumberEntity>> = dao.observeKenyanNumbers()
    val referenceCodesFlow: Flow<List<String>> = dao.observeReferenceCodes()

    suspend fun ensureDefaultAccount(): Long {
        val existing = dao.getAccountsOnce()
        if (existing.isNotEmpty()) return existing.first().id
        return dao.insertAccount(
            AccountEntity(
                name = "Main Wallet",
                type = AccountType.CHECKING,
                initialBalanceCents = 0L,
                accentColorHex = 0xFF2F7BFF,
            )
        )
    }

    suspend fun saveAccount(account: AccountEntity) {
        if (account.id == 0L) {
            dao.insertAccount(account)
        } else {
            dao.updateAccount(account)
        }
    }

    suspend fun deleteAccount(accountId: Long) {
        database.withTransaction {
            dao.deleteTransactionsForAccount(accountId)
            dao.deleteAccountById(accountId)
            if (dao.countAccounts() == 0) {
                dao.insertAccount(
                    AccountEntity(
                        name = "Main Wallet",
                        type = AccountType.CHECKING,
                        initialBalanceCents = 0L,
                        accentColorHex = 0xFF2F7BFF,
                    )
                )
            }
        }
    }

    suspend fun saveTransaction(transaction: TransactionEntity) {
        if (transaction.id == 0L) {
            dao.insertTransaction(transaction)
        } else {
            dao.updateTransaction(transaction)
        }
    }

    suspend fun importParsedMessage(
        parsed: ParsedMessageTransaction,
        preferredAccountId: Long? = null,
        timestampMillis: Long = System.currentTimeMillis(),
    ): Boolean {
        return database.withTransaction {
            if (parsed.referenceCode.isNotBlank() &&
                dao.countTransactionsByReference(parsed.referenceCode) > 0
            ) {
                return@withTransaction false
            }

            val accounts = dao.getAccountsOnce()
            val resolvedAccountId = when {
                preferredAccountId != null && accounts.any { it.id == preferredAccountId } ->
                    preferredAccountId
                else -> {
                    val providerLower = parsed.providerHint.lowercase()
                    accounts.firstOrNull {
                        it.name.lowercase().contains(providerLower) ||
                            (providerLower.contains("mpesa") && it.name.lowercase().contains("m-pesa"))
                    }?.id ?: accounts.firstOrNull()?.id ?: ensureDefaultAccount()
                }
            }

            dao.insertTransaction(
                TransactionEntity(
                    title = parsed.title,
                    amountCents = parsed.amountCents,
                    type = parsed.type,
                    category = parsed.category,
                    accountId = resolvedAccountId,
                    targetAccountId = null,
                    note = parsed.note,
                    phoneNumber = parsed.phoneNumber,
                    referenceCode = parsed.referenceCode,
                    timestampMillis = timestampMillis,
                )
            )
            true
        }
    }

    suspend fun importParsedMessages(
        items: List<ParsedMessageTransaction>,
        preferredAccountId: Long? = null,
    ): Int {
        var inserted = 0
        for (item in items) {
            if (importParsedMessage(item, preferredAccountId)) {
                inserted++
            }
        }
        return inserted
    }

    suspend fun deleteTransaction(transactionId: Long) {
        dao.deleteTransactionById(transactionId)
    }

    suspend fun upsertBudget(category: MoneyCategory, monthlyLimitCents: Long) {
        val existing = dao.getBudgetByCategory(category)
        val entity = if (existing != null) {
            existing.copy(
                monthlyLimitCents = monthlyLimitCents,
                updatedAt = System.currentTimeMillis(),
            )
        } else {
            BudgetEntity(
                category = category,
                monthlyLimitCents = monthlyLimitCents,
            )
        }
        dao.upsertBudget(entity)
    }

    suspend fun deleteBudget(budgetId: Long) {
        dao.deleteBudgetById(budgetId)
    }

    suspend fun saveKenyanNumber(
        slotIndex: Int,
        label: String,
        formattedPhone: String,
        isPublic: Boolean,
    ) {
        require(slotIndex in 1..MAX_KENYAN_NUMBERS) { "Only 3 Kenyan numbers are supported" }
        val existing = dao.getKenyanNumberBySlot(slotIndex)
        val entity = if (existing != null) {
            existing.copy(
                label = label.trim(),
                phoneNumber = formattedPhone,
                isPublic = isPublic,
                updatedAt = System.currentTimeMillis(),
            )
        } else {
            KenyanNumberEntity(
                slotIndex = slotIndex,
                label = label.trim(),
                phoneNumber = formattedPhone,
                isPublic = isPublic,
            )
        }
        dao.upsertKenyanNumber(entity)
    }

    suspend fun deleteKenyanNumber(id: Long) {
        dao.deleteKenyanNumberById(id)
    }

    suspend fun resetAllData() {
        database.withTransaction {
            dao.clearAllTransactions()
            dao.clearAllBudgets()
            dao.clearAllKenyanNumbers()
            dao.clearAllAccounts()
            dao.insertAccount(
                AccountEntity(
                    name = "Main Wallet",
                    type = AccountType.CHECKING,
                    initialBalanceCents = 0L,
                    accentColorHex = 0xFF2F7BFF,
                )
            )
        }
    }

    companion object {
        const val MAX_KENYAN_NUMBERS = 3
    }
}
