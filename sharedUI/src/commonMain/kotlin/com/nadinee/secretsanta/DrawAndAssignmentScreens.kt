package com.nadinee.secretsanta

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun DrawCeremonyScreen(
    event: SantaEvent,
    onBack: () -> Unit,
    onDrawSuccess: (List<Assignment>) -> Unit,
    onOpenEnvelope: () -> Unit,
) {
    var isDrawing by remember { mutableStateOf(false) }
    var isDone by remember(event.id) { mutableStateOf(event.status == EventStatus.DRAWN) }
    var shuffleLabel by remember(event.id) {
        mutableStateOf(
            if (event.status == EventStatus.DRAWN) "Конверт для вас готов"
            else "${event.participants.size} конвертов запечатано"
        )
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var tiltAngle by remember { mutableStateOf(0f) }
    val animatedTilt by animateFloatAsState(targetValue = tiltAngle)

    LaunchedEffect(isDrawing) {
        if (!isDrawing) return@LaunchedEffect
        val engine = SecretSantaDrawEngine()
        when (val result = engine.draw(event.participants, event.exclusions)) {
            is DrawResult.Error -> {
                errorMessage = result.message
                isDrawing = false
                tiltAngle = 0f
            }
            is DrawResult.Success -> {
                val names = event.participants.map { it.name }
                for (step in 0 until 10) {
                    shuffleLabel = "${names[step % names.size]} → ?"
                    tiltAngle = if (step % 2 == 0) -6f else 6f
                    delay(140)
                }
                tiltAngle = 0f
                onDrawSuccess(result.assignments)
                shuffleLabel = "Конверт для вас готов"
                isDrawing = false
                isDone = true
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SantaTopBanner(
            subtitle = "${event.title} · ${event.participants.size} участников",
            title = "Жеребьёвка",
            onBack = onBack,
            showRibbon = true,
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                WarmSantaCard(
                    borderWidth = 2.dp,
                    borderColor = SantaPalette.AmberGold.copy(alpha = 0.65f),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isDone) SantaPalette.MintBadge else SantaPalette.WarmGoldLight,
                        ) {
                            Text(
                                text = when {
                                    isDrawing -> "Магия распределения..."
                                    isDone -> "Жеребьёвка завершена"
                                    else -> "Готово к распределению"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isDone) SantaPalette.ForestGreen else SantaPalette.AmberText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }

                        GiftBoxArt(modifier = Modifier.size(152.dp).rotate(animatedTilt))

                        Text(
                            text = when {
                                isDrawing -> "Перемешиваем конверты"
                                isDone -> "Все ${event.participants.size} пар распределены!"
                                else -> "Тайный Санта ждёт сигнала"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                        )

                        Text(
                            text = if (isDone) {
                                "Ваш тайный подопечный уже ждёт подарок. Откройте конверт, чтобы узнать имя."
                            } else {
                                "Учтено правил исключений: ${event.exclusions.size}. Никто не вытянет сам себя."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = SantaPalette.TextMuted,
                        )

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = SantaPalette.CardWarm,
                            border = BorderStroke(1.dp, SantaPalette.BorderSand),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Статус пары:", style = MaterialTheme.typography.labelMedium, color = SantaPalette.TextMuted)
                                Text(shuffleLabel, style = MaterialTheme.typography.titleMedium, color = SantaPalette.CrimsonRed)
                            }
                        }
                    }
                }
            }

            item {
                WarmSantaCard {
                    Text("Анонимность гарантирована", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Каждый участник увидит только своего получателя.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SantaPalette.TextMuted,
                    )
                }
            }

            if (errorMessage != null) {
                item {
                    Text(errorMessage!!, color = SantaPalette.CrimsonRed, style = MaterialTheme.typography.bodyMedium)
                }
            }

            item {
                if (!isDone) {
                    Button(
                        onClick = {
                            errorMessage = null
                            isDrawing = true
                        },
                        enabled = !isDrawing,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SantaPalette.ForestGreen),
                    ) {
                        Text(
                            text = if (isDrawing) "Идёт жеребьёвка..." else "Запустить жеребьёвку",
                            style = MaterialTheme.typography.labelLarge,
                            color = SantaPalette.CardWhite,
                        )
                    }
                } else {
                    Button(
                        onClick = onOpenEnvelope,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SantaPalette.CrimsonRed),
                    ) {
                        Text("Открыть свой конверт", style = MaterialTheme.typography.labelLarge, color = SantaPalette.CardWhite)
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { isDone = false; isDrawing = true },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SantaPalette.BorderSand),
                    ) {
                        Text("Провести заново", color = SantaPalette.TextMain)
                    }
                }
            }
        }
    }
}

@Composable
private fun GiftBoxArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(
            color = SantaPalette.WarmGoldLight.copy(alpha = 0.72f),
            radius = w * 0.45f,
        )
        drawCircle(
            color = SantaPalette.AmberGold.copy(alpha = 0.28f),
            radius = w * 0.45f,
            style = Stroke(width = 2.dp.toPx()),
        )

        // Искры и снежинки вокруг подарка
        val sparkles = listOf(
            Offset(0.14f, 0.22f) to SantaPalette.AmberGold,
            Offset(0.86f, 0.20f) to SantaPalette.CrimsonRed,
            Offset(0.12f, 0.68f) to SantaPalette.ForestGreen,
            Offset(0.88f, 0.72f) to SantaPalette.AmberGold,
            Offset(0.24f, 0.12f) to SantaPalette.WarmGoldLight,
            Offset(0.76f, 0.12f) to SantaPalette.WarmGoldLight,
        )
        sparkles.forEach { (pos, c) ->
            drawCircle(color = c, radius = 3.2.dp.toPx(), center = Offset(w * pos.x, h * pos.y))
        }

        // Бант сверху крышки
        drawOval(
            color = SantaPalette.WarmGoldLight,
            topLeft = Offset(w * 0.34f, h * 0.17f),
            size = Size(w * 0.16f, h * 0.12f),
            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
        )
        drawOval(
            color = SantaPalette.WarmGoldLight,
            topLeft = Offset(w * 0.50f, h * 0.17f),
            size = Size(w * 0.16f, h * 0.12f),
            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
        )
        drawCircle(color = SantaPalette.AmberGold, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.26f))

        // Коробка и крышка
        drawRoundRect(
            color = SantaPalette.CrimsonRed,
            topLeft = Offset(w * 0.22f, h * 0.37f),
            size = Size(w * 0.56f, h * 0.43f),
            cornerRadius = CornerRadius(14f, 14f),
        )
        drawRoundRect(
            color = SantaPalette.CrimsonDark,
            topLeft = Offset(w * 0.18f, h * 0.28f),
            size = Size(w * 0.64f, h * 0.13f),
            cornerRadius = CornerRadius(10f, 10f),
        )
        drawRect(
            color = SantaPalette.WarmGoldLight,
            topLeft = Offset(w * 0.45f, h * 0.28f),
            size = Size(w * 0.10f, h * 0.52f),
        )
        drawRect(
            color = SantaPalette.WarmGoldLight,
            topLeft = Offset(w * 0.22f, h * 0.54f),
            size = Size(w * 0.56f, h * 0.08f),
        )
    }
}

@Composable
fun MyAssignmentScreen(
    event: SantaEvent,
    drawnEvents: List<SantaEvent>,
    onSelectEvent: (String) -> Unit,
    onTogglePurchased: (String) -> Unit,
    onOpenWishlist: () -> Unit,
    onGoToDraw: () -> Unit,
) {
    var hidden by remember { mutableStateOf(false) }
    val pair = event.assignments.find { it.giverId == event.currentUserId }
    val recipient = pair?.let { p -> event.participants.find { it.id == p.receiverId } }

    Column(modifier = Modifier.fillMaxSize()) {
        SantaTopBanner(
            subtitle = "Секретный конверт · ${event.title}",
            title = "Кому я дарю",
            showRibbon = true,
            trailingAction = {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SantaPalette.NightBurgundy.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, SantaPalette.WarmGoldLight.copy(alpha = 0.5f)),
                    modifier = Modifier.clickable { hidden = !hidden },
                ) {
                    Text(
                        text = if (hidden) "Показать" else "Скрыть",
                        style = MaterialTheme.typography.labelMedium,
                        color = SantaPalette.CardWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            },
        )

        Text(
            text = "Обмен ${event.shortDate} · Бюджет до ${formatRubles(event.budget)}",
            style = MaterialTheme.typography.bodyMedium,
            color = SantaPalette.CardWhite.copy(alpha = 0.9f),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (drawnEvents.size > 1) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        drawnEvents.forEach { ev ->
                            val selected = ev.id == event.id
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) SantaPalette.NightBurgundy else SantaPalette.CardWhite,
                                border = BorderStroke(1.dp, SantaPalette.BorderSand),
                                modifier = Modifier.clickable { onSelectEvent(ev.id) },
                            ) {
                                Text(
                                    text = ev.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) SantaPalette.WarmGoldLight else SantaPalette.TextMuted,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
            }

            item {
                if (recipient == null) {
                    WarmSantaCard(borderWidth = 2.dp) {
                        Text("Жеребьёвка ещё не проведена", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "Запустите распределение для события «${event.title}».",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SantaPalette.TextMuted,
                        )
                        Button(
                            onClick = onGoToDraw,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = SantaPalette.CrimsonRed),
                        ) {
                            Text("Перейти к жеребьёвке", color = SantaPalette.CardWhite)
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        PeekingSantaFigure(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 18.dp),
                        )

                        WarmSantaCard(
                            modifier = Modifier.padding(top = 46.dp),
                            borderWidth = 2.dp,
                            borderColor = SantaPalette.AmberGold.copy(alpha = 0.7f),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Бирка получателя", style = MaterialTheme.typography.labelMedium, color = SantaPalette.AmberGold)
                                Surface(shape = RoundedCornerShape(999.dp), color = SantaPalette.CrimsonRed) {
                                    Text(
                                        text = "Сургучная печать",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SantaPalette.CardWhite,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            HorizontalDivider(color = SantaPalette.BorderSand)

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                ParticipantBadgeAvatar(
                                    initials = if (hidden) "••" else recipient.initials,
                                    toneIndex = 0,
                                    size = 54.dp,
                                    isOrganizer = recipient.isOrganizer && !hidden,
                                )
                                Column {
                                    Text("Ваш подопечный", style = MaterialTheme.typography.labelMedium, color = SantaPalette.CrimsonRed)
                                    Text(
                                        text = if (hidden) "••• ••••••••" else recipient.name,
                                        style = MaterialTheme.typography.headlineSmall,
                                    )
                                    if (!hidden && recipient.role != null) {
                                        Text(recipient.role!!, style = MaterialTheme.typography.bodyMedium, color = SantaPalette.TextMuted)
                                    }
                                }
                            }

                            HorizontalDivider(color = SantaPalette.BorderSand)

                            Text(
                                text = if (hidden) "Пожелания скрыты" else "Пожелания ${recipient.name.substringBefore(" ")}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SantaPalette.TextMuted,
                            )

                            if (!hidden) {
                                if (recipient.wishes.isEmpty()) {
                                    Text(
                                        "Пожелания ещё не добавлены — выберите приятный сюрприз в рамках бюджета.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SantaPalette.TextMuted,
                                    )
                                } else {
                                    recipient.wishes.forEach { wish ->
                                        Text("✓  $wish", style = MaterialTheme.typography.bodyMedium)
                                    }
                                }

                                if (recipient.avoidNote != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(SantaPalette.CardWarm, RoundedCornerShape(12.dp))
                                            .padding(12.dp),
                                    ) {
                                        Text(recipient.avoidNote!!, style = MaterialTheme.typography.bodyMedium, color = SantaPalette.TextMuted)
                                    }
                                }
                            }

                            Button(
                                onClick = { onTogglePurchased(event.id) },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (event.giftPurchased) SantaPalette.MintBadge else SantaPalette.ForestGreen,
                                ),
                            ) {
                                Text(
                                    text = if (event.giftPurchased) "Подарок куплен ✓" else "Отметить подарок купленным",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (event.giftPurchased) SantaPalette.ForestGreen else SantaPalette.CardWhite,
                                )
                            }
                        }
                    }
                }
            }

            item {
                WarmSantaCard(onClick = onOpenWishlist) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Мой вишлист", style = MaterialTheme.typography.titleMedium)
                            Text("Редактировать свои пожелания", style = MaterialTheme.typography.bodyMedium, color = SantaPalette.TextMuted)
                        }
                        Text("→", style = MaterialTheme.typography.titleMedium, color = SantaPalette.CrimsonRed)
                    }
                }
            }
        }
    }
}
