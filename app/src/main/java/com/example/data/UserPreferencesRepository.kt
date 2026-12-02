package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPrefsDataStore by preferencesDataStore(name = "bluevault_prefs")

data class UserPreferences(
    val currency: CurrencyOption = CurrencyOption.KES,
    val hideBalances: Boolean = false,
    val isPublicLedger: Boolean = true,
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val HIDE_BALANCES = booleanPreferencesKey("hide_balances")
        val IS_PUBLIC_LEDGER = booleanPreferencesKey("is_public_ledger")
    }

    val preferencesFlow: Flow<UserPreferences> = context.userPrefsDataStore.data.map { prefs ->
        UserPreferences(
            currency = CurrencyOption.fromCode(prefs[Keys.CURRENCY_CODE] ?: CurrencyOption.KES.code),
            hideBalances = prefs[Keys.HIDE_BALANCES] ?: false,
            isPublicLedger = prefs[Keys.IS_PUBLIC_LEDGER] ?: true,
        )
    }

    suspend fun setCurrency(currency: CurrencyOption) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.CURRENCY_CODE] = currency.code
        }
    }

    suspend fun setHideBalances(hide: Boolean) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.HIDE_BALANCES] = hide
        }
    }

    suspend fun setPublicLedger(isPublic: Boolean) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.IS_PUBLIC_LEDGER] = isPublic
        }
    }
}
