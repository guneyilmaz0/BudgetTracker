package budgettracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import budgettracker.model.Category
import budgettracker.model.Period
import budgettracker.model.TransactionType
import budgettracker.model.User
import budgettracker.ui.AppState
import budgettracker.ui.components.ErrorText
import budgettracker.ui.components.FormField
import budgettracker.ui.components.SectionCard
import budgettracker.ui.components.SelectField
import budgettracker.ui.components.TypeSelector
import budgettracker.ui.components.amountColor
import budgettracker.util.Dates
import budgettracker.util.Money
import java.time.LocalDate

@Composable
fun RecurringScreen(state: AppState, user: User) {
    val strings = state.strings
    var type by remember { mutableStateOf(TransactionType.EXPENSE) }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<Category?>(null) }
    var period by remember { mutableStateOf(Period.MONTHLY) }
    var start by remember { mutableStateOf(Dates.format(LocalDate.now())) }
    var description by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    state.revision
    val items = user.recurring.toList()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SectionCard(strings.newRecurring) {
            TypeSelector(type, strings) { type = it }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FormField(strings.amount, amount, Modifier.width(160.dp)) { amount = it }
                SelectField(
                    label = strings.category,
                    options = user.categories,
                    selected = category,
                    display = { it.name },
                    onSelect = { category = it },
                    modifier = Modifier.width(220.dp),
                )
                FormField("${strings.startDate} (${strings.dateHint})", start, Modifier.width(200.dp)) { start = it }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.period)
                Period.entries.forEach { value ->
                    FilterChip(
                        selected = period == value,
                        onClick = { period = value },
                        label = { Text(strings.period(value)) },
                    )
                }
            }
            FormField(strings.description, description, Modifier.fillMaxWidth()) { description = it }
            ErrorText(error)
            Button(onClick = {
                error = null
                val ok = state.attempt({ error = it }) {
                    state.transactions.addRecurring(
                        user = user,
                        type = type,
                        amount = Money.parsePositive(amount),
                        categoryId = category?.id,
                        period = period,
                        startDate = Dates.parse(start),
                        description = description,
                    )
                }
                if (ok) {
                    amount = ""
                    description = ""
                }
            }) { Text(strings.save) }
        }

        if (items.isEmpty()) Text(strings.noRecurring)
        items.forEach { item ->
            val categoryName = user.category(item.categoryId)?.name.orEmpty()
            Card(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            item.description.ifBlank { categoryName },
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "$categoryName · ${strings.period(item.period)} · " +
                                "${strings.startDate}: ${Dates.format(item.startDate)}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Text(Money.format(item.amount), color = amountColor(item.type), fontWeight = FontWeight.SemiBold)
                    if (item.active) {
                        TextButton(onClick = {
                            state.attempt({}) { state.transactions.stopRecurring(user, item.id) }
                        }) { Text(strings.stop) }
                    } else {
                        Text(strings.stopped, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }
    }
}
