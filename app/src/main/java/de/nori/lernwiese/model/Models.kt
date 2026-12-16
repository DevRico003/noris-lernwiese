package de.nori.lernwiese.model

enum class AreaId {
    NUMBERS, LETTERS, WRITING, THINKING
}

data class LearningArea(
    val id: AreaId,
    val title: String,
    val subtitle: String,
    val prompt: String
)

data class Skill(
    val id: String,
    val area: AreaId,
    val title: String,
    val description: String,
    val offlineIdea: String
)

data class QuizOption(
    val label: String,
    val emoji: String? = null
)

sealed interface Visual {
    data class Count(val emoji: String, val count: Int) : Visual
    data class Compare(
        val leftEmoji: String,
        val leftCount: Int,
        val rightEmoji: String,
        val rightCount: Int
    ) : Visual

    data class Partial(val emoji: String, val shown: Int, val total: Int) : Visual
    data class Pattern(val items: List<String>, val trailingQuestion: Boolean = true) : Visual
    data class Groups(val emoji: String, val groups: Int, val perGroup: Int) : Visual
    data class Letter(val text: String) : Visual
    data class Word(val text: String) : Visual
    data class Picture(val emoji: String) : Visual
    data class Row(val items: List<String>, val trailingQuestion: Boolean = true) : Visual
    data object None : Visual
}

data class QuizRound(
    val id: String,
    val prompt: String,
    val visual: Visual,
    val options: List<QuizOption>,
    val correctIndex: Int,
    val hint: String? = null
)

sealed interface LearningActivity {
    val id: String
    val skillId: String
    val title: String
    val subtitle: String
}

data class QuizActivity(
    override val id: String,
    override val skillId: String,
    override val title: String,
    override val subtitle: String,
    val audioKey: String,
    val rounds: List<QuizRound>
) : LearningActivity

data class ActivityExplanation(
    val title: String,
    val text: String,
    val audioKey: String,
    val visual: Visual
)

data class NormPoint(val x: Float, val y: Float)

data class TraceStroke(val points: List<NormPoint>)

data class TraceItem(
    val id: String,
    val label: String,
    val strokes: List<TraceStroke>
)

data class TracePack(
    override val id: String,
    override val skillId: String,
    override val title: String,
    override val subtitle: String,
    val audioKey: String,
    val itemNoun: String,
    val items: List<TraceItem>,
    val isName: Boolean = false
) : LearningActivity

data class TraceResult(
    val score: Float,
    val idealCoverage: Float,
    val userCoverage: Float,
    val success: Boolean
)

enum class SkillState(val label: String) {
    NEW("Neu"),
    PRACTICING("In Übung"),
    MASTERED("Sicher")
}

data class SkillSummary(
    val skill: Skill,
    val attempts: Int,
    val correct: Int,
    val distinctDays: Int,
    val lastTimestamp: Long?,
    val state: SkillState
)
