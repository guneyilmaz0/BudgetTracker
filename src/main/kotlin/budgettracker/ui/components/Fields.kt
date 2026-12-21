package budgettracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.*
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import budgettracker.i18n.Strings
import budgettracker.model.Language
import budgettracker.model.TransactionType

@Composable
fun FormField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    icon: Glyph? = null,
    hidden: Boolean = false,
    trailing: @Composable () -> Unit = {},
    onSubmit: (() -> Unit)? = null,
    onChange: (String) -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.small
    Column(modifier, verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(label, style = MaterialTheme.typography.titleSmall)
        BasicTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label }
                .onPreviewKeyEvent {
                    if (onSubmit != null && it.type == KeyEventType.KeyDown && it.key == Key.Enter) {
                        onSubmit()
                        true
                    } else false
                },
            singleLine = true,
            interactionSource = source,
            cursorBrush = SolidColor(colors.primary),
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface),
            visualTransformation = if (hidden) PasswordVisualTransformation() else VisualTransformation.None,
            decorationBox = { input ->
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 46.dp).background(colors.surface, shape)
                        .border(if (focused) 1.5.dp else 1.dp, if (focused) colors.primary else colors.outline, shape)
                        .padding(start = 13.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (icon != null) IconMark(icon, if (focused) colors.primary else colors.onSurfaceVariant, 18.dp)
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty()) Text(placeholder, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        input()
                    }
                    trailing()
                }
            },
        )
    }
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
    showLabel: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }
    var width by remember { mutableIntStateOf(0) }
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.small
    Column(modifier, verticalArrangement = Arrangement.spacedBy(7.dp)) {
        if (showLabel) Text(label, style = MaterialTheme.typography.titleSmall)
        Box {
            Row(
                Modifier.fillMaxWidth().onSizeChanged { width = it.width }
                    .heightIn(min = if (showLabel) 46.dp else 42.dp)
                    .background(colors.surface, shape)
                    .border(1.dp, if (expanded) colors.primary else colors.outline, shape)
                    .clip(shape).hand().clickable(role = Role.DropdownList) { expanded = true }
                    .semantics { contentDescription = label }.padding(horizontal = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconMark(Glyph.Tag, colors.onSurfaceVariant, 17.dp)
                Text(
                    selected?.let(display) ?: placeholder, Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                IconMark(Glyph.Down, colors.onSurfaceVariant, 17.dp)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.width(with(LocalDensity.current) { width.toDp() }).heightIn(max = 360.dp),
                shape = shape,
                containerColor = colors.surface,
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(display(option), style = MaterialTheme.typography.bodyMedium) },
                        trailingIcon = { if (selected == option) IconMark(Glyph.Check, colors.primary, 17.dp) },
                        modifier = Modifier.hand(),
                        onClick = {
                            onSelect(option)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun <T> Segments(
    values: List<T>,
    selected: T,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onSelect: (T) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier.selectableGroup().background(colors.surfaceVariant, MaterialTheme.shapes.small).padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        values.forEach { value ->
            val active = selected == value
            val shape = MaterialTheme.shapes.extraSmall
            Box(
                (if (compact) Modifier.width(40.dp).height(30.dp) else Modifier.weight(1f).height(36.dp))
                    .clip(shape).then(if (active) Modifier.background(colors.surface) else Modifier)
                    .hand().selectable(active, role = Role.RadioButton) { onSelect(value) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label(value), style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                    color = if (active) colors.primary else colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun TypeSelector(selected: TransactionType, strings: Strings, onSelect: (TransactionType) -> Unit) {
    Segments(TransactionType.entries, selected, strings::transactionType, Modifier.fillMaxWidth(), onSelect = onSelect)
}

@Composable
fun LanguageSelector(selected: Language, onSelect: (Language) -> Unit) {
    Segments(Language.entries, selected, { it.name }, compact = true, onSelect = onSelect)
}

@Composable
fun FormDialog(
    title: String,
    strings: Strings,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    confirm: String = strings.save,
    destructive: Boolean = false,
    onDelete: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        textContentColor = MaterialTheme.colorScheme.onSurface,
        text = {
            Column(
                Modifier.width(400.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp), content = content,
            )
        },
        confirmButton = { ActionButton(confirm, destructive = destructive, onClick = onSave) },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                if (onDelete != null) Link(strings.delete, color = MaterialTheme.colorScheme.error, onClick = onDelete)
                ActionButton(strings.cancel, outlined = true, onClick = onDismiss)
            }
        },
    )
}
