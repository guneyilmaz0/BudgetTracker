package budgettracker.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import budgettracker.data.DataStore
import budgettracker.i18n.Strings
import budgettracker.model.Language
import budgettracker.model.Transaction
import budgettracker.model.TransactionType
import budgettracker.model.User
import budgettracker.service.BudgetException
import budgettracker.service.GoalBadgeService
import budgettracker.service.PdfExporter
import budgettracker.service.ReportService
import budgettracker.service.TransactionService
import budgettracker.service.UserService
import budgettracker.ui.components.limitMessage
import java.time.YearMonth

class AppState(val store: DataStore) {
    val users = UserService(store)
    val transactions = TransactionService(store)
    val goals = GoalBadgeService(store, transactions)
    val reports = ReportService(transactions)
    val pdf = PdfExporter()

    var language by mutableStateOf(store.data.language)
        private set
    var user by mutableStateOf<User?>(null)
        private set
    // Kullanıcının listeleri değiştiğinde Compose ekranlarını yenilemek için.
    var revision by mutableIntStateOf(0)
        private set
    var message by mutableStateOf<String?>(null)

    val strings: Strings get() = Strings.of(language)

    fun changeLanguage(value: Language) {
        language = value
        store.data.language = value
        store.save()
    }

    fun login(email: String, password: String) {
        val loggedIn = users.login(email, password)
        transactions.applyRecurring(loggedIn)
        user = loggedIn
        checkBadges()
        refresh()
    }

    fun logout() {
        users.logout()
        user = null
        message = null
    }

    fun refresh() {
        revision++
    }

    fun transactionSaved(transaction: Transaction) {
        val current = user ?: return
        if (transaction.type == TransactionType.EXPENSE) {
            val month = YearMonth.from(transaction.date)
            val status = transactions.checkLimit(current, transaction.categoryId, month)
            val warning = status?.let { limitMessage(it, strings) }
            val category = current.category(transaction.categoryId)
            message = if (warning == null) null else "${category?.name.orEmpty()}: $warning"
        }
        checkBadges()
    }

    private fun checkBadges() {
        val current = user ?: return
        val before = current.badges.size
        goals.checkBadges(current)
        announceNewBadges(before)
    }

    fun announceNewBadges(previousCount: Int) {
        val current = user ?: return
        val earned = current.badges.drop(previousCount)
        if (earned.isNotEmpty()) {
            message = earned.joinToString("\n") { strings.newBadge(strings.badge(it.type)) }
        }
    }

    fun attempt(onError: (String) -> Unit, block: () -> Unit): Boolean = try {
        block()
        refresh()
        true
    } catch (e: BudgetException) {
        onError(strings.error(e.code))
        false
    }
}
