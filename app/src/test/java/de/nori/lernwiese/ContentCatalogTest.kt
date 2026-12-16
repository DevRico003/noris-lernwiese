package de.nori.lernwiese

import de.nori.lernwiese.data.quizActivities
import de.nori.lernwiese.data.skills
import de.nori.lernwiese.data.tracePacks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentCatalogTest {
    @Test
    fun everyActivityReferencesARealSkillAndHasValidRounds() {
        val skillIds = skills.map { it.id }.toSet()
        quizActivities.forEach { activity ->
            assertTrue("Unbekannte Kompetenz: ${activity.skillId}", activity.skillId in skillIds)
            assertTrue("Aktivität ohne Runden: ${activity.id}", activity.rounds.isNotEmpty())
            activity.rounds.forEach { round ->
                assertTrue("Zu wenige Optionen: ${round.id}", round.options.size >= 2)
                assertTrue("Falscher Antwortindex: ${round.id}", round.correctIndex in round.options.indices)
                assertTrue("Doppelte Runden-ID: ${round.id}", quizActivities.flatMap { it.rounds }.map { it.id }.distinct().size == quizActivities.sumOf { it.rounds.size })
            }
        }
    }

    @Test
    fun everySkillIsCoveredByAtLeastOneActivity() {
        val covered = (quizActivities.map { it.skillId } + tracePacks.map { it.skillId }).toSet()
        assertEquals(skills.map { it.id }.toSet(), covered)
    }

    @Test
    fun tracePacksHaveSensibleSizesAndValidPaths() {
        val packs = tracePacks.associateBy { it.id }
        assertEquals(6, packs.getValue("writing_strokes").items.size)
        assertEquals(26, packs.getValue("writing_letters").items.size)
        assertEquals(10, packs.getValue("writing_numbers").items.size)
        assertEquals(4, packs.getValue("writing_name").items.size)
        tracePacks.forEach { pack ->
            assertTrue(pack.items.isNotEmpty())
            pack.items.forEach { item ->
                assertTrue("Keine Striche: ${item.id}", item.strokes.isNotEmpty())
                item.strokes.forEach { stroke ->
                    assertTrue("Zu kurzer Strich: ${item.id}", stroke.points.size >= 2)
                    stroke.points.forEach { point ->
                        assertTrue(point.x in 0f..1f)
                        assertTrue(point.y in 0f..1f)
                    }
                }
            }
        }
    }
}
