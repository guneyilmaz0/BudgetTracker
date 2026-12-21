package budgettracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// All icons share a 24-unit grid and take their tint from the surrounding control.
enum class Glyph(data: String) {
    Dashboard("M3 3H10V12H3Z M14 3H21V8H14Z M3 16H10V21H3Z M14 12H21V21H14Z"),
    Transactions("M3 7H20L16 3 M21 17H4L8 21"),
    Categories("M10 6.5A3.5 3.5 0 1 1 3 6.5A3.5 3.5 0 1 1 10 6.5 M14 3H21V10H14Z M3 14H10V21H3Z M21 17.5A3.5 3.5 0 1 1 14 17.5A3.5 3.5 0 1 1 21 17.5"),
    Target("M21 12A9 9 0 1 1 3 12A9 9 0 1 1 21 12 M17 12A5 5 0 1 1 7 12A5 5 0 1 1 17 12 M12 12H12.1"),
    Repeat("M16 2L20 6L16 10 M20 6H7Q3 6 3 10V12 M8 22L4 18L8 14 M4 18H17Q21 18 21 14V12"),
    Chart("M3 20H21 M6 16V10 M12 16V4 M18 16V7"),
    Pie("M10 3A9 9 0 1 0 21 14H10Z M14 2V10H22Q21 3 14 2Z"),
    Wallet("M20 8H5A2 2 0 0 1 5 4H17V8 M3 6V18Q3 20 5 20H20V16 M20 8V12 M21 12H16A2 2 0 0 0 16 16H21Z"),
    Income("M19 5L5 19 M5 7V19H17"),
    Expense("M5 19L19 5 M7 5H19V17"),
    Plus("M5 12H19 M12 5V19"),
    Close("M6 6L18 18 M6 18L18 6"),
    Check("M4 12L9 17L20 6"),
    Left("M15 6L9 12L15 18"),
    Right("M9 6L15 12L9 18"),
    Down("M6 9L12 15L18 9"),
    Edit("M4 16L16 4Q18 2 20 4T20 8L8 20L3 21Z M14 6L18 10"),
    Delete("M3 6H21 M9 6V3H15V6 M5 6L6 21H18L19 6 M10 10V17 M14 10V17"),
    Calendar("M3 5H21V21H3Z M8 3V7 M16 3V7 M3 10H21 M8 14H8.2 M12 14H12.2 M16 14H16.2 M8 17H8.2 M12 17H12.2"),
    Mail("M5 5H19Q21 5 21 7V17Q21 19 19 19H5Q3 19 3 17V7Q3 5 5 5Z M3 7L12 13L21 7"),
    Lock("M6 10H18Q20 10 20 12V19Q20 21 18 21H6Q4 21 4 19V12Q4 10 6 10Z M8 10V7A4 4 0 0 1 16 7V10 M12 15V17"),
    User("M16 7A4 4 0 1 1 8 7A4 4 0 1 1 16 7 M4 21V19Q4 15 9 15H15Q20 15 20 19V21"),
    Eye("M2 12Q12 -3 22 12Q12 27 2 12Z M15 12A3 3 0 1 1 9 12A3 3 0 1 1 15 12"),
    EyeOff("M3 3L21 21 M10 5Q17 4 22 12L19 16 M6 7L2 12Q9 22 17 18 M9 10Q8 16 14 15"),
    Logout("M10 3H4V21H10 M9 12H21L16 7 M21 12L16 17"),
    Moon("M21 14A9.5 9.5 0 0 1 10 3A9.5 9.5 0 1 0 21 14Z"),
    Sun("M16 12A4 4 0 1 0 8 12A4 4 0 1 0 16 12 M12 2V4 M12 20V22 M2 12H4 M20 12H22 M5 5L6 6 M18 18L19 19 M5 19L6 18 M18 6L19 5"),
    Download("M12 3V15 M7 10L12 15L17 10 M3 16V21H21V16"),
    Alert("M22 12A10 10 0 1 1 2 12A10 10 0 1 1 22 12 M12 7V13 M12 17V17.1"),
    Award("M19 9A7 7 0 1 1 5 9A7 7 0 1 1 19 9 M8 15L7 22L12 19L17 22L16 15 M9 9L11 11L15 7"),
    Cart("M2 4H5L8 16H19L22 7H6 M11 20A1.2 1.2 0 1 1 8.6 20A1.2 1.2 0 1 1 11 20 M19 20A1.2 1.2 0 1 1 16.6 20A1.2 1.2 0 1 1 19 20"),
    Car("M3 18V12L6 5H18L21 12V18Z M4 11H20 M6 18V21 M18 18V21 M7 15H8 M16 15H17"),
    Bill("M5 3H19V21L16 19L12 21L8 19L5 21Z M9 8H15 M9 12H14"),
    Music("M10 17V6L21 3V14 M10 17A3.5 3 0 1 1 3 17A3.5 3 0 1 1 10 17 M21 14A3.5 3 0 1 1 14 14A3.5 3 0 1 1 21 14"),
    School("M2 9L12 4L22 9L12 14Z M6 12V17Q12 21 18 17V12 M22 9V16"),
    Tag("M3 3H12L22 13L13 22L3 12Z M8 8H8.2"),
    Pause("M8 5V19 M16 5V19"),
    ;

    val path = PathParser().parsePathString(data).toPath()
}

@Composable
fun IconMark(
    glyph: Glyph,
    color: Color = LocalContentColor.current,
    size: Dp = 20.dp,
    description: String? = null,
) {
    Canvas(Modifier.size(size).semantics { if (description != null) contentDescription = description }) {
        scale(this.size.minDimension / 24f, pivot = Offset.Zero) {
            drawPath(glyph.path, color, style = Stroke(1.85f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Composable
fun Brand(name: String, inverted: Boolean = false, compact: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        val tint = if (inverted) Color.White else Color(0xFF315AE8)
        Box(Modifier.size(36.dp).background(tint, MaterialTheme.shapes.small), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(23.dp)) {
                withTransform({
                    scale(size.width / 24, size.height / 24, Offset.Zero)
                    rotate(-8f, Offset(12f, 12f))
                }) {
                    repeat(3) { i ->
                        val h = 9f + 5 * i
                        drawRoundRect(
                            if (i == 2) Color(0xFF35D6BA) else if (inverted) Color(0xFF315AE8) else Color.White,
                            Offset(2.5f + i * 7, 21f - h), Size(5f, h), CornerRadius(2f),
                        )
                    }
                }
            }
        }
        if (!compact) Text(
            name, style = MaterialTheme.typography.titleLarge,
            color = if (inverted) Color.White else MaterialTheme.colorScheme.onSurface,
        )
    }
}
