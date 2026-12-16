package de.nori.lernwiese

import de.nori.lernwiese.data.AttemptEntity
import de.nori.lernwiese.data.skills
import de.nori.lernwiese.model.AreaId
import de.nori.lernwiese.model.Skill
import de.nori.lernwiese.model.SkillState
import de.nori.lernwiese.model.summarizeSkill
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class ProgressLogicTest {
    private val zone = ZoneId.of("Europe/Berlin")
    private val skill = Skill(
        "test.skill",
        AreaId.NUMBERS,
        "Test",
        "Testbeschreibung",
        "Testidee"
    )

    private fun at(day: Int, hour: Int = 10): Long =
        ZonedDateTime.of(2026, 12, day, hour, 0, 0, 0, zone).toInstant().toEpochMilli()

    private fun attempt(timestamp: Long, correct: Boolean = true) = AttemptEntity(
        skillId = skill.id,
        activityId = "test.activity",
        roundId = "test.round",
        timestamp = timestamp,
        correctFirstTry = correct,
        usedHint = !correct
    )

    @Test
    fun emptySkillIsNew() {
        val summary = summarizeSkill(skill, emptyList(), zone)
        assertEquals(SkillState.NEW, summary.state)
        assertEquals(0, summary.attempts)
    }

    @Test
    fun fourSuccessesOnTwoDaysAreMastered() {
        val attempts = listOf(
            attempt(at(16, 9)),
            attempt(at(16, 10)),
            attempt(at(17, 9)),
            attempt(at(17, 10))
        )
        val summary = summarizeSkill(skill, attempts, zone)
        assertEquals(SkillState.MASTERED, summary.state)
        assertEquals(4, summary.correct)
        assertEquals(2, summary.distinctDays)
    }

    @Test
    fun manySuccessesOnOneDayRemainPracticing() {
        val attempts = List(6) { attempt(at(16, 9 + it)) }
        val summary = summarizeSkill(skill, attempts, zone)
        assertEquals(SkillState.PRACTICING, summary.state)
        assertEquals(1, summary.distinctDays)
    }

    @Test
    fun lowFirstTryRateRemainsPracticing() {
        val attempts = listOf(
            attempt(at(16, 9), true),
            attempt(at(16, 10), false),
            attempt(at(17, 9), false),
            attempt(at(17, 10), false)
        )
        val summary = summarizeSkill(skill, attempts, zone)
        assertEquals(SkillState.PRACTICING, summary.state)
        assertEquals(1, summary.correct)
    }

    @Test
    fun allCatalogSkillsAreReachable() {
        assertEquals(18, skills.size)
        assertEquals(18, skills.map { it.id }.distinct().size)
    }
}
