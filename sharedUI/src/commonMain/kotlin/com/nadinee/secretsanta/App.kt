package com.nadinee.secretsanta

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


private enum class Screen {
    HOME,
    CREATE,
    PARTICIPANTS,
    DRAW,
    ASSIGNMENT,
    WISHLIST,
}

@Composable
@Preview
fun App() {
    SantaAppTheme {
        var events by remember { mutableStateOf(SantaSeedData.initialEvents) }
        var wishlist by remember { mutableStateOf(SantaSeedData.initialWishlist) }
        var avoidNote by remember { mutableStateOf(SantaSeedData.INITIAL_AVOID_NOTE) }
        var activeEventId by remember { mutableStateOf(events.first().id) }
        var screen by remember { mutableStateOf(Screen.HOME) }
        var nextId by remember { mutableStateOf(100) }

        val activeEvent = events.find { it.id == activeEventId } ?: events.first()
        val drawnEvents = events.filter { it.status == EventStatus.DRAWN }
        val assignmentEvent = if (activeEvent.status == EventStatus.DRAWN) {
            activeEvent
        } else {
            drawnEvents.firstOrNull() ?: activeEvent
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SantaPalette.NightBurgundy),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
                    .background(SantaPalette.BackgroundNightToSnow)
                    .safeDrawingPadding(),
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    when (screen) {
                        Screen.HOME -> HomeScreen(
                            events = events,
                            onOpenEvent = { ev ->
                                activeEventId = ev.id
                                screen = if (ev.status == EventStatus.DRAWN) {
                                    Screen.ASSIGNMENT
                                } else {
                                    Screen.PARTICIPANTS
                                }
                            },
                            onOpenWishlist = { screen = Screen.WISHLIST },
                        )

                        Screen.CREATE -> CreateEventScreen(
                            onBack = { screen = Screen.HOME },
                            onCreate = { title, budget, date, mandatory ->
                                nextId += 1
                                val id = "event-$nextId"
                                val meId = "me-$nextId"
                                val created = SantaEvent(
                                    id = id,
                                    title = title,
                                    shortDate = date.take(6).trim(),
                                    fullDate = date,
                                    budget = budget,
                                    status = EventStatus.COLLECTING,
                                    mandatoryWishlist = mandatory,
                                    currentUserId = meId,
                                    inviteCode = "SANTA-$nextId",
                                    participants = listOf(
                                        Participant(meId, "Вы (Организатор)", "Я", isOrganizer = true, wishlistFilled = true, wishes = wishlist.map { it.title }, avatarToneIndex = 0),
                                        Participant("p-a-$nextId", "Аня Соколова", "АС", wishlistFilled = true, wishes = listOf("Термокружка"), avatarToneIndex = 1),
                                        Participant("p-b-$nextId", "Дима Ковалёв", "ДК", wishlistFilled = false, avatarToneIndex = 2),
                                    ),
                                )
                                events = listOf(created) + events
                                activeEventId = id
                                screen = Screen.PARTICIPANTS
                            },
                        )

                        Screen.PARTICIPANTS -> ParticipantsScreen(
                            event = activeEvent,
                            onBack = { screen = Screen.HOME },
                            onStartDraw = { screen = Screen.DRAW },
                            onOpenAssignment = { screen = Screen.ASSIGNMENT },
                            onOpenWishlist = { screen = Screen.WISHLIST },
                            onAddParticipant = { name, wishesLine ->
                                nextId += 1
                                val wishes = wishesLine.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                                val person = Participant(
                                    id = "p-$nextId",
                                    name = name,
                                    initials = extractInitials(name),
                                    wishlistFilled = wishes.isNotEmpty(),
                                    wishes = wishes,
                                    avatarToneIndex = if (wishes.isNotEmpty()) activeEvent.participants.size else 4,
                                )
                                events = events.map { ev ->
                                    if (ev.id == activeEvent.id) ev.copy(participants = ev.participants + person) else ev
                                }
                            },
                            onAddExclusion = { aId, bId ->
                                nextId += 1
                                val exists = activeEvent.exclusions.any {
                                    (it.participantAId == aId && it.participantBId == bId) ||
                                            (it.participantAId == bId && it.participantBId == aId)
                                }
                                if (!exists) {
                                    events = events.map { ev ->
                                        if (ev.id == activeEvent.id) {
                                            ev.copy(exclusions = ev.exclusions + PairExclusion("ex-$nextId", aId, bId))
                                        } else ev
                                    }
                                }
                            },
                            onRemoveExclusion = { ruleId ->
                                events = events.map { ev ->
                                    if (ev.id == activeEvent.id) {
                                        ev.copy(exclusions = ev.exclusions.filterNot { it.id == ruleId })
                                    } else ev
                                }
                            },
                        )

                        Screen.DRAW -> DrawCeremonyScreen(
                            event = activeEvent,
                            onBack = { screen = Screen.PARTICIPANTS },
                            onDrawSuccess = { pairs ->
                                events = events.map { ev ->
                                    if (ev.id == activeEvent.id) {
                                        ev.copy(status = EventStatus.DRAWN, assignments = pairs)
                                    } else ev
                                }
                            },
                            onOpenEnvelope = { screen = Screen.ASSIGNMENT },
                        )

                        Screen.ASSIGNMENT -> MyAssignmentScreen(
                            event = assignmentEvent,
                            drawnEvents = drawnEvents,
                            onSelectEvent = { activeEventId = it },
                            onTogglePurchased = { id ->
                                events = events.map { ev ->
                                    if (ev.id == id) ev.copy(giftPurchased = !ev.giftPurchased) else ev
                                }
                            },
                            onOpenWishlist = { screen = Screen.WISHLIST },
                            onGoToDraw = {
                                activeEventId = assignmentEvent.id
                                screen = Screen.DRAW
                            },
                        )

                        Screen.WISHLIST -> WishlistScreen(
                            budget = activeEvent.budget,
                            items = wishlist,
                            avoidNote = avoidNote,
                            onBack = { screen = Screen.HOME },
                            onAddWish = { title, desc, price ->
                                nextId += 1
                                wishlist = wishlist + WishlistItem("w-$nextId", title, desc, price)
                            },
                            onDeleteWish = { id ->
                                wishlist = wishlist.filterNot { it.id == id }
                            },
                            onUpdateAvoidNote = { avoidNote = it },
                        )
                    }
                }

                if (screen == Screen.HOME || screen == Screen.ASSIGNMENT) {
                    HorizontalDivider(color = SantaPalette.BorderSand)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SantaPalette.CardWhite)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Мероприятия",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (screen == Screen.HOME) SantaPalette.CrimsonRed else SantaPalette.TextMuted,
                            modifier = Modifier.clickable { screen = Screen.HOME }.padding(8.dp),
                        )

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SantaPalette.CrimsonRed,
                            modifier = Modifier.clickable { screen = Screen.CREATE },
                        ) {
                            Text(
                                text = "+ Создать",
                                style = MaterialTheme.typography.labelLarge,
                                color = SantaPalette.CardWhite,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                            )
                        }

                        Text(
                            text = "Мой Санта",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (screen == Screen.ASSIGNMENT) SantaPalette.CrimsonRed else SantaPalette.TextMuted,
                            modifier = Modifier.clickable { screen = Screen.ASSIGNMENT }.padding(8.dp),
                        )
                    }
                }
            }
        }
    }
}
