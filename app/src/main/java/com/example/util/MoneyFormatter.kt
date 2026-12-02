package com.example.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.LocalGroceryStore
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.AccountType
import com.example.data.CurrencyOption
import com.example.data.MoneyCategory
import com.example.ui.theme.ChartAmber
import com.example.ui.theme.ChartCobalt
import com.example.ui.theme.ChartCoral
import com.example.ui.theme.ChartCyan
import com.example.ui.theme.ChartIndigo
import com.example.ui.theme.ChartMint
import com.example.ui.theme.ChartTeal
import com.example.ui.theme.ChartViolet
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object MoneyFormatter {

    fun formatCents(
        cents: Long,
        currency: CurrencyOption,
        includePlusSign: Boolean = false,
        masked: Boolean = false,
    ): String {
        if (masked) return "${currency.symbol} ••••••"
        val isNegative = cents < 0
        val absValue = abs(cents) / 100.0
        val numberFormat = NumberFormat.getNumberInstance(Locale.US).apply {
            if (currency == CurrencyOption.JPY) {
                minimumFractionDigits = 0
                maximumFractionDigits = 0
            } else {
                minimumFractionDigits = 2
                maximumFractionDigits = 2
            }
        }
        val formattedNumber = numberFormat.format(absValue)
        val sign = when {
            isNegative -> "-"
            includePlusSign && cents > 0 -> "+"
            else -> ""
        }
        return "$sign${currency.symbol}$formattedNumber"
    }

    fun formatInputFromCents(cents: Long): String {
        val absCents = abs(cents)
        val dollars = absCents / 100
        val remCents = absCents % 100
        return if (remCents == 0L) {
            dollars.toString()
        } else {
            String.format(Locale.US, "%d.%02d", dollars, remCents)
        }
    }

    fun parseAmountToCents(raw: String): Long? {
        val cleaned = raw.trim().replace(",", "")
        if (cleaned.isEmpty()) return null
        val parsed = cleaned.toDoubleOrNull() ?: return null
        if (parsed.isNaN() || parsed.isInfinite()) return null
        return (parsed * 100.0).roundToLong()
    }

    fun formatMonthYear(year: Int, monthZeroBased: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
    }

    fun formatDayHeader(timestampMillis: Long): String {
        val target = Calendar.getInstance().apply { timeInMillis = timestampMillis }
        val today = Calendar.getInstance()
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }

        return when {
            isSameDay(target, today) -> "Today"
            isSameDay(target, yesterday) -> "Yesterday"
            target.get(Calendar.YEAR) == today.get(Calendar.YEAR) ->
                SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(timestampMillis))
            else ->
                SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(timestampMillis))
        }
    }

    fun formatShortDateTime(timestampMillis: Long): String {
        return SimpleDateFormat("MMM d · h:mm a", Locale.getDefault()).format(Date(timestampMillis))
    }

    fun formatShortDayLabel(timestampMillis: Long): String {
        return SimpleDateFormat("EEE", Locale.getDefault()).format(Date(timestampMillis))
    }

    /**
     * Validates and formats Kenyan mobile numbers (07XXXXXXXX, 01XXXXXXXX, 254..., +254...)
     * into standardized `+254 XXX XXX XXX` format. Returns null if invalid.
     */
    fun normalizeKenyanPhone(raw: String): String? {
        val digitsOnly = raw.filter { it.isDigit() }
        val subscriber = when {
            digitsOnly.startsWith("254") && digitsOnly.length == 12 -> digitsOnly.substring(3)
            digitsOnly.startsWith("0") && digitsOnly.length == 10 -> digitsOnly.substring(1)
            digitsOnly.length == 9 -> digitsOnly
            else -> return null
        }
        if (subscriber.length != 9) return null
        if (!subscriber.startsWith("7") && !subscriber.startsWith("1")) return null
        return "+254 ${subscriber.substring(0, 3)} ${subscriber.substring(3, 6)} ${subscriber.substring(6, 9)}"
    }

    fun detectKenyanNetwork(formattedOrRaw: String): String {
        val normalized = normalizeKenyanPhone(formattedOrRaw) ?: return "Kenya Mobile"
        val prefix3 = normalized.removePrefix("+254 ").take(3)
        val p = prefix3.toIntOrNull() ?: return "Kenya Mobile"
        return when {
            p in 700..729 || p in 740..743 || p in 745..746 || p == 748 ||
                p in 757..759 || p in 768..769 || p in 790..799 || p in 110..115 -> "Safaricom / M-Pesa"
            p in 730..739 || p in 750..756 || p in 780..789 || p in 100..109 -> "Airtel Money"
            p in 770..779 -> "Telkom / T-Kash"
            p in 763..766 -> "Equitel"
            else -> "Kenya Mobile"
        }
    }

    private fun isSameDay(a: Calendar, b: Calendar): Boolean =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
}

fun MoneyCategory.icon(): ImageVector = when (this) {
    MoneyCategory.FOOD -> Icons.Rounded.Restaurant
    MoneyCategory.GROCERIES -> Icons.Rounded.LocalGroceryStore
    MoneyCategory.TRANSPORT -> Icons.Rounded.DirectionsCar
    MoneyCategory.HOUSING -> Icons.Rounded.Home
    MoneyCategory.UTILITIES -> Icons.Rounded.Bolt
    MoneyCategory.SHOPPING -> Icons.Rounded.ShoppingBag
    MoneyCategory.ENTERTAINMENT -> Icons.Rounded.Movie
    MoneyCategory.HEALTH -> Icons.Rounded.Favorite
    MoneyCategory.TRAVEL -> Icons.Rounded.Flight
    MoneyCategory.SUBSCRIPTIONS -> Icons.Rounded.Subscriptions
    MoneyCategory.SALARY -> Icons.Rounded.Payments
    MoneyCategory.FREELANCE -> Icons.Rounded.Laptop
    MoneyCategory.INVESTMENT -> Icons.Rounded.TrendingUp
    MoneyCategory.GIFT -> Icons.Rounded.CardGiftcard
    MoneyCategory.OTHER -> Icons.Rounded.Category
}

fun MoneyCategory.accentColor(): Color = when (this) {
    MoneyCategory.FOOD -> ChartCoral
    MoneyCategory.GROCERIES -> ChartTeal
    MoneyCategory.TRANSPORT -> ChartCobalt
    MoneyCategory.HOUSING -> ChartIndigo
    MoneyCategory.UTILITIES -> ChartAmber
    MoneyCategory.SHOPPING -> ChartViolet
    MoneyCategory.ENTERTAINMENT -> ChartCyan
    MoneyCategory.HEALTH -> Color(0xFFFB7185)
    MoneyCategory.TRAVEL -> Color(0xFF60A5FA)
    MoneyCategory.SUBSCRIPTIONS -> Color(0xFFA78BFA)
    MoneyCategory.SALARY -> ChartMint
    MoneyCategory.FREELANCE -> ChartCyan
    MoneyCategory.INVESTMENT -> ChartCobalt
    MoneyCategory.GIFT -> ChartAmber
    MoneyCategory.OTHER -> Color(0xFF64748B)
}

fun AccountType.icon(): ImageVector = when (this) {
    AccountType.CHECKING -> Icons.Rounded.AccountBalance
    AccountType.SAVINGS -> Icons.Rounded.Savings
    AccountType.CASH -> Icons.Rounded.AccountBalanceWallet
    AccountType.CREDIT -> Icons.Rounded.CreditCard
    AccountType.INVESTMENT -> Icons.Rounded.TrendingUp
}
