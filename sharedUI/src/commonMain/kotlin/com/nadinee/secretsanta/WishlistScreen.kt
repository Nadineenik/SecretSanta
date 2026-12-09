package com.nadinee.secretsanta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun WishlistScreen(
    budget: Int,
    items: List<WishlistItem>,
    avoidNote: String,
    onBack: () -> Unit,
    onAddWish: (title: String, description: String, price: Int) -> Unit,
    onDeleteWish: (String) -> Unit,
    onUpdateAvoidNote: (String) -> Unit,
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingAvoid by remember { mutableStateOf(false) }
    var avoidDraft by remember(avoidNote) { mutableStateOf(avoidNote) }

    Column(modifier = Modifier.fillMaxSize()) {
        SantaTopBanner(
            subtitle = "Письмо Санте · до ${formatRubles(budget)}",
            title = "Мой вишлист",
            onBack = onBack,
            centerTitle = true,
            showRibbon = true,
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                WarmSantaCard(
                    containerColor = SantaPalette.CardWarm,
                    borderWidth = 2.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SantaPalette.CrimsonRed,
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                MailIconCanvas(modifier = Modifier.size(18.dp))
                            }
                        }
                        Text(
                            text = "Эти идеи увидит только ваш Тайный Санта после жеребьёвки.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SantaPalette.TextMuted,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            items(items, key = { it.id }) { wish ->
                WarmSantaCard(borderWidth = 2.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f).padding(end = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(wish.title, style = MaterialTheme.typography.titleMedium)
                            Text(wish.description, style = MaterialTheme.typography.bodyMedium, color = SantaPalette.TextMuted)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(top = 4.dp),
                            ) {
                                Text(
                                    text = "~ ${formatRubles(wish.estimatedPrice)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SantaPalette.CrimsonRed,
                                )
                                TextButton(onClick = { onDeleteWish(wish.id) }) {
                                    Text("Удалить", style = MaterialTheme.typography.labelMedium, color = SantaPalette.TextMuted)
                                }
                            }
                        }
                        GiftIconCanvas(
                            modifier = Modifier.size(22.dp),
                            color = SantaPalette.ForestGreen,
                        )
                    }
                }
            }

            item {
                WarmSantaCard(
                    containerColor = SantaPalette.CardWarm,
                    borderWidth = 1.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Лучше не дарить", style = MaterialTheme.typography.labelMedium, color = SantaPalette.AmberText)
                        if (!editingAvoid) {
                            TextButton(onClick = { editingAvoid = true }) {
                                Text("Изменить", color = SantaPalette.CrimsonRed)
                            }
                        }
                    }
                    if (editingAvoid) {
                        OutlinedTextField(
                            value = avoidDraft,
                            onValueChange = { avoidDraft = it },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = {
                                onUpdateAvoidNote(avoidDraft.trim())
                                editingAvoid = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SantaPalette.ForestGreen),
                        ) {
                            Text("Сохранить", color = SantaPalette.CardWhite)
                        }
                    } else {
                        Text(avoidNote, style = MaterialTheme.typography.bodyMedium, color = SantaPalette.TextMuted)
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            WhisperingElvesFigure(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 12.dp),
            )
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 60.dp)
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SantaPalette.CrimsonRed),
            ) {
                Text("+ Добавить желание", style = MaterialTheme.typography.labelLarge, color = SantaPalette.CardWhite)
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var priceText by remember { mutableStateOf("1200") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = SantaPalette.CardWhite,
            title = { Text("Новое желание") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Название подарка") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Цвет, размер, детали") },
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Примерная цена (₽)") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddWish(
                                title.trim(),
                                desc.trim().ifBlank { "На ваш вкус" },
                                priceText.toIntOrNull() ?: 1000,
                            )
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SantaPalette.ForestGreen),
                ) {
                    Text("Сохранить", color = SantaPalette.CardWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Отмена", color = SantaPalette.TextMuted)
                }
            },
        )
    }
}
