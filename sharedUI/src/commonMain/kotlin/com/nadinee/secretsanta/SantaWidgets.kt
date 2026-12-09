package com.nadinee.secretsanta

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WarmSantaCard(
    modifier: Modifier = Modifier,
    borderWidth: Dp = 1.dp,
    borderColor: Color = SantaPalette.BorderSand,
    containerColor: Color = SantaPalette.CardWhite,
    shadowElevation: Dp = 4.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cardModifier = if (onClick != null) {
        modifier.fillMaxWidth().clickable(onClick = onClick)
    } else {
        modifier.fillMaxWidth()
    }
    Surface(
        modifier = cardModifier,
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor),
        shadowElevation = shadowElevation,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
}

@Composable
fun EventStatusTag(status: EventStatus) {
    val bg = if (status == EventStatus.DRAWN) SantaPalette.MintBadge else SantaPalette.WarmGoldLight
    val fg = if (status == EventStatus.DRAWN) SantaPalette.ForestGreen else SantaPalette.AmberText
    val label = if (status == EventStatus.DRAWN) "✓ Жеребьёвка прошла" else "◷ Идёт сбор"

    Surface(shape = RoundedCornerShape(999.dp), color = bg) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

@Composable
fun ParticipantBadgeAvatar(
    initials: String,
    toneIndex: Int,
    size: Dp = 42.dp,
    isOrganizer: Boolean = false,
) {
    val tones = listOf(
        SantaPalette.CrimsonRed to SantaPalette.CardWhite,
        SantaPalette.ForestGreen to SantaPalette.CardWhite,
        SantaPalette.AmberGold to SantaPalette.CardWhite,
        SantaPalette.CrimsonDark to SantaPalette.CardWhite,
        SantaPalette.CardWarm to SantaPalette.TextMain,
    )
    val (bg, fg) = tones[toneIndex % tones.size]

    Box(modifier = Modifier.size(size)) {
        Surface(
            modifier = Modifier.matchParentSize(),
            shape = CircleShape,
            color = bg,
            border = if (toneIndex % tones.size == 4) BorderStroke(1.dp, SantaPalette.BorderSand) else null,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = initials,
                    color = fg,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        if (isOrganizer) {
            Surface(
                modifier = Modifier.align(Alignment.BottomEnd).size(16.dp),
                shape = CircleShape,
                color = SantaPalette.WarmGoldLight,
                border = BorderStroke(1.5.dp, SantaPalette.CardWhite),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "★",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = SantaPalette.AmberGold,
                    )
                }
            }
        }
    }
}

@Composable
fun SantaTopBanner(
    subtitle: String,
    title: String,
    onBack: (() -> Unit)? = null,
    headerMeta: String? = null,
    centerTitle: Boolean = false,
    showFairyLights: Boolean = true,
    showChimney: Boolean = false,
    showRibbon: Boolean = false,
    trailingAction: (@Composable RowScope.() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SantaPalette.HeaderCrimsonFade),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (showFairyLights) {
                FairyLightsGarlandBar(
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }

            if (showChimney) {
                ChimneyWithSantaBoots(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 54.dp, bottom = 2.dp),
                )
            }

            val topPad = if (showChimney) 28.dp else 18.dp
            val bottomPad = if (showChimney) 22.dp else 18.dp

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = topPad, bottom = bottomPad),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = if (showChimney) Alignment.Top else Alignment.CenterVertically,
            ) {
                if (onBack != null) {
                    Surface(
                        shape = CircleShape,
                        color = SantaPalette.NightBurgundy.copy(alpha = 0.80f),
                        border = BorderStroke(1.dp, SantaPalette.WarmGoldLight.copy(alpha = 0.50f)),
                        modifier = Modifier.size(38.dp).clickable(onClick = onBack),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("←", color = SantaPalette.CardWhite, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = if (onBack != null) 10.dp else 0.dp),
                    horizontalAlignment = if (centerTitle) Alignment.CenterHorizontally else Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        if (!centerTitle) {
                            SparkleIconCanvas(modifier = Modifier.size(14.dp), color = SantaPalette.WarmGoldLight)
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = SantaPalette.WarmGoldLight,
                            textAlign = if (centerTitle) TextAlign.Center else TextAlign.Start,
                        )
                    }
                    Text(
                        text = title,
                        style = if (showChimney) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.headlineMedium,
                        color = SantaPalette.CardWhite,
                        textAlign = if (centerTitle) TextAlign.Center else TextAlign.Start,
                    )
                    if (headerMeta != null) {
                        Text(
                            text = headerMeta,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SantaPalette.CardWhite.copy(alpha = 0.90f),
                        )
                    }
                }

                if (trailingAction != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        content = trailingAction,
                    )
                } else if (centerTitle && onBack != null) {
                    Spacer(Modifier.size(38.dp))
                }
            }
        }

        if (showRibbon) {
            StitchedGoldRibbonDivider()
        }
    }
}

@Composable
fun BellBadgeButton(
    hasUnread: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = SantaPalette.NightBurgundy.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, SantaPalette.WarmGoldLight.copy(alpha = 0.50f)),
        modifier = Modifier.size(38.dp).clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(18.dp)) {
                val w = size.width
                val h = size.height
                val bell = Path().apply {
                    moveTo(w * 0.5f, h * 0.14f)
                    cubicTo(w * 0.24f, h * 0.14f, w * 0.22f, h * 0.48f, w * 0.16f, h * 0.68f)
                    lineTo(w * 0.84f, h * 0.68f)
                    cubicTo(w * 0.78f, h * 0.48f, w * 0.76f, h * 0.14f, w * 0.5f, h * 0.14f)
                    close()
                }
                drawPath(
                    path = bell,
                    color = SantaPalette.WarmGoldLight,
                    style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round),
                )
                drawArc(
                    color = SantaPalette.WarmGoldLight,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.37f, h * 0.68f),
                    size = Size(w * 0.26f, h * 0.16f),
                    style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round),
                )
            }
            if (hasUnread) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(7.dp)
                        .background(SantaPalette.CrimsonRed, CircleShape),
                )
            }
        }
    }
}

@Composable
fun SparkleIconCanvas(
    modifier: Modifier = Modifier,
    color: Color = SantaPalette.WarmGoldLight,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val arm = size.minDimension * 0.46f
        val path = Path().apply {
            moveTo(cx, cy - arm)
            lineTo(cx + arm * 0.28f, cy - arm * 0.28f)
            lineTo(cx + arm, cy)
            lineTo(cx + arm * 0.28f, cy + arm * 0.28f)
            lineTo(cx, cy + arm)
            lineTo(cx - arm * 0.28f, cy + arm * 0.28f)
            lineTo(cx - arm, cy)
            lineTo(cx - arm * 0.28f, cy - arm * 0.28f)
            close()
        }
        drawPath(path, color = color)
    }
}

@Composable
fun LockIconCanvas(
    modifier: Modifier = Modifier,
    color: Color = SantaPalette.CrimsonRed,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawArc(
            color = color,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.27f, h * 0.12f),
            size = Size(w * 0.46f, h * 0.44f),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.20f, h * 0.44f),
            size = Size(w * 0.60f, h * 0.44f),
            cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
        )
    }
}

@Composable
fun GiftIconCanvas(
    modifier: Modifier = Modifier,
    color: Color = SantaPalette.CardWhite,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.14f, h * 0.34f),
            size = Size(w * 0.72f, h * 0.18f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = stroke,
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.20f, h * 0.52f),
            size = Size(w * 0.60f, h * 0.36f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = stroke,
        )
        drawLine(color = color, start = Offset(w * 0.50f, h * 0.34f), end = Offset(w * 0.50f, h * 0.88f), strokeWidth = 1.6.dp.toPx())
        drawCircle(color = color, radius = w * 0.10f, center = Offset(w * 0.38f, h * 0.24f), style = stroke)
        drawCircle(color = color, radius = w * 0.10f, center = Offset(w * 0.62f, h * 0.24f), style = stroke)
    }
}

@Composable
fun MailIconCanvas(
    modifier: Modifier = Modifier,
    color: Color = SantaPalette.CardWhite,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.12f, h * 0.22f),
            size = Size(w * 0.76f, h * 0.56f),
            cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
            style = stroke,
        )
        val flap = Path().apply {
            moveTo(w * 0.14f, h * 0.28f)
            lineTo(w * 0.50f, h * 0.56f)
            lineTo(w * 0.86f, h * 0.28f)
        }
        drawPath(flap, color = color, style = stroke)
    }
}

@Composable
fun ShieldCheckIconCanvas(
    modifier: Modifier = Modifier,
    color: Color = SantaPalette.ForestGreen,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val shield = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.84f, h * 0.26f)
            lineTo(w * 0.80f, h * 0.60f)
            cubicTo(w * 0.76f, h * 0.76f, w * 0.62f, h * 0.86f, w * 0.50f, h * 0.90f)
            cubicTo(w * 0.38f, h * 0.86f, w * 0.24f, h * 0.76f, w * 0.20f, h * 0.60f)
            lineTo(w * 0.16f, h * 0.26f)
            close()
        }
        drawPath(shield, color = color, style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round))
        val check = Path().apply {
            moveTo(w * 0.35f, h * 0.52f)
            lineTo(w * 0.47f, h * 0.64f)
            lineTo(w * 0.68f, h * 0.40f)
        }
        drawPath(check, color = color, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
fun NotificationsDialog(
    events: List<SantaEvent>,
    onDismiss: () -> Unit,
) {
    val drawnCount = events.count { it.status == EventStatus.DRAWN }
    val collectingEvents = events.filter { it.status == EventStatus.COLLECTING }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SantaPalette.CardWhite,
        title = {
            Text(
                text = "Вести из мастерской",
                style = MaterialTheme.typography.headlineSmall,
                color = SantaPalette.TextMain,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (drawnCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SantaPalette.MintBadge,
                    ) {
                        Text(
                            text = "Готовые конверты ($drawnCount): можно открыть имя подопечного во вкладке «Мой Санта».",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SantaPalette.ForestGreen,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
                collectingEvents.forEach { ev ->
                    val filled = ev.participants.count { it.wishlistFilled }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(ev.title, style = MaterialTheme.typography.titleMedium, color = SantaPalette.TextMain)
                        Text(
                            text = "Вишлисты заполнены: $filled из ${ev.participants.size} · Исключений: ${ev.exclusions.size}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SantaPalette.TextMuted,
                        )
                    }
                    HorizontalDivider(color = SantaPalette.BorderSand)
                }
                if (events.isEmpty()) {
                    Text(
                        text = "Пока нет активных обменов — самое время создать первый!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SantaPalette.TextMuted,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Понятно", color = SantaPalette.CrimsonRed)
            }
        },
    )
}
