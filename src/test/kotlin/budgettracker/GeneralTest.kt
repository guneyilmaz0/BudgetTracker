package budgettracker

import budgettracker.data.DataCorruptedException
import budgettracker.data.AppDataCodec
import budgettracker.i18n.Strings
import budgettracker.service.BudgetException
import budgettracker.util.Money
import java.time.YearMonth
import kotlin.system.measureTimeMillis
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GeneralTest {

    @Test
    fun corruptedRecordIsReportedNotCrashed() {
        val env = TestEnv()
        env.newUser()
        env.store.records["broken"] = "{ bozuk json"
        val store = InMemoryDataStore(env.store.records)
        assertFailsWith<DataCorruptedException> { store.load() }
        store.reset()
        assertEquals(1, store.data.users.size)
    }

    @Test
    fun corruptedUserCannotBeDecoded() {
        assertNull(AppDataCodec.decodeUser("{ bozuk json"))
    }

    @Test
    fun largeDataIsFast() {
        val env = TestEnv()
        val user = env.newUser()
        val start = NOV_10.minusDays(730)
        repeat(3000) {
            user.transactions.add(
                budgettracker.model.Transaction(
                    type = budgettracker.model.TransactionType.EXPENSE,
                    amount = Money.of("10"),
                    categoryId = user.cat("Market").id,
                    date = start.plusDays((it % 730).toLong()),
                ),
            )
        }
        env.store.save()
        val elapsed = measureTimeMillis {
            env.transactions.listTransactions(user)
            env.reports.monthlySummary(user, YearMonth.of(2026, 11))
            env.reports.categoryDistribution(user, YearMonth.of(2026, 11))
        }
        assertTrue(elapsed < 2000, "$elapsed ms")
    }

    @Test
    fun errorMessagesAreTurkishByDefault() {
        val error = assertFailsWith<BudgetException> { Money.parsePositive("abc") }
        assertEquals("Geçerli bir tutar girin", error.message)
        assertEquals("Enter a valid amount", Strings.EN.error(error.code))
    }
}
