package budgettracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val light = lightColorScheme(
    primary = Color(0xFF315AE8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEAF0FF),
    onPrimaryContainer = Color(0xFF244CC9),
    secondary = Color(0xFF007E61),
    secondaryContainer = Color(0xFFDCF8EF),
    onSecondaryContainer = Color(0xFF04634D),
    tertiary = Color(0xFF9B6200),
    tertiaryContainer = Color(0xFFFFF2CF),
    background = Color(0xFFF5F7FB),
    onBackground = Color(0xFF131E36),
    surface = Color.White,
    onSurface = Color(0xFF131E36),
    onSurfaceVariant = Color(0xFF627089),
    surfaceVariant = Color(0xFFEEF2F8),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFD),
    surfaceContainer = Color(0xFFF2F5FA),
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFE8ECF5),
    outline = Color(0xFFC9D2E2),
    outlineVariant = Color(0xFFE2E7F0),
    error = Color(0xFFCC4053),
    errorContainer = Color(0xFFFFEAEF),
    inverseSurface = Color(0xFF17233E),
    inverseOnSurface = Color.White,
)

private val dark = darkColorScheme(
    primary = Color(0xFF95B0FF),
    onPrimary = Color(0xFF0B215B),
    primaryContainer = Color(0xFF223665),
    onPrimaryContainer = Color(0xFFB6CAFF),
    secondary = Color(0xFF52D9B2),
    secondaryContainer = Color(0xFF103F39),
    onSecondaryContainer = Color(0xFF8FEFCE),
    tertiary = Color(0xFFFFC761),
    tertiaryContainer = Color(0xFF47371E),
    background = Color(0xFF0C1220),
    onBackground = Color(0xFFEEF3FF),
    surface = Color(0xFF151E30),
    onSurface = Color(0xFFEEF3FF),
    onSurfaceVariant = Color(0xFFA3B1CC),
    surfaceVariant = Color(0xFF222F45),
    surfaceContainerLowest = Color(0xFF101828),
    surfaceContainerLow = Color(0xFF172235),
    surfaceContainer = Color(0xFF1D2940),
    surfaceContainerHigh = Color(0xFF1A263C),
    surfaceContainerHighest = Color(0xFF28364E),
    outline = Color(0xFF41516C),
    outlineVariant = Color(0xFF29364E),
    error = Color(0xFFFF8D9A),
    errorContainer = Color(0xFF4B2535),
    inverseSurface = Color(0xFFE5EBFA),
    inverseOnSurface = Color(0xFF101828),
)

private val sans = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { weight ->
        Font("fonts/AdwaitaSans.ttf", weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)))
    }
)

private fun style(size: Int, height: Int, weight: FontWeight, tracking: Double = 0.0) = TextStyle(
    fontFamily = sans,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = height.sp,
    letterSpacing = tracking.sp,
    fontFeatureSettings = "tnum",
)

private val type = Typography(
    displayLarge = style(48, 56, FontWeight.Bold, -1.6),
    displayMedium = style(40, 48, FontWeight.Bold, -1.2),
    displaySmall = style(36, 44, FontWeight.Bold, -1.0),
    headlineLarge = style(32, 40, FontWeight.Bold, -0.9),
    headlineMedium = style(28, 36, FontWeight.Bold, -0.7),
    headlineSmall = style(24, 32, FontWeight.Bold, -0.6),
    titleLarge = style(20, 28, FontWeight.SemiBold, -0.4),
    titleMedium = style(17, 24, FontWeight.SemiBold, -0.3),
    titleSmall = style(14, 20, FontWeight.SemiBold, -0.15),
    bodyLarge = style(16, 24, FontWeight.Normal),
    bodyMedium = style(14, 21, FontWeight.Normal),
    bodySmall = style(13, 19, FontWeight.Normal),
    labelLarge = style(14, 20, FontWeight.SemiBold),
    labelMedium = style(13, 18, FontWeight.Medium),
    labelSmall = style(12, 16, FontWeight.Medium),
)

private val shapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

val LocalDarkTheme = staticCompositionLocalOf { false }
val LocalToggleTheme = staticCompositionLocalOf<() -> Unit> { {} }

@Composable
fun BudgetTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    var manualTheme by remember { mutableStateOf<Boolean?>(null) }
    val isDark = manualTheme ?: darkTheme
    CompositionLocalProvider(
        LocalDarkTheme provides isDark,
        LocalToggleTheme provides { manualTheme = !isDark },
    ) {
        MaterialTheme(
            colorScheme = if (isDark) dark else light,
            typography = type,
            shapes = shapes,
            content = content,
        )
    }
}
