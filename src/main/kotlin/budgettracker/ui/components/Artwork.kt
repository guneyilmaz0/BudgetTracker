package budgettracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.*

val blueGradient = Brush.linearGradient(listOf(Color(0xFF1735A6), Color(0xFF3159EE), Color(0xFF427DF5)))

fun DrawScope.drawWaves() {
    val center = Offset(size.width * 1.08f, size.height * 1.25f)
    repeat(16) { i ->
        drawCircle(Color.White.copy(.14f), size.width * (.25f + i * .024f), center, style = Stroke(1f))
    }
}

@Composable
fun WelcomeArt(modifier: Modifier) {
    Canvas(modifier) {
        val ratio = minOf(size.width / 480f, size.height / 360f)
        translate(center.x - 240 * ratio, center.y - 180 * ratio) {
            scale(ratio, Offset.Zero) {
                val origin = Offset(240f, 180f)
                drawCircle(
                    Brush.radialGradient(listOf(Color(0x704DEBFF), Color.Transparent), origin, 262f),
                    262f, origin,
                )
                rotate(-23f, origin) {
                    repeat(3) { i ->
                        val w = 236f + i * 26
                        val h = 117f + i * 19
                        drawOval(
                            Color.White.copy(.22f - i * .06f), origin - Offset(w, h),
                            Size(w * 2, h * 2), style = Stroke(1f),
                        )
                    }
                }

                rotate(10f, origin) {
                    drawRoundRect(
                        Brush.linearGradient(listOf(Color(0xFF83FFE9), Color(0xFF18BEB8)), Offset(146f, 64f), Offset(380f, 237f)),
                        Offset(113f, 67f), Size(298f, 187f), CornerRadius(22f),
                    )
                }
                rotate(-12f, origin) { paymentCard() }
                rotate(12f, Offset(369f, 268f)) { trendTile() }
                rotate(-12f, Offset(88f, 104f)) { coin() }
                sparkle(Offset(395f, 46f), 14f)
                sparkle(Offset(54f, 259f), 9f)
                sparkle(Offset(175f, 320f), 6f)
                drawCircle(Color(0xFF6DFBE6), 6f, Offset(419f, 176f))
                drawCircle(Color(0xFFE0EAFF), 4f, Offset(184f, 26f))
            }
        }
    }
}

private fun DrawScope.paymentCard() {
    val corner = CornerRadius(22f)
    val top = Offset(76f, 80f)
    val bounds = Size(312f, 196f)
    drawRoundRect(Color(0x44223487), top + Offset(2f, 10f), bounds, corner)
    drawRoundRect(
        Brush.linearGradient(
            listOf(Color(0xFFA1C6FF), Color(0xFF5E80FF), Color(0xFF263DCC), Color(0xFF19268B)),
            top, Offset(325f, 320f),
        ), top, bounds, corner,
    )
    clipPath(Path().apply { addRoundRect(RoundRect(76f, 80f, 388f, 276f, corner)) }) {
        repeat(25) { i ->
            drawCircle(Color.White.copy(.19f), 83f + 6 * i, Offset(407f, 304f), style = Stroke(1f))
        }
    }
    drawRoundRect(Color.White.copy(.58f), top, bounds, corner, style = Stroke(1.5f))
    drawRoundRect(
        Brush.linearGradient(listOf(Color(0xFFFFE4A1), Color(0xFFFFF5D1), Color(0xFFE3A552)), Offset(105f, 126f), Offset(154f, 164f)),
        Offset(108f, 126f), Size(42f, 32f), CornerRadius(6f),
    )
    val gold = Color(0xFFCA994C)
    drawRoundRect(gold, Offset(119f, 132f), Size(20f, 20f), CornerRadius(5f), style = Stroke(1.2f))
    for (y in listOf(136f, 147f)) {
        drawLine(gold, Offset(108f, y), Offset(119f, y), 1.2f)
        drawLine(gold, Offset(139f, y), Offset(150f, y), 1.2f)
    }
    for (r in 8..26 step 6) {
        drawArc(Color.White, -34f, 68f, false, Offset(156f - r, 142f - r), Size(r * 2f, r * 2f), style = Stroke(2.4f, cap = StrokeCap.Round))
    }
    repeat(16) { i ->
        drawCircle(Color.White.copy(.86f), 3f, Offset(110f + i * 11 + (i / 4) * 15, 200f))
    }
    drawRoundRect(Color.White.copy(.68f), Offset(108f, 235f), Size(86f, 7f), CornerRadius(5f))
    drawCircle(Color.White.copy(.84f), 18f, Offset(321f, 121f))
    drawCircle(Color(0xCB65FBE5), 18f, Offset(341f, 121f))
}

private fun DrawScope.coin() {
    val center = Offset(88f, 104f)
    drawCircle(Color(0xFFCE7E1A), 42f, center + Offset(1f, 5f))
    drawCircle(
        Brush.linearGradient(listOf(Color(0xFFFFF7C8), Color(0xFFFFB72D)), center - Offset(24f, 26f), center + Offset(26f, 28f)),
        42f, center,
    )
    drawCircle(Color(0xFFF4A727), 34f, center, style = Stroke(2f))
    val mark = Path().apply {
        moveTo(82f, 86f)
        lineTo(82f, 121f)
        quadraticTo(104f, 119f, 104f, 102f)
        moveTo(75f, 101f)
        lineTo(96f, 93f)
        moveTo(75f, 109f)
        lineTo(96f, 101f)
    }
    drawPath(mark, Color(0xFFBD7415), style = Stroke(4.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.trendTile() {
    drawRoundRect(Color(0x33203188), Offset(303f, 227f), Size(136f, 96f), CornerRadius(18f))
    drawRoundRect(Color(0xFFF5F9FF), Offset(301f, 220f), Size(136f, 96f), CornerRadius(18f))
    repeat(6) { i ->
        val h = listOf(12, 22, 18, 35, 26, 50)[i].toFloat()
        drawRoundRect(Color(0xFFC5E3FF), Offset(320f + i * 17, 299f - h), Size(11f, h), CornerRadius(3f))
    }
    val arrow = Path().apply {
        moveTo(320f, 276f)
        lineTo(342f, 252f)
        lineTo(364f, 263f)
        lineTo(402f, 236f)
        lineTo(402f, 250f)
        moveTo(402f, 236f)
        lineTo(388f, 236f)
    }
    drawPath(arrow, Color(0xFF06B295), style = Stroke(4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.sparkle(origin: Offset, r: Float) {
    translate(origin.x, origin.y) {
        drawPath(Path().apply {
            moveTo(0f, -r)
            quadraticTo(0f, 0f, r, 0f)
            quadraticTo(0f, 0f, 0f, r)
            quadraticTo(0f, 0f, -r, 0f)
            quadraticTo(0f, 0f, 0f, -r)
        }, Color.White)
    }
}
