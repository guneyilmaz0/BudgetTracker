package budgettracker.service

import budgettracker.data.DataStore
import budgettracker.model.Badge
import budgettracker.model.BadgeType
import budgettracker.model.SavingsGoal
import budgettracker.model.TransactionType
import budgettracker.model.User
import budgettracker.util.Money
import budgettracker.util.scaled
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

class GoalBadgeService(
    private val store: DataStore,
    private val transactions: TransactionService,
) {

    fun createGoal(user: User, name: String, target: BigDecimal): SavingsGoal {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) throw BudgetException(ErrorCode.GOAL_NAME_EMPTY)
        Money.requirePositive(target)
        val goal = SavingsGoal(name = trimmed, targetAmount = target.scaled(), savedAmount = BigDecimal.ZERO.scaled())
        user.goals.add(goal)
        store.save()
        return goal
    }

    fun addMoney(user: User, goalId: String, amount: BigDecimal, today: LocalDate = LocalDate.now()): SavingsGoal {
        Money.requirePositive(amount)
        val index = user.goals.indexOfFirst { it.id == goalId }
        if (index < 0) throw BudgetException(ErrorCode.NOT_FOUND)
        val current = user.goals[index]
        var updated = current.copy(savedAmount = (current.savedAmount + amount).scaled())
        if (updated.isCompleted && current.completedAt == null) {
            updated = updated.copy(completedAt = today)
            if (!user.hasBadge(BadgeType.GOAL_HUNTER)) {
                user.badges.add(Badge(BadgeType.GOAL_HUNTER, today))
            }
        }
        user.goals[index] = updated
        store.save()
        return updated
    }

    fun checkBadges(user: User, today: LocalDate = LocalDate.now()): List<BadgeType> {
        val earned = mutableListOf<BadgeType>()
        val lastMonth = YearMonth.from(today).minusMonths(1)
        for (type in BadgeType.entries) {
            if (user.hasBadge(type)) continue
            val qualifies = when (type) {
                BadgeType.GOAL_HUNTER -> user.goals.any { it.isCompleted }
                BadgeType.DISCIPLINED_BUDGETER -> finishedMonthWithinLimits(user, lastMonth)
                BadgeType.REGULAR_RECORDER -> longestDailyStreak(user, today) >= REGULAR_STREAK_DAYS
            }
            if (qualifies) {
                user.badges.add(Badge(type, today))
                earned.add(type)
            }
        }
        if (earned.isNotEmpty()) store.save()
        return earned
    }

    fun finishedMonthWithinLimits(user: User, month: YearMonth): Boolean {
        if (user.limits.isEmpty()) return false
        val hasExpense = user.transactions.any { it.type == TransactionType.EXPENSE && YearMonth.from(it.date) == month }
        if (!hasExpense) return false
        return user.limits.all { transactions.spentInCategory(user, it.categoryId, month) <= it.amount }
    }

    fun longestDailyStreak(user: User, today: LocalDate): Int {
        val days = sortedSetOf<LocalDate>()
        for (item in user.transactions) {
            if (item.date <= today) days.add(item.date)
        }
        var longest = 0
        var current = 0
        var previous: LocalDate? = null
        for (day in days) {
            current = if (previous?.plusDays(1) == day) current + 1 else 1
            longest = maxOf(longest, current)
            previous = day
        }
        return longest
    }

    companion object {
        const val REGULAR_STREAK_DAYS = 30
    }
}
