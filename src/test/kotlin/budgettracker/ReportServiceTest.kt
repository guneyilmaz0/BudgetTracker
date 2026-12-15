package budgettracker

import budgettracker.i18n.Strings
import budgettracker.service.PdfExporter
import budgettracker.util.Money
import java.math.BigDecimal
import java.nio.file.Files
import java.time.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReportServiceTest {
    private val november = YearMonth.of(2026, 11)

    @Test
    fun monthlySummaryTotals() {
        val env = TestEnv()
        val user = env.newUser()
        env.income(user, "5000", "Burs/Maaş", NOV_10)
        env.expense(user, "1200", "Market", NOV_10)
        val summary = env.reports.monthlySummary(user, november)
        assertEquals(Money.of("5000"), summary.income)
        assertEquals(Money.of("1200"), summary.expense)
        assertEquals(Money.of("3800"), summary.remaining)
    }

    @Test
    fun emptyMonthIsZero() {
        val env = TestEnv()
        val summary = env.reports.monthlySummary(env.newUser(), november)
        assertEquals(Money.of("0"), summary.income)
        assertEquals(Money.of("0"), summary.expense)
        assertEquals(Money.of("0"), summary.remaining)
    }

    @Test
    fun otherMonthsAreNotIncluded() {
        val env = TestEnv()
        val user = env.newUser()
        env.expense(user, "300", "Market", OCT_10)
        assertEquals(Money.of("0"), env.reports.monthlySummary(user, november).expense)
    }

    @Test
    fun categoryDistributionPercentages() {
        val env = TestEnv()
        val user = env.newUser()
        env.expense(user, "300", "Market", NOV_10)
        env.expense(user, "700", "Fatura", NOV_10)
        val shares = env.reports.categoryDistribution(user, november).associate { it.category.name to it.percent }
        assertEquals(BigDecimal("30.00"), shares["Market"])
        assertEquals(BigDecimal("70.00"), shares["Fatura"])
    }

    @Test
    fun percentagesAlwaysSumToHundred() {
        val env = TestEnv()
        val user = env.newUser()
        env.expense(user, "100", "Market", NOV_10)
        env.expense(user, "100", "Fatura", NOV_10)
        env.expense(user, "100", "Eğlence", NOV_10)
        val percents = env.reports.categoryDistribution(user, november).map { it.percent }
        assertEquals(BigDecimal("100.00"), percents.fold(BigDecimal.ZERO, BigDecimal::add))
        assertEquals(listOf("33.34", "33.33", "33.33"), percents.map { it.toPlainString() })
    }

    @Test
    fun noExpensesMeansEmptyDistribution() {
        val env = TestEnv()
        val user = env.newUser()
        env.income(user, "5000", "Burs/Maaş", NOV_10)
        assertTrue(env.reports.categoryDistribution(user, november).isEmpty())
    }

    @Test
    fun csvHasHeaderAndRows() {
        val env = TestEnv()
        val user = env.newUser()
        repeat(5) { env.expense(user, "10", "Market", NOV_10.plusDays(it.toLong())) }
        env.expense(user, "10", "Market", OCT_10)
        val lines = env.reports.buildCsv(user, november).trimEnd().lines()
        assertEquals(6, lines.size)
        assertEquals("Tarih;Tür;Kategori;Tutar;Açıklama", lines.first())
    }

    @Test
    fun csvKeepsCommaAndTurkishCharactersInOneCell() {
        val env = TestEnv()
        val user = env.newUser()
        env.expense(user, "85", "Market", NOV_10, "Öğle yemeği, çay")
        val file = Files.createTempFile("islemler", ".csv").toFile()
        env.reports.exportCsv(user, november, file)
        val content = file.readText(Charsets.UTF_8)
        assertTrue(content.startsWith("﻿"))
        assertTrue(content.contains("\"Öğle yemeği, çay\""))
        assertEquals(5, content.lines()[1].split(";").size)
    }

    @Test
    fun csvForEmptyMonthHasOnlyHeader() {
        val env = TestEnv()
        val lines = env.reports.buildCsv(env.newUser(), november).trimEnd().lines()
        assertEquals(1, lines.size)
    }

    @Test
    fun pdfIsCreated() {
        val env = TestEnv()
        val user = env.newUser()
        env.income(user, "5000", "Burs/Maaş", NOV_10)
        env.expense(user, "1200", "Market", NOV_10)
        val file = Files.createTempFile("ozet", ".pdf").toFile()
        PdfExporter().exportSummary(
            file,
            env.reports.monthlySummary(user, november),
            env.reports.categoryDistribution(user, november),
            user.username,
        )
        assertTrue(file.length() > 0)
        assertTrue(file.readBytes().copyOfRange(0, 4).decodeToString() == "%PDF")
    }

    @Test
    fun equalSharesGiveTheExtraHundredthToTheFirstExpenseByDate() {
        val env = TestEnv()
        val user = env.newUser()
        env.expense(user, "30", "Market", NOV_10.plusDays(1))
        env.expense(user, "30", "Ulaşım", NOV_10.minusDays(1))
        env.expense(user, "30", "Eğitim", NOV_10)
        val shares = env.reports.categoryDistribution(user, november)
        assertEquals(listOf("Ulaşım", "Eğitim", "Market"), shares.map { it.category.name })
        assertEquals(BigDecimal("33.34"), shares.first().percent)
    }

    @Test
    fun englishCsvKeepsQuotesAndLineBreaksInsideTheDescription() {
        val env = TestEnv()
        val user = env.newUser()
        env.expense(user, "1234.50", "Eğitim", NOV_10, "Kitap; \"Kotlin\"\nDers")
        val csv = env.reports.buildCsv(user, november, Strings.EN)
        val expected = "Date;Type;Category;Amount;Description\r\n" +
            "10.11.2026;Expense;Eğitim;\"1.234,50\";\"Kitap; \"\"Kotlin\"\"\nDers\"\r\n"
        assertEquals(expected, csv)
    }
}
