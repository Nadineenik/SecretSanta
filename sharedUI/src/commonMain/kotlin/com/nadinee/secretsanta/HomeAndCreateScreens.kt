package com.nadinee.secretsanta

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
    modifier: Modifier = Modifier,
) {
    var filter by remember { mutableStateOf(HomeFilter.ALL) }
    val drawnCount = events.count { it.status == EventStatus.DRAWN }
    val featured = events.firstOrNull { it.isFeatured } ?: events.firstOrNull()
    val others = events.filter { it.id != featured?.id }

    val showFeatured = featured != null && (
            filter == HomeFilter.ALL ||
                    (filter == HomeFilter.DRAWN && featured.status == EventStatus.DRAWN) ||
                    (filter == HomeFilter.COLLECTING && featured.status == EventStatus.COLLECTING)
            )
    val visibleOthers = others.filter {
        filter == HomeFilter.ALL ||
                (filter == HomeFilter.DRAWN && it.status == EventStatus.DRAWN) ||
                (filter == HomeFilter.COLLECTING && it.status == EventStatus.COLLECTING)
    }

    Column(modifier = modifier.fillMaxSize()) {
        SantaTopBanner(
            subtitle = "Волшебная ночь · 2026",
            title = "Мои обмены",
            trailingAction = {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SantaPalette.NightBurgundy.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, SantaPalette.WarmGoldLight.copy(alpha = 0.5f)),
                    modifier = Modifier.clickable(onClick = onOpenWishlist),
                ) {
                    Text(
                        text = "Вишлист",
                        style = MaterialTheme.typography.labelMedium,
                        color = SantaPalette.WarmGoldLight,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            },
        )

        Text(
            text = "${events.size} активных события · $drawnCount распределены",
            style = MaterialTheme.typography.bodyMedium,
            color = SantaPalette.CardWhite.copy(alpha = 0.9f),
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HomeFilter.entries.forEach { item ->
                val selected = filter == item
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (selected) SantaPalette.CrimsonRed else SantaPalette.CardWhite,
                    border = if (selected) null else BorderStroke(1.dp, SantaPalette.BorderSand),
                    modifier = Modifier.clickable { filter = item },
                ) {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) SantaPalette.CardWhite else SantaPalette.TextMuted,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (showFeatured && featured != null) {
                item {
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

                    Spacer(Modifier.height(8.dp))

                    WarmSantaCard(borderWidth = 2.dp) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(SantaPalette.NightBurgundy, SantaPalette.CrimsonRed, SantaPalette.AmberGold)
                                    )
                                )
                                .padding(12.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SantaPalette.CardWhite,
                                border = BorderStroke(1.dp, SantaPalette.BorderSand),
                            ) {
                                Text(
                                    text = "Имя скрыто",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SantaPalette.TextMain,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }

                        Text(
                            text = featured.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = SantaPalette.TextMain,
                        )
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
                            val filled = featured.participants.count { it.wishlistFilled }
                            Text(
                                text = "$filled из ${featured.participants.size} вишлистов",
                                style = MaterialTheme.typography.labelMedium,
                                color = SantaPalette.TextMuted,
                            )
                        }

                        Button(
                            onClick = { onOpenEvent(featured) },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SantaPalette.ForestGreen),
                        ) {
                            Text(
                                text = if (featured.status == EventStatus.DRAWN) {
                                    "Узнать, кому дарю"
                                } else {
                                    "Открыть участников"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = SantaPalette.CardWhite,
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Другие мероприятия",
                        style = MaterialTheme.typography.labelMedium,
                        color = SantaPalette.TextMuted,
                    )
                    Text(
                        text = "${visibleOthers.size} событий",
                        style = MaterialTheme.typography.labelMedium,
                        color = SantaPalette.TextMuted,
                    )
                }
            }

            items(visibleOthers, key = { it.id }) { event ->
                WarmSantaCard(onClick = { onOpenEvent(event) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SantaPalette.CardWarm),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = event.title.take(2).uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                color = SantaPalette.CrimsonRed,
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = event.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SantaPalette.TextMain,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = formatRubles(event.budget),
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
                                    text = "${event.participants.size} уч. · ${event.shortDate}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SantaPalette.TextMuted,
                                )
                                EventStatusTag(event.status)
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
    var title by remember { mutableStateOf("Новогодний обмен в отделе") }
    var budgetText by remember { mutableStateOf("2000") }
    var dateText by remember { mutableStateOf("25 декабря 2026") }
    var mandatoryWishlist by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    val presets = listOf(1000, 1500, 2000, 3000)
    val parsedBudget = budgetText.filter { it.isDigit() }.toIntOrNull() ?: 0

    Column(modifier = Modifier.fillMaxSize()) {
        SantaTopBanner(
            subtitle = "Заказ в мастерскую",
            title = "Создать событие",
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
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
                            text = "Секретно",
                            style = MaterialTheme.typography.labelMedium,
                            color = SantaPalette.CrimsonRed,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }
                }

                HorizontalDivider(color = SantaPalette.BorderSand)

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название мероприятия") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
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
                    presets.forEach { preset ->
                        val active = parsedBudget == preset
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) SantaPalette.CrimsonRed else SantaPalette.CreamCanvas,
                            border = if (active) null else BorderStroke(1.dp, SantaPalette.BorderSand),
                            modifier = Modifier.clickable { budgetText = preset.toString() },
                        ) {
                            Text(
                                text = formatRubles(preset),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) SantaPalette.CardWhite else SantaPalette.TextMuted,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = budgetText,
                    onValueChange = { budgetText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Сумма бюджета (₽)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("Дата вручения подарков") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Обязательный вишлист", style = MaterialTheme.typography.labelLarge)
                        Text(
                            "Попросить пожелания до жеребьёвки",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SantaPalette.TextMuted,
                        )
                    }
                    Checkbox(
                        checked = mandatoryWishlist,
                        onCheckedChange = { mandatoryWishlist = it },
                        colors = CheckboxDefaults.colors(checkedColor = SantaPalette.ForestGreen),
                    )
                }

                if (error != null) {
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.labelMedium,
                        color = SantaPalette.CrimsonRed,
                    )
                }
            }

            Button(
                onClick = {
                    if (title.isBlank()) {
                        error = "Укажите название мероприятия"
                    } else if (parsedBudget < 100) {
                        error = "Укажите бюджет от 100 ₽"
                    } else {
                        error = null
                        onCreate(title.trim(), parsedBudget, dateText.trim(), mandatoryWishlist)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SantaPalette.ForestGreen),
            ) {
                Text("Создать обмен", style = MaterialTheme.typography.labelLarge, color = SantaPalette.CardWhite)
            }
        }
    }
}
