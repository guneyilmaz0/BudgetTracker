package budgettracker

import budgettracker.model.WarningLevel
import budgettracker.service.BudgetException
import budgettracker.service.ErrorCode
import budgettracker.util.Money
import java.time.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class LimitTest {
    private val november = YearMonth.of(2026, 11)

    private fun levelFor(spent: String): Pair<WarningLevel, String> {
        val env = TestEnv()
        val user = env.newUser()
        env.transactions.setLimit(user, user.cat("Market").id, Money.of("1000"))
        env.expense(user, spent, "Market", NOV_10)
        val status = env.transactions.checkLimit(user, user.cat("Market").id, november)!!
        return status.level to status.overAmount.toPlainString()
    }

    @Test
    fun setLimit() {
        val env = TestEnv()
        val user = env.newUser()
        env.transactions.setLimit(user, user.cat("Eğlence").id, Money.of("1000"))
        assertEquals(Money.of("1000"), user.limits.single().amount)
    }

    @Test
    fun zeroLimitIsRejected() {
        assertEquals(ErrorCode.AMOUNT_NOT_POSITIVE, assertFailsWith<BudgetException> { Money.parsePositive("0") }.code)
    }

    @Test
    fun negativeLimitIsRejected() {
        val env = TestEnv()
        val user = env.newUser()
        assertFailsWith<BudgetException> {
            env.transactions.setLimit(user, user.cat("Eğlence").id, Money.of("-200"))
        }
        assertEquals(0, user.limits.size)
    }

    @Test
    fun changingLimitRecalculatesWarning() {
        val env = TestEnv()
        val user = env.newUser()
        val id = user.cat("Eğlence").id
        env.transactions.setLimit(user, id, Money.of("1000"))
        env.expense(user, "900", "Eğlence", NOV_10)
        assertEquals(WarningLevel.YELLOW, env.transactions.checkLimit(user, id, november)?.level)
        env.transactions.setLimit(user, id, Money.of("1500"))
        assertEquals(1, user.limits.size)
        assertEquals(WarningLevel.NORMAL, env.transactions.checkLimit(user, id, november)?.level)
    }

    @Test
    fun limitIsKeptAfterRestart() {
        val env = TestEnv()
        val user = env.newUser()
        env.transactions.setLimit(user, user.cat("Eğlence").id, Money.of("1000"))
        assertEquals(Money.of("1000"), env.reopen().data.users.single().limits.single().amount)
    }

    @Test
    fun belowEightyPercentHasNoWarning() {
        assertEquals(WarningLevel.NORMAL, levelFor("799.99").first)
    }

    @Test
    fun exactlyEightyPercentIsYellow() {
        assertEquals(WarningLevel.YELLOW, levelFor("800").first)
    }

    @Test
    fun justBelowLimitIsYellow() {
        assertEquals(WarningLevel.YELLOW, levelFor("999.99").first)
    }

    @Test
    fun exactlyAtLimitIsYellow() {
        assertEquals(WarningLevel.YELLOW, levelFor("1000").first)
    }

    @Test
    fun oneCentOverLimitIsRed() {
        assertEquals(WarningLevel.RED to "0.01", levelFor("1000.01"))
    }

    @Test
    fun overLimitShowsExceededAmount() {
        assertEquals(WarningLevel.RED to "150.00", levelFor("1150"))
    }

    @Test
    fun categoryWithoutLimitHasNoWarning() {
        val env = TestEnv()
        val user = env.newUser()
        env.expense(user, "2000", "Ulaşım", NOV_10)
        assertNull(env.transactions.checkLimit(user, user.cat("Ulaşım").id, november))
    }

    @Test
    fun previousMonthIsNotCounted() {
        val env = TestEnv()
        val user = env.newUser()
        val id = user.cat("Market").id
        env.transactions.setLimit(user, id, Money.of("1000"))
        env.expense(user, "1200", "Market", OCT_10)
        env.expense(user, "100", "Market", NOV_10)
        assertEquals(WarningLevel.NORMAL, env.transactions.checkLimit(user, id, november)?.level)
    }
}
