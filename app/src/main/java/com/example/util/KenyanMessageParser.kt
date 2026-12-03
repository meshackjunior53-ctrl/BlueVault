package com.example.util

import com.example.data.MoneyCategory
import com.example.data.TransactionType
import java.security.MessageDigest
import java.util.Locale

data class ParsedMessageTransaction(
    val title: String,
    val amountCents: Long,
    val type: TransactionType,
    val category: MoneyCategory,
    val phoneNumber: String,
    val referenceCode: String,
    val providerHint: String,
    val note: String,
    val rawMessage: String,
)

object KenyanMessageParser {

    private val amountRegex = Regex(
        """(?i)(?:ksh|kes)\.?\s*([0-9]{1,3}(?:,[0-9]{3})*(?:\.[0-9]{1,2})?|[0-9]+(?:\.[0-9]{1,2})?)"""
    )

    private val leadingRefRegex = Regex("""^\s*([A-Z0-9]{8,14})\s+Confirmed\b""", RegexOption.IGNORE_CASE)
    private val refFieldRegex = Regex("""(?i)\b(?:ref(?:erence)?|txn(?:\s*id)?|code)\s*[:#-]?\s*([A-Z0-9]{6,16})\b""")
    private val phoneRegex = Regex("""(?:\+?254|0)[17][0-9\s-]{8,11}""")

    private val sentToRegex = Regex("""(?i)\b(?:sent|paid)\s+to\s+([A-Za-z0-9 &'.\-/]{2,48}?)(?=\s+(?:on\s+\d|for\s+account|at\s+\d|\+?254|0[17]\d{8}|[.\n]|$))""")
    private val receivedFromRegex = Regex("""(?i)\breceived\b.*?\bfrom\s+([A-Za-z0-9 &'.\-/]{2,48}?)(?=\s+(?:on\s+\d|at\s+\d|\+?254|0[17]\d{8}|[.\n]|$))""")
    private val withdrawFromRegex = Regex("""(?i)\bwithdraw(?:n)?\b.*?\bfrom\s+([A-Za-z0-9 &'.\-/]{2,48}?)(?=\s+(?:on\s+\d|at\s+\d|new\s+m-?pesa|[.\n]|$))""")
    private val paybillAccountRegex = Regex("""(?i)\bfor\s+account\s+([A-Za-z0-9\-_/]{1,24})""")

    private val providerMentionRegex = Regex("""(?i)\b(m-?pesa|mpesa|airtel\s*money|t-?kash|equitel|kcb|equity|co-?op|ncba|absa|stanbic|i&m|family\s*bank)\b""")

    private val balanceClauseRegex = Regex("""(?i)\b(?:new\s+(?:m-?pesa|airtel\s*money|account|wallet)\s+)?balance\s+is\b.*""")

    fun parseSingle(rawMessage: String, senderHint: String = ""): ParsedMessageTransaction? {
        val text = rawMessage.trim()
        if (text.length < 12) return null

        // Only consider the transaction segment before any "New M-PESA balance is ..." clause
        // so we extract the transaction amount rather than the remaining wallet balance.
        val transactionSegment = balanceClauseRegex.replace(text, " ").trim()
        val amountMatch = amountRegex.find(transactionSegment) ?: amountRegex.find(text) ?: return null
        val amountCents = MoneyFormatter.parseAmountToCents(amountMatch.groupValues[1]) ?: return null
        if (amountCents <= 0L) return null

        val lower = text.lowercase(Locale.getDefault())
        val isLikelyFinancial = containsFinancialSignal(lower, senderHint)
        if (!isLikelyFinancial) return null

        val type = detectTransactionType(lower)
        val counterparty = extractCounterparty(transactionSegment, type)
        val phone = extractKenyanPhone(transactionSegment) ?: extractKenyanPhone(text).orEmpty()
        val provider = detectProvider(text, senderHint, phone)
        val ref = extractReferenceCode(text, amountCents, type)
        val title = buildTitle(type, counterparty, lower, provider)
        val category = inferCategory(type, "$counterparty $lower")
        val acctRef = paybillAccountRegex.find(transactionSegment)?.groupValues?.getOrNull(1)?.trim()

        val noteParts = buildList {
            add("Auto-parsed ($provider)")
            if (!acctRef.isNullOrBlank()) add("Acct: $acctRef")
            if (ref.isNotBlank() && !ref.startsWith("HASH:")) add("Ref: $ref")
        }

        return ParsedMessageTransaction(
            title = title,
            amountCents = amountCents,
            type = type,
            category = category,
            phoneNumber = phone,
            referenceCode = ref,
            providerHint = provider,
            note = noteParts.joinToString(" · "),
            rawMessage = text,
        )
    }

    fun parseBatch(rawInput: String, senderHint: String = ""): List<ParsedMessageTransaction> {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return emptyList()

        // Split multi-message pastes either on blank lines or right before M-Pesa confirmation codes
        val chunks = trimmed
            .split(Regex("""(?:\r?\n\s*\r?\n+|(?=(?<!^)\b[A-Z0-9]{8,14}\s+Confirmed\b))"""))
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val results = mutableListOf<ParsedMessageTransaction>()
        val seenRefs = mutableSetOf<String>()
        for (chunk in chunks) {
            val parsed = parseSingle(chunk, senderHint)
            if (parsed != null && seenRefs.add(parsed.referenceCode)) {
                results += parsed
            }
        }
        if (results.isEmpty()) {
            parseSingle(trimmed, senderHint)?.let { results += it }
        }
        return results
    }

    private fun containsFinancialSignal(lower: String, senderHint: String): Boolean {
        val senderLower = senderHint.lowercase(Locale.getDefault())
        if (senderLower.contains("mpesa") ||
            senderLower.contains("m-pesa") ||
            senderLower.contains("airtel") ||
            senderLower.contains("tkash") ||
            senderLower.contains("equitel") ||
            senderLower.contains("safaricom")
        ) {
            return true
        }
        return listOf(
            "confirmed",
            "sent to",
            "paid to",
            "received",
            "withdraw",
            "airtime",
            "deposited",
            "credited",
            "debited",
            "transferred",
            "m-pesa",
            "mpesa",
            "airtel money",
            "t-kash",
            "equitel",
            "fuliza",
            "m-shwari",
            "paybill",
            "till",
        ).any { lower.contains(it) }
    }

    private fun detectTransactionType(lower: String): TransactionType {
        val incomeSignals = listOf(
            "you have received",
            "received ksh",
            "received kes",
            "credited",
            "deposited",
            "has been credited",
            "cash in",
            "give ksh",
            "incoming",
            "reversal",
            "refund",
        )
        if (incomeSignals.any { lower.contains(it) }) {
            return TransactionType.INCOME
        }
        if (lower.contains("received") && lower.contains("from") && !lower.contains("withdraw")) {
            return TransactionType.INCOME
        }
        return TransactionType.EXPENSE
    }

    private fun extractCounterparty(segment: String, type: TransactionType): String {
        val regexList = when (type) {
            TransactionType.INCOME -> listOf(receivedFromRegex)
            TransactionType.EXPENSE, TransactionType.TRANSFER -> listOf(
                sentToRegex,
                withdrawFromRegex,
            )
        }
        for (regex in regexList) {
            val raw = regex.find(segment)?.groupValues?.getOrNull(1)?.trim()
            if (!raw.isNullOrBlank()) {
                return cleanCounterpartyName(raw)
            }
        }
        return ""
    }

    private fun cleanCounterpartyName(raw: String): String {
        return raw
            .replace(Regex("""\s+"""), " ")
            .trim('.', ',', '-', ' ')
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                if (word.length <= 3 && word.all { it.isUpperCase() }) {
                    word
                } else {
                    word.lowercase(Locale.getDefault())
                        .replaceFirstChar { it.titlecase(Locale.getDefault()) }
                }
            }
            .take(40)
    }

    private fun extractKenyanPhone(text: String): String? {
        for (match in phoneRegex.findAll(text)) {
            val normalized = MoneyFormatter.normalizeKenyanPhone(match.value)
            if (normalized != null) return normalized
        }
        return null
    }

    private fun detectProvider(text: String, senderHint: String, phone: String): String {
        val combined = "$senderHint $text"
        val matched = providerMentionRegex.find(combined)?.groupValues?.getOrNull(1)
        if (!matched.isNullOrBlank()) {
            val low = matched.lowercase(Locale.getDefault())
            return when {
                low.contains("mpesa") || low.contains("m-pesa") -> "M-Pesa"
                low.contains("airtel") -> "Airtel Money"
                low.contains("kash") -> "T-Kash"
                low.contains("equitel") -> "Equitel"
                else -> matched.uppercase(Locale.getDefault())
            }
        }
        if (phone.isNotBlank()) {
            return MoneyFormatter.detectKenyanNetwork(phone)
        }
        return "Mobile Money"
    }

    private fun extractReferenceCode(
        text: String,
        amountCents: Long,
        type: TransactionType,
    ): String {
        val leading = leadingRefRegex.find(text)?.groupValues?.getOrNull(1)?.uppercase(Locale.US)
        if (!leading.isNullOrBlank()) return leading

        val fieldRef = refFieldRegex.find(text)?.groupValues?.getOrNull(1)?.uppercase(Locale.US)
        if (!fieldRef.isNullOrBlank()) return fieldRef

        val normalized = text.lowercase(Locale.US).replace(Regex("""\s+"""), " ").trim()
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("${type.name}|$amountCents|$normalized".toByteArray())
            .take(8)
            .joinToString("") { "%02X".format(it) }
        return "HASH:$digest"
    }

    private fun buildTitle(
        type: TransactionType,
        counterparty: String,
        lower: String,
        provider: String,
    ): String {
        if (lower.contains("airtime") || lower.contains("bundles")) {
            return if (counterparty.isNotBlank()) "Airtime · $counterparty" else "$provider Airtime"
        }
        if (lower.contains("withdraw")) {
            return if (counterparty.isNotBlank()) "Withdraw · $counterparty" else "$provider Withdrawal"
        }
        if (lower.contains("fuliza")) {
            return "Fuliza Repayment"
        }
        if (counterparty.isNotBlank()) {
            return counterparty
        }
        return when (type) {
            TransactionType.INCOME -> "$provider Received"
            TransactionType.EXPENSE -> "$provider Payment"
            TransactionType.TRANSFER -> "$provider Transfer"
        }
    }

    private fun inferCategory(type: TransactionType, combinedLower: String): MoneyCategory {
        val lower = combinedLower.lowercase(Locale.getDefault())
        if (type == TransactionType.INCOME) {
            return when {
                lower.contains("salary") || lower.contains("payroll") -> MoneyCategory.SALARY
                lower.contains("dividend") || lower.contains("interest") || lower.contains("m-shwari") -> MoneyCategory.INVESTMENT
                lower.contains("gift") -> MoneyCategory.GIFT
                else -> MoneyCategory.FREELANCE
            }
        }
        return when {
            lower.containsAny("naivas", "carrefour", "quickmart", "chandarana", "cleanshelf", "supermarket", "grocer", "market") ->
                MoneyCategory.GROCERIES
            lower.containsAny("kplc", "kenya power", "nairobi water", "zuku", "safaricom home", "airtime", "bundles", "token", "electric", "water", "wifi", "internet") ->
                MoneyCategory.UTILITIES
            lower.containsAny("uber", "bolt", "little", "matatu", "super metro", "sgr", "kenya airways", "jambojet", "shell", "total", "rubis", "ola", "fuel", "petrol", "stage") ->
                MoneyCategory.TRANSPORT
            lower.containsAny("java", "kfc", "artcaffe", "chicken inn", "pizza", "galitos", "restaurant", "cafe", "hotel", "bistro", "grill", "eat", "food") ->
                MoneyCategory.FOOD
            lower.containsAny("rent", "landlord", "apartments", "estate", "house") ->
                MoneyCategory.HOUSING
            lower.containsAny("pharmacy", "chemist", "hospital", "clinic", "aga khan", "nairobi hospital", "medic", "goodlife") ->
                MoneyCategory.HEALTH
            lower.containsAny("netflix", "spotify", "showmax", "youtube", "apple", "google play", "dstv", "gotv", "startimes") ->
                MoneyCategory.SUBSCRIPTIONS
            lower.containsAny("cinema", "imax", "ticket", "event", "bet", "sport") ->
                MoneyCategory.ENTERTAINMENT
            lower.containsAny("jumia", "kilimall", "shop", "mall", "boutique", "store", "hardware") ->
                MoneyCategory.SHOPPING
            else -> MoneyCategory.OTHER
        }
    }

    private fun String.containsAny(vararg keywords: String): Boolean =
        keywords.any { this.contains(it) }
}
