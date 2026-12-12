package budgettracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import budgettracker.model.User
import budgettracker.ui.AppState
import budgettracker.ui.components.ErrorText
import budgettracker.ui.components.FormField
import budgettracker.ui.components.LimitProgress
import budgettracker.ui.components.MonthSwitcher
import budgettracker.util.Money
import java.time.YearMonth

@Composable
fun CategoriesScreen(state: AppState, user: User) {
    val strings = state.strings
    var newName by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var month by remember { mutableStateOf(YearMonth.now()) }
    var limitTarget by remember { mutableStateOf<Category?>(null) }

    state.revision
    val categories = user.categories.toList()

    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FormField(strings.categoryName, newName, Modifier.width(280.dp)) { newName = it }
            Button(onClick = {
                error = null
                if (state.attempt({ error = it }) { state.transactions.addCategory(user, newName) }) newName = ""
            }) { Text(strings.add) }
            MonthSwitcher(month, strings) { month = it }
        }
        ErrorText(error)

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories, key = { it.id }) { category ->
                val status = state.transactions.checkLimit(user, category.id, month)
                val spent = status?.spent ?: state.transactions.spentInCategory(user, category.id, month)
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(category.name, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text(
                                if (status == null) "${strings.expense}: ${Money.format(spent)} · ${strings.noLimit}"
                                else "${Money.format(spent)} / ${Money.format(status.limit)}",
                            )
                            TextButton(onClick = { limitTarget = category }) { Text(strings.setLimit) }
                        }
                        if (status != null) {
                            LimitProgress(status, strings)
                        }
                    }
                }
            }
        }
    }

    limitTarget?.let { category ->
        LimitDialog(state, user, category) { limitTarget = null }
    }
}

@Composable
private fun LimitDialog(state: AppState, user: User, category: Category, onDismiss: () -> Unit) {
    val strings = state.strings
    val current = user.limits.firstOrNull { it.categoryId == category.id }
    var amount by remember { mutableStateOf(current?.let { Money.formatPlain(it.amount) } ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.setLimit} - ${category.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FormField(strings.limit, amount) { amount = it }
                ErrorText(error)
            }
        },
        confirmButton = {
            Button(onClick = {
                val ok = state.attempt({ error = it }) {
                    state.transactions.setLimit(user, category.id, Money.parsePositive(amount))
                }
                if (ok) onDismiss()
            }) { Text(strings.save) }
        },
        dismissButton = {
            Row {
                if (current != null) {
                    TextButton(onClick = {
                        state.attempt({}) { state.transactions.removeLimit(user, category.id) }
                        onDismiss()
                    }) { Text(strings.delete) }
                }
                TextButton(onClick = onDismiss) { Text(strings.cancel) }
            }
        },
    )
}
