package com.example.data

import androidx.room.TypeConverter

class MoneyTypeConverters {
    @TypeConverter
    fun fromAccountType(value: AccountType): String = value.name

    @TypeConverter
    fun toAccountType(value: String): AccountType =
        AccountType.entries.firstOrNull { it.name == value } ?: AccountType.CHECKING

    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType =
        TransactionType.entries.firstOrNull { it.name == value } ?: TransactionType.EXPENSE

    @TypeConverter
    fun fromMoneyCategory(value: MoneyCategory): String = value.name

    @TypeConverter
    fun toMoneyCategory(value: String): MoneyCategory =
        MoneyCategory.entries.firstOrNull { it.name == value } ?: MoneyCategory.OTHER
}
