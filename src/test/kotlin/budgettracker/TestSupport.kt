package budgettracker

import budgettracker.data.AppDataCodec
import budgettracker.data.DataCorruptedException
import budgettracker.data.DataStore
import budgettracker.model.AppData
import budgettracker.model.Category
import budgettracker.model.Language
import budgettracker.model.TransactionType
import budgettracker.model.User
import budgettracker.service.BudgetException
import budgettracker.service.ErrorCode
import budgettracker.service.GoalBadgeService
import budgettracker.service.ReportService
import budgettracker.service.TransactionService
import budgettracker.service.UserService
import budgettracker.util.Money
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

fun assertError(code: ErrorCode, block: () -> Unit) {
    val error = assertFailsWith<BudgetException> { block() }
    assertEquals(code, error.code)
}

class MutableClock(private var instant: Instant = Instant.parse("2026-11-16T10:00:00Z")) : Clock() {
    override fun getZone(): ZoneId = ZoneOffset.UTC
    override fun withZone(zone: ZoneId?): Clock = this
    override fun instant(): Instant = instant

    fun advance(duration: Duration) {
        instant = instant.plus(duration)
    }
}

class InMemoryDataStore(val records: MutableMap<String, String> = mutableMapOf()) : DataStore {
    override var data: AppData = AppData()
        private set

    override fun load(): AppData {
        val corrupted = mutableListOf<String>()
        val users = mutableListOf<User>()
        for ((key, text) in records) {
            if (key == LANGUAGE_KEY) continue
            val user = AppDataCodec.decodeUser(text)
            if (user == null) corrupted.add(key) else users.add(user)
        }
        val language = Language.entries.firstOrNull { it.name == records[LANGUAGE_KEY] } ?: Language.TR
        data = AppData(language, users)
        if (corrupted.isNotEmpty()) throw DataCorruptedException(corrupted)
        return data
    }

    override fun save() {
        data.users.forEach { records[it.id] = AppDataCodec.encodeUser(it) }
        records[LANGUAGE_KEY] = data.language.name
    }

    override fun reset() {
        records.entries.removeIf { it.key != LANGUAGE_KEY && AppDataCodec.decodeUser(it.value) == null }
        load()
    }

    companion object {
        const val LANGUAGE_KEY = "settings:language"
    }
}

class TestEnv(val clock: MutableClock = MutableClock()) {
    val store = InMemoryDataStore().also { it.load() }
    val users = UserService(store, clock)
    val transactions = TransactionService(store)
    val goals = GoalBadgeService(store, transactions)
    val reports = ReportService(transactions)

    fun newUser(email: String = "ayse@mail.com", password: String = "butce2026"): User =
        users.register("ayse", email, password)

    fun reopen(): InMemoryDataStore = InMemoryDataStore(store.records.toMutableMap()).also { it.load() }
}

fun User.cat(name: String): Category = categories.first { it.name == name }

fun TestEnv.expense(user: User, amount: String, category: String, date: LocalDate, description: String = "") =
    transactions.addTransaction(user, TransactionType.EXPENSE, Money.of(amount), user.cat(category).id, date, description)

fun TestEnv.income(user: User, amount: String, category: String, date: LocalDate, description: String = "") =
    transactions.addTransaction(user, TransactionType.INCOME, Money.of(amount), user.cat(category).id, date, description)

val NOV_10: LocalDate = LocalDate.of(2026, 11, 10)
val OCT_10: LocalDate = LocalDate.of(2026, 10, 10)
