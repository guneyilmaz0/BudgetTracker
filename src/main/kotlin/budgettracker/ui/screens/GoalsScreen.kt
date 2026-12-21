package budgettracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import budgettracker.model.SavingsGoal
import budgettracker.model.User
import budgettracker.ui.AppState
import budgettracker.ui.components.*
import budgettracker.util.Money
import kotlin.math.roundToInt

@Composable
fun GoalsScreen(state: AppState, user: User) {
    val strings = state.strings
    var creating by remember { mutableStateOf(false) }
    state.revision
    val goals = user.goals.toList()
    Column(Modifier.fillMaxSize()) {
        PageHeader(strings.goals, state, user, modifier = Modifier.padding(end = 12.dp)) {
            ActionButton(strings.newGoal, Glyph.Plus) { creating = true }
        }
        if (goals.isEmpty()) {
            Panel(Modifier.fillMaxWidth().padding(end = 12.dp)) { EmptyState(Glyph.Target, strings.noGoals, Modifier.height(260.dp)) }
        }
        CardGrid {
            items(goals, key = { it.id }) { goal -> GoalCard(state, user, goal) }
        }
    }

    if (creating) {
        var name by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }
        FormDialog(strings.newGoal, strings, onDismiss = { creating = false }, onSave = {
            val ok = state.attempt({ error = it }) {
                state.goals.createGoal(user, name, Money.parsePositive(target))
            }
            if (ok) creating = false
        }) {
            FormField(strings.goalName, name, icon = Glyph.Target) { name = it }
            FormField(strings.targetAmount, target, placeholder = "0,00 TL", icon = Glyph.Wallet) { target = it }
            ErrorText(error)
        }
    }
}

@Composable
private fun GoalCard(state: AppState, user: User, goal: SavingsGoal) {
    val strings = state.strings
    val color = if (goal.isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
    var amount by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    fun addMoney() {
        val before = user.badges.size
        error = null
        if (state.attempt({ error = it }) { state.goals.addMoney(user, goal.id, Money.parsePositive(amount)) }) {
            amount = ""
            state.announceNewBadges(before)
        }
    }

    Panel(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconTile(if (goal.isCompleted) Glyph.Check else Glyph.Target, color)
                SingleLine(goal.name, Modifier.weight(1f))
                Text(
                    if (goal.isCompleted) strings.completed else strings.percent((goal.progress * 100).roundToInt().toString()),
                    color = color, style = MaterialTheme.typography.titleSmall,
                )
            }
            Row(
                Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Muted(strings.saved)
                    Text(Money.format(goal.savedAmount), style = MaterialTheme.typography.titleMedium)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Muted(strings.targetAmount)
                    Text(Money.format(goal.targetAmount), style = MaterialTheme.typography.titleMedium)
                }
            }
            ProgressBar(goal.progress, color)
            Row(
                verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FormField(strings.amount, amount, Modifier.weight(1f), placeholder = "0,00 TL", onSubmit = ::addMoney) { amount = it }
                ActionButton(strings.addMoney, Glyph.Plus, Modifier.heightIn(min = 46.dp), onClick = ::addMoney)
            }
            ErrorText(error)
        }
    }
}
