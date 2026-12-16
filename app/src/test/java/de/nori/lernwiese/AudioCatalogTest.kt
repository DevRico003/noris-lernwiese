package de.nori.lernwiese

import de.nori.lernwiese.data.AudioLibrary
import de.nori.lernwiese.data.explanations
import de.nori.lernwiese.data.learningAreas
import de.nori.lernwiese.data.quizActivities
import de.nori.lernwiese.data.tracePacks
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioCatalogTest {
    @Test
    fun everyNavigationAndTaskHasNarration() {
        val keys = AudioLibrary.allKeys
        assertTrue("greeting" in keys)
        assertTrue("home_again" in keys)
        learningAreas.forEach { area ->
            assertTrue("area_${area.id.name.lowercase()}", "area_${area.id.name.lowercase()}" in keys)
        }
        quizActivities.forEach { activity ->
            assertTrue("card_${activity.id}", "card_${activity.id}" in keys)
            assertTrue("explain_${activity.id}", "explain_${activity.id}" in keys)
            activity.rounds.forEach { round ->
                assertTrue("round_${round.id}", "round_${round.id}" in keys)
            }
        }
        tracePacks.forEach { pack ->
            assertTrue("card_${pack.id}", "card_${pack.id}" in keys)
            assertTrue("explain_${pack.id}", "explain_${pack.id}" in keys)
            pack.items.forEach { item ->
                assertTrue(AudioLibrary.traceKey(pack.id, item.id), AudioLibrary.traceKey(pack.id, item.id) in keys)
            }
        }
        listOf(
            "correct_more", "correct_last", "solution_more", "solution_last",
            "try_again", "trace_next", "trace_ok_more", "trace_ok_last",
            "trace_continue", "activity_done", "name_done", "pause"
        ).forEach { assertTrue(it, it in keys) }
        assertTrue(explanations.keys.containsAll(quizActivities.map { it.id } + tracePacks.map { it.id }))
    }
}
