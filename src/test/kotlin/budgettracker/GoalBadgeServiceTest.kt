package budgettracker

import budgettracker.model.BadgeType
import budgettracker.service.ErrorCode
import budgettracker.util.Money
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GoalBadgeServiceTest {

    @Test
    fun createGoal() {
        val env = TestEnv()
        val goal = env.goals.createGoal(env.newUser(), "Yeni laptop", Money.of("25000"))
        assertEquals(0f, goal.progress)
        assertFalse(goal.isCompleted)
    }

    @Test
    fun zeroTargetIsRejected() {
        val env = TestEnv()
        val user = env.newUser()
        assertError(ErrorCode.AMOUNT_NOT_POSITIVE) { env.goals.createGoal(user, "Tatil", BigDecimal.ZERO) }
        assertTrue(user.goals.isEmpty())
    }

    @Test
    fun emptyGoalNameIsRejected() {
        val env = TestEnv()
        val user = env.newUser()
        assertError(ErrorCode.GOAL_NAME_EMPTY) { env.goals.createGoal(user, "", Money.of("5000")) }
        assertTrue(user.goals.isEmpty())
    }

    @Test
    fun addMoneyUpdatesProgress() {
        val env = TestEnv()
        val user = env.newUser()
        val goal = env.goals.createGoal(user, "Yeni laptop", Money.of("25000"))
        val updated = env.goals.addMoney(user, goal.id, Money.of("2500"))
        assertEquals(Money.of("2500"), updated.savedAmount)
        assertEquals(0.1f, updated.progress, 0.0001f)
    }

    @Test
    fun addingZeroIsRejected() {
        val env = TestEnv()
        val user = env.newUser()
        val goal = env.goals.createGoal(user, "Yeni laptop", Money.of("25000"))
        assertError(ErrorCode.AMOUNT_NOT_POSITIVE) { env.goals.addMoney(user, goal.id, BigDecimal.ZERO) }
    }

    @Test
    fun lastCentCompletesGoal() {
        val env = TestEnv()
        val user = env.newUser()
        val goal = env.goals.createGoal(user, "Yeni laptop", Money.of("25000"))
        env.goals.addMoney(user, goal.id, Money.of("24999.99"))
        val updated = env.goals.addMoney(user, goal.id, Money.of("0.01"))
        assertEquals(Money.of("25000"), updated.savedAmount)
        assertTrue(updated.isCompleted)
    }

    @Test
    fun exceedingTargetKeepsProgressAtHundred() {
        val env = TestEnv()
        val user = env.newUser()
        val goal = env.goals.createGoal(user, "Yeni laptop", Money.of("25000"))
        env.goals.addMoney(user, goal.id, Money.of("24000"))
        val updated = env.goals.addMoney(user, goal.id, Money.of("2000"))
        assertTrue(updated.isCompleted)
        assertEquals(1f, updated.progress)
    }

    @Test
    fun firstCompletedGoalGivesBadge() {
        val env = TestEnv()
        val user = env.newUser()
        val goal = env.goals.createGoal(user, "Yeni laptop", Money.of("1000"))
        env.goals.addMoney(user, goal.id, Money.of("1000"))
        assertTrue(user.hasBadge(BadgeType.GOAL_HUNTER))
    }

    @Test
    fun secondCompletedGoalDoesNotRepeatBadge() {
        val env = TestEnv()
        val user = env.newUser()
        repeat(2) {
            val goal = env.goals.createGoal(user, "Hedef $it", Money.of("1000"))
            env.goals.addMoney(user, goal.id, Money.of("1000"))
        }
        assertEquals(1, user.badges.count { it.type == BadgeType.GOAL_HUNTER })
    }

    @Test
    fun monthWithinLimitsGivesDisciplinedBadge() {
        val env = TestEnv()
        val user = env.newUser()
        env.transactions.setLimit(user, user.cat("Market").id, Money.of("1000"))
        env.transactions.setLimit(user, user.cat("Eğlence").id, Money.of("500"))
        env.expense(user, "900", "Market", OCT_10)
        env.expense(user, "450", "Eğlence", OCT_10)
        val earned = env.goals.checkBadges(user, LocalDate.of(2026, 11, 1))
        assertTrue(BadgeType.DISCIPLINED_BUDGETER in earned)
    }

    @Test
    fun exceededLimitPreventsDisciplinedBadge() {
        val env = TestEnv()
        val user = env.newUser()
        env.transactions.setLimit(user, user.cat("Market").id, Money.of("1000"))
        env.transactions.setLimit(user, user.cat("Eğlence").id, Money.of("500"))
        env.expense(user, "900", "Market", OCT_10)
        env.expense(user, "550", "Eğlence", OCT_10)
        env.goals.checkBadges(user, LocalDate.of(2026, 11, 1))
        assertFalse(user.hasBadge(BadgeType.DISCIPLINED_BUDGETER))
    }

    private fun recordDays(env: TestEnv, user: budgettracker.model.User, start: LocalDate, days: Int) {
        repeat(days) { env.expense(user, "1", "Market", start.plusDays(it.toLong())) }
    }

    @Test
    fun thirtyDayStreakGivesRegularBadge() {
        val env = TestEnv()
        val user = env.newUser()
        val start = LocalDate.of(2026, 10, 1)
        recordDays(env, user, start, 30)
        env.goals.checkBadges(user, start.plusDays(29))
        assertTrue(user.hasBadge(BadgeType.REGULAR_RECORDER))
    }

    @Test
    fun twentyNineDayStreakIsNotEnough() {
        val env = TestEnv()
        val user = env.newUser()
        val start = LocalDate.of(2026, 10, 1)
        recordDays(env, user, start, 29)
        env.goals.checkBadges(user, start.plusDays(28))
        assertFalse(user.hasBadge(BadgeType.REGULAR_RECORDER))
    }

    @Test
    fun missingDayResetsStreak() {
        val env = TestEnv()
        val user = env.newUser()
        val start = LocalDate.of(2026, 10, 1)
        recordDays(env, user, start, 15)
        recordDays(env, user, start.plusDays(16), 15)
        val today = start.plusDays(30)
        env.goals.checkBadges(user, today)
        assertFalse(user.hasBadge(BadgeType.REGULAR_RECORDER))
        assertEquals(15, env.goals.longestDailyStreak(user, today))
    }
}
