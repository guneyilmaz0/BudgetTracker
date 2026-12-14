package budgettracker

import budgettracker.model.Period
import budgettracker.model.TransactionType
import budgettracker.service.BudgetException
import budgettracker.service.ErrorCode
import budgettracker.util.Money
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class RecurringTest {
    private val today = LocalDate.of(2026, 11, 16)

    private fun TestEnv.addRecurring(
        user: budgettracker.model.User,
        amount: String,
        period: Period,
        start: LocalDate,
    ) = transactions.addRecurring(
        user, TransactionType.EXPENSE, Money.of(amount), user.cat("Eğlence").id, period, start, "Dizi aboneliği", today,
    )

    @Test
    fun firstTransactionIsAddedToday() {
        val env = TestEnv()
        val user = env.newUser()
        env.addRecurring(user, "99.90", Period.MONTHLY, today)
        assertEquals(1, user.recurring.size)
        assertEquals(listOf(today), user.transactions.map { it.date })
    }

    @Test
    fun weeklyCatchUpAddsMissedWeeks() {
        val env = TestEnv()
        val user = env.newUser()
        env.addRecurring(user, "50", Period.WEEKLY, today.minusDays(14))
        val dates = user.transactions.map { it.date }.sorted()
        assertEquals(listOf(today.minusDays(14), today.minusDays(7), today), dates)
    }

    @Test
    fun secondRunOnSameDayAddsNothing() {
        val env = TestEnv()
        val user = env.newUser()
        env.addRecurring(user, "50", Period.WEEKLY, today.minusDays(14))
        assertEquals(0, env.transactions.applyRecurring(user, today))
        assertEquals(3, user.transactions.size)
    }

    @Test
    fun zeroAmountIsRejected() {
        val env = TestEnv()
        val user = env.newUser()
        val error = assertFailsWith<BudgetException> {
            env.transactions.addRecurring(
                user, TransactionType.EXPENSE, BigDecimal.ZERO, user.cat("Eğlence").id,
                Period.MONTHLY, today, "", today,
            )
        }
        assertEquals(ErrorCode.AMOUNT_NOT_POSITIVE, error.code)
        assertTrue(user.recurring.isEmpty())
    }

    @Test
    fun stoppedRecurringKeepsOldTransactions() {
        val env = TestEnv()
        val user = env.newUser()
        val recurring = env.addRecurring(user, "50", Period.WEEKLY, today.minusDays(14))
        env.transactions.stopRecurring(user, recurring.id)
        assertEquals(0, env.transactions.applyRecurring(user, today.plusDays(21)))
        assertEquals(3, user.transactions.size)
    }

    @Test
    fun monthlyPaymentsKeepTheOriginalDayAfterFebruary() {
        val env = TestEnv()
        val user = env.newUser()
        val january = LocalDate.of(2026, 1, 31)
        val march = LocalDate.of(2026, 3, 31)
        val rule = env.transactions.addRecurring(
            user, TransactionType.EXPENSE, Money.of("100"), user.cat("Fatura").id,
            Period.MONTHLY, january, "Abonelik", march,
        )
        val saved = env.reopen().data.users.single()
        assertEquals(listOf(january, LocalDate.of(2026, 2, 28), march), saved.transactions.map { it.date })
        assertEquals(3, rule.generatedCount)
        assertEquals(0, env.transactions.applyRecurring(saved, march))
        assertTrue(saved.transactions.all { it.recurringId == rule.id })
    }

    @Test
    fun futurePaymentIsSavedBeforeItsFirstOccurrence() {
        val env = TestEnv()
        val user = env.newUser()
        val tomorrow = today.plusDays(1)
        env.addRecurring(user, "75", Period.WEEKLY, tomorrow)
        val saved = env.reopen().data.users.single()
        assertEquals(tomorrow, saved.recurring.single().startDate)
        assertTrue(saved.transactions.isEmpty())
    }
}
