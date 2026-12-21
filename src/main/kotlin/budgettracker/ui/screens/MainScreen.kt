package budgettracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import budgettracker.i18n.Strings
import budgettracker.model.Language
import budgettracker.model.User
import budgettracker.ui.AppState
import budgettracker.ui.components.*
import budgettracker.util.Money

private enum class Page(val icon: Glyph, val title: (Strings) -> String) {
    DASHBOARD(Glyph.Dashboard, Strings::dashboard),
    TRANSACTIONS(Glyph.Transactions, Strings::transactions),
    CATEGORIES(Glyph.Categories, Strings::categories),
    GOALS(Glyph.Target, Strings::goals),
    RECURRING(Glyph.Repeat, Strings::recurring),
    REPORTS(Glyph.Chart, Strings::reports),
}

@Composable
fun MainScreen(state: AppState, user: User) {
    var page by remember { mutableStateOf(Page.DASHBOARD) }
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            state.message = null
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
            val compact = maxWidth < 1100.dp
            val short = maxHeight < 600.dp
            val inset = if (compact) 18.dp else 28.dp
            Row(Modifier.fillMaxSize()) {
                Sidebar(state, user, page, compact, short) { page = it }
                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
                    Box(Modifier.widthIn(max = 1440.dp).fillMaxSize().padding(start = inset, end = inset - 12.dp)) {
                        when (page) {
                            Page.DASHBOARD -> DashboardScreen(
                                state, user,
                                onTransactions = { page = Page.TRANSACTIONS },
                                onLimits = { page = Page.CATEGORIES },
                                onReports = { page = Page.REPORTS },
                            )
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
}

@Composable
private fun Sidebar(
    state: AppState,
    user: User,
    page: Page,
    compact: Boolean,
    short: Boolean,
    navigate: (Page) -> Unit,
) {
    val strings = state.strings
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.width(if (compact) 76.dp else 234.dp).fillMaxHeight()
            .background(colors.surface).padding(horizontal = 14.dp, vertical = if (short) 10.dp else 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.padding(vertical = 8.dp)) { Brand(strings.appName, compact = compact) }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).selectableGroup()
                .padding(vertical = if (short) 8.dp else 26.dp),
            verticalArrangement = Arrangement.spacedBy(if (short) 3.dp else 6.dp),
        ) {
            if (!compact && !short) {
                Muted(strings.menu, Modifier.padding(start = 14.dp, bottom = 6.dp))
            }
            Page.entries.forEach { item ->
                val selected = item == page
                val tint = if (selected) colors.primary else colors.onSurfaceVariant
                val label = item.title(strings)
                val button: @Composable () -> Unit = {
                    Row(
                        Modifier.fillMaxWidth().height(if (short) 40.dp else 46.dp).clip(MaterialTheme.shapes.medium)
                            .then(if (selected) Modifier.background(colors.primaryContainer) else Modifier)
                            .hand().selectable(selected, role = Role.Tab) { navigate(item) }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        IconMark(item.icon, tint, description = if (compact) label else null)
                        if (!compact) Text(label, color = tint, style = MaterialTheme.typography.labelLarge)
                    }
                }
                if (compact) Hint(label, button) else button()
            }
        }
        if (compact) {
            val language = if (state.language == Language.TR) Language.EN else Language.TR
            Hint(strings.language) { Link(language.name) { state.changeLanguage(language) } }
            ThemeSwitch(strings)
            Spacer(Modifier.height(12.dp))
        } else {
            Row(
                Modifier.fillMaxWidth().padding(start = 8.dp, end = 4.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                LanguageSelector(state.language, state::changeLanguage)
                ThemeSwitch(strings)
            }
        }
        HorizontalDivider(color = colors.outlineVariant)
        Row(
            Modifier.padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!compact) {
                Box(Modifier.size(36.dp).background(colors.primaryContainer, CircleShape), contentAlignment = Alignment.Center) {
                    Text(user.username.take(1).uppercase(), color = colors.primary, style = MaterialTheme.typography.titleMedium)
                }
                Column(Modifier.weight(1f)) {
                    SingleLine(user.username)
                    Text(
                        user.email, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconAction(Glyph.Logout, strings.logout, onClick = state::logout)
        }
    }
}

@Composable
fun PageHeader(
    title: String,
    state: AppState,
    user: User,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit,
) {
    state.revision
    FlowRow(
        modifier.fillMaxWidth().padding(top = 24.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.Start),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).widthIn(min = 180.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            val balance = subtitle ?: "${state.strings.balance}: ${Money.format(state.transactions.balance(user))}"
            Text(balance, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        actions()
    }
}
