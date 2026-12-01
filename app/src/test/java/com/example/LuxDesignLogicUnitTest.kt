package com.example

import com.example.data.DebtEntity
import com.example.data.DebtType
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.data.UserSettings
import com.example.ui.components.lux.evaluateLuxAmountExpression
import com.example.ui.components.lux.groupTransactionsByTimeBucket
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar

class LuxDesignLogicUnitTest {

    @Test
    fun userSettings_luxDesign_defaultsToFalse() {
        val defaults = UserSettings()
        assertFalse(defaults.luxDesignEnabled)
    }

    @Test
    fun evaluateLuxAmountExpression_evaluatesMathAndRejectsInvalid() {
        assertEquals(2500.0, evaluateLuxAmountExpression("1500+1000")!!, 0.001)
        assertEquals(1850.5, evaluateLuxAmountExpression("2000 - 149,5")!!, 0.001)
        assertEquals(1200.0, evaluateLuxAmountExpression("400*3")!!, 0.001)
        assertEquals(2000.0, evaluateLuxAmountExpression("500+500*3")!!, 0.001)
        assertNull(evaluateLuxAmountExpression(""))
        assertEquals(0.0, evaluateLuxAmountExpression("0")!!, 0.001)
        assertNull(evaluateLuxAmountExpression("-500"))
    }

    @Test
    fun groupTransactionsByTimeBucket_groupsTodayAndYesterdaySeparately() {
        val now = System.currentTimeMillis()
        val yesterday = Calendar.getInstance().apply {
            timeInMillis = now
            add(Calendar.DAY_OF_YEAR, -1)
        }.timeInMillis

        val txs = listOf(
            TransactionEntity(
                id = 1L,
                type = TransactionType.EXPENSE,
                amount = 1200.0,
                category = "food",
                title = "Lunch",
                dateMillis = now
            ),
            TransactionEntity(
                id = 2L,
                type = TransactionType.INCOME,
                amount = 5000.0,
                category = "salary",
                title = "Bonus",
                dateMillis = yesterday
            )
        )

        val bucketsEn = groupTransactionsByTimeBucket(txs, isArabic = false)
        assertEquals(2, bucketsEn.size)
        assertEquals("Today", bucketsEn[0].title)
        assertEquals(1, bucketsEn[0].items.size)
        assertEquals(-1200.0, bucketsEn[0].netAmount, 0.01)
        assertEquals("Yesterday", bucketsEn[1].title)
        assertEquals(1, bucketsEn[1].items.size)
        assertEquals(5000.0, bucketsEn[1].netAmount, 0.01)

        val bucketsAr = groupTransactionsByTimeBucket(txs, isArabic = true)
        assertEquals("اليوم", bucketsAr[0].title)
        assertEquals("أمس", bucketsAr[1].title)
    }

    @Test
    fun personLedgerGrouping_aggregatesNetBalanceByPersonCaseInsensitively() {
        val due = System.currentTimeMillis() + 86_400_000L
        val debts = listOf(
            DebtEntity(
                id = 1L,
                type = DebtType.OWED_TO_ME,
                personName = "Karim",
                amount = 10000.0,
                remainingAmount = 8000.0,
                dueDateMillis = due,
                isPaid = false
            ),
            DebtEntity(
                id = 2L,
                type = DebtType.OWED_BY_ME,
                personName = "karim ",
                amount = 3000.0,
                remainingAmount = 3000.0,
                dueDateMillis = due,
                isPaid = false
            )
        )

        val grouped = debts.groupBy { it.personName.trim().lowercase() }
        assertEquals(1, grouped.size)
        val personDebts = grouped["karim"]!!
        val payable = personDebts.filter { it.type == DebtType.OWED_BY_ME && !it.isPaid }.sumOf { it.remainingAmount }
        val receivable = personDebts.filter { it.type == DebtType.OWED_TO_ME && !it.isPaid }.sumOf { it.remainingAmount }
        assertEquals(8000.0, receivable, 0.01)
        assertEquals(3000.0, payable, 0.01)
        assertEquals(5000.0, receivable - payable, 0.01)
    }
}
