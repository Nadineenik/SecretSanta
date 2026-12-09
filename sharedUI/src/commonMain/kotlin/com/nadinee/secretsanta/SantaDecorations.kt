package com.nadinee.secretsanta

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp

@Composable
fun NightSkyAndRooftopsBackdrop(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition()
    val starPulse by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Reverse),
    )

    Canvas(modifier = modifier.fillMaxWidth().height(290.dp)) {
        val w = size.width
        val h = size.height

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x66FDE68A), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.28f),
                radius = w * 0.44f,
            ),
            center = Offset(w * 0.5f, h * 0.28f),
            radius = w * 0.44f,
        )

        val stars = listOf(
            Offset(0.10f, 0.09f) to 2.2f,
            Offset(0.25f, 0.16f) to 1.6f,
            Offset(0.39f, 0.07f) to 2.4f,
            Offset(0.62f, 0.12f) to 1.9f,
            Offset(0.81f, 0.08f) to 2.7f,
            Offset(0.92f, 0.19f) to 1.6f,
            Offset(0.18f, 0.25f) to 2.0f,
        )
        stars.forEachIndexed { idx, (pos, r) ->
            val alpha = if (idx % 2 == 0) starPulse else (1.45f - starPulse).coerceIn(0.4f, 1f)
            drawCircle(
                color = SantaPalette.WarmGoldLight.copy(alpha = alpha),
                radius = r.dp.toPx(),
                center = Offset(w * pos.x, h * pos.y),
            )
        }

        // Четырёхконечные искры в небе
        listOf(Offset(0.54f, 0.09f) to 7f, Offset(0.18f, 0.23f) to 5.5f).forEach { (pos, arm) ->
            val cx = w * pos.x
            val cy = h * pos.y
            val a = arm.dp.toPx()
            val sparkle = Path().apply {
                moveTo(cx, cy - a)
                lineTo(cx + a * 0.24f, cy - a * 0.24f)
                lineTo(cx + a, cy)
                lineTo(cx + a * 0.24f, cy + a * 0.24f)
                lineTo(cx, cy + a)
                lineTo(cx - a * 0.24f, cy + a * 0.24f)
                lineTo(cx - a, cy)
                lineTo(cx - a * 0.24f, cy - a * 0.24f)
                close()
            }
            drawPath(sparkle, color = SantaPalette.WarmGoldLight.copy(alpha = starPulse))
        }

        val roofPath = Path().apply {
            moveTo(0f, h * 0.78f)
            lineTo(w * 0.09f, h * 0.66f)
            lineTo(w * 0.19f, h * 0.76f)
            lineTo(w * 0.31f, h * 0.62f)
            lineTo(w * 0.43f, h * 0.74f)
            lineTo(w * 0.56f, h * 0.64f)
            lineTo(w * 0.69f, h * 0.75f)
            lineTo(w * 0.83f, h * 0.63f)
            lineTo(w * 0.94f, h * 0.73f)
            lineTo(w, h * 0.68f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(roofPath, color = Color(0x705D101B))

        listOf(0.295f, 0.545f, 0.815f).forEach { wx ->
            drawRoundRect(
                color = Color(0xD9FDE68A),
                topLeft = Offset(w * wx, h * 0.72f),
                size = Size(10.dp.toPx(), 12.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            )
        }
    }
}

@Composable
fun FairyLightsGarlandBar(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxWidth().height(56.dp)) {
        val w = size.width
        val h = size.height
        val wire = Path().apply {
            moveTo(0f, h * 0.22f)
            quadraticTo(w * 0.25f, h * 0.72f, w * 0.50f, h * 0.28f)
            quadraticTo(w * 0.75f, h * 0.72f, w, h * 0.20f)
        }
        drawPath(
            path = wire,
            color = Color(0xCCFDE68A),
            style = Stroke(width = 1.6.dp.toPx()),
        )

        val bulbs = listOf(
            0.22f to SantaPalette.WarmGoldLight,
            0.39f to SantaPalette.MintBadge,
            0.60f to SantaPalette.WarmGoldLight,
            0.81f to SantaPalette.WarmGoldLight,
        )
        bulbs.forEach { (bx, bulbColor) ->
            val center = Offset(w * bx, h * 0.45f)
            drawCircle(color = Color(0x55F59E0B), radius = 8.dp.toPx(), center = center)
            drawCircle(color = bulbColor, radius = 3.8.dp.toPx(), center = center)
        }
    }
}

@Composable
fun StitchedGoldRibbonDivider(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxWidth().height(16.dp)) {
        val w = size.width
        val h = size.height
        val ribbon = Path().apply {
            moveTo(0f, h * 0.35f)
            quadraticTo(w * 0.25f, h * 0.90f, w * 0.50f, h * 0.35f)
            quadraticTo(w * 0.75f, -h * 0.15f, w, h * 0.35f)
        }
        drawPath(
            path = ribbon,
            color = Color(0xBFFDE68A),
            style = Stroke(
                width = 1.6.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
            ),
        )
        listOf(0.18f to 0.58f, 0.50f to 0.35f, 0.82f to 0.58f).forEach { (x, y) ->
            drawCircle(
                color = SantaPalette.WarmGoldLight,
                radius = 2.5.dp.toPx(),
                center = Offset(w * x, h * y),
            )
        }
    }
}

@Composable
fun ChimneyWithSantaBoots(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(78.dp)) {
        val s = size.width / 110f

        rotate(-12f, pivot = Offset(42f * s, 52f * s)) {
            drawRoundRect(
                color = Color(0xFFD92626),
                topLeft = Offset(33f * s, 24f * s),
                size = Size(16f * s, 38f * s),
                cornerRadius = CornerRadius(6f * s, 6f * s),
            )
            drawRoundRect(
                color = SantaPalette.CrimsonDark,
                topLeft = Offset(33f * s, 24f * s),
                size = Size(16f * s, 38f * s),
                cornerRadius = CornerRadius(6f * s, 6f * s),
                style = Stroke(width = 1.5f * s),
            )
            drawRoundRect(
                color = SantaPalette.CardWhite,
                topLeft = Offset(31f * s, 18f * s),
                size = Size(20f * s, 9f * s),
                cornerRadius = CornerRadius(4.5f * s, 4.5f * s),
            )
            drawRoundRect(
                color = SantaPalette.TextMain,
                topLeft = Offset(28f * s, 4f * s),
                size = Size(23f * s, 15f * s),
                cornerRadius = CornerRadius(4f * s, 4f * s),
            )
        }

        rotate(14f, pivot = Offset(68f * s, 52f * s)) {
            drawRoundRect(
                color = SantaPalette.CrimsonRed,
                topLeft = Offset(59f * s, 22f * s),
                size = Size(16f * s, 40f * s),
                cornerRadius = CornerRadius(6f * s, 6f * s),
            )
            drawRoundRect(
                color = SantaPalette.CrimsonDark,
                topLeft = Offset(59f * s, 22f * s),
                size = Size(16f * s, 40f * s),
                cornerRadius = CornerRadius(6f * s, 6f * s),
                style = Stroke(width = 1.5f * s),
            )
            drawRoundRect(
                color = SantaPalette.CardWhite,
                topLeft = Offset(57f * s, 16f * s),
                size = Size(20f * s, 9f * s),
                cornerRadius = CornerRadius(4.5f * s, 4.5f * s),
            )
            drawRoundRect(
                color = SantaPalette.TextMain,
                topLeft = Offset(59f * s, 2f * s),
                size = Size(24f * s, 15f * s),
                cornerRadius = CornerRadius(4f * s, 4f * s),
            )
        }

        drawRoundRect(
            color = Color(0xFF9A3412),
            topLeft = Offset(26f * s, 58f * s),
            size = Size(58f * s, 42f * s),
            cornerRadius = CornerRadius(3f * s, 3f * s),
        )
        drawRoundRect(
            color = Color(0xFF451A03),
            topLeft = Offset(26f * s, 58f * s),
            size = Size(58f * s, 42f * s),
            cornerRadius = CornerRadius(3f * s, 3f * s),
            style = Stroke(width = 1.5f * s),
        )
        drawRoundRect(
            color = Color(0xFF7C2D12),
            topLeft = Offset(21f * s, 51f * s),
            size = Size(68f * s, 10f * s),
            cornerRadius = CornerRadius(4f * s, 4f * s),
        )
        val snow = Path().apply {
            moveTo(21f * s, 53f * s)
            cubicTo(25f * s, 48f * s, 33f * s, 48f * s, 39f * s, 52f * s)
            cubicTo(45f * s, 49f * s, 52f * s, 50f * s, 58f * s, 52f * s)
            cubicTo(65f * s, 48f * s, 73f * s, 49f * s, 79f * s, 52f * s)
            cubicTo(84f * s, 49f * s, 88f * s, 50f * s, 89f * s, 54f * s)
            cubicTo(89f * s, 58f * s, 84f * s, 60f * s, 78f * s, 58f * s)
            cubicTo(71f * s, 61f * s, 63f * s, 59f * s, 56f * s, 58f * s)
            cubicTo(49f * s, 60f * s, 40f * s, 59f * s, 33f * s, 58f * s)
            cubicTo(26f * s, 60f * s, 21f * s, 57f * s, 21f * s, 53f * s)
            close()
        }
        drawPath(snow, color = SantaPalette.CardWhite)
    }
}

@Composable
fun PeekingSantaFigure(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 96.dp, height = 84.dp)) {
        val sx = size.width / 96f
        val sy = size.height / 84f

        val hat = Path().apply {
            moveTo(18f * sx, 46f * sy)
            cubicTo(20f * sx, 22f * sy, 40f * sx, 12f * sy, 62f * sx, 18f * sy)
            cubicTo(72f * sx, 21f * sy, 78f * sx, 30f * sy, 76f * sx, 44f * sy)
            close()
        }
        drawPath(hat, color = SantaPalette.CrimsonRed)
        drawPath(hat, color = SantaPalette.CrimsonDark, style = Stroke(width = 1.5f * sx))
        drawCircle(color = Color.White, radius = 6f * sx, center = Offset(76f * sx, 24f * sy))
        drawCircle(color = SantaPalette.BorderSand, radius = 6f * sx, center = Offset(76f * sx, 24f * sy), style = Stroke(width = 1.2f * sx))

        drawRoundRect(
            color = Color.White,
            topLeft = Offset(14f * sx, 40f * sy),
            size = Size(60f * sx, 12f * sy),
            cornerRadius = CornerRadius(6f * sx, 6f * sy),
        )
        drawRoundRect(
            color = SantaPalette.BorderSand,
            topLeft = Offset(14f * sx, 40f * sy),
            size = Size(60f * sx, 12f * sy),
            cornerRadius = CornerRadius(6f * sx, 6f * sy),
            style = Stroke(width = 1.2f * sx),
        )

        drawOval(
            color = Color(0xFFFCD5B5),
            topLeft = Offset(22f * sx, 46f * sy),
            size = Size(46f * sx, 30f * sy),
        )
        val beard = Path().apply {
            moveTo(20f * sx, 58f * sy)
            cubicTo(18f * sx, 72f * sy, 28f * sx, 84f * sy, 45f * sx, 84f * sy)
            cubicTo(62f * sx, 84f * sy, 72f * sx, 72f * sy, 70f * sx, 58f * sy)
            close()
        }
        drawPath(beard, color = Color.White)

        drawCircle(color = Color(0x73F87171), radius = 4.5f * sx, center = Offset(31f * sx, 60f * sy))
        drawCircle(color = Color(0x73F87171), radius = 4.5f * sx, center = Offset(59f * sx, 60f * sy))
        drawCircle(color = SantaPalette.TextMain, radius = 2.2f * sx, center = Offset(36f * sx, 55f * sy))
        drawCircle(color = SantaPalette.TextMain, radius = 2.2f * sx, center = Offset(54f * sx, 55f * sy))
        drawCircle(color = Color(0xFFEA8C72), radius = 3.5f * sx, center = Offset(45f * sx, 59f * sy))
    }
}

@Composable
fun RudolphPeekingFigure(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 82.dp, height = 58.dp)) {
        val sx = size.width / 96f
        val sy = size.height / 72f

        val leftAntler = Path().apply {
            moveTo(30f * sx, 24f * sy)
            cubicTo(24f * sx, 14f * sy, 20f * sx, 8f * sy, 18f * sx, 4f * sy)
            moveTo(24f * sx, 14f * sy)
            cubicTo(28f * sx, 11f * sy, 32f * sx, 10f * sy, 34f * sx, 8f * sy)
        }
        val rightAntler = Path().apply {
            moveTo(66f * sx, 24f * sy)
            cubicTo(72f * sx, 14f * sy, 76f * sx, 8f * sy, 78f * sx, 4f * sy)
            moveTo(72f * sx, 14f * sy)
            cubicTo(68f * sx, 11f * sy, 64f * sx, 10f * sy, 62f * sx, 8f * sy)
        }
        drawPath(leftAntler, color = SantaPalette.AmberText, style = Stroke(width = 3f * sx, cap = StrokeCap.Round))
        drawPath(rightAntler, color = SantaPalette.AmberText, style = Stroke(width = 3f * sx, cap = StrokeCap.Round))

        rotate(-22f, pivot = Offset(22f * sx, 30f * sy)) {
            drawOval(color = Color(0xFF92400E), topLeft = Offset(13f * sx, 25f * sy), size = Size(18f * sx, 10f * sy))
        }
        rotate(22f, pivot = Offset(74f * sx, 30f * sy)) {
            drawOval(color = Color(0xFF92400E), topLeft = Offset(65f * sx, 25f * sy), size = Size(18f * sx, 10f * sy))
        }

        drawRoundRect(
            color = SantaPalette.AmberGold,
            topLeft = Offset(24f * sx, 18f * sy),
            size = Size(48f * sx, 54f * sy),
            cornerRadius = CornerRadius(24f * sx, 24f * sx),
        )
        drawOval(color = Color(0xFFFDE68A), topLeft = Offset(30f * sx, 41f * sy), size = Size(36f * sx, 26f * sy))
        drawCircle(color = SantaPalette.TextMain, radius = 3f * sx, center = Offset(38f * sx, 38f * sy))
        drawCircle(color = SantaPalette.TextMain, radius = 3f * sx, center = Offset(58f * sx, 38f * sy))
        drawCircle(color = Color(0xFFDC2626), radius = 6f * sx, center = Offset(48f * sx, 49f * sy))
        drawCircle(color = Color(0xFFFCA5A5), radius = 2f * sx, center = Offset(46f * sx, 47f * sy))
        drawRoundRect(
            color = SantaPalette.ForestGreen,
            topLeft = Offset(26f * sx, 62f * sy),
            size = Size(44f * sx, 8f * sy),
            cornerRadius = CornerRadius(4f * sx, 4f * sy),
        )
    }
}

@Composable
fun WrappingElfFigure(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 82.dp, height = 64.dp)) {
        val sx = size.width / 96f
        val sy = size.height / 72f

        drawRoundRect(color = SantaPalette.CrimsonRed, topLeft = Offset(46f * sx, 42f * sy), size = Size(30f * sx, 22f * sy), cornerRadius = CornerRadius(3f * sx, 3f * sx))
        drawLine(color = Color(0xFFFDE68A), start = Offset(61f * sx, 42f * sy), end = Offset(61f * sx, 64f * sy), strokeWidth = 2.5f * sx)
        drawRoundRect(color = SantaPalette.ForestGreen, topLeft = Offset(50f * sx, 28f * sy), size = Size(22f * sx, 16f * sy), cornerRadius = CornerRadius(2f * sx, 2f * sx))
        drawLine(color = Color(0xFFFDE68A), start = Offset(61f * sx, 28f * sy), end = Offset(61f * sx, 44f * sy), strokeWidth = 2f * sx)

        val hat = Path().apply {
            moveTo(22f * sx, 36f * sy)
            cubicTo(24f * sx, 18f * sy, 36f * sx, 12f * sy, 48f * sx, 18f * sy)
            lineTo(52f * sx, 14f * sy)
            lineTo(50f * sx, 36f * sy)
            close()
        }
        drawPath(hat, color = SantaPalette.ForestGreen)
        drawCircle(color = Color(0xFFFDE68A), radius = 3.5f * sx, center = Offset(52f * sx, 14f * sy))
        drawRoundRect(color = SantaPalette.CrimsonRed, topLeft = Offset(20f * sx, 33f * sy), size = Size(32f * sx, 7f * sy), cornerRadius = CornerRadius(3.5f * sx, 3.5f * sx))
        drawCircle(color = Color(0xFFFCD5B5), radius = 11f * sx, center = Offset(36f * sx, 45f * sy))
        drawCircle(color = SantaPalette.TextMain, radius = 1.8f * sx, center = Offset(32f * sx, 43f * sy))
        drawCircle(color = SantaPalette.TextMain, radius = 1.8f * sx, center = Offset(40f * sx, 43f * sy))
    }
}

@Composable
fun WhisperingElvesFigure(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 144.dp, height = 82.dp)) {
        val sx = size.width / 144f
        val sy = size.height / 82f

        // --- Левый эльф в профиль, шепчет ---
        val ox = 4f
        val oy = 2f

        val leftHat = Path().apply {
            moveTo((ox + 18f) * sx, (oy + 19f) * sy)
            cubicTo((ox + 16f) * sx, (oy + 6f) * sy, (ox + 26f) * sx, (oy + 2f) * sy, (ox + 37f) * sx, (oy + 8f) * sy)
            lineTo((ox + 43f) * sx, (oy + 5f) * sy)
            lineTo((ox + 38f) * sx, (oy + 19f) * sy)
            close()
        }
        drawPath(leftHat, color = SantaPalette.ForestGreen)
        drawCircle(color = Color(0xFFFDE68A), radius = 3f * sx, center = Offset((ox + 43f) * sx, (oy + 5f) * sy))
        drawRoundRect(color = SantaPalette.CrimsonRed, topLeft = Offset((ox + 16f) * sx, (oy + 16f) * sy), size = Size(24f * sx, 5.5f * sy), cornerRadius = CornerRadius(2.5f * sx, 2.5f * sy))

        // Ушко и лицо в профиль
        val leftEar = Path().apply {
            moveTo((ox + 22f) * sx, (oy + 26f) * sy)
            lineTo((ox + 14f) * sx, (oy + 23f) * sy)
            lineTo((ox + 21f) * sx, (oy + 31f) * sy)
            close()
        }
        drawPath(leftEar, color = Color(0xFFFCD5B5))
        drawCircle(color = Color(0xFFFCD5B5), radius = 8.5f * sx, center = Offset((ox + 31f) * sx, (oy + 27f) * sy))
        val nose = Path().apply {
            moveTo((ox + 38f) * sx, (oy + 26f) * sy)
            lineTo((ox + 42f) * sx, (oy + 28f) * sy)
            lineTo((ox + 38f) * sx, (oy + 30f) * sy)
            close()
        }
        drawPath(nose, color = Color(0xFFFCD5B5))
        drawCircle(color = SantaPalette.TextMain, radius = 1.4f * sx, center = Offset((ox + 34f) * sx, (oy + 25f) * sy))
        drawCircle(color = Color(0x73F87171), radius = 2f * sx, center = Offset((ox + 31f) * sx, (oy + 29f) * sy))

        // Зелёная туника с ремнём и золотой пряжкой
        val leftTunic = Path().apply {
            moveTo((ox + 21f) * sx, (oy + 35f) * sy)
            cubicTo((ox + 28f) * sx, (oy + 34f) * sy, (ox + 36f) * sx, (oy + 37f) * sy, (ox + 37f) * sx, (oy + 47f) * sy)
            lineTo((ox + 35f) * sx, (oy + 55f) * sy)
            lineTo((ox + 17f) * sx, (oy + 55f) * sy)
            lineTo((ox + 18f) * sx, (oy + 44f) * sy)
            close()
        }
        drawPath(leftTunic, color = SantaPalette.ForestGreen)
        drawRect(color = Color(0xFF451A03), topLeft = Offset((ox + 17f) * sx, (oy + 47f) * sy), size = Size(19f * sx, 3.5f * sy))
        drawRoundRect(color = Color(0xFFFDE68A), topLeft = Offset((ox + 27f) * sx, (oy + 46.5f) * sy), size = Size(4f * sx, 4.5f * sy), cornerRadius = CornerRadius(1f * sx, 1f * sx))

        // Ручка у рта
        val leftArm = Path().apply {
            moveTo((ox + 31f) * sx, (oy + 38f) * sy)
            lineTo((ox + 41f) * sx, (oy + 34f) * sy)
            lineTo((ox + 39f) * sx, (oy + 30f) * sy)
        }
        drawPath(leftArm, color = SantaPalette.ForestGreen, style = Stroke(width = 4.5f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(color = Color(0xFFFCD5B5), radius = 2.6f * sx, center = Offset((ox + 40f) * sx, (oy + 30f) * sy))

        // Полосатые чулки и красные сапожки
        listOf(20f, 28f).forEach { lx ->
            drawRoundRect(color = SantaPalette.CardWhite, topLeft = Offset((ox + lx) * sx, (oy + 55f) * sy), size = Size(5f * sx, 16f * sy), cornerRadius = CornerRadius(2f * sx, 2f * sx))
            drawRect(color = SantaPalette.CrimsonRed, topLeft = Offset((ox + lx) * sx, (oy + 59f) * sy), size = Size(5f * sx, 3f * sy))
            drawRect(color = SantaPalette.CrimsonRed, topLeft = Offset((ox + lx) * sx, (oy + 65f) * sy), size = Size(5f * sx, 3f * sy))
            drawRoundRect(color = SantaPalette.CrimsonRed, topLeft = Offset((ox + lx - 1f) * sx, (oy + 70f) * sy), size = Size(10f * sx, 4.5f * sy), cornerRadius = CornerRadius(2f * sx, 2f * sx))
            drawCircle(color = SantaPalette.CrimsonRed, radius = 2.3f * sx, center = Offset((ox + lx + 9f) * sx, (oy + 69f) * sy))
        }

        // Линии шёпота
        val w1 = Path().apply {
            moveTo(51f * sx, 25f * sy)
            quadraticTo(56f * sx, 21f * sy, 61f * sx, 24f * sy)
        }
        val w2 = Path().apply {
            moveTo(52f * sx, 30f * sy)
            quadraticTo(57f * sx, 28f * sy, 61f * sx, 30f * sy)
        }
        val dash = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
        drawPath(w1, color = SantaPalette.AmberGold, style = Stroke(width = 1.4f * sx, cap = StrokeCap.Round, pathEffect = dash))
        drawPath(w2, color = SantaPalette.AmberGold, style = Stroke(width = 1.4f * sx, cap = StrokeCap.Round, pathEffect = dash))

        // --- Правый эльф: прислушивается ---
        val rx = 64f
        val ry = 4f
        val rEar = Path().apply {
            moveTo((rx + 17f) * sx, (ry + 24f) * sy)
            lineTo((rx + 8f) * sx, (ry + 19f) * sy)
            lineTo((rx + 16f) * sx, (ry + 29f) * sy)
            close()
        }
        drawPath(rEar, color = Color(0xFFFCD5B5))

        val rHat = Path().apply {
            moveTo((rx + 16f) * sx, (ry + 18f) * sy)
            cubicTo((rx + 19f) * sx, (ry + 6f) * sy, (rx + 30f) * sx, (ry + 2f) * sy, (rx + 38f) * sx, (ry + 9f) * sy)
            lineTo((rx + 44f) * sx, (ry + 6f) * sy)
            lineTo((rx + 40f) * sx, (ry + 18f) * sy)
            close()
        }
        drawPath(rHat, color = SantaPalette.CrimsonRed)
        drawCircle(color = Color.White, radius = 3f * sx, center = Offset((rx + 44f) * sx, (ry + 6f) * sy))
        drawRoundRect(color = SantaPalette.ForestGreen, topLeft = Offset((rx + 14f) * sx, (ry + 16f) * sy), size = Size(27f * sx, 5.5f * sy), cornerRadius = CornerRadius(2.5f * sx, 2.5f * sy))

        drawCircle(color = Color(0xFFFCD5B5), radius = 9f * sx, center = Offset((rx + 28f) * sx, (ry + 27f) * sy))
        drawCircle(color = SantaPalette.TextMain, radius = 1.5f * sx, center = Offset((rx + 24.5f) * sx, (ry + 25f) * sy))
        drawCircle(color = SantaPalette.TextMain, radius = 1.5f * sx, center = Offset((rx + 31.5f) * sx, (ry + 25f) * sy))
        drawCircle(color = Color(0x73F87171), radius = 2f * sx, center = Offset((rx + 33f) * sx, (ry + 29f) * sy))

        val rTunic = Path().apply {
            moveTo((rx + 18f) * sx, (ry + 36f) * sy)
            lineTo((rx + 38f) * sx, (ry + 36f) * sy)
            lineTo((rx + 41f) * sx, (ry + 53f) * sy)
            lineTo((rx + 15f) * sx, (ry + 53f) * sy)
            close()
        }
        drawPath(rTunic, color = SantaPalette.CrimsonRed)
        drawRect(color = Color(0xFF451A03), topLeft = Offset((rx + 16f) * sx, (ry + 45f) * sy), size = Size(24f * sx, 3.5f * sy))
        drawRoundRect(color = Color(0xFFFDE68A), topLeft = Offset((rx + 26f) * sx, (ry + 44.5f) * sy), size = Size(4f * sx, 4.5f * sy), cornerRadius = CornerRadius(1f * sx, 1f * sx))

        val rArm = Path().apply {
            moveTo((rx + 18f) * sx, (ry + 38f) * sy)
            lineTo((rx + 10f) * sx, (ry + 31f) * sy)
            lineTo((rx + 11f) * sx, (ry + 26f) * sy)
        }
        drawPath(rArm, color = SantaPalette.CrimsonRed, style = Stroke(width = 4f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(color = Color(0xFFFCD5B5), radius = 2.5f * sx, center = Offset((rx + 11f) * sx, (ry + 26f) * sy))

        listOf(20f, 30f).forEach { lx ->
            drawRoundRect(color = SantaPalette.CardWhite, topLeft = Offset((rx + lx) * sx, (ry + 53f) * sy), size = Size(5f * sx, 16f * sy), cornerRadius = CornerRadius(2f * sx, 2f * sy))
            drawRect(color = SantaPalette.ForestGreen, topLeft = Offset((rx + lx) * sx, (ry + 57f) * sy), size = Size(5f * sx, 3f * sy))
            drawRect(color = SantaPalette.ForestGreen, topLeft = Offset((rx + lx) * sx, (ry + 63f) * sy), size = Size(5f * sx, 3f * sy))
            drawRoundRect(color = SantaPalette.ForestGreen, topLeft = Offset((rx + lx - 2f) * sx, (ry + 68f) * sy), size = Size(10f * sx, 4.5f * sy), cornerRadius = CornerRadius(2f * sx, 2f * sx))
            drawCircle(color = SantaPalette.ForestGreen, radius = 2.3f * sx, center = Offset((rx + lx + 8f) * sx, (ry + 67f) * sy))
        }
    }
}

@Composable
fun CozyHearthMantelScene(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition()
    val flameScale by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
    )
    val starAlpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
    )

    Canvas(modifier = modifier.fillMaxWidth().height(235.dp)) {
        val sx = size.width / 390f
        val sy = size.height / 236f
        val yOff = 92f // Сдвиг из SVG viewBox="0 -92 390 236"

        fun p(x: Float, y: Float) = Offset(x * sx, (y + yOff) * sy)
        fun s(w: Float, h: Float) = Size(w * sx, h * sy)

        // 1. Рамка слева (Санта и подарок)
        rotate(-3f, pivot = p(34f, -16f)) {
            drawRoundRect(color = Color(0xFF7C2D12), topLeft = p(14f, -42f), size = s(38f, 48f), cornerRadius = CornerRadius(3f * sx, 3f * sy))
            drawRoundRect(color = Color(0xFF451A03), topLeft = p(14f, -42f), size = s(38f, 48f), cornerRadius = CornerRadius(3f * sx, 3f * sy), style = Stroke(width = 1.5f * sx))
            drawRect(color = SantaPalette.CardWhite, topLeft = p(18f, -38f), size = s(30f, 40f))
            drawRect(color = Color(0xFF991B1B), topLeft = p(20f, -36f), size = s(26f, 36f))
            drawCircle(color = Color(0xFFFCD5B5), radius = 6f * sx, center = p(33f, -21f))
            val miniHat = Path().apply {
                moveTo(26f * sx, (-24f + yOff) * sy)
                cubicTo(28f * sx, (-32f + yOff) * sy, 38f * sx, (-32f + yOff) * sy, 40f * sx, (-24f + yOff) * sy)
                close()
            }
            drawPath(miniHat, color = Color(0xFFDC2626))
            drawCircle(color = Color.White, radius = 2.2f * sx, center = p(40f, -29f))
            drawOval(color = Color.White, topLeft = p(26f, -20f), size = s(14f, 8f))
            drawRect(color = SantaPalette.ForestGreen, topLeft = p(27f, -11f), size = s(12f, 9f))
        }

        // 2. Рамка справа (Зимние сани)
        rotate(3f, pivot = p(357f, -16f)) {
            drawRoundRect(color = SantaPalette.AmberGold, topLeft = p(338f, -40f), size = s(38f, 46f), cornerRadius = CornerRadius(3f * sx, 3f * sy))
            drawRoundRect(color = Color(0xFF451A03), topLeft = p(338f, -40f), size = s(38f, 46f), cornerRadius = CornerRadius(3f * sx, 3f * sy), style = Stroke(width = 1.5f * sx))
            drawRect(color = SantaPalette.CardWhite, topLeft = p(342f, -36f), size = s(30f, 38f))
            drawRect(color = Color(0xFF1E3A5F), topLeft = p(344f, -34f), size = s(26f, 34f))
            drawCircle(color = SantaPalette.WarmGoldLight, radius = 2f * sx, center = p(363f, -27f))
            drawRect(color = Color.White, topLeft = p(344f, -8f), size = s(26f, 8f))
            drawRect(color = SantaPalette.CrimsonRed, topLeft = p(349f, -14f), size = s(15f, 6f))
        }

        // 3. Левый большой снежный шар (домик)
        drawCircle(color = Color(0x6693C5FD), radius = 16f * sx, center = p(80f, -5f))
        drawCircle(color = Color(0xFFE2E8F0), radius = 16f * sx, center = p(80f, -5f), style = Stroke(width = 1.2f * sx))
        drawOval(color = Color.White, topLeft = p(67f, 1f), size = s(26f, 9f))
        drawRect(color = Color(0xFFB4533C), topLeft = p(74f, -8f), size = s(12f, 8f))
        val cottageRoof = Path().apply {
            moveTo(72f * sx, (-8f + yOff) * sy)
            lineTo(80f * sx, (-15f + yOff) * sy)
            lineTo(88f * sx, (-8f + yOff) * sy)
            close()
        }
        drawPath(cottageRoof, color = SantaPalette.CrimsonDark)
        drawRect(color = SantaPalette.WarmGoldLight, topLeft = p(78f, -5f), size = s(4f, 5f))
        drawCircle(color = Color.White, radius = 1.2f * sx, center = p(72f, -14f))
        drawCircle(color = Color.White, radius = 1.1f * sx, center = p(87f, -13f))
        drawRoundRect(color = Color(0xFF7C2D12), topLeft = p(69f, 9f), size = s(22f, 9f), cornerRadius = CornerRadius(2.5f * sx, 2.5f * sy))

        // 4. Левый средний снежный шар (снеговик)
        drawCircle(color = Color(0x6693C5FD), radius = 12f * sx, center = p(116f, 2f))
        drawCircle(color = Color(0xFFE2E8F0), radius = 12f * sx, center = p(116f, 2f), style = Stroke(width = 1.2f * sx))
        drawOval(color = Color.White, topLeft = p(107f, 6f), size = s(18f, 7f))
        drawCircle(color = Color.White, radius = 3f * sx, center = p(116f, 3f))
        drawCircle(color = Color.White, radius = 2.2f * sx, center = p(116f, -1.5f))
        drawRoundRect(color = Color(0xFF7C2D12), topLeft = p(108f, 13f), size = s(16f, 7f), cornerRadius = CornerRadius(2f * sx, 2f * sy))

        // 5. Большая центральная ёлка на полке
        drawRoundRect(color = Color(0xFF9A3412), topLeft = p(185f, 8f), size = s(20f, 14f), cornerRadius = CornerRadius(2f * sx, 2f * sy))
        drawRoundRect(color = Color(0xFF7C2D12), topLeft = p(182f, 6f), size = s(26f, 5f), cornerRadius = CornerRadius(1.5f * sx, 1.5f * sy))
        val bigTree = Path().apply {
            val tx = 143f
            val ty = -84f + yOff
            moveTo((tx + 52f) * sx, (ty + 12f) * sy)
            lineTo((tx + 74f) * sx, (ty + 40f) * sy)
            lineTo((tx + 63f) * sx, (ty + 40f) * sy)
            lineTo((tx + 82f) * sx, (ty + 62f) * sy)
            lineTo((tx + 69f) * sx, (ty + 62f) * sy)
            lineTo((tx + 90f) * sx, (ty + 84f) * sy)
            lineTo((tx + 68f) * sx, (ty + 84f) * sy)
            lineTo((tx + 96f) * sx, (ty + 93f) * sy)
            lineTo((tx + 8f) * sx, (ty + 93f) * sy)
            lineTo((tx + 36f) * sx, (ty + 84f) * sy)
            lineTo((tx + 14f) * sx, (ty + 84f) * sy)
            lineTo((tx + 35f) * sx, (ty + 62f) * sy)
            lineTo((tx + 22f) * sx, (ty + 62f) * sy)
            lineTo((tx + 41f) * sx, (ty + 40f) * sy)
            lineTo((tx + 30f) * sx, (ty + 40f) * sy)
            close()
        }
        drawPath(bigTree, color = SantaPalette.ForestGreen)
        drawPath(bigTree, color = Color(0xFF0B3B1E), style = Stroke(width = 1.2f * sx))

        // Золотая мишура и шарики на ёлке
        val tinsel1 = Path().apply {
            moveTo(178f * sx, (-46f + yOff) * sy)
            quadraticTo(195f * sx, (-38f + yOff) * sy, 212f * sx, (-46f + yOff) * sy)
        }
        val tinsel2 = Path().apply {
            moveTo(169f * sx, (-24f + yOff) * sy)
            quadraticTo(195f * sx, (-14f + yOff) * sy, 221f * sx, (-24f + yOff) * sy)
        }
        val tinsel3 = Path().apply {
            moveTo(161f * sx, (-2f + yOff) * sy)
            quadraticTo(195f * sx, (8f + yOff) * sy, 229f * sx, (-2f + yOff) * sy)
        }
        drawPath(tinsel1, color = Color(0xD9FDE68A), style = Stroke(width = 1.8f * sx, cap = StrokeCap.Round))
        drawPath(tinsel2, color = Color(0xD9FDE68A), style = Stroke(width = 2f * sx, cap = StrokeCap.Round))
        drawPath(tinsel3, color = Color(0xD9FDE68A), style = Stroke(width = 2f * sx, cap = StrokeCap.Round))

        drawCircle(color = Color(0xFFFDE68A).copy(alpha = starAlpha * 0.45f), radius = 10f * sx, center = p(195f, -76f))
        drawCircle(color = Color(0xFFFDE68A), radius = 5.5f * sx, center = p(195f, -76f))
        drawCircle(color = Color(0xFFDC2626), radius = 3f * sx, center = p(187f, -50f))
        drawCircle(color = SantaPalette.WarmGoldLight, radius = 3f * sx, center = p(203f, -36f))
        drawCircle(color = Color(0xFFF59E0B), radius = 3f * sx, center = p(181f, -30f))
        drawCircle(color = Color(0xFFDC2626), radius = 3.2f * sx, center = p(197f, -16f))
        drawCircle(color = SantaPalette.WarmGoldLight, radius = 3f * sx, center = p(213f, -10f))
        drawCircle(color = Color(0xFFDC2626), radius = 3f * sx, center = p(173f, -8f))

        // 6. Правый большой снежный шар (ёлка)
        drawCircle(color = Color(0x6693C5FD), radius = 16f * sx, center = p(278f, -5f))
        drawCircle(color = Color(0xFFE2E8F0), radius = 16f * sx, center = p(278f, -5f), style = Stroke(width = 1.2f * sx))
        drawOval(color = Color.White, topLeft = p(265f, 1f), size = s(26f, 9f))
        val globeTree = Path().apply {
            moveTo(278f * sx, (-14f + yOff) * sy)
            lineTo(284f * sx, (-1f + yOff) * sy)
            lineTo(272f * sx, (-1f + yOff) * sy)
            close()
        }
        drawPath(globeTree, color = SantaPalette.ForestGreen)
        drawRoundRect(color = Color(0xFF7C2D12), topLeft = p(267f, 9f), size = s(22f, 9f), cornerRadius = CornerRadius(2.5f * sx, 2.5f * sy))

        // 7. Правый малый снежный шар (звёздочка)
        drawCircle(color = Color(0x6693C5FD), radius = 12f * sx, center = p(314f, 2f))
        drawCircle(color = Color(0xFFE2E8F0), radius = 12f * sx, center = p(314f, 2f), style = Stroke(width = 1.2f * sx))
        drawOval(color = Color.White, topLeft = p(305f, 6f), size = s(18f, 7f))
        drawCircle(color = Color(0xFFFDE68A), radius = 3.2f * sx, center = p(314f, -1f))
        drawRoundRect(color = Color(0xFF7C2D12), topLeft = p(306f, 13f), size = s(16f, 7f), cornerRadius = CornerRadius(2f * sx, 2f * sy))

        // 8. Кирпичная кладка камина от края до края
        drawRect(color = Color(0xFF5D1E14), topLeft = p(0f, 34f), size = s(390f, 110f))
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xD9FBBF24), Color(0x73EA580C), Color.Transparent),
                center = p(195f, 144f),
                radius = 180f * sx,
            ),
            topLeft = p(0f, 34f),
            size = s(390f, 110f),
        )
        listOf(62f, 90f, 118f).forEach { ly ->
            drawLine(color = Color(0x733B120C), start = p(0f, ly), end = p(390f, ly), strokeWidth = 1.2f * sy)
        }

        // Арка очага и живой анимированный огонь
        val arch = Path().apply {
            moveTo(115f * sx, (144f + yOff) * sy)
            lineTo(115f * sx, (84f + yOff) * sy)
            cubicTo(115f * sx, (58f + yOff) * sy, 148f * sx, (46f + yOff) * sy, 195f * sx, (46f + yOff) * sy)
            cubicTo(242f * sx, (46f + yOff) * sy, 275f * sx, (58f + yOff) * sy, 275f * sx, (84f + yOff) * sy)
            lineTo(275f * sx, (144f + yOff) * sy)
            close()
        }
        drawPath(arch, color = Color(0xFF230F0A))

        scale(scaleX = 1f, scaleY = flameScale, pivot = p(195f, 144f)) {
            val outerFlame = Path().apply {
                moveTo(168f * sx, (144f + yOff) * sy)
                cubicTo(162f * sx, (124f + yOff) * sy, 176f * sx, (104f + yOff) * sy, 195f * sx, (90f + yOff) * sy)
                cubicTo(214f * sx, (104f + yOff) * sy, 228f * sx, (124f + yOff) * sy, 222f * sx, (144f + yOff) * sy)
                close()
            }
            val midFlame = Path().apply {
                moveTo(178f * sx, (144f + yOff) * sy)
                cubicTo(174f * sx, (128f + yOff) * sy, 184f * sx, (114f + yOff) * sy, 195f * sx, (104f + yOff) * sy)
                cubicTo(206f * sx, (114f + yOff) * sy, 216f * sx, (128f + yOff) * sy, 212f * sx, (144f + yOff) * sy)
                close()
            }
            val innerFlame = Path().apply {
                moveTo(186f * sx, (144f + yOff) * sy)
                cubicTo(184f * sx, (134f + yOff) * sy, 190f * sx, (124f + yOff) * sy, 195f * sx, (118f + yOff) * sy)
                cubicTo(200f * sx, (124f + yOff) * sy, 206f * sx, (134f + yOff) * sy, 204f * sx, (144f + yOff) * sy)
                close()
            }
            drawPath(outerFlame, color = Color(0xFFEA580C))
            drawPath(midFlame, color = Color(0xFFF59E0B))
            drawPath(innerFlame, color = SantaPalette.WarmGoldLight)
        }

        // Дубовая полка и хвойная гирлянда
        drawRect(color = Color(0xFF6B2714), topLeft = p(0f, 22f), size = s(390f, 14f))
        drawLine(color = Color(0x59FDE68A), start = p(0f, 22f), end = p(390f, 22f), strokeWidth = 1f * sy)

        val pine = Path().apply {
            moveTo(-10f * sx, (20f + yOff) * sy)
            quadraticTo(65f * sx, (40f + yOff) * sy, 130f * sx, (22f + yOff) * sy)
            quadraticTo(195f * sx, (40f + yOff) * sy, 260f * sx, (22f + yOff) * sy)
            quadraticTo(325f * sx, (40f + yOff) * sy, 400f * sx, (20f + yOff) * sy)
        }
        drawPath(pine, color = SantaPalette.ForestGreen, style = Stroke(width = 9f * sx, cap = StrokeCap.Round))
        drawCircle(color = SantaPalette.WarmGoldLight, radius = 3f * sx, center = p(52f, 29f))
        drawCircle(color = Color(0xFFDC2626), radius = 3.5f * sx, center = p(130f, 22f))
        drawCircle(color = SantaPalette.WarmGoldLight, radius = 3f * sx, center = p(195f, 31f))
        drawCircle(color = Color(0xFFDC2626), radius = 3.5f * sx, center = p(260f, 22f))
        drawCircle(color = SantaPalette.WarmGoldLight, radius = 3f * sx, center = p(338f, 29f))

        // Носки слева и справа
        drawRoundRect(color = SantaPalette.CrimsonRed, topLeft = p(39f, 36f), size = s(7f, 32f), cornerRadius = CornerRadius(3f * sx, 3f * sy))
        drawRoundRect(color = SantaPalette.CrimsonRed, topLeft = p(34f, 62f), size = s(12f, 8f), cornerRadius = CornerRadius(4f * sx, 4f * sy))
        drawRoundRect(color = SantaPalette.CardWhite, topLeft = p(37f, 34f), size = s(11f, 6f), cornerRadius = CornerRadius(2f * sx, 2f * sy))

        drawRoundRect(color = SantaPalette.ForestGreen, topLeft = p(344f, 36f), size = s(7f, 32f), cornerRadius = CornerRadius(3f * sx, 3f * sy))
        drawRoundRect(color = SantaPalette.ForestGreen, topLeft = p(344f, 62f), size = s(12f, 8f), cornerRadius = CornerRadius(4f * sx, 4f * sy))
        drawRoundRect(color = SantaPalette.CardWhite, topLeft = p(342f, 34f), size = s(11f, 6f), cornerRadius = CornerRadius(2f * sx, 2f * sy))
    }
}

@Composable
fun WaxEnvelopeThumb(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(60.dp)) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = SantaPalette.CardWarm,
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
        )
        drawRoundRect(
            color = SantaPalette.CardWhite,
            topLeft = Offset(w * 0.14f, h * 0.24f),
            size = Size(w * 0.72f, h * 0.52f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        )
        val flap = Path().apply {
            moveTo(w * 0.14f, h * 0.26f)
            lineTo(w * 0.50f, h * 0.54f)
            lineTo(w * 0.86f, h * 0.26f)
        }
        drawPath(flap, color = SantaPalette.AmberGold, style = Stroke(width = 1.6.dp.toPx()))
        drawCircle(color = SantaPalette.CrimsonRed, radius = 5.5.dp.toPx(), center = Offset(w * 0.50f, h * 0.52f))
    }
}

@Composable
fun WorkshopHeroArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxWidth().height(168.dp)) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF4A0E17), Color(0xFF7C1422), Color(0xFFB45309)),
            ),
        )
        // Тёплое сияние
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x99FEF3C7), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.45f),
                radius = w * 0.38f,
            ),
            center = Offset(w * 0.5f, h * 0.45f),
            radius = w * 0.38f,
        )
        // Ёлка слева на фоне
        val tree = Path().apply {
            moveTo(w * 0.16f, h * 0.14f)
            lineTo(w * 0.29f, h * 0.78f)
            lineTo(w * 0.03f, h * 0.78f)
            close()
        }
        drawPath(tree, color = SantaPalette.ForestGreen)
        drawCircle(color = SantaPalette.WarmGoldLight, radius = 4.dp.toPx(), center = Offset(w * 0.16f, h * 0.14f))

        // Стопка подарков
        drawRoundRect(color = SantaPalette.CrimsonRed, topLeft = Offset(w * 0.32f, h * 0.52f), size = Size(w * 0.22f, h * 0.36f), cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()))
        drawRect(color = SantaPalette.WarmGoldLight, topLeft = Offset(w * 0.415f, h * 0.52f), size = Size(w * 0.03f, h * 0.36f))
        drawRoundRect(color = SantaPalette.ForestGreen, topLeft = Offset(w * 0.56f, h * 0.42f), size = Size(w * 0.24f, h * 0.46f), cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()))
        drawRect(color = SantaPalette.WarmGoldLight, topLeft = Offset(w * 0.665f, h * 0.42f), size = Size(w * 0.03f, h * 0.46f))
        drawRoundRect(color = Color(0xFFD97706), topLeft = Offset(w * 0.42f, h * 0.34f), size = Size(w * 0.17f, h * 0.22f), cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()))
        drawRect(color = SantaPalette.CardWhite, topLeft = Offset(w * 0.495f, h * 0.34f), size = Size(w * 0.02f, h * 0.22f))

        // Заснеженный пол
        drawRect(color = Color(0xFF9A3412), topLeft = Offset(0f, h * 0.86f), size = Size(w, h * 0.14f))
        // Снежинки/искры
        listOf(0.28f to 0.24f, 0.72f to 0.18f, 0.84f to 0.32f, 0.45f to 0.16f).forEach { (fx, fy) ->
            drawCircle(color = SantaPalette.WarmGoldLight, radius = 2.5.dp.toPx(), center = Offset(w * fx, h * fy))
        }
    }
}

@Composable
fun SleighThumbArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(60.dp)) {
        val w = size.width
        val h = size.height
        drawRoundRect(color = Color(0xFF1E3A5F), size = size, cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()))
        drawRect(color = SantaPalette.CardWhite, topLeft = Offset(0f, h * 0.74f), size = Size(w, h * 0.26f))
        drawRoundRect(color = SantaPalette.CrimsonRed, topLeft = Offset(w * 0.18f, h * 0.48f), size = Size(w * 0.62f, h * 0.22f), cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()))
        drawRoundRect(color = SantaPalette.ForestGreen, topLeft = Offset(w * 0.28f, h * 0.30f), size = Size(w * 0.22f, h * 0.20f), cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()))
        drawRoundRect(color = SantaPalette.AmberGold, topLeft = Offset(w * 0.54f, h * 0.34f), size = Size(w * 0.18f, h * 0.16f), cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()))
        drawCircle(color = SantaPalette.WarmGoldLight, radius = 2.dp.toPx(), center = Offset(w * 0.26f, h * 0.20f))
        drawCircle(color = SantaPalette.WarmGoldLight, radius = 2.5.dp.toPx(), center = Offset(w * 0.76f, h * 0.18f))
    }
}

@Composable
fun RudolphThumbArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(60.dp)) {
        val w = size.width
        val h = size.height
        drawRoundRect(color = Color(0xFF4A0E17), size = size, cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()))
        drawLine(color = SantaPalette.WarmGoldLight, start = Offset(w * 0.36f, h * 0.34f), end = Offset(w * 0.24f, h * 0.14f), strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round)
        drawLine(color = SantaPalette.WarmGoldLight, start = Offset(w * 0.64f, h * 0.34f), end = Offset(w * 0.76f, h * 0.14f), strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(color = SantaPalette.AmberGold, radius = w * 0.26f, center = Offset(w * 0.50f, h * 0.56f))
        drawCircle(color = SantaPalette.TextMain, radius = 2.dp.toPx(), center = Offset(w * 0.42f, h * 0.50f))
        drawCircle(color = SantaPalette.TextMain, radius = 2.dp.toPx(), center = Offset(w * 0.58f, h * 0.50f))
        drawCircle(color = Color(0xFFDC2626), radius = 4.5.dp.toPx(), center = Offset(w * 0.50f, h * 0.62f))
    }
}
