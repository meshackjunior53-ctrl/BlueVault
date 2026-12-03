package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MoneyDao {
    @Query("SELECT * FROM accounts ORDER BY createdAt ASC, id ASC")
    fun observeAccounts(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts ORDER BY createdAt ASC, id ASC")
    suspend fun getAccountsOnce(): List<AccountEntity>

    @Query("SELECT COUNT(*) FROM accounts")
    suspend fun countAccounts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: AccountEntity): Long

    @Update
    suspend fun updateAccount(account: AccountEntity)

    @Query("DELETE FROM accounts WHERE id = :accountId")
    suspend fun deleteAccountById(accountId: Long)

    @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC, id DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT COUNT(*) FROM transactions WHERE referenceCode = :referenceCode AND referenceCode != ''")
    suspend fun countTransactionsByReference(referenceCode: String): Int

    @Query("SELECT DISTINCT referenceCode FROM transactions WHERE referenceCode != ''")
    fun observeReferenceCodes(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :transactionId")
    suspend fun deleteTransactionById(transactionId: Long)

    @Query("DELETE FROM transactions WHERE accountId = :accountId OR targetAccountId = :accountId")
    suspend fun deleteTransactionsForAccount(accountId: Long)

    @Query("SELECT * FROM budgets ORDER BY monthlyLimitCents DESC")
    fun observeBudgets(): Flow<List<BudgetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: BudgetEntity): Long

    @Query("SELECT * FROM budgets WHERE category = :category LIMIT 1")
    suspend fun getBudgetByCategory(category: MoneyCategory): BudgetEntity?

    @Query("DELETE FROM budgets WHERE id = :budgetId")
    suspend fun deleteBudgetById(budgetId: Long)

    @Query("SELECT * FROM kenyan_numbers ORDER BY slotIndex ASC")
    fun observeKenyanNumbers(): Flow<List<KenyanNumberEntity>>

    @Query("SELECT * FROM kenyan_numbers WHERE slotIndex = :slotIndex LIMIT 1")
    suspend fun getKenyanNumberBySlot(slotIndex: Int): KenyanNumberEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKenyanNumber(number: KenyanNumberEntity): Long

    @Query("DELETE FROM kenyan_numbers WHERE id = :id")
    suspend fun deleteKenyanNumberById(id: Long)

    @Query("DELETE FROM kenyan_numbers")
    suspend fun clearAllKenyanNumbers()

    @Query("DELETE FROM transactions")
    suspend fun clearAllTransactions()

    @Query("DELETE FROM budgets")
    suspend fun clearAllBudgets()

    @Query("DELETE FROM accounts")
    suspend fun clearAllAccounts()
}
