package com.nadinee.secretsanta

enum class EventStatus {
    DRAWN,
    COLLECTING,
}

data class Participant(
    val id: String,
    val name: String,
    val initials: String,
    val role: String? = null,
    val isOrganizer: Boolean = false,
    val wishlistFilled: Boolean = false,
    val wishes: List<String> = emptyList(),
    val avoidNote: String? = null,
    val avatarToneIndex: Int = 0,
) {
    val wishesCount: Int get() = wishes.size
}

data class PairExclusion(
    val id: String,
    val participantAId: String,
    val participantBId: String,
)

data class Assignment(
    val giverId: String,
    val receiverId: String,
)

data class SantaEvent(
    val id: String,
    val title: String,
    val shortDate: String,
    val fullDate: String,
    val budget: Int,
    val status: EventStatus,
    val mandatoryWishlist: Boolean = true,
    val isFeatured: Boolean = false,
    val participants: List<Participant>,
    val exclusions: List<PairExclusion> = emptyList(),
    val assignments: List<Assignment> = emptyList(),
    val currentUserId: String,
    val giftPurchased: Boolean = false,
    val inviteCode: String,
)

data class WishlistItem(
    val id: String,
    val title: String,
    val description: String,
    val estimatedPrice: Int,
)

sealed interface DrawResult {
    data class Success(val assignments: List<Assignment>) : DrawResult
    data class Error(val message: String) : DrawResult
}

fun formatRubles(amount: Int): String {
    val digits = amount.coerceAtLeast(0).toString()
    val sb = StringBuilder()
    for (i in digits.indices) {
        if (i > 0 && (digits.length - i) % 3 == 0) {
            sb.append(' ')
        }
        sb.append(digits[i])
    }
    sb.append(" ₽")
    return sb.toString()
}

fun extractInitials(name: String): String {
    val parts = name.trim().split(" ").filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "ТС"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0].first()}${parts[1].first()}".uppercase()
    }
}
