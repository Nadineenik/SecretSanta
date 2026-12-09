package com.nadinee.secretsanta

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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

private enum class HomeFilter(val label: String) {
    ALL("Все"),
    DRAWN("Распределены"),
    COLLECTING("Ждут жеребьёвку"),
}

@Composable
fun HomeScreen(
    events: List<SantaEvent>,
    onOpenEvent: (SantaEvent) -> Unit,
    onOpenWishlist: () -> Unit,
) {
    var filter by remember { mutableStateOf(HomeFilter.ALL) }
    var showNotifications by remember { mutableStateOf(false) }

    val drawnCount = events.count { it.status == EventStatus.DRAWN }
    val filteredEvents = when (filter) {
        HomeFilter.ALL -> events
        HomeFilter.DRAWN -> events.filter { it.status == EventStatus.DRAWN }
        HomeFilter.COLLECTING -> events.filter { it.status == EventStatus.COLLECTING }
    }
    val featured = filteredEvents.firstOrNull()
    val others = if (filteredEvents.size > 1) filteredEvents.drop(1) else emptyList()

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
                subtitle = "Волшебная ночь · 2026",
                title = "Мои обмены",
                headerMeta = "${events.size} активных события · $drawnCount распределены",
                showChimney = true,
                showRibbon = true,
                trailingAction = {
                    BellBadgeButton(
                        hasUnread = events.isNotEmpty(),
                        onClick = { showNotifications = true },
                    )
                },
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HomeFilter.entries.forEach { entry ->
                    val selected = filter == entry
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) SantaPalette.CrimsonRed else SantaPalette.CardWhite,
                        border = if (selected) null else BorderStroke(1.dp, SantaPalette.BorderSand),
                        shadowElevation = if (selected) 2.dp else 0.dp,
                        modifier = Modifier.clickable { filter = entry },
                    ) {
                        Text(
                            text = entry.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) SantaPalette.CardWhite else SantaPalette.TextMuted,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 76.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (featured != null) {
                    item {
                        val filledCount = featured.participants.count { it.wishlistFilled }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = SantaPalette.NightBurgundy.copy(alpha = 0.85f),
                                ) {
                                    Text(
                                        text = "Ближайший обмен",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SantaPalette.CardWhite,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = SantaPalette.NightBurgundy.copy(alpha = 0.85f),
                                ) {
                                    Text(
                                        text = "до ${featured.shortDate}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SantaPalette.WarmGoldLight,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            Box(modifier = Modifier.fillMaxWidth()) {
                                PeekingSantaFigure(
                                    modifier = Modifier.align(Alignment.TopCenter),
                                )

                                WarmSantaCard(
                                    modifier = Modifier.padding(top = 52.dp),
                                    borderWidth = 2.dp,
                                    borderColor = SantaPalette.BorderSand,
                                    onClick = { onOpenEvent(featured) },
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp)),
                                    ) {
                                        WorkshopHeroArt()
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = SantaPalette.CardWhite,
                                            border = BorderStroke(1.dp, SantaPalette.BorderSand),
                                            shadowElevation = 2.dp,
                                            modifier = Modifier.padding(10.dp).align(Alignment.TopStart),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            ) {
                                                LockIconCanvas(modifier = Modifier.size(13.dp))
                                                Text(
                                                    text = if (featured.status == EventStatus.DRAWN) "Имя скрыто" else "Сбор заявок",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = SantaPalette.TextMain,
                                                )
                                            }
                                        }
                                    }

                                    Text(featured.title, style = MaterialTheme.typography.headlineMedium)

                                    Text(
                                        text = "${featured.participants.size} участников · Бюджет до ${formatRubles(featured.budget)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SantaPalette.TextMuted,
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        EventStatusTag(featured.status)
                                        Text(
                                            text = "$filledCount из ${featured.participants.size} вишлистов",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SantaPalette.TextMuted,
                                        )
                                    }

                                    Button(
                                        onClick = { onOpenEvent(featured) },
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (featured.status == EventStatus.DRAWN) {
                                                SantaPalette.ForestGreen
                                            } else {
                                                SantaPalette.CrimsonRed
                                            },
                                        ),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            MailIconCanvas(modifier = Modifier.size(16.dp))
                                            Text(
                                                text = if (featured.status == EventStatus.DRAWN) {
                                                    "Узнать, кому дарю"
                                                } else {
                                                    "Управлять обменом"
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = SantaPalette.CardWhite,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (others.isNotEmpty()) {
                    item {
                        val suffix = when {
                            others.size == 1 -> "событие"
                            others.size in 2..4 -> "события"
                            else -> "событий"
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Другие мероприятия", style = MaterialTheme.typography.labelMedium, color = SantaPalette.TextMuted)
                            Text("${others.size} $suffix", style = MaterialTheme.typography.labelMedium, color = SantaPalette.TextMuted)
                        }
                    }
                }

                items(others, key = { it.id }) { ev ->
                    WarmSantaCard(onClick = { onOpenEvent(ev) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            when {
                                ev.id == "book-club" -> WaxEnvelopeThumb()
                                ev.status == EventStatus.DRAWN -> RudolphThumbArt()
                                else -> SleighThumbArt()
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Text(
                                        text = ev.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                                    )
                                    Text(
                                        text = formatRubles(ev.budget),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SantaPalette.CrimsonRed,
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${ev.participants.size} уч. · ${ev.shortDate}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SantaPalette.TextMuted,
                                    )
                                    EventStatusTag(ev.status)
                                }
                            }
                        }
                    }
                }

                item {
                    WarmSantaCard(
                        containerColor = SantaPalette.CardWarm,
                        onClick = onOpenWishlist,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SantaPalette.CrimsonRed,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    MailIconCanvas(modifier = Modifier.size(18.dp))
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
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
            }
        }
    }
}

@Composable
fun CreateEventScreen(
    onBack: () -> Unit,
    onCreate: (title: String, budget: Int, date: String, mandatoryWishlist: Boolean) -> Unit,
) {
    var title by remember { mutableStateOf("Новогодний обмен в отделе") }
    var budgetText by remember { mutableStateOf("2000") }
    var dateText by remember { mutableStateOf("25 декабря 2026") }
    var mandatory by remember { mutableStateOf(true) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val presets = listOf(1000, 1500, 2000, 3000)
    val parsedBudget = budgetText.toIntOrNull()?.coerceAtLeast(300) ?: 2000

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = SantaPalette.CreamCanvas,
        unfocusedContainerColor = SantaPalette.CreamCanvas,
        focusedBorderColor = SantaPalette.CrimsonRed,
        unfocusedBorderColor = SantaPalette.BorderSand,
    )

    Column(modifier = Modifier.fillMaxSize()) {
        SantaTopBanner(
            subtitle = "Заказ в мастерскую",
            title = "Создать событие",
            onBack = onBack,
            centerTitle = true,
            showRibbon = true,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                WarmSantaCard(borderWidth = 2.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Бланк тайного обмена",
                            style = MaterialTheme.typography.labelMedium,
                            color = SantaPalette.AmberGold,
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SantaPalette.CardWarm,
                            border = BorderStroke(1.dp, SantaPalette.BorderSand),
                        ) {
                            Text(
                                text = "✓ Секретно",
                                style = MaterialTheme.typography.labelMedium,
                                color = SantaPalette.CrimsonRed,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    HorizontalDivider(color = SantaPalette.BorderSand)

                    Text("Название мероприятия", style = MaterialTheme.typography.labelLarge)
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            errorText = null
                        },
                        placeholder = { Text("Например, Друзья с универа") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Бюджет подарка", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = "до ${formatRubles(parsedBudget)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = SantaPalette.CrimsonRed,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        presets.forEach { amount ->
                            val selected = budgetText == amount.toString()
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) SantaPalette.CrimsonRed else SantaPalette.CreamCanvas,
                                border = if (selected) null else BorderStroke(1.dp, SantaPalette.BorderSand),
                                modifier = Modifier.clickable { budgetText = amount.toString() },
                            ) {
                                Text(
                                    text = formatRubles(amount),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) SantaPalette.CardWhite else SantaPalette.TextMuted,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = { budgetText = it.filter(Char::isDigit) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text("Дата вручения подарков", style = MaterialTheme.typography.labelLarge)
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = { dateText = it },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    HorizontalDivider(color = SantaPalette.BorderSand)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text("Обязательный вишлист", style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = "Попросить пожелания до жеребьёвки",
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

                if (errorText != null) {
                    Text(errorText!!, color = SantaPalette.CrimsonRed, style = MaterialTheme.typography.bodyMedium)
                }

                Button(
                    onClick = {
                        val trimmedTitle = title.trim()
                        if (trimmedTitle.isEmpty()) {
                            errorText = "Введите название мероприятия"
                            return@Button
                        }
                        val date = dateText.trim().ifEmpty { "30 декабря 2026" }
                        onCreate(trimmedTitle, parsedBudget, date, mandatory)
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SantaPalette.ForestGreen),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GiftIconCanvas(modifier = Modifier.size(18.dp))
                        Text("Создать обмен", style = MaterialTheme.typography.labelLarge, color = SantaPalette.CardWhite)
                    }
                }
            }

            Spacer(Modifier.weight(1f, fill = false))
            CozyHearthMantelScene(modifier = Modifier.fillMaxWidth())
        }
    }
}
