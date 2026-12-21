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
import budgettracker.model.Transaction
import budgettracker.model.TransactionType
import budgettracker.model.User
import budgettracker.ui.AppState
import budgettracker.ui.components.*
import budgettracker.util.Dates
import budgettracker.util.Money
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun TransactionsScreen(state: AppState, user: User) {
    val strings = state.strings
    var categoryFilter by remember { mutableStateOf<Category?>(null) }
    var monthFilter by remember { mutableStateOf<YearMonth?>(null) }
    var editing by remember { mutableStateOf<Transaction?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Transaction?>(null) }
    val items = remember(state.revision, categoryFilter, monthFilter) {
        state.transactions.listTransactions(user, categoryFilter?.id, monthFilter)
    }

    Column(Modifier.fillMaxSize().padding(end = 12.dp, bottom = 24.dp)) {
        PageHeader(strings.transactions, state, user) {
            ActionButton(strings.addTransaction, Glyph.Plus) { creating = true }
        }
        FlowRow(
            itemVerticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SelectField(
                label = strings.category,
                options = listOf<Category?>(null) + user.categories,
                selected = categoryFilter,
                display = { it?.name ?: strings.all },
                onSelect = { categoryFilter = it },
                placeholder = "${strings.category} · ${strings.all}",
                modifier = Modifier.width(208.dp),
                showLabel = false,
            )
            val selectedMonth = monthFilter
            if (selectedMonth == null) {
                ActionButton(strings.allMonths, Glyph.Calendar, outlined = true) { monthFilter = YearMonth.now() }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MonthSwitcher(selectedMonth, strings) { monthFilter = it }
                    IconAction(Glyph.Close, strings.allMonths) { monthFilter = null }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Panel(Modifier.fillMaxWidth()) {
            if (items.isEmpty()) {
                val filtered = categoryFilter != null || monthFilter != null
                EmptyState(Glyph.Transactions, if (filtered) strings.noMatch else strings.noTransactions, Modifier.height(260.dp))
            } else {
                PanelList {
                    itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
                        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Box(Modifier.weight(1f)) { TransactionSummary(item, user) }
                            Row {
                                IconAction(Glyph.Edit, strings.edit) { editing = item }
                                IconAction(Glyph.Delete, strings.delete, MaterialTheme.colorScheme.error) { deleting = item }
                            }
                        }
                    }
                }
            }
        }
    }
    if (creating || editing != null) {
        TransactionDialog(state, user, editing) {
            creating = false
            editing = null
        }
    }
    deleting?.let { item ->
        var error by remember { mutableStateOf<String?>(null) }
        FormDialog(
            strings.delete, strings, onDismiss = { deleting = null }, confirm = strings.delete, destructive = true,
            onSave = {
                if (state.attempt({ error = it }) { state.transactions.deleteTransaction(user, item.id) }) deleting = null
            },
        ) {
            Text(strings.deleteConfirm)
            TransactionSummary(item, user)
            ErrorText(error)
        }
    }
}

@Composable
fun TransactionSummary(transaction: Transaction, user: User) {
    val name = user.category(transaction.categoryId)?.name.orEmpty()
    val sign = if (transaction.type == TransactionType.INCOME) "+" else "−"
    val date = Dates.format(transaction.date)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        CategoryIcon(name)
        Column(Modifier.weight(1f)) {
            SingleLine(transaction.description.ifBlank { name })
            Muted(if (transaction.description.isBlank()) date else "$name · $date")
        }
        Text(
            "$sign${Money.format(transaction.amount)}",
            style = MaterialTheme.typography.titleSmall, color = amountColor(transaction.type),
        )
    }
}

@Composable
fun TransactionDialog(state: AppState, user: User, existing: Transaction?, onDismiss: () -> Unit) {
    val strings = state.strings
    var type by remember { mutableStateOf(existing?.type ?: TransactionType.EXPENSE) }
    var amount by remember { mutableStateOf(existing?.let { Money.formatPlain(it.amount) } ?: "") }
    var category by remember { mutableStateOf(existing?.let { user.category(it.categoryId) }) }
    var date by remember { mutableStateOf(Dates.format(existing?.date ?: LocalDate.now())) }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    FormDialog(
        if (existing == null) strings.addTransaction else strings.editTransaction, strings, onDismiss,
        onSave = {
            val ok = state.attempt({ error = it }) {
                val value = Money.parsePositive(amount)
                val day = Dates.parse(date)
                val saved = if (existing == null) {
                    state.transactions.addTransaction(user, type, value, category?.id, day, description)
                } else {
                    state.transactions.editTransaction(user, existing.id, type, value, category?.id, day, description)
                }
                state.transactionSaved(saved)
            }
            if (ok) onDismiss()
        },
    ) {
        TypeSelector(type, strings) { type = it }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FormField(strings.amount, amount, Modifier.weight(1f), placeholder = "0,00 TL", icon = Glyph.Wallet) { amount = it }
            SelectField(strings.category, user.categories, category, Category::name, { category = it }, Modifier.weight(1f))
        }
        FormField("${strings.date} (${strings.dateHint})", date, icon = Glyph.Calendar) { date = it }
        FormField(strings.description, description) { description = it }
        ErrorText(error)
    }
}
