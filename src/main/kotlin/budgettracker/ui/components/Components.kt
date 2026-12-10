package budgettracker.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import budgettracker.i18n.Strings
import budgettracker.model.Language
import budgettracker.model.TransactionType
import budgettracker.model.WarningLevel
import budgettracker.service.LimitStatus
import budgettracker.util.Money
import java.time.YearMonth

val WarningYellow = Color(0xFFF9A825)
val IncomeGreen = Color(0xFF2E7D32)

@Composable
fun FormField(label: String, value: String, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        modifier = modifier,
    )
}

@Composable
fun <T> SelectField(
    label: String,
    options: List<T>,
    selected: T?,
    display: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedTextField(
            value = selected?.let(display) ?: placeholder,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label) },
            trailingIcon = { Text("▾") },
            modifier = Modifier.fillMaxWidth(),
        )
        Box(Modifier.matchParentSize().clickable { expanded = true })
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(display(option)) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
fun MonthSwitcher(month: YearMonth, strings: Strings, onChange: (YearMonth) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = { onChange(month.minusMonths(1)) }) { Text("‹") }
        Text(strings.yearMonth(month), style = MaterialTheme.typography.titleMedium)
        TextButton(onClick = { onChange(month.plusMonths(1)) }) { Text("›") }
    }
}

@Composable
fun TypeSelector(selected: TransactionType, strings: Strings, onSelect: (TransactionType) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TransactionType.entries.forEach { type ->
            FilterChip(
                selected = selected == type,
                onClick = { onSelect(type) },
                label = { Text(strings.transactionType(type)) },
            )
        }
    }
}

@Composable
fun LanguageSelector(selected: Language, onSelect: (Language) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Language.entries.forEach { language ->
            FilterChip(
                selected = selected == language,
                onClick = { onSelect(language) },
                label = { Text(language.name) },
            )
        }
    }
}

@Composable
fun ErrorText(text: String?) {
    if (text != null) {
        Text(text, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun SectionCard(title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            content()
        }
    }
}

fun limitMessage(status: LimitStatus, strings: Strings): String? = when (status.level) {
    WarningLevel.NORMAL -> null
    WarningLevel.YELLOW -> strings.limitNear
    WarningLevel.RED -> strings.limitExceeded(Money.format(status.overAmount))
}

@Composable
fun LimitProgress(status: LimitStatus, strings: Strings) {
    val color = when (status.level) {
        WarningLevel.NORMAL -> MaterialTheme.colorScheme.primary
        WarningLevel.YELLOW -> WarningYellow
        WarningLevel.RED -> MaterialTheme.colorScheme.error
    }
    val fraction = status.spent.toFloat() / status.limit.toFloat()
    LinearProgressIndicator(
        progress = { fraction.coerceIn(0f, 1f) },
        color = color,
        modifier = Modifier.fillMaxWidth(),
    )
    val message = limitMessage(status, strings)
    if (message != null) Text(message, color = color)
}

@Composable
fun amountColor(type: TransactionType): Color =
    if (type == TransactionType.INCOME) IncomeGreen else MaterialTheme.colorScheme.error
