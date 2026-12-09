package budgettracker.service

import budgettracker.i18n.Strings
import budgettracker.model.Category
import budgettracker.model.TransactionType
import budgettracker.model.User
import budgettracker.util.Money
import budgettracker.util.scaled
import java.io.File
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.YearMonth
import java.time.format.DateTimeFormatter

data class MonthlySummary(
    val month: YearMonth,
    val income: BigDecimal,
    val expense: BigDecimal,
) {
    val remaining: BigDecimal get() = (income - expense).scaled()
}

data class CategoryShare(
    val category: Category,
    val amount: BigDecimal,
    val percent: BigDecimal,
)

class ReportService(private val transactions: TransactionService) {

    fun monthlySummary(user: User, month: YearMonth): MonthlySummary {
        var income = BigDecimal.ZERO
        var expense = BigDecimal.ZERO
        for (item in user.transactions) {
            if (YearMonth.from(item.date) != month) continue
            when (item.type) {
                TransactionType.INCOME -> income += item.amount
                TransactionType.EXPENSE -> expense += item.amount
            }
        }
        return MonthlySummary(month, income.scaled(), expense.scaled())
    }

    fun categoryDistribution(user: User, month: YearMonth): List<CategoryShare> {
        val totals = mutableMapOf<String, BigDecimal>()
        val items = transactions.listTransactions(user, month = month)
        // Eşit toplamı olan kategorilerde önceki rapor sırasını koru.
        for (item in items.asReversed()) {
            if (item.type != TransactionType.EXPENSE) continue
            val previous = totals[item.categoryId] ?: BigDecimal.ZERO
            totals[item.categoryId] = previous + item.amount
        }

        val total = totals.values.sumOf { it }
        if (total.signum() == 0) return emptyList()

        val sorted = totals.entries.sortedByDescending { it.value }
        val percentages = calculatePercentages(sorted.map { it.value }, total)
        val shares = mutableListOf<CategoryShare>()
        for ((index, entry) in sorted.withIndex()) {
            val category = user.category(entry.key) ?: continue
            shares.add(CategoryShare(category, entry.value.scaled(), percentages[index]))
        }
        return shares
    }

    private fun calculatePercentages(amounts: List<BigDecimal>, total: BigDecimal): List<BigDecimal> {
        val exact = amounts.map { (it * HUNDRED).divide(total, 10, RoundingMode.HALF_UP) }
        val percentages = exact.map { it.setScale(2, RoundingMode.DOWN) }.toMutableList()

        // Örneğin üç eşit pay 33,33 + 33,33 + 33,33 eder.
        // Eksik 0,01 puanları, yuvarlamada en çok kaybeden kategorilere dağıt.
        val missing = HUNDRED - percentages.sumOf { it }
        val steps = missing.movePointRight(2).toInt()
        if (steps <= 0) return percentages
        val order = exact.indices.sortedByDescending { exact[it] - percentages[it] }
        for (index in order.take(steps)) {
            percentages[index] += CENT
        }
        return percentages
    }

    fun buildCsv(user: User, month: YearMonth?, strings: Strings = Strings.TR): String {
        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
        val rows = mutableListOf<String>()
        rows.add(csvRow(strings.date, strings.type, strings.category, strings.amount, strings.description))
        for (item in transactions.listTransactions(user, month = month)) {
            val row = csvRow(
                item.date.format(formatter),
                strings.transactionType(item.type),
                user.category(item.categoryId)?.name.orEmpty(),
                Money.formatPlain(item.amount),
                item.description,
            )
            rows.add(row)
        }
        return rows.joinToString("\r\n", postfix = "\r\n")
    }

    private fun csvRow(vararg fields: String): String = fields.joinToString(";") { csvField(it) }

    fun exportCsv(user: User, month: YearMonth?, file: File, strings: Strings = Strings.TR) {
        file.writeText("\uFEFF" + buildCsv(user, month, strings), Charsets.UTF_8)
    }

    private fun csvField(value: String): String =
        if (value.any { it == ';' || it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }

    companion object {
        private val HUNDRED = BigDecimal(100)
        private val CENT = BigDecimal("0.01")
    }
}
