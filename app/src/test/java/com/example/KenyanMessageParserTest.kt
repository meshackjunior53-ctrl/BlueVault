package com.example

import com.example.data.MoneyCategory
import com.example.data.TransactionType
import com.example.util.KenyanMessageParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class KenyanMessageParserTest {

    @Test
    fun parseSingle_mpesaReceived_extractsIncomeCounterpartyPhoneAndRef() {
        val sms = "SJ84K9L2M1 Confirmed. You have received Ksh2,500.00 from JOHN KAMAU 0712345678 on 2/12/26 at 10:15 AM. New M-PESA balance is Ksh14,200.00."
        val parsed = KenyanMessageParser.parseSingle(sms, senderHint = "MPESA")
        assertNotNull(parsed)
        assertEquals(TransactionType.INCOME, parsed!!.type)
        assertEquals(250_000L, parsed.amountCents)
        assertEquals("John Kamau", parsed.title)
        assertEquals("+254 712 345 678", parsed.phoneNumber)
        assertEquals("SJ84K9L2M1", parsed.referenceCode)
    }

    @Test
    fun parseSingle_mpesaBuyGoodsGroceries_detectsExpenseAndCategory() {
        val sms = "TJ11A2B3C4 Confirmed. Ksh1,450.50 paid to NAIVAS SUPERMARKET. on 2/12/26 at 1:40 PM. New M-PESA balance is Ksh9,000.00."
        val parsed = KenyanMessageParser.parseSingle(sms)
        assertNotNull(parsed)
        assertEquals(TransactionType.EXPENSE, parsed!!.type)
        assertEquals(145_050L, parsed.amountCents)
        assertEquals(MoneyCategory.GROCERIES, parsed.category)
        assertEquals("Naivas Supermarket", parsed.title)
        assertEquals("TJ11A2B3C4", parsed.referenceCode)
    }

    @Test
    fun parseSingle_mpesaPaybillKplc_detectsUtilitiesAndAccountRef() {
        val sms = "UA99X8Y7Z6 Confirmed. Ksh2,000.00 sent to KPLC PREPAID for account 14253678901 on 2/12/26 at 8:00 AM. New M-PESA balance is Ksh5,000.00."
        val parsed = KenyanMessageParser.parseSingle(sms)
        assertNotNull(parsed)
        assertEquals(TransactionType.EXPENSE, parsed!!.type)
        assertEquals(200_000L, parsed.amountCents)
        assertEquals(MoneyCategory.UTILITIES, parsed.category)
        assertEquals("UA99X8Y7Z6", parsed.referenceCode)
    }

    @Test
    fun parseSingle_airtelMoneySent_parsesKesAndPhone() {
        val sms = "Confirmed. KES 750.00 sent to MARY WAMBUI +254733111222 via Airtel Money. Ref: AM456789. New balance is KES 3,200.00."
        val parsed = KenyanMessageParser.parseSingle(sms, senderHint = "AirtelMoney")
        assertNotNull(parsed)
        assertEquals(TransactionType.EXPENSE, parsed!!.type)
        assertEquals(75_000L, parsed.amountCents)
        assertEquals("+254 733 111 222", parsed.phoneNumber)
        assertEquals("AM456789", parsed.referenceCode)
    }

    @Test
    fun parseBatch_deduplicatesSameReferenceCodeAndIgnoresNonFinancialSms() {
        val batch = """
            SJ84K9L2M1 Confirmed. You have received Ksh2,500.00 from JOHN KAMAU 0712345678 on 2/12/26 at 10:15 AM.

            SJ84K9L2M1 Confirmed. You have received Ksh2,500.00 from JOHN KAMAU 0712345678 on 2/12/26 at 10:15 AM.

            TK22P3Q4R5 Confirmed. You bought Ksh100.00 of airtime on 2/12/26 at 11:00 AM.
        """.trimIndent()
        val parsed = KenyanMessageParser.parseBatch(batch)
        assertEquals(2, parsed.size)
        assertEquals("SJ84K9L2M1", parsed[0].referenceCode)
        assertEquals("TK22P3Q4R5", parsed[1].referenceCode)
        assertEquals(MoneyCategory.UTILITIES, parsed[1].category)
        assertNull(KenyanMessageParser.parseSingle("Hey, let's meet at 5pm!"))
    }
}
