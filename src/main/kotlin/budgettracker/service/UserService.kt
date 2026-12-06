package budgettracker.service

import budgettracker.data.DataStore
import budgettracker.model.Category
import budgettracker.model.User
import budgettracker.util.PasswordHasher
import java.time.Clock
import java.time.LocalDateTime
import java.util.Locale

class UserService(
    private val store: DataStore,
    private val clock: Clock = Clock.systemDefaultZone(),
) {
    var currentUser: User? = null
        private set

    fun register(username: String, email: String, password: String): User {
        val name = username.trim()
        val mail = email.trim()
        if (name.isEmpty()) throw BudgetException(ErrorCode.USERNAME_EMPTY)
        if (!EMAIL_REGEX.matches(mail)) throw BudgetException(ErrorCode.EMAIL_INVALID)
        if (findByEmail(mail) != null) throw BudgetException(ErrorCode.EMAIL_TAKEN)
        if (password.length < MIN_PASSWORD_LENGTH) throw BudgetException(ErrorCode.PASSWORD_TOO_SHORT)

        val user = User(
            username = name,
            email = mail,
            passwordHash = PasswordHasher.hash(password),
        )
        for (categoryName in DEFAULT_CATEGORIES) {
            user.categories.add(Category(name = categoryName, isDefault = true))
        }
        store.data.users.add(user)
        store.save()
        return user
    }

    fun login(email: String, password: String): User {
        if (password.isEmpty()) throw BudgetException(ErrorCode.PASSWORD_EMPTY)
        val user = findByEmail(email.trim()) ?: throw BudgetException(ErrorCode.LOGIN_FAILED)
        val now = LocalDateTime.now(clock)

        val lockedUntil = user.lockedUntil
        if (lockedUntil != null) {
            if (now < lockedUntil) throw BudgetException(ErrorCode.ACCOUNT_LOCKED)
            user.lockedUntil = null
            user.failedAttempts = 0
        }

        if (!PasswordHasher.verify(password, user.passwordHash)) {
            user.failedAttempts++
            val locked = user.failedAttempts >= MAX_FAILED_ATTEMPTS
            if (locked) {
                user.lockedUntil = now.plusMinutes(LOCK_MINUTES)
                user.failedAttempts = 0
            }
            store.save()
            throw BudgetException(if (locked) ErrorCode.ACCOUNT_LOCKED else ErrorCode.LOGIN_FAILED)
        }

        user.failedAttempts = 0
        user.lockedUntil = null
        store.save()
        currentUser = user
        return user
    }

    fun logout() {
        currentUser = null
    }

    private fun findByEmail(email: String): User? {
        val address = email.lowercase(Locale.ROOT)
        return store.data.users.firstOrNull { it.email.lowercase(Locale.ROOT) == address }
    }

    companion object {
        const val MIN_PASSWORD_LENGTH = 8
        const val MAX_FAILED_ATTEMPTS = 5
        const val LOCK_MINUTES = 1L
        val DEFAULT_CATEGORIES = listOf("Market", "Ulaşım", "Fatura", "Eğlence", "Eğitim", "Burs/Maaş")
        private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    }
}
