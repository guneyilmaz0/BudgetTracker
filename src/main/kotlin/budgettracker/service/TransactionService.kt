package budgettracker.service

import budgettracker.data.DataStore
import budgettracker.model.BudgetLimit
import budgettracker.model.Category
import budgettracker.model.Period
import budgettracker.model.RecurringTransaction
import budgettracker.model.Transaction
import budgettracker.model.TransactionType
import budgettracker.model.User
import budgettracker.model.WarningLevel
import budgettracker.util.Money
import budgettracker.util.normalizedKey
import budgettracker.util.scaled
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

data class LimitStatus(
    val limit: BigDecimal,
    val spent: BigDecimal,
    val level: WarningLevel,
) {
    val overAmount: BigDecimal get() = (spent - limit).max(BigDecimal.ZERO).scaled()
}

class TransactionService(private val store: DataStore) {

    fun addTransaction(
        user: User,
        type: TransactionType,
        amount: BigDecimal,
        categoryId: String?,
        date: LocalDate,
        description: String = "",
    ): Transaction {
        Money.requirePositive(amount)
        val category = requireCategory(user, categoryId)
        val transaction = Transaction(
            type = type,
            amount = amount.scaled(),
            categoryId = category.id,
            date = date,
            description = description.trim(),
        )
        user.transactions.add(transaction)
        store.save()
        return transaction
    }

    fun editTransaction(
        user: User,
        id: String,
        type: TransactionType,
        amount: BigDecimal,
        categoryId: String?,
        date: LocalDate,
        description: String,
    ): Transaction {
        Money.requirePositive(amount)
        val category = requireCategory(user, categoryId)
        val index = user.transactions.indexOfFirst { it.id == id }
        if (index < 0) throw BudgetException(ErrorCode.NOT_FOUND)
        val updated = user.transactions[index].copy(
            type = type,
            amount = amount.scaled(),
            categoryId = category.id,
            date = date,
            description = description.trim(),
        )
        user.transactions[index] = updated
        store.save()
        return updated
    }

    fun deleteTransaction(user: User, id: String) {
        if (!user.transactions.removeIf { it.id == id }) throw BudgetException(ErrorCode.NOT_FOUND)
        store.save()
    }

    fun listTransactions(user: User, categoryId: String? = null, month: YearMonth? = null): List<Transaction> {
        val items = user.transactions.filter { item ->
            val matchesCategory = categoryId == null || item.categoryId == categoryId
            val matchesMonth = month == null || YearMonth.from(item.date) == month
            matchesCategory && matchesMonth
        }
        return items.sortedByDescending { it.date }
    }

    fun balance(user: User): BigDecimal {
        var balance = BigDecimal.ZERO
        for (item in user.transactions) {
            if (item.type == TransactionType.INCOME) {
                balance += item.amount
            } else {
                balance -= item.amount
            }
        }
        return balance.scaled()
    }

    fun addCategory(user: User, name: String): Category {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) throw BudgetException(ErrorCode.CATEGORY_NAME_EMPTY)
        val key = trimmed.normalizedKey()
        if (user.categories.any { it.name.normalizedKey() == key }) {
            throw BudgetException(ErrorCode.CATEGORY_EXISTS)
        }
        val category = Category(name = trimmed)
        user.categories.add(category)
        store.save()
        return category
    }

    fun setLimit(user: User, categoryId: String?, amount: BigDecimal): BudgetLimit {
        Money.requirePositive(amount)
        val category = requireCategory(user, categoryId)
        val limit = BudgetLimit(category.id, amount.scaled())
        user.limits.removeIf { it.categoryId == category.id }
        user.limits.add(limit)
        store.save()
        return limit
    }

    fun removeLimit(user: User, categoryId: String) {
        user.limits.removeIf { it.categoryId == categoryId }
        store.save()
    }

    fun spentInCategory(user: User, categoryId: String, month: YearMonth): BigDecimal {
        var spent = BigDecimal.ZERO
        for (item in user.transactions) {
            if (item.type != TransactionType.EXPENSE || item.categoryId != categoryId) continue
            if (YearMonth.from(item.date) == month) spent += item.amount
        }
        return spent.scaled()
    }

    fun checkLimit(user: User, categoryId: String, month: YearMonth): LimitStatus? {
        val limit = user.limits.firstOrNull { it.categoryId == categoryId } ?: return null
        val spent = spentInCategory(user, categoryId, month)
        val level = when {
            spent > limit.amount -> WarningLevel.RED
            spent >= limit.amount * WARNING_RATIO -> WarningLevel.YELLOW
            else -> WarningLevel.NORMAL
        }
        return LimitStatus(limit.amount, spent, level)
    }

    fun addRecurring(
        user: User,
        type: TransactionType,
        amount: BigDecimal,
        categoryId: String?,
        period: Period,
        startDate: LocalDate,
        description: String,
        today: LocalDate = LocalDate.now(),
    ): RecurringTransaction {
        Money.requirePositive(amount)
        val category = requireCategory(user, categoryId)
        val recurring = RecurringTransaction(
            type = type,
            amount = amount.scaled(),
            categoryId = category.id,
            period = period,
            startDate = startDate,
            description = description.trim(),
        )
        user.recurring.add(recurring)
        generateDueTransactions(user, today)
        store.save()
        return user.recurring.last()
    }

    fun applyRecurring(user: User, today: LocalDate = LocalDate.now()): Int {
        val added = generateDueTransactions(user, today)
        if (added > 0) store.save()
        return added
    }

    private fun generateDueTransactions(user: User, today: LocalDate): Int {
        var added = 0
        for (index in user.recurring.indices) {
            val item = user.recurring[index]
            if (!item.active) continue

            var count = item.generatedCount
            var date = item.occurrence(count)
            while (date <= today) {
                val transaction = Transaction(
                    type = item.type,
                    amount = item.amount,
                    categoryId = item.categoryId,
                    date = date,
                    description = item.description,
                    recurringId = item.id,
                )
                user.transactions.add(transaction)
                count++
                added++
                date = item.occurrence(count)
            }
            if (count != item.generatedCount) {
                user.recurring[index] = item.copy(generatedCount = count)
            }
        }
        return added
    }

    fun stopRecurring(user: User, id: String) {
        val index = user.recurring.indexOfFirst { it.id == id }
        if (index < 0) throw BudgetException(ErrorCode.NOT_FOUND)
        user.recurring[index] = user.recurring[index].copy(active = false)
        store.save()
    }

    private fun requireCategory(user: User, categoryId: String?): Category {
        return user.categories.firstOrNull { it.id == categoryId } ?: throw BudgetException(ErrorCode.CATEGORY_REQUIRED)
    }

    companion object {
        private val WARNING_RATIO = BigDecimal("0.80")
    }
}
