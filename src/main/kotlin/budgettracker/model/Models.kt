@file:UseSerializers(BigDecimalSerializer::class, LocalDateSerializer::class, LocalDateTimeSerializer::class)

package budgettracker.model

import budgettracker.util.BigDecimalSerializer
import budgettracker.util.LocalDateSerializer
import budgettracker.util.LocalDateTimeSerializer
import budgettracker.util.newId
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Serializable
data class Category(
    val id: String = newId(),
    val name: String,
    val isDefault: Boolean = false,
)

@Serializable
data class Transaction(
    val id: String = newId(),
    val type: TransactionType,
    val amount: BigDecimal,
    val categoryId: String,
    val date: LocalDate,
    val description: String = "",
    val recurringId: String? = null,
)

@Serializable
data class BudgetLimit(
    val categoryId: String,
    val amount: BigDecimal,
)

@Serializable
data class SavingsGoal(
    val id: String = newId(),
    val name: String,
    val targetAmount: BigDecimal,
    val savedAmount: BigDecimal = BigDecimal.ZERO,
    val completedAt: LocalDate? = null,
) {
    val isCompleted: Boolean get() = savedAmount >= targetAmount

    val progress: Float
        get() {
            if (targetAmount.signum() == 0) return 0f
            val fraction = savedAmount.toFloat() / targetAmount.toFloat()
            return fraction.coerceIn(0f, 1f)
        }
}

@Serializable
data class RecurringTransaction(
    val id: String = newId(),
    val type: TransactionType,
    val amount: BigDecimal,
    val categoryId: String,
    val period: Period,
    val startDate: LocalDate,
    val description: String = "",
    val generatedCount: Int = 0,
    val active: Boolean = true,
) {
    // Ay sonunda başlayan ödemeler için her tarihi ilk günden hesaplıyoruz.
    fun occurrence(index: Int): LocalDate = when (period) {
        Period.WEEKLY -> startDate.plusWeeks(index.toLong())
        Period.MONTHLY -> startDate.plusMonths(index.toLong())
    }
}

@Serializable
data class Badge(
    val type: BadgeType,
    val earnedAt: LocalDate,
)

@Serializable
data class User(
    val id: String = newId(),
    val username: String,
    val email: String,
    val passwordHash: String,
    var failedAttempts: Int = 0,
    var lockedUntil: LocalDateTime? = null,
    val categories: MutableList<Category> = mutableListOf(),
    val transactions: MutableList<Transaction> = mutableListOf(),
    val limits: MutableList<BudgetLimit> = mutableListOf(),
    val goals: MutableList<SavingsGoal> = mutableListOf(),
    val recurring: MutableList<RecurringTransaction> = mutableListOf(),
    val badges: MutableList<Badge> = mutableListOf(),
) {
    fun category(id: String): Category? = categories.firstOrNull { it.id == id }

    fun hasBadge(type: BadgeType): Boolean = badges.any { it.type == type }
}

@Serializable
data class AppData(
    var language: Language = Language.TR,
    val users: MutableList<User> = mutableListOf(),
)
