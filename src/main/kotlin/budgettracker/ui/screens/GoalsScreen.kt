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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import budgettracker.model.SavingsGoal
import budgettracker.model.User
import budgettracker.ui.AppState
import budgettracker.ui.components.ErrorText
import budgettracker.ui.components.FormField
import budgettracker.ui.components.IncomeGreen
import budgettracker.util.Money
import kotlin.math.roundToInt

@Composable
fun GoalsScreen(state: AppState, user: User) {
    val strings = state.strings
    var name by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    state.revision
    val goals = user.goals.toList()

    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FormField(strings.goalName, name, Modifier.width(260.dp)) { name = it }
            FormField(strings.targetAmount, target, Modifier.width(180.dp)) { target = it }
            Button(onClick = {
                error = null
                val ok = state.attempt({ error = it }) {
                    state.goals.createGoal(user, name, Money.parsePositive(target))
                }
                if (ok) {
                    name = ""
                    target = ""
                }
            }) { Text(strings.newGoal) }
        }
        ErrorText(error)

        if (goals.isEmpty()) Text(strings.noGoals)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(goals, key = { it.id }) { goal -> GoalCard(state, user, goal) }
        }
    }
}

@Composable
private fun GoalCard(state: AppState, user: User, goal: SavingsGoal) {
    val strings = state.strings
    var amount by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(goal.name, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                if (goal.isCompleted) Text("✔ ${strings.completed}", color = IncomeGreen, fontWeight = FontWeight.SemiBold)
            }
            Text("${strings.saved}: ${Money.format(goal.savedAmount)} / ${Money.format(goal.targetAmount)}")
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LinearProgressIndicator(progress = { goal.progress }, modifier = Modifier.weight(1f))
                Text("%${(goal.progress * 100).roundToInt()}", style = MaterialTheme.typography.labelLarge)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FormField(strings.amount, amount, Modifier.width(180.dp)) { amount = it }
                OutlinedButton(onClick = {
                    error = null
                    val before = user.badges.size
                    val ok = state.attempt({ error = it }) {
                        state.goals.addMoney(user, goal.id, Money.parsePositive(amount))
                    }
                    if (ok) {
                        amount = ""
                        state.announceNewBadges(before)
                    }
                }) { Text(strings.addMoney) }
            }
            ErrorText(error)
        }
    }
}
