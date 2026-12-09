package com.nadinee.secretsanta

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    events: List<SantaEvent>,
    onOpenEvent: (SantaEvent) -> Unit,
    onOpenWishlist: () -> Unit,
) {
    val featured = events.firstOrNull()
    val others = if (events.size > 1) events.drop(1) else emptyList()
    var showNotifications by remember { mutableStateOf(false) }

    if (showNotifications) {
        NotificationsDialog(
            events = events,
            onDismiss = { showNotifications = false },
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NightSkyAndRooftopsBackdrop(modifier = Modifier.align(Alignment.TopCenter))

        Column(modifier = Modifier.fillMaxSize()) {
            SantaTopBanner(
                subtitle = "Мастерская подарков",
                title = "Тайный Санта",
                showChimney = true,
                showRibbon = true,
                trailingAction = {
                    BellBadgeButton(
                        hasUnread = events.isNotEmpty(),
                        onClick = { showNotifications = true },
                    )
                },
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (featured != null) {
                    item {
                        val filledCount = featured.participants.count { it.wishlistFilled }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            PeekingSantaFigure(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(end = 18.dp),
                            )

                            WarmSantaCard(
                                modifier = Modifier.padding(top = 46.dp),
                                borderWidth = 2.dp,
                                borderColor = SantaPalette.AmberGold.copy(alpha = 0.65f),
                                onClick = { onOpenEvent(featured) },
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    EventStatusTag(featured.status)
                                    Text(
                                        text = featured.shortDate,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SantaPalette.AmberGold,
                                    )
                                }

                                Text(featured.title, style = MaterialTheme.typography.headlineSmall)

                                Text(
                                    text = "${featured.participants.size} участников · бюджет до ${formatRubles(featured.budget)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SantaPalette.TextMuted,
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = SantaPalette.CardWarm,
                                    ) {
                                        Text(
                                            text = "Вишлисты: $filledCount/${featured.participants.size}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SantaPalette.TextMain,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        )
                                    }
                                    Text(
                                        text = if (featured.status == EventStatus.DRAWN) {
                                            "Открыть конверт →"
                                        } else {
                                            "Управлять обменом →"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SantaPalette.CrimsonRed,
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
                                Text(
                                    "Настроить пожелания и запреты к подаркам",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SantaPalette.TextMuted,
                                )
                            }
                            Text("→", style = MaterialTheme.typography.titleMedium, color = SantaPalette.CrimsonRed)
                        }
                    }
                }

                if (others.isNotEmpty()) {
                    item {
                        Text(
                            text = "Другие обмены",
                            style = MaterialTheme.typography.labelMedium,
                            color = SantaPalette.TextMuted,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }

                items(others, key = { it.id }) { ev ->
                    WarmSantaCard(onClick = { onOpenEvent(ev) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (ev.id == "book-club" || ev.status == EventStatus.DRAWN) {
                                WaxEnvelopeThumb()
                            } else {
                                Surface(
                                    modifier = Modifier.size(50.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = SantaPalette.CardWarm,
                                    border = BorderStroke(1.dp, SantaPalette.BorderSand),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = ev.shortDate.take(6),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SantaPalette.CrimsonRed,
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(ev.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    EventStatusTag(ev.status)
                                }
                                Text(
                                    text = "${ev.participants.size} участников · до ${formatRubles(ev.budget)} · ${ev.shortDate}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SantaPalette.TextMuted,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CreateEventScreen(
    onBack: () -> Unit,
    onCreate: (title: String, budget: Int, date: String, mandatoryWishlist: Boolean) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var budgetText by remember { mutableStateOf("1500") }
    var dateText by remember { mutableStateOf("29 декабря, 19:00") }
    var mandatory by remember { mutableStateOf(true) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val presets = listOf(1000, 1500, 2500, 3000)

    Column(modifier = Modifier.fillMaxSize()) {
        SantaTopBanner(
            subtitle = "Новый обмен",
            title = "Создать событие",
            onBack = onBack,
            showRibbon = true,
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                WarmSantaCard {
                    Text("Название обмена", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            errorText = null
                        },
                        placeholder = { Text("Например: Новогодний офис") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text("Бюджет подарка (₽)", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        presets.forEach { amount ->
                            val selected = budgetText == amount.toString()
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) SantaPalette.CrimsonRed else SantaPalette.CardWarm,
                                border = BorderStroke(1.dp, if (selected) SantaPalette.CrimsonRed else SantaPalette.BorderSand),
                                modifier = Modifier.clickable { budgetText = amount.toString() },
                            ) {
                                Text(
                                    text = formatRubles(amount),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) SantaPalette.CardWhite else SantaPalette.TextMain,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = { budgetText = it.filter(Char::isDigit) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text("Дата и время обмена", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = { dateText = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            item {
                WarmSantaCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Обязательный вишлист", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Участники указывают пожелания до начала жеребьёвки",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SantaPalette.TextMuted,
                            )
                        }
                        Switch(
                            checked = mandatory,
                            onCheckedChange = { mandatory = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = SantaPalette.CardWhite,
                                checkedTrackColor = SantaPalette.ForestGreen,
                            ),
                        )
                    }
                }
            }

            if (errorText != null) {
                item {
                    Text(errorText!!, color = SantaPalette.CrimsonRed, style = MaterialTheme.typography.bodyMedium)
                }
            }

            item {
                Button(
                    onClick = {
                        val trimmedTitle = title.trim()
                        if (trimmedTitle.isEmpty()) {
                            errorText = "Введите название обмена"
                            return@Button
                        }
                        val budget = budgetText.toIntOrNull()?.coerceAtLeast(300) ?: 1500
                        val date = dateText.trim().ifEmpty { "30 декабря, 19:00" }
                        onCreate(trimmedTitle, budget, date, mandatory)
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SantaPalette.CrimsonRed),
                ) {
                    Text("Создать обмен", style = MaterialTheme.typography.labelLarge, color = SantaPalette.CardWhite)
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    color = SantaPalette.NightBurgundy,
                    border = BorderStroke(1.dp, SantaPalette.WarmGoldLight.copy(alpha = 0.35f)),
                ) {
                    CozyHearthMantelScene()
                }
            }
        }
    }
}
