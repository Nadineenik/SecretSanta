package com.nadinee.secretsanta

import kotlin.random.Random

class SecretSantaDrawEngine(
    private val random: Random = Random.Default,
) {
    fun draw(
        participants: List<Participant>,
        exclusions: List<PairExclusion> = emptyList(),
    ): DrawResult {
        if (participants.size < 3) {
            return DrawResult.Error("Для жеребьёвки нужно минимум 3 участника.")
        }

        val forbiddenPairs = buildSet {
            for (ex in exclusions) {
                add(ex.participantAId to ex.participantBId)
                add(ex.participantBId to ex.participantAId)
            }
        }

        val giverIds = participants.map { it.id }
        val receiverCandidates = giverIds.shuffled(random)
        val used = BooleanArray(participants.size)
        val assigned = ArrayList<String?>(participants.size).apply {
            repeat(participants.size) { add(null) }
        }

        fun backtrack(index: Int): Boolean {
            if (index == giverIds.size) return true
            val giverId = giverIds[index]

            for (i in receiverCandidates.indices) {
                if (used[i]) continue
                val receiverId = receiverCandidates[i]
                if (giverId == receiverId) continue
                if ((giverId to receiverId) in forbiddenPairs) continue

                used[i] = true
                assigned[index] = receiverId
                if (backtrack(index + 1)) return true
                used[i] = false
                assigned[index] = null
            }
            return false
        }

        if (!backtrack(0)) {
            return DrawResult.Error(
                "Невозможно распределить пары с текущими исключениями. Ослабьте ограничения."
            )
        }

        val result = giverIds.mapIndexed { index, giverId ->
            Assignment(giverId = giverId, receiverId = assigned[index]!!)
        }
        return DrawResult.Success(result)
    }
}
