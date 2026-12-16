package de.nori.lernwiese.data

import de.nori.lernwiese.model.AreaId
import de.nori.lernwiese.model.ActivityExplanation
import de.nori.lernwiese.model.LearningActivity
import de.nori.lernwiese.model.LearningArea
import de.nori.lernwiese.model.QuizActivity
import de.nori.lernwiese.model.QuizOption
import de.nori.lernwiese.model.QuizRound
import de.nori.lernwiese.model.Skill
import de.nori.lernwiese.model.TracePack
import de.nori.lernwiese.model.Visual

val learningAreas: List<LearningArea> = listOf(
    LearningArea(
        AreaId.NUMBERS,
        "Zahlenhügel",
        "Zählen, vergleichen, Muster",
        "Hier wohnen Zahlen und Mengen."
    ),
    LearningArea(
        AreaId.LETTERS,
        "Lautewald",
        "Hören, reimen, Buchstaben",
        "Hier hörst du Laute und findest Buchstaben."
    ),
    LearningArea(
        AreaId.WRITING,
        "Sandkasten",
        "Mit dem Finger schreiben",
        "Hier spurst du Linien, Buchstaben und Zahlen."
    ),
    LearningArea(
        AreaId.THINKING,
        "Denkpfad",
        "Muster, Merken, Kombinieren",
        "Hier knobelst du und findest Muster."
    )
)

val skills: List<Skill> = listOf(
    Skill("numbers.count5", AreaId.NUMBERS, "Mengen bis 5", "Mengen bis fünf erfassen und zählen.", "Zählt beim Tischdecken die Teller."),
    Skill("numbers.count10", AreaId.NUMBERS, "Mengen bis 10", "Mengen bis zehn erfassen und zählen.", "Zählt Treppenstufen bis zehn."),
    Skill("numbers.compare", AreaId.NUMBERS, "Mehr oder weniger", "Mengen vergleichen.", "Legt zwei Reihen Bauklötze und fragt: Wo sind mehr?"),
    Skill("numbers.decompose", AreaId.NUMBERS, "Bis 5 zerlegen", "Teile und Ganzes bis fünf.", "Teilt fünf Äpfel auf zwei Teller."),
    Skill("numbers.pattern", AreaId.NUMBERS, "Muster", "Muster erkennen und fortsetzen.", "Legt mit Besteck ein Muster: Messer, Gabel, Messer ..."),
    Skill("numbers.groups", AreaId.NUMBERS, "Gleiche Gruppen", "Gleiche Gruppen bilden und zusammen zählen.", "Packt je zwei Socken in drei Paare."),
    Skill("letters.rhyme", AreaId.LETTERS, "Reime", "Reime hören und finden.", "Reimt im Alltag: Haus – Maus."),
    Skill("letters.syllable", AreaId.LETTERS, "Silben", "Silben klatschen und zählen.", "Klatscht die Silben von Wörtern."),
    Skill("letters.initial", AreaId.LETTERS, "Anlaute", "Anlaute hören.", "Sucht Dinge, die mit M klingen."),
    Skill("letters.sound", AreaId.LETTERS, "Buchstabe und Laut", "Buchstaben mit Anlauten verbinden.", "Buchstabe M – wie Maus."),
    Skill("letters.match", AreaId.LETTERS, "Groß und klein", "Große und kleine Buchstaben erkennen.", "Sucht Buchstaben in Büchern."),
    Skill("thinking.pattern", AreaId.THINKING, "Muster fortsetzen", "Muster erkennen und fortsetzen.", "Legt eine Reihe mit Löffeln und Gabeln."),
    Skill("thinking.odd", AreaId.THINKING, "Was passt nicht?", "Dinge vergleichen und aussortieren.", "Sortiert beim Aufräumen nach Oberbegriffen."),
    Skill("thinking.memory", AreaId.THINKING, "Was fehlt?", "Reihen ergänzen und genau hinsehen.", "Legt eine Reihe aus drei Dingen und lasst eines weg."),
    Skill("writing.strokes", AreaId.WRITING, "Grundstriche", "Linien, Bögen und Kreise.", "Malt Linien, Bögen und Kreise in den Sand."),
    Skill("writing.letters", AreaId.WRITING, "Buchstaben nachspuren", "Große Druckbuchstaben mit dem Finger.", "Spurt Buchstaben mit dem Finger auf Papier."),
    Skill("writing.numbers", AreaId.WRITING, "Zahlen nachspuren", "Zahlen von 0 bis 9.", "Schreibt Zahlen in Sand oder Mehl."),
    Skill("writing.name", AreaId.WRITING, "Noris Name", "Nori – Strich für Strich.", "Spurt Nori mit dem Finger auf den Tisch.")
)

private fun o(label: String, emoji: String? = null) = QuizOption(label, emoji)
private fun pic(emoji: String, label: String) = QuizOption(label, emoji)
private fun nums(vararg values: Int) = values.map { o(it.toString()) }
private fun r(
    id: String,
    prompt: String,
    visual: Visual,
    options: List<QuizOption>,
    correctIndex: Int,
    hint: String? = null
) = QuizRound(id, prompt, visual, options, correctIndex, hint)

val quizActivities: List<QuizActivity> = listOf(
    QuizActivity(
        id = "numbers_count5",
        skillId = "numbers.count5",
        title = "Wie viele sind es?",
        subtitle = "Mengen bis 5 zählen",
        audioKey = "count_question",
        rounds = listOf(
            r("count5_1", "Wie viele Äpfel sind es?", Visual.Count("🍎", 3), nums(2, 3, 4), 1),
            r("count5_2", "Wie viele Sterne sind es?", Visual.Count("⭐", 5), nums(5, 4, 6), 0),
            r("count5_3", "Wie viele Fische sind es?", Visual.Count("🐟", 4), nums(3, 4, 5), 1)
        )
    ),
    QuizActivity(
        id = "numbers_count10",
        skillId = "numbers.count10",
        title = "Bis zehn zählen",
        subtitle = "Mehr Dinge, mehr Zahl",
        audioKey = "count_question",
        rounds = listOf(
            r("count10_1", "Wie viele Beeren sind es?", Visual.Count("🍓", 7), nums(6, 7, 8), 1),
            r("count10_2", "Wie viele Sterne sind es?", Visual.Count("⭐", 9), nums(9, 8, 10), 0),
            r("count10_3", "Wie viele Fische sind es?", Visual.Count("🐟", 6), nums(5, 6, 7), 1)
        )
    ),
    QuizActivity(
        id = "numbers_compare",
        skillId = "numbers.compare",
        title = "Mehr oder weniger?",
        subtitle = "Zwei Mengen vergleichen",
        audioKey = "compare_question",
        rounds = listOf(
            r("compare_1", "Wo sind mehr Sterne?", Visual.Compare("⭐", 4, "⭐", 6), listOf(o("Links"), o("Rechts")), 1),
            r("compare_2", "Wo sind mehr Äpfel?", Visual.Compare("🍎", 7, "🍎", 3), listOf(o("Links"), o("Rechts")), 0),
            r("compare_3", "Wo sind mehr Fische?", Visual.Compare("🐟", 5, "🐟", 8), listOf(o("Links"), o("Rechts")), 1)
        )
    ),
    QuizActivity(
        id = "numbers_decompose",
        skillId = "numbers.decompose",
        title = "Bis fünf ergänzen",
        subtitle = "Wie viele fehlen noch?",
        audioKey = "decompose_question",
        rounds = listOf(
            r("decompose_1", "Zwei Äpfel sind da. Wie viele fehlen bis fünf?", Visual.Partial("🍎", 2, 5), nums(2, 3, 4), 1),
            r("decompose_2", "Ein Stern ist da. Wie viele fehlen bis fünf?", Visual.Partial("⭐", 1, 5), nums(4, 3, 2), 0),
            r("decompose_3", "Drei Beeren sind da. Wie viele fehlen bis fünf?", Visual.Partial("🍓", 3, 5), nums(1, 2, 3), 1)
        )
    ),
    QuizActivity(
        id = "numbers_pattern",
        skillId = "numbers.pattern",
        title = "Wie geht das Muster weiter?",
        subtitle = "Farben und Formen",
        audioKey = "pattern_question",
        rounds = listOf(
            r("npattern_1", "Welche Farbe kommt als Nächstes?", Visual.Pattern(listOf("🔴", "🔵", "🔴", "🔵")), listOf(o("Rot", "🔴"), o("Blau", "🔵"), o("Gelb", "🟡")), 0),
            r("npattern_2", "Welche Form kommt als Nächstes?", Visual.Pattern(listOf("🔺", "🟩", "🔺", "🟩")), listOf(o("Quadrat", "🟩"), o("Dreieck", "🔺"), o("Kreis", "🔵")), 1),
            r("npattern_3", "Was kommt als Nächstes?", Visual.Pattern(listOf("🍎", "🍌", "🍎", "🍌")), listOf(o("Banane", "🍌"), o("Apfel", "🍎"), o("Traube", "🍇")), 1)
        )
    ),
    QuizActivity(
        id = "numbers_groups",
        skillId = "numbers.groups",
        title = "Gleiche Gruppen",
        subtitle = "Wie viele sind es zusammen?",
        audioKey = "groups_question",
        rounds = listOf(
            r("groups_1", "Drei Teller mit je zwei Äpfeln. Wie viele Äpfel sind es zusammen?", Visual.Groups("🍎", 3, 2), nums(5, 6, 7), 1),
            r("groups_2", "Zwei Gruppen mit je drei Sternen. Wie viele Sterne sind es zusammen?", Visual.Groups("⭐", 2, 3), nums(6, 5, 7), 0),
            r("groups_3", "Vier Nester mit je zwei Eiern. Wie viele Eier sind es zusammen?", Visual.Groups("🥚", 4, 2), nums(6, 7, 8), 2)
        )
    ),
    QuizActivity(
        id = "letters_rhyme",
        skillId = "letters.rhyme",
        title = "Was reimt sich?",
        subtitle = "Reime hören",
        audioKey = "rhyme_question",
        rounds = listOf(
            r("rhyme_1", "Was reimt sich auf Maus?", Visual.Picture("🐭"), listOf(pic("🏠", "Haus"), pic("🍎", "Apfel"), pic("☀️", "Sonne")), 0),
            r("rhyme_2", "Was reimt sich auf Hase?", Visual.Picture("🐰"), listOf(pic("🍌", "Banane"), pic("👃", "Nase"), pic("🐶", "Hund")), 1),
            r("rhyme_3", "Was reimt sich auf Bus?", Visual.Picture("🚌"), listOf(pic("🍎", "Apfel"), pic("🦶", "Fuß"), pic("🌳", "Baum")), 1)
        )
    ),
    QuizActivity(
        id = "letters_syllable",
        skillId = "letters.syllable",
        title = "Silben klatschen",
        subtitle = "Wie viele Silben hat das Wort?",
        audioKey = "syllable_question",
        rounds = listOf(
            r("syllable_1", "Wie viele Silben hat Sonne?", Visual.Word("Sonne"), nums(1, 2, 3), 1),
            r("syllable_2", "Wie viele Silben hat Banane?", Visual.Word("Banane"), nums(2, 3, 4), 1),
            r("syllable_3", "Wie viele Silben hat Apfel?", Visual.Word("Apfel"), nums(1, 2, 3), 1)
        )
    ),
    QuizActivity(
        id = "letters_initial",
        skillId = "letters.initial",
        title = "Welcher Anlaut?",
        subtitle = "Hör genau hin",
        audioKey = "initial_question",
        rounds = listOf(
            r("initial_1", "Welches Bild klingt am Anfang wie Mond?", Visual.Letter("M"), listOf(pic("🍎", "Apfel"), pic("🐭", "Maus"), pic("☀️", "Sonne")), 1),
            r("initial_2", "Welches Bild klingt am Anfang wie Schlange?", Visual.Letter("S"), listOf(pic("🐭", "Maus"), pic("⭐", "Stern"), pic("🍎", "Apfel")), 1),
            r("initial_3", "Welches Bild klingt am Anfang wie Affe?", Visual.Letter("A"), listOf(pic("🍎", "Apfel"), pic("🐶", "Hund"), pic("🌳", "Baum")), 0)
        )
    ),
    QuizActivity(
        id = "letters_sound",
        skillId = "letters.sound",
        title = "Welcher Buchstabe?",
        subtitle = "Buchstabe und Anlaut",
        audioKey = "letter_sound_question",
        rounds = listOf(
            r("sound_1", "Mit welchem Buchstaben beginnt Maus?", Visual.Picture("🐭"), listOf(o("M"), o("A"), o("S")), 0),
            r("sound_2", "Mit welchem Buchstaben beginnt Sonne?", Visual.Picture("☀️"), listOf(o("M"), o("S"), o("A")), 1),
            r("sound_3", "Mit welchem Buchstaben beginnt Apfel?", Visual.Picture("🍎"), listOf(o("O"), o("A"), o("E")), 1)
        )
    ),
    QuizActivity(
        id = "letters_match",
        skillId = "letters.match",
        title = "Groß und klein",
        subtitle = "Finde den kleinen Buchstaben",
        audioKey = "letter_match_question",
        rounds = listOf(
            r("match_1", "Wo ist das kleine m?", Visual.Letter("M"), listOf(o("m"), o("n"), o("w")), 0),
            r("match_2", "Wo ist das kleine a?", Visual.Letter("A"), listOf(o("e"), o("a"), o("o")), 1),
            r("match_3", "Wo ist das kleine s?", Visual.Letter("S"), listOf(o("s"), o("r"), o("t")), 0)
        )
    ),
    QuizActivity(
        id = "thinking_pattern",
        skillId = "thinking.pattern",
        title = "Muster fortsetzen",
        subtitle = "Schau genau und finde die Regel",
        audioKey = "pattern_question",
        rounds = listOf(
            r("tpattern_1", "Was kommt als Nächstes?", Visual.Pattern(listOf("🔺", "🔵", "🔺", "🔵")), listOf(o("Kreis", "🔵"), o("Dreieck", "🔺"), o("Quadrat", "🟩")), 1),
            r("tpattern_2", "Was kommt als Nächstes?", Visual.Pattern(listOf("🌞", "🌙", "🌞", "🌙")), listOf(o("Mond", "🌙"), o("Sonne", "🌞"), o("Stern", "⭐")), 1),
            r("tpattern_3", "Was kommt als Nächstes?", Visual.Pattern(listOf("🟥", "🟥", "🟦", "🟥", "🟥", "🟦")), listOf(o("Rot", "🟥"), o("Blau", "🟦"), o("Grün", "🟩")), 0)
        )
    ),
    QuizActivity(
        id = "thinking_odd",
        skillId = "thinking.odd",
        title = "Was passt nicht?",
        subtitle = "Finde das Ding, das anders ist",
        audioKey = "odd_question",
        rounds = listOf(
            r("odd_1", "Was passt nicht dazu?", Visual.Row(listOf("🍎", "🍌", "🍇", "🚗"), trailingQuestion = false), listOf(pic("🍎", "Apfel"), pic("🚗", "Auto"), pic("🍇", "Traube")), 1),
            r("odd_2", "Was passt nicht dazu?", Visual.Row(listOf("🐶", "🐱", "🐭", "🚗"), trailingQuestion = false), listOf(pic("🚗", "Auto"), pic("🐶", "Hund"), pic("🐱", "Katze")), 0),
            r("odd_3", "Was passt nicht dazu?", Visual.Row(listOf("🚗", "🚌", "🚲", "🍎"), trailingQuestion = false), listOf(pic("🍎", "Apfel"), pic("🚌", "Bus"), pic("🚲", "Fahrrad")), 0)
        )
    ),
    QuizActivity(
        id = "thinking_memory",
        skillId = "thinking.memory",
        title = "Was fehlt?",
        subtitle = "Ergänze die Reihe",
        audioKey = "missing_question",
        rounds = listOf(
            r("missing_1", "Was fehlt?", Visual.Pattern(listOf("🍎", "🍌", "🍎", "❓"), trailingQuestion = false), listOf(pic("🍌", "Banane"), pic("🍎", "Apfel"), pic("🍇", "Traube")), 0),
            r("missing_2", "Was fehlt?", Visual.Pattern(listOf("🐶", "🐱", "🐶", "❓"), trailingQuestion = false), listOf(pic("🐶", "Hund"), pic("🐱", "Katze"), pic("🐭", "Maus")), 1),
            r("missing_3", "Was fehlt?", Visual.Pattern(listOf("⭐", "🔵", "⭐", "❓"), trailingQuestion = false), listOf(pic("🔵", "Blau"), pic("⭐", "Stern"), pic("🔺", "Dreieck")), 0)
        )
    )
)

fun skillById(id: String): Skill = skills.first { it.id == id }
fun areaById(id: AreaId): LearningArea = learningAreas.first { it.id == id }
fun quizActivityById(id: String): QuizActivity = quizActivities.first { it.id == id }
fun tracePackById(id: String): TracePack = tracePacks.first { it.id == id }

fun activitiesForArea(area: AreaId): List<LearningActivity> {
    val quizzes = quizActivities.filter { skillById(it.skillId).area == area }
    val traces = if (area == AreaId.WRITING) tracePacks else emptyList()
    return quizzes + traces
}

fun activityById(id: String): LearningActivity =
    quizActivities.firstOrNull { it.id == id } ?: tracePacks.first { it.id == id }

fun firstActivityForSkill(skillId: String): LearningActivity? =
    (quizActivities + tracePacks).firstOrNull { it.skillId == skillId }

val explanations: Map<String, ActivityExplanation> = mapOf(
    "numbers_count5" to ActivityExplanation(
        title = "Zählen",
        text = "Zählen heißt: Zu jedem Ding gehört eine Zahl. Eins, zwei, drei. Die letzte Zahl sagt dir, wie viele Dinge es sind. Zähl mit mir: eins, zwei, drei. Drei Äpfel.",
        audioKey = "explain_numbers_count5",
        visual = Visual.Count("🍎", 3)
    ),
    "numbers_count10" to ActivityExplanation(
        title = "Zählen bis zehn",
        text = "Zählen heißt: Zu jedem Ding gehört eine Zahl. Zähl langsam und tippe auf die Zahl, die zuletzt kommt. Zähl mit mir: eins, zwei, drei, vier, fünf, sechs, sieben. Sieben Sterne.",
        audioKey = "explain_numbers_count10",
        visual = Visual.Count("⭐", 7)
    ),
    "numbers_compare" to ActivityExplanation(
        title = "Mehr und weniger",
        text = "Mehr heißt: Auf einer Seite sind mehr Dinge. Weniger heißt: Es sind weniger. Schau genau: Hier sind vier Sterne. Dort sind sechs Sterne. Sechs ist mehr.",
        audioKey = "explain_numbers_compare",
        visual = Visual.Compare("⭐", 4, "⭐", 6)
    ),
    "numbers_decompose" to ActivityExplanation(
        title = "Fünf teilen",
        text = "Fünf kann man teilen. Zwei und drei sind zusammen fünf. Schau: Zwei Äpfel sind schon da. Drei Plätze sind noch leer. Wie viele fehlen bis fünf?",
        audioKey = "explain_numbers_decompose",
        visual = Visual.Partial("🍎", 2, 5)
    ),
    "numbers_pattern" to ActivityExplanation(
        title = "Muster",
        text = "Ein Muster wiederholt sich immer wieder. Rot, blau, rot, blau. Immer so weiter. Schau genau, was als Nächstes kommt.",
        audioKey = "explain_numbers_pattern",
        visual = Visual.Pattern(listOf("🔴", "🔵", "🔴", "🔵"))
    ),
    "numbers_groups" to ActivityExplanation(
        title = "Gleiche Gruppen",
        text = "Gleiche Gruppen haben in jeder Gruppe gleich viele Dinge. Drei Teller mit je zwei Äpfeln. Zwei, vier, sechs. Zusammen sind es sechs Äpfel.",
        audioKey = "explain_numbers_groups",
        visual = Visual.Groups("🍎", 3, 2)
    ),
    "letters_rhyme" to ActivityExplanation(
        title = "Reime",
        text = "Reime klingen am Ende gleich. Haus und Maus. Hase und Nase. Hör gut hin: Welches Wort klingt am Ende wie das andere?",
        audioKey = "explain_letters_rhyme",
        visual = Visual.Row(listOf("🐭", "🏠"), trailingQuestion = false)
    ),
    "letters_syllable" to ActivityExplanation(
        title = "Silben",
        text = "Silben sind die Teile eines Wortes. Du kannst sie klatschen. Sonne hat zwei Silben: Son, ne. Banane hat drei Silben: Ba, na, ne. Klatsche mit!",
        audioKey = "explain_letters_syllable",
        visual = Visual.Word("Sonne")
    ),
    "letters_initial" to ActivityExplanation(
        title = "Anlaute",
        text = "Der Anlaut ist der erste Laut eines Wortes. Maus beginnt mit dem Laut M, wie Mond. Hör auf den ersten Laut: Welches Bild klingt am Anfang wie Mond?",
        audioKey = "explain_letters_initial",
        visual = Visual.Picture("🐭")
    ),
    "letters_sound" to ActivityExplanation(
        title = "Buchstabe und Laut",
        text = "Jeder Buchstabe hat einen Laut. Das M klingt wie am Anfang von Maus. Der Buchstabe M und der Laut M gehören zusammen. Welcher Buchstabe beginnt das Wort?",
        audioKey = "explain_letters_sound",
        visual = Visual.Letter("M")
    ),
    "letters_match" to ActivityExplanation(
        title = "Groß und klein",
        text = "Große und kleine Buchstaben gehören zusammen. Das große M und das kleine m sind beide M. Sie sehen verschieden aus, klingen aber gleich.",
        audioKey = "explain_letters_match",
        visual = Visual.Letter("M")
    ),
    "thinking_pattern" to ActivityExplanation(
        title = "Muster fortsetzen",
        text = "Ein Muster wiederholt sich. Schau genau: Dreieck, Kreis, Dreieck, Kreis. Was kommt danach? Das Dreieck.",
        audioKey = "explain_thinking_pattern",
        visual = Visual.Pattern(listOf("🔺", "🔵", "🔺", "🔵"))
    ),
    "thinking_odd" to ActivityExplanation(
        title = "Was passt nicht?",
        text = "Drei Dinge gehören zusammen. Eines ist anders. Schau genau: Apfel, Banane und Traube sind Obst. Das Auto passt nicht dazu.",
        audioKey = "explain_thinking_odd",
        visual = Visual.Row(listOf("🍎", "🍌", "🍇", "🚗"), trailingQuestion = false)
    ),
    "thinking_memory" to ActivityExplanation(
        title = "Was fehlt?",
        text = "In einer Reihe wiederholt sich etwas. Schau, was sich wiederholt. Dann findest du das fehlende Ding. Apfel, Banane, Apfel. Was fehlt? Die Banane.",
        audioKey = "explain_thinking_memory",
        visual = Visual.Pattern(listOf("🍎", "🍌", "🍎", "❓"), trailingQuestion = false)
    ),
    "writing_strokes" to ActivityExplanation(
        title = "Mit dem Finger schreiben",
        text = "Setze deinen Finger auf den Punkt. Fahre langsam die Linie nach. Du kannst es immer wieder versuchen. Nimm dir Zeit.",
        audioKey = "explain_writing_strokes",
        visual = Visual.Letter("A")
    ),
    "writing_letters" to ActivityExplanation(
        title = "Buchstaben spuren",
        text = "Buchstaben bestehen aus Strichen. Spure jeden Strich einzeln. Setze deinen Finger auf den Punkt und fahre langsam nach. Der Buchstabe A hat drei Striche.",
        audioKey = "explain_writing_letters",
        visual = Visual.Letter("A")
    ),
    "writing_numbers" to ActivityExplanation(
        title = "Zahlen spuren",
        text = "Zahlen bestehen aus Strichen. Spure jeden Strich einzeln. Setze deinen Finger auf den Punkt und fahre langsam nach. Die Zahl Drei hat zwei Bögen.",
        audioKey = "explain_writing_numbers",
        visual = Visual.Letter("3")
    ),
    "writing_name" to ActivityExplanation(
        title = "Dein Name",
        text = "Dein Name ist Nori. Spure die Buchstaben N, O, R und I. Setze deinen Finger auf den Punkt und fahre langsam nach. Nimm dir Zeit.",
        audioKey = "explain_writing_name",
        visual = Visual.Word("Nori")
    )
)

fun explanationFor(activityId: String): ActivityExplanation =
    explanations[activityId] ?: error("Keine Erklärung für $activityId")
