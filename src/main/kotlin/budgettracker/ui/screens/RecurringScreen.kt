package budgettracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import budgettracker.model.Category
import budgettracker.model.Period
import budgettracker.model.TransactionType
import budgettracker.model.User
import budgettracker.ui.AppState
import budgettracker.ui.components.*
import budgettracker.util.Dates
import budgettracker.util.Money
import java.time.LocalDate

@Composable
fun RecurringScreen(state: AppState, user: User) {
    val strings = state.strings
    var creating by remember { mutableStateOf(false) }
    state.revision
    val items = user.recurring.toList()
    Column(Modifier.fillMaxSize().padding(end = 12.dp, bottom = 24.dp)) {
        PageHeader(strings.recurring, state, user) {
            ActionButton(strings.newRecurring, Glyph.Plus) { creating = true }
        }
        Panel(Modifier.fillMaxWidth()) {
            if (items.isEmpty()) {
                EmptyState(Glyph.Repeat, strings.noRecurring, Modifier.height(260.dp))
            } else {
                PanelList {
                    itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
                        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(
                            Modifier.padding(vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            val category = user.category(item.categoryId)?.name.orEmpty()
                            CategoryIcon(category)
                            Column(Modifier.weight(1f)) {
                                SingleLine(item.description.ifBlank { category })
                                Muted("$category · ${strings.period(item.period)} · ${strings.startDate} ${Dates.format(item.startDate)}")
                            }
                            Text(Money.format(item.amount), color = amountColor(item.type), style = MaterialTheme.typography.titleSmall)
                            if (item.active) {
                                ActionButton(strings.stop, Glyph.Pause, outlined = true) {
                                    state.attempt({ state.message = it }) { state.transactions.stopRecurring(user, item.id) }
                                }
                            } else {
                                Muted(strings.stopped)
                            }
                        }
                    }
                }
            }
        }
    }
    if (creating) RecurringDialog(state, user) { creating = false }
}

@Composable
private fun RecurringDialog(state: AppState, user: User, onDismiss: () -> Unit) {
    val strings = state.strings
    var type by remember { mutableStateOf(TransactionType.EXPENSE) }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<Category?>(null) }
    var period by remember { mutableStateOf(Period.MONTHLY) }
    var start by remember { mutableStateOf(Dates.format(LocalDate.now())) }
    var description by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    FormDialog(strings.newRecurring, strings, onDismiss, onSave = {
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
        if (ok) onDismiss()
    }) {
        TypeSelector(type, strings) { type = it }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FormField(strings.amount, amount, Modifier.weight(1f), placeholder = "0,00 TL", icon = Glyph.Wallet) { amount = it }
            SelectField(strings.category, user.categories, category, Category::name, { category = it }, Modifier.weight(1f))
        }
        FormField("${strings.startDate} (${strings.dateHint})", start, icon = Glyph.Calendar) { start = it }
        Segments(Period.entries, period, strings::period, Modifier.fillMaxWidth()) { period = it }
        FormField(strings.description, description) { description = it }
        ErrorText(error)
    }
}
