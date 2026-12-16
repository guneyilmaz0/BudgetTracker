package budgettracker

import budgettracker.model.Language
import budgettracker.model.Period
import budgettracker.model.TransactionType
import budgettracker.ui.AppState
import budgettracker.util.Money
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BudgetFlowTest {
    private val env = TestEnv()
    private val app = AppState(env.store)

    @Test
    fun incomeAndExpenseSurviveLogoutAndRestart() {
        app.users.register("Ayşe", "ayse@mail.com", "butce2026")
        app.login("ayse@mail.com", "butce2026")
        val user = assertNotNull(app.user)
        app.changeLanguage(Language.EN)
        env.income(user, "5000", "Burs/Maaş", NOV_10)
        val expense = env.expense(user, "450", "Market", NOV_10)
        app.logout()
        assertNull(app.user)

        val reopened = AppState(env.reopen())
        reopened.login("ayse@mail.com", "butce2026")
        val saved = assertNotNull(reopened.user)
        val summary = reopened.reports.monthlySummary(saved, YearMonth.from(NOV_10))
        assertEquals(Language.EN, reopened.language)
        assertEquals(Money.of("4550"), summary.remaining)
        assertEquals(summary.remaining, reopened.transactions.balance(saved))

        reopened.transactions.deleteTransaction(saved, expense.id)
        assertEquals(Money.of("5000"), reopened.transactions.balance(saved))
    }

    @Test
    fun savingAndEditingAnExpenseUpdatesWarningsAndReport() {
        env.newUser()
        app.login("ayse@mail.com", "butce2026")
        val user = assertNotNull(app.user)
        val market = user.cat("Market").id
        val today = LocalDate.now()
        app.transactions.setLimit(user, market, Money.of("1000"))
        val item = env.expense(user, "800", "Market", today)
        app.transactionSaved(item)
        assertEquals("Market: Limite yaklaşıldı", app.message)

        app.changeLanguage(Language.EN)
        val updated = app.transactions.editTransaction(
            user, item.id, item.type, Money.of("1000.01"), market, today, "Alışveriş",
        )
        app.transactionSaved(updated)
        assertEquals("Market: Exceeded by 0,01 TL", app.message)
        val summary = app.reports.monthlySummary(user, YearMonth.from(today))
        assertEquals(updated.amount, summary.expense)
        assertEquals(1, user.transactions.size)
    }

    @Test
    fun newBadgeTakesPriorityOverTheLimitWarningOnlyOnce() {
        env.newUser()
        app.login("ayse@mail.com", "butce2026")
        val user = assertNotNull(app.user)
        val lastMonth = YearMonth.now().minusMonths(1).atDay(10)
        app.transactions.setLimit(user, user.cat("Market").id, Money.of("1000"))
        app.transactionSaved(env.expense(user, "800", "Market", lastMonth))
        assertEquals("Yeni rozet kazandınız: Disiplinli Bütçeci", app.message)
        app.transactionSaved(env.expense(user, "50", "Market", lastMonth))
        assertEquals("Market: Limite yaklaşıldı", app.message)
        assertEquals(1, user.badges.size)
    }

    @Test
    fun loginAddsMissedPaymentsOnlyOnce() {
        val user = env.newUser()
        val today = LocalDate.now()
        app.transactions.addRecurring(
            user, TransactionType.EXPENSE, Money.of("50"), user.cat("Fatura").id,
            Period.WEEKLY, today.minusWeeks(1), "Abonelik", today.minusWeeks(2),
        )
        assertTrue(user.transactions.isEmpty())
        repeat(2) {
            app.login(user.email, "butce2026")
            assertEquals(listOf(today.minusWeeks(1), today), user.transactions.map { it.date })
            app.logout()
        }
        assertEquals(2, env.reopen().data.users.single().recurring.single().generatedCount)
    }
}
