package com.nadinee.secretsanta

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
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
    onRemoveExclusion: (ruleId: String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    var copiedBanner by remember(event.id) { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showExclusionsDialog by remember { mutableStateOf(false) }
    var showAllParticipants by remember(event.id) { mutableStateOf(false) }

    val filledCount = event.participants.count { it.wishlistFilled }
    val visibleParticipants = if (showAllParticipants || event.participants.size <= 5) {
        event.participants
    } else {
        event.participants.take(5)
    }

    if (showAddDialog) {
        AddParticipantModal(
            onDismiss = { showAddDialog = false },
            onAdd = { name, wishes ->
                onAddParticipant(name, wishes)
                showAddDialog = false
            },
        )
    }

    if (showExclusionsDialog) {
        ExclusionsModal(
            participants = event.participants,
            exclusions = event.exclusions,
            onAddExclusion = onAddExclusion,
            onRemoveExclusion = onRemoveExclusion,
            onDismiss = { showExclusionsDialog = false },
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SantaTopBanner(
            subtitle = "${event.title} · ${formatRubles(event.budget)}",
            title = "Участники (${event.participants.size})",
            onBack = onBack,
            centerTitle = true,
            showRibbon = true,
            trailingAction = {
                Surface(
                    shape = CircleShape,
                    color = SantaPalette.NightBurgundy.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, SantaPalette.WarmGoldLight.copy(alpha = 0.50f)),
                    modifier = Modifier.size(38.dp).clickable { showAddDialog = true },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("+", style = MaterialTheme.typography.titleLarge, color = SantaPalette.CardWhite)
                    }
                }
            },
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                WarmSantaCard(
                    containerColor = SantaPalette.CardWarm,
                    borderWidth = 2.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                Box(modifier = Modifier.fillMaxWidth()) {
                    WrappingElfFigure(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 16.dp),
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(top = 44.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = SantaPalette.CardWhite,
                        border = BorderStroke(2.dp, SantaPalette.BorderSand),
                        shadowElevation = 4.dp,
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            visibleParticipants.forEachIndexed { index, person ->
                                val subtitle = when {
                                    person.isOrganizer && person.role == null -> "Организатор"
                                    person.role != null -> person.role!!
                                    person.wishes.isNotEmpty() -> {
                                        val wCount = person.wishes.size
                                        val word = when {
                                            wCount % 10 == 1 && wCount % 100 != 11 -> "желание"
                                            wCount % 10 in 2..4 && wCount % 100 !in 12..14 -> "желания"
                                            else -> "желаний"
                                        }
                                        "$wCount $word"
                                    }
                                    else -> "Ещё не заполнил"
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        ParticipantBadgeAvatar(
                                            initials = person.initials,
                                            toneIndex = person.avatarToneIndex,
                                            size = 40.dp,
                                            isOrganizer = person.isOrganizer,
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                            Text(person.name, style = MaterialTheme.typography.titleMedium)
                                            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = SantaPalette.TextMuted)
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (person.wishlistFilled) SantaPalette.MintBadge else SantaPalette.WarmGoldLight,
                                    ) {
                                        Text(
                                            text = if (person.wishlistFilled) "✓ Вишлист" else "◷ Ждём",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (person.wishlistFilled) SantaPalette.ForestGreen else SantaPalette.AmberText,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                }

                                if (index < visibleParticipants.lastIndex || (!showAllParticipants && event.participants.size > 5)) {
                                    HorizontalDivider(color = SantaPalette.BorderSand)
                                }
                            }

                            if (!showAllParticipants && event.participants.size > 5) {
                                val hiddenCount = event.participants.size - 5
                                Text(
                                    text = "Показать ещё $hiddenCount участников",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SantaPalette.CrimsonRed,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showAllParticipants = true }
                                        .padding(vertical = 12.dp, horizontal = 16.dp),
                                )
                            }
                        }
                    }
                }
            }

            item {
                val firstRuleSummary = event.exclusions.firstOrNull()?.let { rule ->
                    val a = event.participants.find { it.id == rule.participantAId }?.name?.substringBefore(" ") ?: "?"
                    val b = event.participants.find { it.id == rule.participantBId }?.name?.substringBefore(" ") ?: "?"
                    "${event.exclusions.size} правило · $a ↔ $b"
                } ?: "Ограничения не заданы"

                WarmSantaCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = SantaPalette.CardWarm,
                                border = BorderStroke(1.dp, SantaPalette.BorderSand),
                                modifier = Modifier.size(38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("⇄", style = MaterialTheme.typography.titleMedium, color = SantaPalette.CrimsonRed)
                                }
                            }
                            Column {
                                Text("Исключения пар", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = firstRuleSummary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SantaPalette.TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SantaPalette.CardWarm,
                            border = BorderStroke(1.dp, SantaPalette.BorderSand),
                            modifier = Modifier.clickable { showExclusionsDialog = true },
                        ) {
                            Text(
                                text = "Настроить",
                                style = MaterialTheme.typography.labelMedium,
                                color = SantaPalette.TextMain,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Заполнить мой вишлист", style = MaterialTheme.typography.titleMedium)
                        Text("→", style = MaterialTheme.typography.titleMedium, color = SantaPalette.CrimsonRed)
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (event.status == EventStatus.DRAWN) {
                        Button(
                            onClick = onOpenAssignment,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SantaPalette.CrimsonRed),
                        ) {
                            Text("Открыть мой конверт", style = MaterialTheme.typography.labelLarge, color = SantaPalette.CardWhite)
                        }
                    } else {
                        Button(
                            onClick = onStartDraw,
                            enabled = event.participants.size >= 2,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SantaPalette.CrimsonRed),
                        ) {
                            Text("Запустить жеребьёвку", style = MaterialTheme.typography.labelLarge, color = SantaPalette.CardWhite)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString("https://santa.app/join/${event.inviteCode}"))
                            copiedBanner = true
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SantaPalette.BorderSand),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = SantaPalette.CardWhite),
                    ) {
                        Text(
                            text = if (copiedBanner) "Ссылка скопирована ✓ (${event.inviteCode})" else "Скопировать ссылку-приглашение",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (copiedBanner) SantaPalette.ForestGreen else SantaPalette.TextMain,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddParticipantModal(
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var wishes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SantaPalette.CardWhite,
        title = { Text("Добавить участника", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Имя и фамилия") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = wishes,
                    onValueChange = { wishes = it },
                    label = { Text("Пожелания через запятую") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = name.trim()
                    if (clean.isNotEmpty()) onAdd(clean, wishes)
                },
                colors = ButtonDefaults.buttonColors(containerColor = SantaPalette.CrimsonRed),
            ) {
                Text("Добавить", color = SantaPalette.CardWhite)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = SantaPalette.TextMuted)
            }
        },
    )
}

@Composable
private fun ExclusionsModal(
    participants: List<Participant>,
    exclusions: List<PairExclusion>,
    onAddExclusion: (String, String) -> Unit,
    onRemoveExclusion: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var firstId by remember(participants) { mutableStateOf(participants.firstOrNull()?.id.orEmpty()) }
    var secondId by remember(participants) { mutableStateOf(participants.getOrNull(1)?.id.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SantaPalette.CardWhite,
        title = { Text("Правила исключений", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Выберите пару участников, которые не должны вытянуть друг друга:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SantaPalette.TextMuted,
                )
                Text("Первый участник:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    participants.forEach { p ->
                        val selected = p.id == firstId
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) SantaPalette.CrimsonRed else SantaPalette.CardWarm,
                            modifier = Modifier.clickable { firstId = p.id },
                        ) {
                            Text(
                                text = p.name.substringBefore(" "),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) SantaPalette.CardWhite else SantaPalette.TextMain,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
                Text("Второй участник:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    participants.forEach { p ->
                        val selected = p.id == secondId
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) SantaPalette.ForestGreen else SantaPalette.CardWarm,
                            modifier = Modifier.clickable { secondId = p.id },
                        ) {
                            Text(
                                text = p.name.substringBefore(" "),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) SantaPalette.CardWhite else SantaPalette.TextMain,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
                Button(
                    onClick = {
                        if (firstId.isNotEmpty() && secondId.isNotEmpty() && firstId != secondId) {
                            onAddExclusion(firstId, secondId)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = SantaPalette.ForestGreen),
                ) {
                    Text("Добавить правило", color = SantaPalette.CardWhite)
                }

                if (exclusions.isNotEmpty()) {
                    HorizontalDivider(color = SantaPalette.BorderSand)
                    exclusions.forEach { rule ->
                        val nameA = participants.find { it.id == rule.participantAId }?.name ?: "?"
                        val nameB = participants.find { it.id == rule.participantBId }?.name ?: "?"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("${nameA.substringBefore(" ")} ↔ ${nameB.substringBefore(" ")}", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "Удалить",
                                style = MaterialTheme.typography.labelMedium,
                                color = SantaPalette.CrimsonRed,
                                modifier = Modifier.clickable { onRemoveExclusion(rule.id) },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Готово", color = SantaPalette.CrimsonRed)
            }
        },
    )
}
