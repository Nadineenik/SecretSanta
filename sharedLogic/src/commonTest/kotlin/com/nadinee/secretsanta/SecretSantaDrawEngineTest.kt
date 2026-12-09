package com.nadinee.secretsanta

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class SecretSantaDrawEngineTest {

    private val engine = SecretSantaDrawEngine(Random(42))

    private fun sampleParticipants(count: Int): List<Participant> =
        (1..count).map { idx ->
            Participant(id = "p-$idx", name = "Участник $idx", initials = "У$idx")
        }

    @Test
    fun noSelfAssignmentsAndUniqueBijection() {
        val participants = sampleParticipants(8)
        repeat(20) {
            val result = engine.draw(participants)
            val success = assertIs<DrawResult.Success>(result)

            assertEquals(8, success.assignments.size)
            assertEquals(participants.map { it.id }.toSet(), success.assignments.map { it.giverId }.toSet())
            assertEquals(participants.map { it.id }.toSet(), success.assignments.map { it.receiverId }.toSet())
            assertTrue(success.assignments.all { it.giverId != it.receiverId })
        }
    }

    @Test
    fun respectsBidirectionalExclusions() {
        val participants = sampleParticipants(6)
        val exclusions = listOf(
            PairExclusion(id = "ex-1", participantAId = "p-1", participantBId = "p-2"),
            PairExclusion(id = "ex-2", participantAId = "p-3", participantBId = "p-4"),
        )

        repeat(30) {
            val result = engine.draw(participants, exclusions)
            val success = assertIs<DrawResult.Success>(result)
            val pairs = success.assignments.map { it.giverId to it.receiverId }.toSet()

            assertTrue(("p-1" to "p-2") !in pairs)
            assertTrue(("p-2" to "p-1") !in pairs)
            assertTrue(("p-3" to "p-4") !in pairs)
            assertTrue(("p-4" to "p-3") !in pairs)
        }
    }

    @Test
    fun returnsErrorWhenExclusionsMakeDrawImpossible() {
        val participants = sampleParticipants(3)
        val impossibleExclusions = listOf(
            PairExclusion("1", "p-1", "p-2"),
            PairExclusion("2", "p-1", "p-3"),
        )

        val result = engine.draw(participants, impossibleExclusions)
        assertIs<DrawResult.Error>(result)
    }

    @Test
    fun returnsErrorWhenFewerThanThreeParticipants() {
        val result = engine.draw(sampleParticipants(2))
        assertIs<DrawResult.Error>(result)
        assertNotEquals("", result.message)
    }
}
