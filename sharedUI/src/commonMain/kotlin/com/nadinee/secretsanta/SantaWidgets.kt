package com.nadinee.secretsanta

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun WarmSantaCard(
    modifier: Modifier = Modifier,
    containerColor: Color = SantaPalette.CardSurfaceCompat,
    borderWidth: Dp = 1.5.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cardModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else {
        modifier
    }

    Surface(
        modifier = cardModifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(borderWidth, SantaPalette.BorderSand),
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
}

private val SantaPalette.CardSurfaceCompat: Color
    get() = CardWhite

@Composable
fun EventStatusTag(status: EventStatus) {
    val isDrawn = status == EventStatus.DRAWN
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (isDrawn) SantaPalette.MintBadge else SantaPalette.WarmGoldLight,
    ) {
        Text(
            text = if (isDrawn) "Жеребьёвка прошла" else "Идёт сбор",
            style = MaterialTheme.typography.labelMedium,
            color = if (isDrawn) SantaPalette.ForestGreen else SantaPalette.AmberText,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun ParticipantBadgeAvatar(
    initials: String,
    toneIndex: Int,
    size: Dp = 40.dp,
) {
    val bg = when (toneIndex % 5) {
        0 -> SantaPalette.CrimsonRed
        1 -> SantaPalette.ForestGreen
        2 -> SantaPalette.AmberGold
        3 -> SantaPalette.CrimsonDark
        else -> SantaPalette.CardWarm
    }
    val fg = if (toneIndex % 5 == 4) SantaPalette.TextMain else SantaPalette.CardWhite

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.labelLarge,
            color = fg,
        )
    }
}

@Composable
fun SantaTopBanner(
    subtitle: String,
    title: String,
    onBack: (() -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        SantaPalette.CrimsonRed,
                        Color(0xFF991B1B),
                        Color.Transparent,
                    )
                )
            )
            .padding(horizontal = 16.dp, vertical = 20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (onBack != null) {
                Surface(
                    modifier = Modifier
                        .size(40.dp)
                        .clickable(onClick = onBack),
                    shape = CircleShape,
                    color = SantaPalette.NightBurgundy.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, SantaPalette.WarmGoldLight.copy(alpha = 0.5f)),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "←",
                            color = SantaPalette.CardWhite,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
            ) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = SantaPalette.WarmGoldLight,
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = SantaPalette.CardWhite,
                )
            }

            if (trailingAction != null) {
                trailingAction()
            }
        }
    }
}
