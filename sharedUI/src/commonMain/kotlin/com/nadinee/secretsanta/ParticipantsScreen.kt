package com.nadinee.secretsanta

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
fun ParticipantsScreen(
    event: SantaEvent,
    onBack: () -> Unit,
    onStartDraw: () -> Unit,
    onOpenAssignment: () -> Unit,
    onOpenWishlist: () -> Unit,
    onAddParticipant: (name: String, wishesLine: String) -> Unit,
    onAddExclusion: (aId: String, bId: String) -> Unit,
    onRemoveExclusion: (id: String) -> Unit,
) {
    var showAll by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showExclusionDialog by remember { mutableStateOf(false) }
    var copiedMessage by remember { mutableStateOf(false) }

    val filledCount = event.participants.count { it.wishlistFilled }
    val visibleList = if (showAll) event.participants else event.participants.take(5)
    val hiddenCount = (event.participants.size - 5).coerceAtLeast(0)
    val canDraw = event.participants.size >= 3

    Column(modifier = Modifier.fillMaxSize()) {
        SantaTopBanner(
            subtitle = "${event.title} · ${formatRubles(event.budget)}",
            title = "Участники (${event.participants.size})",
            onBack = onBack,
            trailingAction = {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SantaPalette.NightBurgundy.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, SantaPalette.WarmGoldLight.copy(alpha = 0.5f)),
                    modifier = Modifier.clickable { showAddDialog = true },
                ) {
                    Text(
                        text = "+ Добавить",
                        style = MaterialTheme.typography.labelMedium,
                        color = SantaPalette.CardWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            },
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                WarmSantaCard(containerColor = SantaPalette.CardWarm, borderWidth = 2.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Помощники мастерской", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "$filledCount из ${event.participants.size} заполнили вишлист",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SantaPalette.TextMuted,
                            )
                        }
                        EventStatusTag(event.status)
                    }
                }
            }

            item {
                WarmSantaCard(borderWidth = 2.dp) {
                    visibleList.forEachIndexed { idx, person ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                ParticipantBadgeAvatar(person.initials, person.avatarToneIndex)
                                Column {
                                    Text(person.name, style = MaterialTheme.typography.titleMedium)
                                    val sub = when {
                                        person.isOrganizer -> "Организатор"
                                        person.wishlistFilled -> "${person.wishesCount} желаний"
                                        else -> "Ещё не заполнил"
                                    }
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SantaPalette.TextMuted,
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (person.wishlistFilled) SantaPalette.MintBadge else SantaPalette.WarmGoldLight,
                            ) {
                                Text(
                                    text = if (person.wishlistFilled) "Вишлист" else "Ждём",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (person.wishlistFilled) SantaPalette.ForestGreen else SantaPalette.AmberText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }

                        if (idx < visibleList.lastIndex) {
                            HorizontalDivider(color = SantaPalette.BorderSand)
                        }
                    }

                    if (hiddenCount > 0) {
                        HorizontalDivider(color = SantaPalette.BorderSand)
                        TextButton(
                            onClick = { showAll = !showAll },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = if (showAll) "Свернуть список" else "Показать ещё $hiddenCount участников",
                                color = SantaPalette.CrimsonRed,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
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
                            Text("Исключения пар", style = MaterialTheme.typography.titleMedium)
                            val summary = if (event.exclusions.isEmpty()) {
                                "Нет ограничений"
                            } else {
                                val first = event.exclusions.first()
                                val a = event.participants.find { it.id == first.participantAId }?.name?.substringBefore(" ") ?: ""
                                val b = event.participants.find { it.id == first.participantBId }?.name?.substringBefore(" ") ?: ""
                                "${event.exclusions.size} правило · $a ↔ $b"
                            }
                            Text(summary, style = MaterialTheme.typography.bodyMedium, color = SantaPalette.TextMuted)
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SantaPalette.CardWarm,
                            border = BorderStroke(1.dp, SantaPalette.BorderSand),
                            modifier = Modifier.clickable { showExclusionDialog = true },
                        ) {
                            Text(
                                text = "Настроить",
                                style = MaterialTheme.typography.labelMedium,
                                color = SantaPalette.TextMain,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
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
                                "Добавить или изменить пожелания",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SantaPalette.TextMuted,
                            )
                        }
                        Text("→", style = MaterialTheme.typography.titleMedium, color = SantaPalette.CrimsonRed)
                    }
                }
            }

            item {
                if (!canDraw) {
                    Text(
                        text = "Добавьте минимум 3 участников, чтобы запустить жеребьёвку.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SantaPalette.CrimsonRed,
                    )
                }

                if (copiedMessage) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SantaPalette.MintBadge,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Код приглашения: ${event.inviteCode}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SantaPalette.ForestGreen,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }

                Button(
                    onClick = if (event.status == EventStatus.DRAWN) onOpenAssignment else onStartDraw,
                    enabled = event.status == EventStatus.DRAWN || canDraw,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (event.status == EventStatus.DRAWN) SantaPalette.ForestGreen else SantaPalette.CrimsonRed,
                    ),
                ) {
                    Text(
                        text = if (event.status == EventStatus.DRAWN) "Открыть свой конверт" else "Запустить жеребьёвку",
                        style = MaterialTheme.typography.labelLarge,
                        color = SantaPalette.CardWhite,
                    )
                }

                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { copiedMessage = true },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SantaPalette.BorderSand),
                ) {
                    Text(
                        text = "Показать код приглашения",
                        style = MaterialTheme.typography.labelLarge,
                        color = SantaPalette.TextMain,
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddParticipantModal(
            onDismiss = { showAddDialog = false },
            onSave = { name, wishes ->
                onAddParticipant(name, wishes)
                showAddDialog = false
            },
        )
    }

    if (showExclusionDialog) {
        ExclusionsModal(
            event = event,
            onDismiss = { showExclusionDialog = false },
            onAdd = onAddExclusion,
            onRemove = onRemoveExclusion,
        )
    }
}

@Composable
private fun AddParticipantModal(
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var wishes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новый участник") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Имя и фамилия") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = wishes,
                    onValueChange = { wishes = it },
                    label = { Text("Пожелания через запятую") },
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onSave(name.trim(), wishes.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = SantaPalette.CrimsonRed),
            ) {
                Text("Добавить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
    )
}

@Composable
private fun ExclusionsModal(
    event: SantaEvent,
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit,
    onRemove: (String) -> Unit,
) {
    var indexA by remember { mutableStateOf(0) }
    var indexB by remember { mutableStateOf(if (event.participants.size > 1) 1 else 0) }
    val people = event.participants

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Исключения пар") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Выберите двух людей, которые не должны вытянуть друг друга:",
                    style = MaterialTheme.typography.bodyMedium,
                )
                event.exclusions.forEach { rule ->
                    val nameA = people.find { it.id == rule.participantAId }?.name ?: "?"
                    val nameB = people.find { it.id == rule.participantBId }?.name ?: "?"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("$nameA ↔ $nameB", modifier = Modifier.weight(1f))
                        TextButton(onClick = { onRemove(rule.id) }) {
                            Text("Удалить", color = SantaPalette.CrimsonRed)
                        }
                    }
                }

                if (people.size >= 2) {
                    HorizontalDivider(color = SantaPalette.BorderSand)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { indexA = (indexA + 1) % people.size },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(people[indexA].name.substringBefore(" "))
                        }
                        Spacer(Modifier.width(4.dp))
                        OutlinedButton(
                            onClick = { indexB = (indexB + 1) % people.size },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(people[indexB].name.substringBefore(" "))
                        }
                    }
                    Button(
                        onClick = {
                            val a = people[indexA].id
                            val b = people[indexB].id
                            if (a != b) onAdd(a, b)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SantaPalette.ForestGreen),
                    ) {
                        Text("Добавить правило")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Готово") }
        },
    )
}
