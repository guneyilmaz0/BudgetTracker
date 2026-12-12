package budgettracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import budgettracker.model.User
import budgettracker.ui.AppState
import budgettracker.ui.components.IncomeGreen
import budgettracker.ui.components.LimitProgress
import budgettracker.ui.components.SectionCard
import budgettracker.util.Dates
import budgettracker.util.Money
import java.time.YearMonth

@Composable
fun DashboardScreen(state: AppState, user: User) {
    val strings = state.strings
    state.revision
    val month = YearMonth.now()
    val balance = state.transactions.balance(user)
    val summary = state.reports.monthlySummary(user, month)
    val statuses = user.limits.mapNotNull { limit ->
        val category = user.category(limit.categoryId) ?: return@mapNotNull null
        state.transactions.checkLimit(user, limit.categoryId, month)?.let { category to it }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SectionCard(strings.balance) {
            Text(
                Money.format(balance),
                style = MaterialTheme.typography.headlineLarge,
                color = if (balance.signum() < 0) MaterialTheme.colorScheme.error else IncomeGreen,
            )
        }

        SectionCard("${strings.monthlySummary} - ${strings.yearMonth(month)}") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SummaryValue(strings.income, Money.format(summary.income))
                SummaryValue(strings.expense, Money.format(summary.expense))
                SummaryValue(strings.remaining, Money.format(summary.remaining))
            }
        }

        SectionCard(strings.limit) {
            if (statuses.isEmpty()) Text(strings.noLimit)
            statuses.forEach { (category, status) ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(category.name, fontWeight = FontWeight.Medium)
                        Text("${Money.format(status.spent)} / ${Money.format(status.limit)}")
                    }
                    LimitProgress(status, strings)
                }
            }
        }

        SectionCard(strings.badges) {
            if (user.badges.isEmpty()) Text(strings.noBadges)
            user.badges.forEach { badge ->
                Text("🏅 ${strings.badge(badge.type)} - ${Dates.format(badge.earnedAt)}")
            }
        }
    }
}

@Composable
private fun SummaryValue(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Text(value, style = MaterialTheme.typography.titleLarge)
    }
}
