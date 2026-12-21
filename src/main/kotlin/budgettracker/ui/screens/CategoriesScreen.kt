package budgettracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import budgettracker.model.Category
import budgettracker.model.User
import budgettracker.model.WarningLevel
import budgettracker.service.LimitStatus
import budgettracker.ui.AppState
import budgettracker.ui.components.*
import budgettracker.util.Money
import java.math.BigDecimal
import java.time.YearMonth

@Composable
fun CategoriesScreen(state: AppState, user: User) {
    val strings = state.strings
    var creating by remember { mutableStateOf(false) }
    var month by remember { mutableStateOf(YearMonth.now()) }
    var limitTarget by remember { mutableStateOf<Category?>(null) }
    val revision = state.revision
    val categories = user.categories.toList()

    Column(Modifier.fillMaxSize()) {
        PageHeader(strings.categories, state, user, modifier = Modifier.padding(end = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MonthSwitcher(month, strings) { month = it }
                ActionButton(strings.newCategory, Glyph.Plus) { creating = true }
            }
        }
        CardGrid {
            items(categories, key = { it.id }) { category ->
                val status = remember(revision, month) { state.transactions.checkLimit(user, category.id, month) }
                val spent = status?.spent ?: state.transactions.spentInCategory(user, category.id, month)
                CategoryCard(state, category, spent, status) { limitTarget = category }
            }
        }
    }

    if (creating) {
        var name by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }
        FormDialog(strings.newCategory, strings, onDismiss = { creating = false }, onSave = {
            if (state.attempt({ error = it }) { state.transactions.addCategory(user, name) }) creating = false
        }) {
            FormField(strings.categoryName, name, icon = Glyph.Tag) { name = it }
            ErrorText(error)
        }
    }
    limitTarget?.let { category -> LimitDialog(state, user, category) { limitTarget = null } }
}

@Composable
private fun CategoryCard(
    state: AppState,
    category: Category,
    spent: BigDecimal,
    status: LimitStatus?,
    onLimit: () -> Unit,
) {
    val strings = state.strings
    Panel(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CategoryIcon(category.name)
                Column(Modifier.weight(1f)) {
                    SingleLine(category.name)
                    if (status != null) LimitWarning(status, strings)
                }
                Link(strings.setLimit, onClick = onLimit)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Muted(strings.expense)
                    Text(
                        Money.format(spent), style = MaterialTheme.typography.titleMedium,
                        color = if (status?.level == WarningLevel.RED) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurface,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Muted(strings.limit)
                    Text(status?.let { Money.format(it.limit) } ?: strings.noLimit, style = MaterialTheme.typography.titleMedium)
                }
            }
            if (status != null) LimitProgress(status) else Spacer(Modifier.height(7.dp))
        }
    }
}

@Composable
private fun LimitDialog(state: AppState, user: User, category: Category, onDismiss: () -> Unit) {
    val strings = state.strings
    val current = user.limits.firstOrNull { it.categoryId == category.id }
    var amount by remember { mutableStateOf(current?.let { Money.formatPlain(it.amount) } ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    FormDialog(
        "${strings.setLimit} · ${category.name}", strings, onDismiss,
        onSave = {
            val ok = state.attempt({ error = it }) {
                state.transactions.setLimit(user, category.id, Money.parsePositive(amount))
            }
            if (ok) onDismiss()
        },
        onDelete = if (current == null) null else {
            { if (state.attempt({ error = it }) { state.transactions.removeLimit(user, category.id) }) onDismiss() }
        },
    ) {
        FormField(strings.limit, amount, placeholder = "0,00 TL", icon = Glyph.Wallet) { amount = it }
        ErrorText(error)
    }
}
