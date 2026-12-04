package budgettracker.util

import budgettracker.service.BudgetException
import budgettracker.service.ErrorCode
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

object Dates {
    private val formatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT)

    fun format(date: LocalDate): String = date.format(formatter)

    fun parse(text: String): LocalDate = try {
        LocalDate.parse(text.trim(), formatter)
    } catch (e: DateTimeParseException) {
        throw BudgetException(ErrorCode.DATE_INVALID)
    }
}
