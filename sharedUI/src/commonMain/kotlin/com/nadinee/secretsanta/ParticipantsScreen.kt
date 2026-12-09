package com.nadinee.secretsanta

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

    val filledCount = event.participants.count { it.wishlistFilled }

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
            subtitle = "${event.shortDate} · до ${formatRubles(event.budget)}",
            title = event.title,
            onBack = onBack,
            showRibbon = true,
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    WrappingElfFigure(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 16.dp),
                    )

                    WarmSantaCard(
                        modifier = Modifier.padding(top = 42.dp),
                        borderWidth = 1.5.dp,
                        borderColor = SantaPalette.AmberGold.copy(alpha = 0.5f),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            EventStatusTag(event.status)
                            Text(
                                text = "Готово $filledCount/${event.participants.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SantaPalette.ForestGreen,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("Код приглашения", style = MaterialTheme.typography.labelMedium, color = SantaPalette.TextMuted)
                                Text(event.inviteCode, style = MaterialTheme.typography.titleMedium, color = SantaPalette.CrimsonRed)
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (copiedBanner) SantaPalette.MintBadge else SantaPalette.CardWarm,
                                border = BorderStroke(1.dp, SantaPalette.BorderSand),
                                modifier = Modifier.clickable {
                                    clipboard.setText(AnnotatedString(event.inviteCode))
                                    copiedBanner = true
                                },
                            ) {
                                Text(
                                    text = if (copiedBanner) "Скопировано ✓" else "Копировать",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (copiedBanner) SantaPalette.ForestGreen else SantaPalette.TextMain,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                )
                            }
                        }

                        HorizontalDivider(color = SantaPalette.BorderSand)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { showAddDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SantaPalette.BorderSand),
                            ) {
                                Text("+ Участник", color = SantaPalette.TextMain)
                            }
                            OutlinedButton(
                                onClick = { showExclusionsDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SantaPalette.BorderSand),
                            ) {
                                Text("Исключения (${event.exclusions.size})", color = SantaPalette.TextMain)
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
                        Text("Заполнить мой вишлист", style = MaterialTheme.typography.titleMedium)
                        Text("→", style = MaterialTheme.typography.titleMedium, color = SantaPalette.CrimsonRed)
                    }
                }
            }

            item {
                Text(
                    text = "Участники (${event.participants.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = SantaPalette.TextMuted,
                )
            }

            items(event.participants, key = { it.id }) { person ->
                WarmSantaCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ParticipantBadgeAvatar(
                            initials = person.initials,
                            toneIndex = person.avatarToneIndex,
                            isOrganizer = person.isOrganizer,
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(person.name, style = MaterialTheme.typography.titleMedium)
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (person.wishlistFilled) SantaPalette.MintBadge else SantaPalette.WarmGoldLight,
                                ) {
                                    Text(
                                        text = if (person.wishlistFilled) "Вишлист готов" else "Ждёт заполнения",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (person.wishlistFilled) SantaPalette.ForestGreen else SantaPalette.AmberText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            if (person.role != null) {
                                Text(person.role!!, style = MaterialTheme.typography.bodyMedium, color = SantaPalette.TextMuted)
                            }
                            if (person.wishes.isNotEmpty()) {
                                Text(
                                    text = person.wishes.joinToString(" · "),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SantaPalette.TextMuted,
                                )
                            }
                        }
                    }
                }
            }

            item {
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
                        colors = ButtonDefaults.buttonColors(containerColor = SantaPalette.ForestGreen),
                    ) {
                        Text("Перейти к жеребьёвке", style = MaterialTheme.typography.labelLarge, color = SantaPalette.CardWhite)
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
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    participants.take(3).forEach { p ->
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
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    participants.take(3).forEach { p ->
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
