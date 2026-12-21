package budgettracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import budgettracker.i18n.Strings
import budgettracker.service.CategoryShare
import budgettracker.service.MonthlySummary
import budgettracker.ui.theme.LocalDarkTheme
import budgettracker.util.Money
import java.math.BigDecimal
import java.math.RoundingMode

@Composable
fun SummaryCards(strings: Strings, summary: MonthlySummary, balance: BigDecimal? = null) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val compact = maxWidth < 760.dp && balance != null
        FlowRow(
            Modifier.fillMaxWidth(), maxItemsInEachRow = if (compact) 2 else 4,
            horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (balance != null) {
                Box(
                    Modifier.weight(if (compact) 1f else 1.15f)
                        .clip(MaterialTheme.shapes.large).background(blueGradient)
                        .drawBehind { drawWaves() },
                ) {
                    SummaryValue(strings.totalBalance, balance, Glyph.Wallet, Color.White, featured = true)
                }
            }
            Panel(Modifier.weight(1f)) {
                SummaryValue(strings.monthlyIncome, summary.income, Glyph.Income, colors.secondary)
            }
            Panel(Modifier.weight(1f)) {
                SummaryValue(strings.monthlyExpense, summary.expense, Glyph.Expense, colors.error)
            }
            Panel(Modifier.weight(1f)) {
                SummaryValue(strings.monthlyNet, summary.remaining, Glyph.Chart, colors.primary)
            }
        }
    }
}

@Composable
private fun SummaryValue(label: String, value: BigDecimal, icon: Glyph, color: Color, featured: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            IconTile(icon, color, 32.dp)
            Text(label, style = MaterialTheme.typography.labelMedium, color = if (featured) Color.White else colors.onSurfaceVariant)
        }
        Amount(Money.format(value), when {
            featured -> Color.White
            value.signum() < 0 -> colors.error
            else -> colors.onSurface
        })
    }
}

@Composable
fun ColorKey(color: Color) {
    Box(Modifier.size(9.dp).background(color, CircleShape))
}

@Composable
fun CashFlowChart(strings: Strings, months: List<MonthlySummary>) {
    val colors = MaterialTheme.colorScheme
    val income = colors.primary
    val expense = if (LocalDarkTheme.current) Color(0xFF5AE0CB) else Color(0xFF28C3B0)
    val peak = months.maxOf { it.income.max(it.expense) }
    if (peak.signum() == 0) {
        EmptyState(Glyph.Chart, strings.noActivity, Modifier.height(180.dp))
        return
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ColorKey(income)
        Muted(strings.income)
        Spacer(Modifier.width(7.dp))
        ColorKey(expense)
        Muted(strings.expense)
    }
    val step = peak.divide(BigDecimal(4)).round(java.math.MathContext(2, RoundingMode.UP))
    val ceiling = step * BigDecimal(4)
    Row(Modifier.fillMaxWidth().height(151.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.height(137.dp), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.End) {
            for (n in 4 downTo 0) {
                val value = step * BigDecimal(n)
                val label = when {
                    value >= BigDecimal("1000000") -> value.movePointLeft(6).stripTrailingZeros().toPlainString() + "M"
                    value >= BigDecimal("1000") -> value.movePointLeft(3).stripTrailingZeros().toPlainString() + "k"
                    else -> value.stripTrailingZeros().toPlainString()
                }
                Text(label.replace('.', ','), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
        }
        Row(
            Modifier.weight(1f).drawBehind {
                for (i in 0..4) {
                    val y = (8 + 30 * i).dp.toPx()
                    drawLine(colors.outlineVariant, Offset(0f, y), Offset(size.width, y),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f)))
                }
            },
        ) {
            months.forEach { month ->
                val info = "${strings.yearMonth(month.month)}\n${strings.income}  ${Money.format(month.income)}\n" +
                    "${strings.expense}  ${Money.format(month.expense)}"
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Hint(info) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().semantics {
                            contentDescription = info
                        }) {
                            Row(
                                Modifier.padding(top = 8.dp).height(120.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom,
                            ) {
                                Bar(month.income, ceiling, income)
                                Bar(month.expense, ceiling, expense)
                            }
                            Text(
                                strings.monthName(month.month.monthValue).take(3), Modifier.padding(top = 7.dp),
                                style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Bar(value: BigDecimal, ceiling: BigDecimal, color: Color) {
    val fraction = value.divide(ceiling, 6, RoundingMode.HALF_UP).toFloat().coerceIn(0f, 1f)
    Box(Modifier.width(14.dp).fillMaxHeight(fraction).background(color, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)))
}

private val palette = listOf(
    Color(0xFF4671F6), Color(0xFF24C5AC), Color(0xFFFFB850), Color(0xFF9976F6),
    Color(0xFFF47789), Color(0xFF4FB9F4), Color(0xFFE175C5), Color(0xFF8FA0C0),
)

@Composable
fun ExpenseBreakdown(strings: Strings, shares: List<CategoryShare>, detailed: Boolean = false) {
    if (shares.isEmpty()) {
        EmptyState(Glyph.Pie, strings.noExpenses, Modifier.height(180.dp))
        return
    }
    val grouped = !detailed && shares.size > 5
    val entries = if (grouped) shares.take(4) else shares
    val percents = entries.map { it.percent } + if (grouped) listOf(shares.drop(4).sumOf { it.percent }) else emptyList()
    Row(
        Modifier.fillMaxWidth().heightIn(min = 180.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (detailed) 30.dp else 18.dp),
    ) {
        val size = if (detailed) 182.dp else 132.dp
        Box(Modifier.size(size), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val thickness = this.size.width * .14f
                val diameter = this.size.width - thickness
                var angle = -90f
                percents.forEachIndexed { i, percent ->
                    val sweep = percent.toFloat() * 3.6f
                    val gap = if (percent.toInt() == 100) 0f else minOf(sweep * .12f, 2f)
                    drawArc(
                        palette[i % palette.size], angle + gap / 2, sweep - gap, false,
                        Offset(thickness / 2, thickness / 2), Size(diameter, diameter), style = Stroke(thickness),
                    )
                    angle += sweep
                }
            }
            IconMark(Glyph.Pie, MaterialTheme.colorScheme.onSurfaceVariant, size * .19f)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(if (detailed) 16.dp else 10.dp)) {
            percents.forEachIndexed { i, percent ->
                val entry = entries.getOrNull(i)
                val color = palette[i % palette.size]
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ColorKey(color)
                        SingleLine(entry?.category?.name ?: strings.other, Modifier.weight(1f))
                        Muted(strings.percent(Money.formatPlain(percent).removeSuffix(",00")))
                        if (detailed && entry != null) SingleLine(Money.format(entry.amount))
                    }
                    if (detailed) ProgressBar(percent.toFloat() / 100f, color)
                }
            }
        }
    }
}
