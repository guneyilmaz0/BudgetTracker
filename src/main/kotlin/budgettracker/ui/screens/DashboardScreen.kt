package budgettracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import budgettracker.i18n.Strings
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import budgettracker.model.BadgeType
import budgettracker.model.WarningLevel
import budgettracker.model.User
import budgettracker.ui.AppState
import budgettracker.ui.components.*
import budgettracker.util.Dates
import budgettracker.util.Money
import java.time.YearMonth

@Composable
fun DashboardScreen(
    state: AppState,
    user: User,
    onTransactions: () -> Unit,
    onLimits: () -> Unit,
    onReports: () -> Unit,
) {
    val strings = state.strings
    val month = YearMonth.now()
    var creating by remember { mutableStateOf(false) }
    val months = remember(state.revision, month) {
        (5L downTo 0L).map { state.reports.monthlySummary(user, month.minusMonths(it)) }
    }
    val shares = remember(state.revision, month) { state.reports.categoryDistribution(user, month) }
    val recent = remember(state.revision) { state.transactions.listTransactions(user).take(5) }
    val statuses = remember(state.revision, month) {
        user.limits.mapNotNull { limit ->
            val category = user.category(limit.categoryId) ?: return@mapNotNull null
            state.transactions.checkLimit(user, limit.categoryId, month)?.let { category to it }
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 810.dp
        ScrollColumn {
            PageHeader(strings.overview, state, user, strings.welcome(user.username)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        IconMark(Glyph.Calendar, MaterialTheme.colorScheme.onSurfaceVariant, 17.dp)
                        Muted(strings.yearMonth(month))
                    }
                    if (recent.isNotEmpty()) ActionButton(strings.addTransaction, Glyph.Plus) { creating = true }
                }
            }
            SummaryCards(strings, months.last(), state.transactions.balance(user))
            Spacer(Modifier.height(16.dp))
            if (recent.isEmpty()) {
                FirstTransaction(strings) { creating = true }
            } else {
                DashboardRow(wide, first = {
                    SectionCard(strings.cashFlow, action = { Muted(strings.pastMonths) }) {
                        CashFlowChart(strings, months)
                    }
                }, second = {
                    SectionCard(strings.distribution, action = { Link(strings.reports, Glyph.Right, onClick = onReports) }) {
                        ExpenseBreakdown(strings, shares)
                    }
                })
            }
            Spacer(Modifier.height(16.dp))
            val limits: @Composable () -> Unit = {
                SectionCard(strings.limits, action = { Link(strings.setLimit, Glyph.Right, onClick = onLimits) }) {
                    if (statuses.isEmpty()) EmptyState(Glyph.Target, strings.noLimits)
                    statuses.forEach { (category, status) ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SingleLine(category.name, Modifier.weight(1f))
                            val colors = MaterialTheme.colorScheme
                            Text(
                                "${Money.formatPlain(status.spent)} / ${Money.format(status.limit)}",
                                color = if (status.level == WarningLevel.RED) colors.error else colors.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        LimitProgress(status)
                        LimitWarning(status, strings)
                    }
                }
            }
            val badges: @Composable () -> Unit = {
                SectionCard(strings.badges) {
                    BadgeType.entries.forEach { type ->
                        val badge = user.badges.firstOrNull { it.type == type }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (badge == null) IconTile(Glyph.Lock, MaterialTheme.colorScheme.onSurfaceVariant)
                            else IconTile(Glyph.Award, MaterialTheme.colorScheme.tertiary)
                            Column(Modifier.weight(1f)) {
                                SingleLine(strings.badge(type))
                                Muted(strings.badgeRule(type))
                                if (badge != null) Muted(Dates.format(badge.earnedAt))
                            }
                        }
                    }
                }
            }
            if (recent.isEmpty()) {
                DashboardRow(wide, limits, badges)
            } else {
                DashboardRow(wide, first = {
                    SectionCard(strings.recent, action = { Link(strings.seeAll, Glyph.Right, onClick = onTransactions) }) {
                        recent.forEachIndexed { index, item ->
                            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            TransactionSummary(item, user)
                        }
                    }
                }, second = {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        limits()
                        badges()
                    }
                })
            }
        }
    }
    if (creating) TransactionDialog(state, user, null) { creating = false }
}

@Composable
private fun FirstTransaction(strings: Strings, onAdd: () -> Unit) {
    Panel(Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(horizontal = 30.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(strings.firstEntry, style = MaterialTheme.typography.headlineSmall)
                Text(
                    strings.firstEntryHint, Modifier.widthIn(max = 380.dp),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                ActionButton(strings.addTransaction, Glyph.Plus, onClick = onAdd)
            }
            WelcomeArt(Modifier.fillMaxWidth(.38f).height(200.dp))
        }
    }
}

@Composable
private fun DashboardRow(wide: Boolean, first: @Composable () -> Unit, second: @Composable () -> Unit) {
    if (wide) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(Modifier.weight(1.22f)) { first() }
            Box(Modifier.weight(1f)) { second() }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            first()
            second()
        }
    }
}
