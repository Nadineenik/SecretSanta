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
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WarmSantaCard(
    modifier: Modifier = Modifier,
    borderWidth: Dp = 1.dp,
    borderColor: Color = SantaPalette.BorderSand,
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
        color = SantaPalette.CardWhite,
        border = BorderStroke(borderWidth, borderColor),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
}

@Composable
fun EventStatusTag(status: EventStatus) {
    val bg = if (status == EventStatus.DRAWN) SantaPalette.MintBadge else SantaPalette.WarmGoldLight
    val fg = if (status == EventStatus.DRAWN) SantaPalette.ForestGreen else SantaPalette.AmberText
    val label = if (status == EventStatus.DRAWN) "Жеребьёвка прошла" else "Сбор желаний"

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
    size: Dp = 44.dp,
    isOrganizer: Boolean = false,
) {
    val tones = listOf(
        SantaPalette.CrimsonRed to SantaPalette.CardWhite,
        SantaPalette.ForestGreen to SantaPalette.CardWhite,
        SantaPalette.AmberGold to SantaPalette.CardWhite,
        SantaPalette.NightBurgundy to SantaPalette.WarmGoldLight,
        SantaPalette.WarmGoldLight to SantaPalette.AmberText,
    )
    val (bg, fg) = tones[toneIndex % tones.size]

    Box(modifier = Modifier.size(size)) {
        Surface(
            modifier = Modifier.matchParentSize(),
            shape = CircleShape,
            color = bg,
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
                        color = SantaPalette.AmberText,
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
    showFairyLights: Boolean = true,
    showChimney: Boolean = false,
    showRibbon: Boolean = false,
    trailingAction: (@Composable RowScope.() -> Unit)? = null,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (showFairyLights) {
                FairyLightsGarlandBar(
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    if (onBack != null) {
                        Surface(
                            shape = CircleShape,
                            color = SantaPalette.NightBurgundy.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, SantaPalette.WarmGoldLight.copy(alpha = 0.45f)),
                            modifier = Modifier.size(40.dp).clickable(onClick = onBack),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("←", color = SantaPalette.CardWhite, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    } else if (showChimney) {
                        ChimneyWithSantaBoots(modifier = Modifier.size(54.dp))
                    }
                    Column {
                        Text(
                            text = subtitle.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = SantaPalette.WarmGoldLight,
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = SantaPalette.CardWhite,
                        )
                    }
                }
                if (trailingAction != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        content = trailingAction,
                    )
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
        color = SantaPalette.NightBurgundy.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, SantaPalette.WarmGoldLight.copy(alpha = 0.55f)),
        modifier = Modifier.size(42.dp).clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(20.dp)) {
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
                    size = androidx.compose.ui.geometry.Size(w * 0.26f, h * 0.16f),
                    style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round),
                )
            }
            if (hasUnread) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                        .size(8.dp)
                        .background(SantaPalette.CrimsonRed, CircleShape),
                )
            }
        }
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
