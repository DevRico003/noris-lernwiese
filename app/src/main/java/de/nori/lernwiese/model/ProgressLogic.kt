package de.nori.lernwiese.model

import de.nori.lernwiese.data.AttemptEntity
import java.time.Instant
import java.time.ZoneId

/**
 * Simple, transparent mastery rules for the MVP.
 * A skill is "Sicher" after at least four first-try successes on at least two different days,
 * with at least 70% first-try success across all recorded attempts.
 */
fun summarizeSkill(
    skill: Skill,
    attempts: List<AttemptEntity>,
    zoneId: ZoneId = ZoneId.systemDefault()
): SkillSummary {
    val mine = attempts.filter { it.skillId == skill.id }
    val correct = mine.count { it.correctFirstTry }
    val days = mine.map {
        Instant.ofEpochMilli(it.timestamp).atZone(zoneId).toLocalDate()
    }.distinct().size
    val mastered = mine.size >= 4 && correct >= 4 && days >= 2 && correct.toFloat() / mine.size >= 0.70f
    val state = when {
        mine.isEmpty() -> SkillState.NEW
        mastered -> SkillState.MASTERED
        else -> SkillState.PRACTICING
    }
    return SkillSummary(
        skill = skill,
        attempts = mine.size,
        correct = correct,
        distinctDays = days,
        lastTimestamp = mine.maxOfOrNull { it.timestamp },
        state = state
    )
}

fun summarizeAll(
    skills: List<Skill>,
    attempts: List<AttemptEntity>,
    zoneId: ZoneId = ZoneId.systemDefault()
): List<SkillSummary> = skills.map { summarizeSkill(it, attempts, zoneId) }

fun nextSkillToPractice(
    skills: List<Skill>,
    attempts: List<AttemptEntity>,
    zoneId: ZoneId = ZoneId.systemDefault()
): SkillSummary? = summarizeAll(skills, attempts, zoneId).firstOrNull { it.state != SkillState.MASTERED }

fun areaProgress(
    area: AreaId,
    skills: List<Skill>,
    attempts: List<AttemptEntity>,
    zoneId: ZoneId = ZoneId.systemDefault()
): Pair<Int, Int> {
    val relevant = skills.filter { it.area == area }
    val mastered = summarizeAll(relevant, attempts, zoneId).count { it.state == SkillState.MASTERED }
    return mastered to relevant.size
}
