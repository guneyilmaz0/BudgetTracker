package budgettracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import budgettracker.i18n.Strings
import budgettracker.ui.components.ActionButton
import budgettracker.ui.components.Glyph
import budgettracker.ui.components.IconTile

@Composable
fun DataErrorScreen(
    strings: Strings,
    title: String,
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    onExit: () -> Unit,
) {
    WelcomeLayout(strings) {
        IconTile(Glyph.Alert, MaterialTheme.colorScheme.error, 54.dp)
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionButton(actionLabel, onClick = onAction)
            ActionButton(strings.exit, outlined = true, onClick = onExit)
        }
    }
}
