package com.nadinee.secretsanta

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

@Composable
fun NightSkyAndRooftopsBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxWidth().height(230.dp)) {
        val w = size.width
        val h = size.height

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x66FDE68A), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.3f),
                radius = w * 0.45f,
            ),
            center = Offset(w * 0.5f, h * 0.3f),
            radius = w * 0.45f,
        )

        val stars = listOf(
            Offset(0.10f, 0.10f) to 2.5f,
            Offset(0.25f, 0.18f) to 1.8f,
            Offset(0.40f, 0.08f) to 2.8f,
            Offset(0.62f, 0.14f) to 2.0f,
            Offset(0.81f, 0.09f) to 3.0f,
            Offset(0.92f, 0.21f) to 1.8f,
            Offset(0.18f, 0.28f) to 2.2f,
        )
        stars.forEach { (pos, r) ->
            drawCircle(
                color = SantaPalette.WarmGoldLight,
                radius = r.dp.toPx(),
                center = Offset(w * pos.x, h * pos.y),
            )
        }

        val roofPath = Path().apply {
            moveTo(0f, h * 0.78f)
            lineTo(w * 0.10f, h * 0.66f)
            lineTo(w * 0.20f, h * 0.76f)
            lineTo(w * 0.32f, h * 0.62f)
            lineTo(w * 0.44f, h * 0.74f)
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

        listOf(0.305f, 0.545f, 0.815f).forEach { wx ->
            drawRoundRect(
                color = Color(0xD9FDE68A),
                topLeft = Offset(w * wx, h * 0.73f),
                size = Size(10.dp.toPx(), 12.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            )
        }
    }
}

@Composable
fun FairyLightsGarlandBar(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxWidth().height(54.dp)) {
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
    Canvas(modifier = modifier.size(74.dp)) {
        val s = size.width / 110f

        rotate(-12f, pivot = Offset(42f * s, 52f * s)) {
            drawRoundRect(
                color = Color(0xFFD92626),
                topLeft = Offset(33f * s, 24f * s),
                size = Size(16f * s, 38f * s),
                cornerRadius = CornerRadius(6f * s, 6f * s),
            )
            drawRoundRect(
                color = SantaPalette.CardWhite,
                topLeft = Offset(31f * s, 18f * s),
                size = Size(20f * s, 9f * s),
                cornerRadius = CornerRadius(4f * s, 4f * s),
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
                color = SantaPalette.CardWhite,
                topLeft = Offset(57f * s, 16f * s),
                size = Size(20f * s, 9f * s),
                cornerRadius = CornerRadius(4f * s, 4f * s),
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
            color = Color(0xFF7C2D12),
            topLeft = Offset(21f * s, 51f * s),
            size = Size(68f * s, 10f * s),
            cornerRadius = CornerRadius(4f * s, 4f * s),
        )
        drawRoundRect(
            color = SantaPalette.CardWhite,
            topLeft = Offset(20f * s, 49f * s),
            size = Size(70f * s, 7f * s),
            cornerRadius = CornerRadius(4f * s, 4f * s),
        )
    }
}

@Composable
fun PeekingSantaFigure(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 88.dp, height = 74.dp)) {
        val sx = size.width / 96f
        val sy = size.height / 84f

        val hat = Path().apply {
            moveTo(18f * sx, 46f * sy)
            cubicTo(20f * sx, 22f * sy, 40f * sx, 12f * sy, 62f * sx, 18f * sy)
            cubicTo(72f * sx, 21f * sy, 78f * sx, 30f * sy, 76f * sx, 44f * sy)
            close()
        }
        drawPath(hat, color = SantaPalette.CrimsonRed)
        drawCircle(color = Color.White, radius = 6f * sx, center = Offset(76f * sx, 24f * sy))
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(14f * sx, 40f * sy),
            size = Size(60f * sx, 12f * sy),
            cornerRadius = CornerRadius(6f * sx, 6f * sy),
        )
        drawOval(
            color = Color(0xFFFCD5B5),
            topLeft = Offset(22f * sx, 46f * sy),
            size = Size(46f * sx, 30f * sy),
        )
        drawOval(
            color = Color.White,
            topLeft = Offset(20f * sx, 58f * sy),
            size = Size(50f * sx, 26f * sy),
        )
        drawCircle(color = Color(0x73F87171), radius = 4.5f * sx, center = Offset(31f * sx, 60f * sy))
        drawCircle(color = Color(0x73F87171), radius = 4.5f * sx, center = Offset(59f * sx, 60f * sy))
        drawCircle(color = SantaPalette.TextMain, radius = 2.2f * sx, center = Offset(36f * sx, 55f * sy))
        drawCircle(color = SantaPalette.TextMain, radius = 2.2f * sx, center = Offset(54f * sx, 55f * sy))
        drawCircle(color = Color(0xFFEA8C72), radius = 3.5f * sx, center = Offset(45f * sx, 59f * sy))
    }
}

@Composable
fun RudolphPeekingFigure(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 80.dp, height = 58.dp)) {
        val sx = size.width / 96f
        val sy = size.height / 72f

        drawLine(
            color = SantaPalette.AmberText,
            start = Offset(30f * sx, 24f * sy),
            end = Offset(18f * sx, 4f * sy),
            strokeWidth = 3f * sx,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = SantaPalette.AmberText,
            start = Offset(66f * sx, 24f * sy),
            end = Offset(78f * sx, 4f * sy),
            strokeWidth = 3f * sx,
            cap = StrokeCap.Round,
        )
        drawOval(color = Color(0xFF92400E), topLeft = Offset(14f * sx, 24f * sy), size = Size(16f * sx, 10f * sy))
        drawOval(color = Color(0xFF92400E), topLeft = Offset(66f * sx, 24f * sy), size = Size(16f * sx, 10f * sy))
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
    Canvas(modifier = modifier.size(width = 78.dp, height = 60.dp)) {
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
        drawRoundRect(color = SantaPalette.CrimsonRed, topLeft = Offset(20f * sx, 33f * sy), size = Size(32f * sx, 7f * sy), cornerRadius = CornerRadius(3.5f * sx, 3.5f * sy))
        drawCircle(color = Color(0xFFFCD5B5), radius = 11f * sx, center = Offset(36f * sx, 45f * sy))
        drawCircle(color = SantaPalette.TextMain, radius = 1.8f * sx, center = Offset(32f * sx, 43f * sy))
        drawCircle(color = SantaPalette.TextMain, radius = 1.8f * sx, center = Offset(40f * sx, 43f * sy))
    }
}

@Composable
fun WhisperingElvesFigure(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 132.dp, height = 74.dp)) {
        val sx = size.width / 144f
        val sy = size.height / 82f

        drawRoundRect(color = SantaPalette.ForestGreen, topLeft = Offset(21f * sx, 36f * sy), size = Size(19f * sx, 22f * sy), cornerRadius = CornerRadius(6f * sx, 6f * sx))
        drawCircle(color = Color(0xFFFCD5B5), radius = 8.5f * sx, center = Offset(34f * sx, 28f * sy))
        drawRoundRect(color = SantaPalette.ForestGreen, topLeft = Offset(20f * sx, 6f * sy), size = Size(23f * sx, 14f * sy), cornerRadius = CornerRadius(7f * sx, 7f * sx))
        drawRoundRect(color = SantaPalette.CrimsonRed, topLeft = Offset(19f * sx, 17f * sy), size = Size(25f * sx, 5.5f * sy), cornerRadius = CornerRadius(2.5f * sx, 2.5f * sx))
        drawCircle(color = Color(0xFFFDE68A), radius = 3f * sx, center = Offset(45f * sx, 7f * sy))
        drawCircle(color = SantaPalette.TextMain, radius = 1.5f * sx, center = Offset(37f * sx, 26f * sy))
        drawRect(color = SantaPalette.CardWhite, topLeft = Offset(24f * sx, 58f * sy), size = Size(5f * sx, 16f * sy))
        drawRect(color = SantaPalette.CardWhite, topLeft = Offset(32f * sx, 58f * sy), size = Size(5f * sx, 16f * sy))
        drawRoundRect(color = SantaPalette.CrimsonRed, topLeft = Offset(23f * sx, 71f * sy), size = Size(8f * sx, 5f * sy), cornerRadius = CornerRadius(2f * sx, 2f * sx))
        drawRoundRect(color = SantaPalette.CrimsonRed, topLeft = Offset(31f * sx, 71f * sy), size = Size(8f * sx, 5f * sy), cornerRadius = CornerRadius(2f * sx, 2f * sx))

        drawLine(
            color = SantaPalette.AmberGold,
            start = Offset(52f * sx, 26f * sy),
            end = Offset(64f * sx, 24f * sy),
            strokeWidth = 1.5f * sx,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f),
        )

        drawRoundRect(color = SantaPalette.CrimsonRed, topLeft = Offset(80f * sx, 38f * sy), size = Size(24f * sx, 19f * sy), cornerRadius = CornerRadius(6f * sx, 6f * sx))
        drawCircle(color = Color(0xFFFCD5B5), radius = 9f * sx, center = Offset(92f * sx, 29f * sy))
        drawRoundRect(color = SantaPalette.CrimsonRed, topLeft = Offset(80f * sx, 7f * sy), size = Size(24f * sx, 13f * sy), cornerRadius = CornerRadius(7f * sx, 7f * sx))
        drawRoundRect(color = SantaPalette.ForestGreen, topLeft = Offset(78f * sx, 18f * sy), size = Size(27f * sx, 5.5f * sy), cornerRadius = CornerRadius(2.5f * sx, 2.5f * sx))
        drawCircle(color = Color.White, radius = 3f * sx, center = Offset(108f * sx, 9f * sy))
        drawCircle(color = SantaPalette.TextMain, radius = 1.5f * sx, center = Offset(88.5f * sx, 27f * sy))
        drawCircle(color = SantaPalette.TextMain, radius = 1.5f * sx, center = Offset(95.5f * sx, 27f * sy))
        drawRect(color = SantaPalette.CardWhite, topLeft = Offset(84f * sx, 57f * sy), size = Size(5f * sx, 16f * sy))
        drawRect(color = SantaPalette.CardWhite, topLeft = Offset(94f * sx, 57f * sy), size = Size(5f * sx, 16f * sy))
        drawRoundRect(color = SantaPalette.ForestGreen, topLeft = Offset(82f * sx, 70f * sy), size = Size(9f * sx, 5f * sy), cornerRadius = CornerRadius(2f * sx, 2f * sx))
        drawRoundRect(color = SantaPalette.ForestGreen, topLeft = Offset(93f * sx, 70f * sy), size = Size(9f * sx, 5f * sy), cornerRadius = CornerRadius(2f * sx, 2f * sx))
    }
}

@Composable
fun CozyHearthMantelScene(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxWidth().height(170.dp)) {
        val w = size.width
        val h = size.height
        val mantelY = h * 0.42f

        drawRect(
            color = Color(0xFF5D1E14),
            topLeft = Offset(0f, mantelY + 8.dp.toPx()),
            size = Size(w, h - mantelY),
        )
        drawRoundRect(
            color = Color(0xFF230F0A),
            topLeft = Offset(w * 0.30f, mantelY + 18.dp.toPx()),
            size = Size(w * 0.40f, h - mantelY),
            cornerRadius = CornerRadius(32.dp.toPx(), 32.dp.toPx()),
        )
        drawOval(
            color = Color(0xFFEA580C),
            topLeft = Offset(w * 0.43f, h * 0.68f),
            size = Size(w * 0.14f, h * 0.36f),
        )
        drawOval(
            color = Color(0xFFF59E0B),
            topLeft = Offset(w * 0.455f, h * 0.74f),
            size = Size(w * 0.09f, h * 0.28f),
        )
        drawOval(
            color = Color(0xFFFEF3C7),
            topLeft = Offset(w * 0.475f, h * 0.80f),
            size = Size(w * 0.05f, h * 0.20f),
        )

        drawRect(color = Color(0xFF6B2714), topLeft = Offset(0f, mantelY), size = Size(w, 12.dp.toPx()))
        val pine = Path().apply {
            moveTo(0f, mantelY)
            quadraticTo(w * 0.25f, mantelY + 18.dp.toPx(), w * 0.50f, mantelY + 2.dp.toPx())
            quadraticTo(w * 0.75f, mantelY + 18.dp.toPx(), w, mantelY)
        }
        drawPath(pine, color = SantaPalette.ForestGreen, style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round))

        drawRoundRect(color = SantaPalette.CrimsonRed, topLeft = Offset(w * 0.10f, mantelY + 10.dp.toPx()), size = Size(12.dp.toPx(), 24.dp.toPx()), cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()))
        drawRoundRect(color = SantaPalette.ForestGreen, topLeft = Offset(w * 0.87f, mantelY + 10.dp.toPx()), size = Size(12.dp.toPx(), 24.dp.toPx()), cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()))

        val tree = Path().apply {
            moveTo(w * 0.50f, h * 0.04f)
            lineTo(w * 0.61f, mantelY)
            lineTo(w * 0.39f, mantelY)
            close()
        }
        drawPath(tree, color = SantaPalette.ForestGreen)
        drawCircle(color = Color(0xFFFDE68A), radius = 5.dp.toPx(), center = Offset(w * 0.50f, h * 0.04f))
        drawCircle(color = SantaPalette.CrimsonRed, radius = 3.dp.toPx(), center = Offset(w * 0.47f, h * 0.22f))
        drawCircle(color = SantaPalette.WarmGoldLight, radius = 3.dp.toPx(), center = Offset(w * 0.53f, h * 0.29f))

        listOf(0.22f to 16.dp, 0.33f to 12.dp, 0.67f to 16.dp, 0.78f to 12.dp).forEach { (gx, gr) ->
            val rPx = gr.toPx()
            val cy = mantelY - rPx - 4.dp.toPx()
            drawCircle(color = Color(0x99E0F2FE), radius = rPx, center = Offset(w * gx, cy))
            drawCircle(color = Color.White, radius = rPx * 0.28f, center = Offset(w * gx - rPx * 0.25f, cy - rPx * 0.25f))
            drawRoundRect(
                color = Color(0xFF7C2D12),
                topLeft = Offset(w * gx - rPx * 0.65f, mantelY - 5.dp.toPx()),
                size = Size(rPx * 1.3f, 5.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            )
        }
    }
}

@Composable
fun WaxEnvelopeThumb(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(50.dp)) {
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
        drawCircle(color = SantaPalette.CrimsonRed, radius = 5.dp.toPx(), center = Offset(w * 0.50f, h * 0.52f))
    }
}
