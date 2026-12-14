package budgettracker

import budgettracker.model.TransactionType
import budgettracker.service.ErrorCode
import budgettracker.service.UserService
import budgettracker.util.Money
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TransactionServiceTest {

    @Test
    fun expenseDecreasesBalance() {
        val env = TestEnv()
        val user = env.newUser()
        env.expense(user, "450", "Market", LocalDate.now(), "Market alışverişi")
        assertEquals(1, user.transactions.size)
        assertEquals(Money.of("-450"), env.transactions.balance(user))
    }

    @Test
    fun incomeIncreasesBalance() {
        val env = TestEnv()
        val user = env.newUser()
        env.income(user, "5000", "Burs/Maaş", LocalDate.now())
        assertEquals(Money.of("5000"), env.transactions.balance(user))
    }

    @Test
    fun zeroAmountIsRejected() {
        assertError(ErrorCode.AMOUNT_NOT_POSITIVE) { Money.parsePositive("0") }
    }

    @Test
    fun negativeAmountIsRejected() {
        assertError(ErrorCode.AMOUNT_NOT_POSITIVE) { Money.parsePositive("-50") }
    }

    @Test
    fun textAmountIsRejected() {
        assertError(ErrorCode.AMOUNT_INVALID) { Money.parsePositive("abc") }
    }

    @Test
    fun smallestAmountIsAccepted() {
        assertEquals(BigDecimal("0.01"), Money.parsePositive("0,01"))
    }

    @Test
    fun amountIsStoredWithTwoDecimals() {
        assertEquals("12.50", Money.parsePositive("12,5").toPlainString())
    }

    @Test
    fun categoryIsRequired() {
        val env = TestEnv()
        val user = env.newUser()
        assertError(ErrorCode.CATEGORY_REQUIRED) {
            env.transactions.addTransaction(user, TransactionType.EXPENSE, Money.of("100"), null, LocalDate.now())
        }
        assertTrue(user.transactions.isEmpty())
    }

    @Test
    fun descriptionIsOptional() {
        val env = TestEnv()
        val user = env.newUser()
        env.expense(user, "75", "Ulaşım", LocalDate.now(), "")
        assertEquals(1, user.transactions.size)
    }

    @Test
    fun newUserHasNoTransactions() {
        val env = TestEnv()
        assertTrue(env.transactions.listTransactions(env.newUser()).isEmpty())
    }

    @Test
    fun listIsSortedNewestFirst() {
        val env = TestEnv()
        val user = env.newUser()
        env.expense(user, "10", "Market", LocalDate.of(2026, 11, 5))
        env.expense(user, "20", "Market", LocalDate.of(2026, 11, 20))
        env.expense(user, "30", "Market", LocalDate.of(2026, 11, 12))
        val dates = env.transactions.listTransactions(user).map { it.date.dayOfMonth }
        assertEquals(listOf(20, 12, 5), dates)
    }

    @Test
    fun filterByCategory() {
        val env = TestEnv()
        val user = env.newUser()
        env.expense(user, "10", "Market", NOV_10)
        env.expense(user, "20", "Ulaşım", NOV_10)
        val result = env.transactions.listTransactions(user, categoryId = user.cat("Market").id)
        assertEquals(1, result.size)
        assertEquals(user.cat("Market").id, result.single().categoryId)
    }

    @Test
    fun filterByMonth() {
        val env = TestEnv()
        val user = env.newUser()
        env.expense(user, "10", "Market", NOV_10)
        env.expense(user, "20", "Market", OCT_10)
        val result = env.transactions.listTransactions(user, month = YearMonth.of(2026, 11))
        assertEquals(listOf(NOV_10), result.map { it.date })
    }

    @Test
    fun newUserHasDefaultCategories() {
        val user = TestEnv().newUser()
        assertEquals(UserService.DEFAULT_CATEGORIES, user.categories.map { it.name })
    }

    @Test
    fun addNewCategory() {
        val env = TestEnv()
        val user = env.newUser()
        env.transactions.addCategory(user, "Spor Salonu")
        env.expense(user, "300", "Spor Salonu", NOV_10)
        assertEquals(7, user.categories.size)
    }

    @Test
    fun duplicateCategoryIsRejected() {
        val env = TestEnv()
        val user = env.newUser()
        assertError(ErrorCode.CATEGORY_EXISTS) { env.transactions.addCategory(user, "Market") }
    }

    @Test
    fun duplicateCategoryInLowercaseIsRejected() {
        val env = TestEnv()
        val user = env.newUser()
        assertError(ErrorCode.CATEGORY_EXISTS) { env.transactions.addCategory(user, "market") }
    }

    @Test
    fun emptyCategoryNameIsRejected() {
        val env = TestEnv()
        val user = env.newUser()
        assertError(ErrorCode.CATEGORY_NAME_EMPTY) { env.transactions.addCategory(user, "") }
        assertEquals(6, user.categories.size)
    }

    @Test
    fun balanceWithIncomeAndExpenses() {
        val env = TestEnv()
        val user = env.newUser()
        env.income(user, "5000", "Burs/Maaş", NOV_10)
        env.expense(user, "450", "Market", NOV_10)
        env.expense(user, "75", "Ulaşım", NOV_10)
        assertEquals(Money.of("4475"), env.transactions.balance(user))
    }

    @Test
    fun editingExpenseUpdatesBalance() {
        val env = TestEnv()
        val user = env.newUser()
        env.income(user, "5000", "Burs/Maaş", NOV_10)
        val expense = env.expense(user, "450", "Market", NOV_10)
        env.transactions.editTransaction(
            user, expense.id, TransactionType.EXPENSE, Money.of("500"), expense.categoryId, NOV_10, "",
        )
        assertEquals(Money.of("4500"), env.transactions.balance(user))
        assertEquals(Money.of("500"), env.reports.monthlySummary(user, YearMonth.of(2026, 11)).expense)
    }

    @Test
    fun deletingExpenseUpdatesBalance() {
        val env = TestEnv()
        val user = env.newUser()
        env.income(user, "5000", "Burs/Maaş", NOV_10)
        val expense = env.expense(user, "450", "Market", NOV_10)
        env.transactions.deleteTransaction(user, expense.id)
        assertTrue(user.transactions.none { it.id == expense.id })
        assertEquals(Money.of("5000"), env.transactions.balance(user))
    }

    @Test
    fun tenSmallExpensesHaveNoRoundingError() {
        val env = TestEnv()
        val user = env.newUser()
        repeat(10) { env.expense(user, "0.10", "Market", NOV_10) }
        assertEquals(Money.of("1.00"), env.reports.monthlySummary(user, YearMonth.of(2026, 11)).expense)
    }

    @Test
    fun dataIsKeptAfterRestart() {
        val env = TestEnv()
        val user = env.newUser()
        env.income(user, "5000", "Burs/Maaş", NOV_10)
        env.expense(user, "450", "Market", NOV_10)
        val reloaded = env.reopen().data.users.single()
        assertEquals(2, reloaded.transactions.size)
        assertEquals(Money.of("4550"), env.transactions.balance(reloaded))
    }

    @Test
    fun acceptsThousandsAndBothDecimalSeparators() {
        assertEquals(Money.of("1234.50"), Money.parse("1.234,50"))
        assertEquals(Money.of("1234.50"), Money.parse("1234.50"))
        assertEquals(Money.of("1234"), Money.parse("1.234"))
        assertError(ErrorCode.AMOUNT_INVALID) { Money.parse("12,345") }
    }

    @Test
    fun monthAndCategoryFiltersWorkTogether() {
        val env = TestEnv()
        val user = env.newUser()
        val matching = env.expense(user, "450", "Market", NOV_10)
        env.expense(user, "20", "Market", OCT_10)
        env.expense(user, "70", "Ulaşım", NOV_10)
        val items = env.transactions.listTransactions(user, matching.categoryId, YearMonth.from(NOV_10))
        assertEquals(listOf(matching), items)
    }
}
