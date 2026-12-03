package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class AccountType(val label: String) {
    CHECKING("Checking"),
    SAVINGS("Savings"),
    CASH("Cash"),
    CREDIT("Credit"),
    INVESTMENT("Invest"),
}

enum class TransactionType(val label: String) {
    EXPENSE("Expense"),
    INCOME("Income"),
    TRANSFER("Transfer"),
}

enum class MoneyCategory(
    val label: String,
    val isIncomeCategory: Boolean = false,
) {
    FOOD("Food & Dining"),
    GROCERIES("Groceries"),
    TRANSPORT("Transport"),
    HOUSING("Housing & Rent"),
    UTILITIES("Bills & Utilities"),
    SHOPPING("Shopping"),
    ENTERTAINMENT("Entertainment"),
    HEALTH("Health"),
    TRAVEL("Travel"),
    SUBSCRIPTIONS("Subscriptions"),
    SALARY("Salary", isIncomeCategory = true),
    FREELANCE("Freelance", isIncomeCategory = true),
    INVESTMENT("Returns", isIncomeCategory = true),
    GIFT("Gift", isIncomeCategory = true),
    OTHER("Other"),
    ;

    companion object {
        val expenseCategories: List<MoneyCategory> = entries.filter { !it.isIncomeCategory }
        val incomeCategories: List<MoneyCategory> =
            entries.filter { it.isIncomeCategory || it == OTHER }
    }
}

enum class CurrencyOption(
    val code: String,
    val symbol: String,
    val label: String,
) {
    KES("KES", "KSh", "Kenyan Shilling"),
    USD("USD", "$", "US Dollar"),
    EUR("EUR", "€", "Euro"),
    GBP("GBP", "£", "British Pound"),
    CAD("CAD", "CA$", "Canadian Dollar"),
    AUD("AUD", "A$", "Australian Dollar"),
    JPY("JPY", "¥", "Japanese Yen"),
    INR("INR", "₹", "Indian Rupee"),
    ;

    companion object {
        fun fromCode(code: String): CurrencyOption =
            entries.firstOrNull { it.code == code } ?: KES
    }
}

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val type: AccountType,
    val initialBalanceCents: Long,
    val accentColorHex: Long,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "transactions",
    indices = [
        Index("accountId"),
        Index("targetAccountId"),
        Index("timestampMillis"),
        Index("referenceCode"),
    ],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val amountCents: Long,
    val type: TransactionType,
    val category: MoneyCategory,
    val accountId: Long,
    val targetAccountId: Long? = null,
    val note: String = "",
    val phoneNumber: String = "",
    val referenceCode: String = "",
    val timestampMillis: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "budgets",
    indices = [Index(value = ["category"], unique = true)],
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val category: MoneyCategory,
    val monthlyLimitCents: Long,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "kenyan_numbers",
    indices = [Index(value = ["slotIndex"], unique = true)],
)
data class KenyanNumberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val slotIndex: Int,
    val label: String,
    val phoneNumber: String,
    val isPublic: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis(),
)
