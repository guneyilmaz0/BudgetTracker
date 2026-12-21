package budgettracker.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.TooltipArea
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import budgettracker.i18n.Strings
import budgettracker.model.TransactionType
import budgettracker.model.WarningLevel
import budgettracker.service.LimitStatus
import budgettracker.ui.theme.LocalDarkTheme
import budgettracker.ui.theme.LocalToggleTheme
import budgettracker.util.Money
import java.math.RoundingMode
import java.time.YearMonth

fun Modifier.hand() = pointerHoverIcon(PointerIcon.Hand)

@Composable
fun ActionButton(
    label: String,
    icon: Glyph? = null,
    modifier: Modifier = Modifier,
    outlined: Boolean = false,
    destructive: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val background = when {
        outlined -> colors.surface
        destructive -> colors.error
        else -> colors.primary
    }
    val foreground = when {
        outlined -> colors.onSurface
        destructive -> colors.onError
        else -> colors.onPrimary
    }
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 42.dp).hand(),
        shape = MaterialTheme.shapes.small,
        color = background,
        contentColor = foreground,
        border = if (outlined) BorderStroke(1.dp, colors.outlineVariant) else null,
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
            if (icon != null) IconMark(icon, size = 18.dp)
            Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun Link(
    label: String,
    icon: Glyph? = null,
    color: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit,
) {
    Row(
        Modifier.clip(MaterialTheme.shapes.extraSmall).hand().clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 5.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = color)
        if (icon != null) IconMark(icon, color, 16.dp)
    }
}

@Composable
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
fun Hint(text: String, content: @Composable () -> Unit) {
    TooltipArea(tooltip = {
        Surface(
            color = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            shape = MaterialTheme.shapes.extraSmall,
        ) {
            Text(text, Modifier.padding(10.dp, 6.dp), style = MaterialTheme.typography.labelMedium)
        }
    }, content = content)
}

@Composable
fun IconAction(
    icon: Glyph,
    label: String,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    size: Dp = 36.dp,
    onClick: () -> Unit,
) {
    Hint(label) {
        Box(
            Modifier.size(size).clip(MaterialTheme.shapes.small).hand()
                .clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            IconMark(icon, color, 19.dp, label)
        }
    }
}

@Composable
fun ThemeSwitch(strings: Strings) {
    val dark = LocalDarkTheme.current
    IconAction(
        if (dark) Glyph.Sun else Glyph.Moon,
        if (dark) strings.lightMode else strings.darkMode,
        onClick = LocalToggleTheme.current,
    )
}

@Composable
fun MonthSwitcher(month: YearMonth, strings: Strings, onChange: (YearMonth) -> Unit) {
    Surface(
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.small,
    ) {
        Row(Modifier.padding(3.dp), verticalAlignment = Alignment.CenterVertically) {
            IconAction(Glyph.Left, strings.previousMonth) { onChange(month.minusMonths(1)) }
            Text(
                strings.yearMonth(month), style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.widthIn(min = 114.dp), textAlign = TextAlign.Center,
            )
            IconAction(Glyph.Right, strings.nextMonth) { onChange(month.plusMonths(1)) }
        }
    }
}

@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        content = content,
    )
}

@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    Panel(modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 32.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                action()
            }
            content()
        }
    }
}

@Composable
fun Muted(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
}

@Composable
fun SingleLine(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
fun Amount(text: String, color: Color = LocalContentColor.current) {
    Text(
        text, color = color, maxLines = 1, style = MaterialTheme.typography.headlineSmall,
        autoSize = TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = 24.sp),
    )
}

@Composable
fun IconTile(
    icon: Glyph,
    color: Color = MaterialTheme.colorScheme.primary,
    size: Dp = 38.dp,
    background: Color = color.copy(alpha = if (LocalDarkTheme.current) 0.15f else 0.10f),
) {
    Box(
        Modifier.size(size).background(background, MaterialTheme.shapes.medium),
        contentAlignment = Alignment.Center,
    ) {
        IconMark(icon, color, size * .53f)
    }
}

@Composable
fun CategoryIcon(name: String) {
    val (icon, color) = when (name) {
        "Market" -> Glyph.Cart to MaterialTheme.colorScheme.primary
        "Ulaşım" -> Glyph.Car to MaterialTheme.colorScheme.secondary
        "Fatura" -> Glyph.Bill to MaterialTheme.colorScheme.tertiary
        "Eğlence" -> Glyph.Music to MaterialTheme.colorScheme.error
        "Eğitim" -> Glyph.School to if (LocalDarkTheme.current) Color(0xFFC3A6FF) else Color(0xFF8056CB)
        "Burs/Maaş" -> Glyph.Wallet to MaterialTheme.colorScheme.secondary
        else -> Glyph.Tag to MaterialTheme.colorScheme.primary
    }
    IconTile(icon, color)
}

@Composable
fun EmptyState(icon: Glyph, message: String, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        IconTile(icon, size = 46.dp)
        Text(
            message, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun ErrorText(text: String?) {
    if (text != null) {
        Row(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.errorContainer, MaterialTheme.shapes.small)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconMark(Glyph.Alert, MaterialTheme.colorScheme.error, 18.dp)
            Text(text, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun ProgressBar(fraction: Float, color: Color = MaterialTheme.colorScheme.primary) {
    Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).fillMaxHeight().background(color, CircleShape))
    }
}

fun limitMessage(status: LimitStatus, strings: Strings): String? = when (status.level) {
    WarningLevel.NORMAL -> null
    WarningLevel.YELLOW -> strings.limitNear
    WarningLevel.RED -> strings.limitExceeded(Money.format(status.overAmount))
}

@Composable
fun LimitProgress(status: LimitStatus) {
    val colors = MaterialTheme.colorScheme
    val color = when (status.level) {
        WarningLevel.NORMAL -> colors.primary
        WarningLevel.YELLOW -> Color(0xFFF3B622)
        WarningLevel.RED -> colors.error
    }
    val fraction = status.spent.divide(status.limit, 5, RoundingMode.HALF_UP).toFloat()
    ProgressBar(fraction, color)
}

@Composable
fun LimitWarning(status: LimitStatus, strings: Strings) {
    val colors = MaterialTheme.colorScheme
    limitMessage(status, strings)?.let {
        Text(
            it, color = if (status.level == WarningLevel.YELLOW) colors.tertiary else colors.error,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
fun amountColor(type: TransactionType): Color =
    if (type == TransactionType.INCOME) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
