package budgettracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import budgettracker.i18n.Strings
import budgettracker.model.User
import budgettracker.ui.AppState
import budgettracker.ui.components.LanguageSelector
import budgettracker.util.Money

private enum class Page { DASHBOARD, TRANSACTIONS, CATEGORIES, GOALS, RECURRING, REPORTS }

private fun Page.title(strings: Strings): String = when (this) {
    Page.DASHBOARD -> strings.dashboard
    Page.TRANSACTIONS -> strings.transactions
    Page.CATEGORIES -> strings.categories
    Page.GOALS -> strings.goals
    Page.RECURRING -> strings.recurring
    Page.REPORTS -> strings.reports
}

@Composable
fun MainScreen(state: AppState, user: User) {
    val strings = state.strings
    var page by remember { mutableStateOf(Page.DASHBOARD) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            state.message = null
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Row(Modifier.fillMaxSize().padding(padding)) {
            Surface(tonalElevation = 2.dp, modifier = Modifier.width(230.dp).fillMaxHeight()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(strings.appName, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(12.dp))
                    Page.entries.forEach { item ->
                        NavigationDrawerItem(
                            label = { Text(item.title(strings)) },
                            selected = page == item,
                            onClick = { page = item },
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    LanguageSelector(state.language, state::changeLanguage)
                    OutlinedButton(onClick = state::logout, modifier = Modifier.fillMaxWidth()) {
                        Text(strings.logout)
                    }
                }
            }
            Column(Modifier.fillMaxSize()) {
                state.revision
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(page.title(strings), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(strings.welcome(user.username), style = MaterialTheme.typography.labelLarge)
                        Text(
                            "${strings.balance}: ${Money.format(state.transactions.balance(user))}",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
                HorizontalDivider()
                Box(Modifier.fillMaxSize()) {
                    when (page) {
                        Page.DASHBOARD -> DashboardScreen(state, user)
                        Page.TRANSACTIONS -> TransactionsScreen(state, user)
                        Page.CATEGORIES -> CategoriesScreen(state, user)
                        Page.GOALS -> GoalsScreen(state, user)
                        Page.RECURRING -> RecurringScreen(state, user)
                        Page.REPORTS -> ReportsScreen(state, user)
                    }
                }
            }
        }
    }
}
