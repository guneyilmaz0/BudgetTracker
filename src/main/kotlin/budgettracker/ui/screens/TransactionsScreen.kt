package budgettracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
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
import budgettracker.model.Transaction
import budgettracker.model.TransactionType
import budgettracker.model.User
import budgettracker.ui.AppState
import budgettracker.ui.components.ErrorText
import budgettracker.ui.components.FormField
import budgettracker.ui.components.MonthSwitcher
import budgettracker.ui.components.SelectField
import budgettracker.ui.components.TypeSelector
import budgettracker.ui.components.amountColor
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

    state.revision
    val items = state.transactions.listTransactions(user, categoryFilter?.id, monthFilter)

    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SelectField(
                label = strings.category,
                options = listOf<Category?>(null) + user.categories,
                selected = categoryFilter,
                display = { it?.name ?: strings.all },
                onSelect = { categoryFilter = it },
                placeholder = strings.all,
                modifier = Modifier.width(220.dp),
            )
            FilterChip(
                selected = monthFilter == null,
                onClick = { monthFilter = if (monthFilter == null) YearMonth.now() else null },
                label = { Text(strings.allMonths) },
            )
            monthFilter?.let { month -> MonthSwitcher(month, strings) { monthFilter = it } }
            Spacer(Modifier.weight(1f))
            Button(onClick = { creating = true }) { Text(strings.addTransaction) }
        }

        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(strings.noTransactions, style = MaterialTheme.typography.titleMedium)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items, key = { it.id }) { transaction ->
                    TransactionRow(
                        state = state,
                        user = user,
                        transaction = transaction,
                        onEdit = { editing = transaction },
                        onDelete = { deleting = transaction },
                    )
                }
            }
        }
    }

    if (creating || editing != null) {
        TransactionDialog(
            state = state,
            user = user,
            existing = editing,
            onDismiss = {
                creating = false
                editing = null
            },
        )
    }

    deleting?.let { transaction ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(strings.delete) },
            text = { Text(strings.deleteConfirm) },
            confirmButton = {
                TextButton(onClick = {
                    state.attempt({}) { state.transactions.deleteTransaction(user, transaction.id) }
                    deleting = null
                }) { Text(strings.yes) }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) { Text(strings.no) }
            },
        )
    }
}

@Composable
private fun TransactionRow(
    state: AppState,
    user: User,
    transaction: Transaction,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val strings = state.strings
    val sign = if (transaction.type == TransactionType.INCOME) "+" else "-"
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(Dates.format(transaction.date), modifier = Modifier.width(100.dp))
            Text(user.category(transaction.categoryId)?.name.orEmpty(), modifier = Modifier.width(140.dp))
            Text(transaction.description, modifier = Modifier.weight(1f))
            Text(
                "$sign${Money.format(transaction.amount)}",
                color = amountColor(transaction.type),
                fontWeight = FontWeight.SemiBold,
            )
            TextButton(onClick = onEdit) { Text(strings.edit) }
            TextButton(onClick = onDelete) { Text(strings.delete) }
        }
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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) strings.addTransaction else strings.editTransaction) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.width(380.dp)) {
                TypeSelector(type, strings) { type = it }
                FormField(strings.amount, amount, Modifier.fillMaxWidth()) { amount = it }
                SelectField(
                    label = strings.category,
                    options = user.categories,
                    selected = category,
                    display = { it.name },
                    onSelect = { category = it },
                    modifier = Modifier.fillMaxWidth(),
                )
                FormField("${strings.date} (${strings.dateHint})", date, Modifier.fillMaxWidth()) { date = it }
                FormField(strings.description, description, Modifier.fillMaxWidth()) { description = it }
                ErrorText(error)
            }
        },
        confirmButton = {
            Button(onClick = {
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
            }) { Text(strings.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}
