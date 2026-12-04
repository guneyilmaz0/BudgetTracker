package budgettracker.util

import budgettracker.service.BudgetException
import budgettracker.service.ErrorCode
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import java.util.UUID

object Money {
    private val trLocale: Locale = Locale.forLanguageTag("tr-TR")
    private val pattern = Regex("^-?\\d+(\\.\\d{3})*(,\\d+)?$|^-?\\d+([.,]\\d+)?$")
    private val thousands = Regex("^-?\\d{1,3}(\\.\\d{3})+$")

    fun of(value: String): BigDecimal = BigDecimal(value).scaled()

    fun parse(text: String): BigDecimal {
        val raw = text.trim().replace(" ", "")
        if (!pattern.matches(raw)) throw BudgetException(ErrorCode.AMOUNT_INVALID)

        // 1.250 ve 1.250,50 yazılırken nokta binlik ayırıcıdır.
        val normalized = if (',' in raw || thousands.matches(raw)) {
            raw.replace(".", "").replace(',', '.')
        } else {
            raw
        }
        val value = normalized.toBigDecimalOrNull() ?: throw BudgetException(ErrorCode.AMOUNT_INVALID)
        if (value.scale() > 2) throw BudgetException(ErrorCode.AMOUNT_INVALID)
        return value.scaled()
    }

    fun parsePositive(text: String): BigDecimal {
        val amount = parse(text)
        requirePositive(amount)
        return amount
    }

    fun requirePositive(value: BigDecimal) {
        if (value.signum() <= 0) throw BudgetException(ErrorCode.AMOUNT_NOT_POSITIVE)
    }

    fun format(value: BigDecimal): String = formatPlain(value) + " TL"

    fun formatPlain(value: BigDecimal): String {
        val formatter = DecimalFormat("#,##0.00", DecimalFormatSymbols(trLocale))
        return formatter.format(value.scaled())
    }
}

fun BigDecimal.scaled(): BigDecimal = setScale(2, RoundingMode.HALF_UP)

fun newId(): String = UUID.randomUUID().toString()

fun String.normalizedKey(): String = trim().lowercase(Locale.forLanguageTag("tr-TR"))
