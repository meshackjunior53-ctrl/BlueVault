package com.example

import com.example.data.CurrencyOption
import com.example.util.MoneyFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun formatCents_formatsKenyanShillingsAndMasksCorrectly() {
        assertEquals("KSh1,250.50", MoneyFormatter.formatCents(125050L, CurrencyOption.KES))
        assertEquals("+KSh42.00", MoneyFormatter.formatCents(4200L, CurrencyOption.KES, includePlusSign = true))
        assertEquals("-KSh19.99", MoneyFormatter.formatCents(-1999L, CurrencyOption.KES))
        assertEquals("KSh ••••••", MoneyFormatter.formatCents(125050L, CurrencyOption.KES, masked = true))
    }

    @Test
    fun parseAmountToCents_parsesValidDecimalsAndRejectsInvalid() {
        assertEquals(1999L, MoneyFormatter.parseAmountToCents("19.99"))
        assertEquals(50000L, MoneyFormatter.parseAmountToCents("500"))
        assertNull(MoneyFormatter.parseAmountToCents(""))
        assertNull(MoneyFormatter.parseAmountToCents("abc"))
    }

    @Test
    fun normalizeKenyanPhone_formatsValidAndRejectsInvalidNumbers() {
        assertEquals("+254 712 345 678", MoneyFormatter.normalizeKenyanPhone("0712345678"))
        assertEquals("+254 112 345 678", MoneyFormatter.normalizeKenyanPhone("0112 345 678"))
        assertEquals("+254 733 111 222", MoneyFormatter.normalizeKenyanPhone("+254733111222"))
        assertEquals("+254 722 987 654", MoneyFormatter.normalizeKenyanPhone("254722987654"))
        assertNull(MoneyFormatter.normalizeKenyanPhone("0812345678"))
        assertNull(MoneyFormatter.normalizeKenyanPhone("0712345"))
    }

    @Test
    fun detectKenyanNetwork_identifiesCarriers() {
        assertEquals("Safaricom / M-Pesa", MoneyFormatter.detectKenyanNetwork("0712345678"))
        assertEquals("Airtel Money", MoneyFormatter.detectKenyanNetwork("+254 733 111 222"))
        assertEquals("Telkom / T-Kash", MoneyFormatter.detectKenyanNetwork("0770123456"))
    }
}
