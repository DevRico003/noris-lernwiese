# Lernwiese – private Android-Lernapp für Vorschulkinder

**Stand:** 16. Dezember 2026  
**Status:** V0.2 – freigegeben und als MVP umgesetzt; Umsetzungsstand siehe [README](../README.md)  
**Rahmen:** private Familien-App für Nori, offline, Android-Tablet, private Pokémon-/Pikachu-Welt, keine Veröffentlichung und kein Kita-Einsatz

> **Arbeitstitel:** „Lernwiese“; Nori reist mit **Pikachu** durch die Lernwelt. Die App bleibt privat – keine Veröffentlichung.  
> **Kurz gesagt:** Eine ruhige, audio-geführte Lernapp mit vier Bereichen – Zahlen, Laute/Buchstaben, Schreiben/Nachspuren, Denken/Merken –, einem geschützten Elternbereich und Codex-CLI-generierten Illustrationen. Kurze, abschließbare Runden, keine Werbung, keine Konten, keine Cloud. „1x1“ wird über Verstehen angebahnt, nicht über Tabellenabfragen.

---

## 0. Was du mit „passt“ freigibst

1. Das Zielbild: spielerische Vorschulbildung, keine digitale Schule, keine Diagnose.
2. Die vier Lernbereiche und die Scope-Grenze: Zahlen & Mengen, Laute & Buchstaben, Schreiben & Nachspuren, Denken & Merken. „Ich & Wir“ und Weltwissen kommen später.
3. Die 1x1-Entscheidung: gleiche Gruppen, Verteilen, Verdoppeln/Halbieren und Muster – **keine Einmaleins-Tabellen im Vorschul-MVP**.
4. Die Produktleitplanken: lokal-only, keine Laufzeit-KI, keine Werbung, keine Konten, keine Streaks; kurze, abschließbare Runden und ein **optionales** Zeitlimit (standardmäßig aus).
5. MVP-Umfang, Umsetzungsstufen und Abnahmekriterien in den Abschnitten 8–10.
6. Die noch offenen Rückfragen in Abschnitt 11.

Die Umsetzung beginnt erst nach deiner Freigabe. Zuerst entsteht dann ein Stilbogen mit Pikachu-Referenzblatt zur erneuten Freigabe, danach ein Vertical Slice zum Ausprobieren.

---

## 1. Ausgangspunkt: Was ein Vorschulkind in Deutschland wirklich braucht

Die KMK beschreibt in ihrer gemeinsamen Empfehlung zum Übergang vom Elementar- in den Primarbereich (März 2026) drei zentrale Bereiche: **sprachliche, mathematische sowie soziale und emotionale Kompetenzen**. Sie betont, dass diese Kompetenzen in Beziehungen, in Alltagshandlungen und in kindzentrierten, bildungsbereichsübergreifenden Situationen erworben werden – nicht durch isoliertes Abfragen. ([KMK/JFMK 2026, S. 2–10](https://www.kmk.org/fileadmin/Dateien/veroeffentlichungen_beschluesse/2026/2026_03_26-Uebergang-Elementar-Primarbereich.pdf))

Dazu kommen weitere wichtige Entwicklungsfelder: Feinmotorik und Graphomotorik, Ausdauer und Selbstregulation, Konzentration, Merkfähigkeit, räumliches Denken, Weltwissen, Bewegung, Gesundheit und ein sicherer Umgang mit Medien. Die aktuellen Bildungspläne von Bayern, Berlin und NRW nennen außerdem unter anderem Natur/Umwelt/Technik, ästhetische Bildung, Medienbildung und Werteorientierung. Die Grundschule knüpft an die im Elementarbereich gelegten Fähigkeiten an und führt erst dort schrittweise an systematischere Formen des schulischen Lernens heran. ([KMK, Grundschule/Primarbereich](https://www.kmk.org/bildungsministerkonferenz/vertiefende-bildungsinhalte/bildungswege-und-schulabschluesse/grundschule-primarbereich.html); [Rechercheanhang](research/paedagogik.md))

**Die ehrliche Konsequenz:** Ein Tablet kann davon nur einen Ausschnitt abbilden – vor allem das Üben von Lauten, Mengen, Mustern und Stiftwegen. Soziale Konflikte, Freundschaften, Anziehen, Hände waschen, Balancieren, Frust aushalten und echte Gespräche lernt kein Bildschirm. Die App ersetzt weder Kita noch Eltern noch Kinderarzt. Sie ist ein kleiner, gut gemachter Übungsbaustein und gibt dir Ideen für den Alltag.

### Leitplanken

- **Spielerisch, nicht schulisch:** keine Noten, keine Prozente fürs Kind, keine Zeitlimits, keine „Tests“.
- **Audio first:** Das Kind muss nicht lesen können, um zu verstehen, was zu tun ist. Jede Anweisung ist wiederholbar.
- **Fehler sind Hinweise:** Wir sagen nicht „falsch“, sondern zeigen einen nächsten Schritt. Nach zwei Versuchen wird die Hilfe größer, nicht der Druck.
- **Weniger ist mehr:** keine Endlosschleife, keine Werbung, keine In-App-Käufe, keine Konten, keine Cloud, keine Chat-Funktionen.
- **Selbstwirksamkeit statt Belohnungsjagd:** Das Kind wählt mit, sieht seinen Fortschritt wachsen und darf jederzeit aufhören, ohne etwas zu verlieren.
- **Das Tablet ist ein Baustein:** Am Ende jeder Einheit stehen ein, zwei konkrete Offline-Ideen für den Alltag.
- **Keine Diagnose:** Der Elternbereich beobachtet nur, was in der App passiert. Er sagt nichts über Schulreife, Intelligenz oder Entwicklungsstörungen.

---

## 2. Zielbild und Erfolg

**Leitsatz:** *Eine ruhige Lernwiese, auf der Nori mit Pikachu in kurzen Missionen Mengen, Laute und Stiftwege entdeckt – und Erwachsene verstehen, was als Nächstes im Alltag hilft.*

Erfolg heißt **nicht** „möglichst viele Minuten in der App“. Erfolg heißt:

- Das Kind kann etwas Neues und zeigt es vielleicht auch außerhalb der App („Ich zähle die Teller!“).
- Es traut sich an eine Aufgabe, die es noch nicht sicher kann, und bleibt ohne Druck dran.
- Es kann eine Sitzung beenden, ohne dass die App weiterlockt.
- Du verstehst im Elternbereich, was gerade sitzt, was in Übung ist und was du gemeinsam mit dem Kind ausprobieren könntest.
- Die App ist ruhig, verlässlich, offline und ohne Nebenwirkungen wie Werbung oder Belohnungszwang.

### Nicht-Ziele

Kein Lesekurs, kein Schreiblehrgang, kein Einmaleins-Trainer, kein Schulreife-Check, keine Diagnostik, kein KI-Chat, keine Kita-Gruppenverwaltung, keine Lernplattform, kein Ersatz für draußen, Bewegung oder Gespräche.

---

## 3. Inhalt und Kompetenzmodell

### 3.1 „1x1“: verstehen statt abfragen

Wenn du „1x1“ sagst, meinst du vermutlich die kleinen Einmaleins-Reihen („7 mal 8“). Die gehören in die Grundschule. Die von uns geprüften Länderpläne (Bayern, Berlin, NRW) führen das kleine Einmaleins nicht als Vorschulziel; die KMK nennt Multiplikation und Division als Inhaltsbereich, der auch im Elementarbereich über konkrete Erfahrungen angebahnt werden kann – aber nicht als auswendig gelernte Tabellen. ([KMK/JFMK 2026, S. 10](https://www.kmk.org/fileadmin/Dateien/veroeffentlichungen_beschluesse/2026/2026_03_26-Uebergang-Elementar-Primarbereich.pdf); [Rechercheanhang](research/paedagogik.md))

Für die Vorschule ist die sinnvolle Vorstufe:

- gleiche Gruppen bilden („4 Tüten mit je 2 Äpfeln“),
- fair verteilen („12 Stück für 3 Kinder“),
- verdoppeln und halbieren,
- wiederholte Mengen beschreiben („3 mal 2“),
- Muster und Reihen erkennen und fortsetzen,
- in 2er-, 5er- und 10er-Schritten zählen,
- Mengen strukturieren (Fünfer-/Zehnerbild, Würfelbilder).

Die App macht daraus kurze, konkrete Aufgaben mit Bildern und Sprache – **keine „7×8“-Abfrage**. Wenn du Tabellen möchtest, wäre das ein separater „Schulstart“-Modus, nicht Teil des Vorschul-MVPs. Meine Empfehlung: jetzt nicht.

### 3.2 Laute, Buchstaben und Nachspuren

Sprachliche Bildung im Elementarbereich ist alltagsintegriert. Die KMK nennt unter anderem **phonetisch-phonologische Bewusstheit, Wortbewusstheit, Wortschatz und schriftsprachliche Kompetenzen** als Bereiche, die Kinder im Elementarbereich anbahnen. ([KMK/JFMK 2026, S. 8](https://www.kmk.org/fileadmin/Dateien/veroeffentlichungen_beschluesse/2026/2026_03_26-Uebergang-Elementar-Primarbereich.pdf))

Für die App heißt das:

- **Erst hören, dann sehen, dann schreiben:** Reim, Silbe, Anlaut und Laut; danach die Buchstabenform; danach die Spur.
- **Buchstabe = Laut, nicht Name:** Wir üben /m/ wie in „Maus“, nicht „em“. Der Buchstabenname kommt später.
- **Druckbuchstaben, keine verbundene Schreibschrift.** Die genaue Form und Strichfolge legen wir mit einer Kita- oder Grundschulfachkraft fest. Wir leiten sie nicht aus einer beliebigen Schriftart ab und lassen sie nicht vom Bildgenerator zeichnen.
- **Große Formen, wenig Text.** Buchstaben werden auf einem großen, ruhigen Schreibfeld nachgespurt – erst mit Demo, dann mit Geisterlinie, dann mit Startpunkt, dann frei.
- **Der eigene Name** ist ein starkes Motiv. Wir können ihn lokal als eigene Spur aufnehmen, wenn du das möchtest. Der Name verlässt das Tablet nicht.
- **Nachspuren ist ein Baustein, nicht das Ziel:** Jede Buchstabenmission verbindet Form, Laut und eine kleine Anwendung (etwas mit /m/ finden, den Namen schreiben, eine Linie weiterführen).

Im MVP: alle 26 Grundbuchstaben plus Ä, Ö, Ü und ß als Spurpfad, Aktivitäten für zwölf häufige Buchstaben plus die Buchstaben im Namen des Kindes. Keine Lesetexte, keine Diktate, kein Lesetempo.

### 3.3 Die vier MVP-Bereiche

| Bereich | Was das Kind übt | Beispielmission | Bewusst nicht im MVP |
|---|---|---|---|
| **Zahlen & Mengen** | Mengen bis 10 erfassen und vergleichen, zählen, Zahl–Menge–Zahlwort verbinden, bis 10 zerlegen, Muster und Reihen, Formen und Raumlage, Größen vergleichen; Brücke zum 1x1 | „Füttere die fünf Hasen. Wie viele Möhren bekommt jeder?“ / „Welche Reihe wächst immer um zwei?“ | Einmaleins abfragen, Zahlenraum über 20, schriftliche Rechenverfahren, Zeitdruck |
| **Laute & Buchstaben** | Hörverstehen, Reime, Silben, Anlaute, Buchstabe–Laut, Buchstaben in Wörtern erkennen, eigener Name | „Welches Bild beginnt mit /m/?“ / „Zähle die Silben von Sonne.“ | Lesetexte, Lesegeschwindigkeit, Diktate, alle Buchstaben gleichzeitig |
| **Schreiben & Spuren** | Grundstriche (senkrecht, waagerecht, diagonal, Bogen, Kreis, Welle, Zickzack), Start und Richtung, Buchstaben und Zahlen nachspuren, Name, freies Malen im Sandkasten | „Spure das M: erst der Strich, dann die Bögen.“ | verbundene Schreibschrift, Schönschrift, Tempo, pixelgenaue Treffer |
| **Denken & Merken** | Muster erkennen, kategorisieren, Raumlage, Merkfähigkeit, einfache Regeln und Sequenzen | „Was fehlt?“ / „Ordne nach Größe.“ | IQ-Test, Konzentrationsdiagnostik, Prozentwerte |

**Denken & Merken** läuft nicht als eigener Frontalunterricht, sondern ist in die anderen Bereiche eingebettet und bekommt einen kleinen eigenen Pfad mit kurzen Spielen. So bleibt der Alltag abwechslungsreich, ohne dass die App zu einem Sammelsurium wird.

### 3.4 Weitere Bereiche – bewusst für später

- **Ich & Wir:** Gefühle erkennen und benennen, sich beruhigen, abwechseln, um Hilfe bitten, Regeln aushandeln, Körpergrenzen. Das braucht eine fachliche Prüfung und kindgerechte Geschichten, keine Quizfragen. Deshalb nicht im MVP.
- **Weltwissen & Alltag:** Jahreszeiten, Tiere, Pflanzen, Körper, Verkehr, Notruf, Mediennutzung. Hoher Anspruch an Richtigkeit und regionale Unterschiede; später mit Fachprüfung.
- **Sprachen und Deutsch als Zweitsprache:** Bild-Wort-Audio, Wertschätzung der Familiensprachen. Im MVP ist die App bildstark; Deutsch ist Standard. Ob weitere Familiensprachen von Anfang an dazukommen, klären wir in R1. Falls ja: nur mit menschlicher Aufnahme und Prüfung, nicht per Maschinenübersetzung.
- **Bewegung & Selbstständigkeit:** bleibt offline. Die App gibt höchstens Impulse („Hüpf fünfmal“), zählt aber keine Bewegung und keine Alltagsfähigkeiten.

### 3.5 Wie Lernen in der App funktioniert

Hinter jedem Angebot steht ein **Kompetenzgraph**: Jede Fähigkeit hat Voraussetzungen und höchstens drei sichtbare Stufen.

- **Neu:** noch nicht eingeführt.
- **In Übung:** eingeführt, braucht noch Hilfe.
- **Sicher:** klappt ohne Hilfe in mindestens zwei Sitzungen an verschiedenen Tagen.

„Sicher“ hängt nicht von Tempo oder Perfektion ab. Wer einen Buchstaben mit einer kleinen Abweichung spurt, hat ihn trotzdem geschrieben. Nach zwei Fehlversuchen gibt es eine größere Hilfe; nach drei wechseln wir die Aufgabe oder machen eine Pause. Wiederholungen sind zeitlich gestreut (z. B. nach 1, 3 und 7 Tagen). Die App wählt ungefähr 70 % Sicheres, 25 % Neues und 5 % freie Wahl – kein starres Programm.

Evidenz aus der Forschung spricht dafür, dass gut gestaltete Lern-Apps frühe Literacy- und Mathefähigkeiten unterstützen können, die Effekte aber stark von Inhalt und Messung abhängen. Gemeinsame Nutzung mit Erwachsenen ist mit einem kleinen positiven Effekt verbunden. ([Kim et al. 2021](https://doi.org/10.1177/23328584211004183); [Taylor et al. 2024](https://doi.org/10.1016/j.edurev.2024.100614)) Daraus folgen keine Wunder, aber eine klare Designpflicht: konkrete Inhalte, kurze Übung, Feedback, Alltagsbezug.

---

## 4. Erlebnis, Gamification und Nachspuren

### Die Lernwiese

Nori landet als Trainer:in mit Pikachu auf einer überschaubaren Insel mit vier Orten:

- **Zahlenhügel** – zählen, vergleichen, zerlegen, Muster.
- **Lautewald** – hören, reimen, Anlaute, Buchstaben.
- **Sandkasten** – Grundstriche, Buchstaben, Zahlen, eigener Name.
- **Denkpfad** – merken, sortieren, räumlich denken.

Die Begleitfigur ist **Pikachu**, Noris Lieblingsfigur. Pikachu macht etwas vor, macht selbst Fehler und freut sich mit. Die Anweisungen spricht eine warme Erwachsenenstimme. Pikachu ist kein Chatbot und spricht nicht mit dem Kind. Die Welt ist eine private Pokémon-/Pikachu-Welt für Nori; sie wird nicht veröffentlicht.

### Eine Sitzung

| Schritt | Dauer | Was passiert |
|---|---|---|
| Ankommen | ca. 1 Min. | Nori und Pikachu begrüßen sich; „Heute passt“ mit drei Empfehlungen; Nori darf auch selbst einen Ort wählen. |
| Missionen | ca. 6–10 Min. | Zwei bis drei kurze Aufgaben. Audio, Bild, eine aktive Handlung, sofortiges Feedback. |
| Abschluss | ca. 1 Min. | Die Abenteuerkarte zeigt, was heute geübt wurde; ein konkreter Satz wie „Du hast heute fünf Perlen gezählt“; keine Prozentzahl. |
| Pause | – | Ruhiger Abschiedsbildschirm. Danach ist Schluss; kein „Noch eine Runde?“ und kein Autoplay. |

**Runden statt Zeitdruck:** Eine Runde besteht aus zwei bis drei Missionen und endet mit einem ruhigen Abschluss. Danach entscheidet Nori, ob es eine neue Runde startet. Es gibt kein automatisches Ende und keinen Countdown; ein Zeitlimit kann im Elternbereich optional gesetzt werden (Standard: aus). Die BZgA nennt für 3- bis 5-Jährige insgesamt höchstens 30 Minuten Bildschirmmedien pro Tag als Orientierung; die WHO nennt für 2- bis 4-Jährige höchstens eine Stunde, weniger ist besser. Die App drängt nicht zur Verlängerung und ersetzt diese Familienentscheidung nicht. ([BZgA: Medienumgang 3–6 Jahre](https://www.kindergesundheit-info.de/fileadmin/user_upload/kindergesundheit-info.de/Download/Medienumgang/Medienumgang-3-6-Jahre_BZgA_kindergesundheit-info.pdf); [WHO-Leitlinien 2019](https://www.who.int/news-room/detail/24-04-2019-to-grow-up-healthy-children-need-to-sit-less-and-play-more))

### Gamification: Spielwelt statt Belohnungsautomat

Die Forschung zu Gamification im Vorschulalter ist heterogen und noch dünn; viele Studien sind klein und kurz. Erwartete materielle Belohnungen können die intrinsische Motivation sogar senken, während konkrete positive Rückmeldung sie eher stützt. ([Deci, Koestner & Ryan 1999](https://pubmed.ncbi.nlm.nih.gov/10589297/); [Systematischer Review 2026](https://www.mdpi.com/2073-431X/15/7/464)) Deshalb ist die Spielwelt die Gamification – nicht ein Münzsystem.

**Abenteuerkarte und Abzeichen sind ein Kompetenzbild, kein Belohnungsladen:** Jede Kompetenz, die geübt oder sicher beherrscht wird, erscheint als Abzeichen auf Noris Karte. Nichts verfällt, nichts ist zufällig, und es gibt keine Münzen, Truhen oder Tauschwerte. Pikachu reagiert auf das, was Nori getan hat – ohne neue Gegenstände als Belohnung.

**Was wir vermeiden:**

- keine Streaks, Serien oder „Du warst 3 Tage nicht da“,
- keine Herzen, Leben, Zeitbalken oder Bestenlisten,
- keine Lootboxen, Seltenheitsstufen, Glücksrad, Münzen oder „nur noch heute“-Angebote,
- keine Werbung, keine In-App-Käufe, keine externen Links,
- keine Push-Nachrichten an das Kind,
- kein rotes Kreuz und kein „Falsch!“,
- keine Endlosschleife und keine Belohnung für bloßes Dranbleiben.

**Was wir gezielt fördern:** Ausprobieren, Hilfe holen, eine Aufgabe zu Ende bringen, etwas Neues wagen, Pause machen. Rückmeldung ist konkret („Du hast alle fünf Äpfel verteilt“) statt pauschal („Super gemacht!“).

### Nachspuren im Detail

1. **Schau zu:** Eine ruhige Animation zeigt die Bewegung, die Stimme sagt Startpunkt und Richtung.
2. **Fahr mit:** Geisterlinie und Startpunkt; Nori fährt mit dem Finger nach.
3. **Jetzt du:** Die Linie wird blass; nur der Startpunkt bleibt.
4. **Bei Bedarf:** noch einmal die Demo, dann nur ein Teilstück, dann ein anderer Buchstabe oder eine Pause. Nie „Du hast es nicht geschafft“.
5. **Frei:** Im Sandkasten darf das Kind ohne Bewertung schreiben und malen.

**Rückmeldung statt Note:** Intern prüfen wir, ob die Sollspur überwiegend bedeckt ist, ob Start und Richtung ungefähr stimmen und ob die Reihenfolge der Striche passt. Nori sieht keine Punkte, Prozente oder Note; die Analyse steuert nur, wann es mehr Hilfe bekommt. Wir bewerten nicht Pixelgenauigkeit, Schönheit oder Geschwindigkeit. Nori schreibt mit dem Finger; ein Stift ist nicht nötig. Die Toleranz ist auf Finger ausgelegt, nicht auf Stiftdruck oder Neigung.

**Papier bleibt Leitmedium:** Eine Studie mit 145 Vorschulkindern fand beim Buchstabenlernen keinen Vorteil von Tablet-Stift gegenüber Papier und Bleistift. Die App verspricht deshalb keine bessere Handschrift; sie ist eine freiwillige zusätzliche Übungsform, kein Ersatz für Kneten, Schneiden, Malen und Schreiben auf Papier. ([Lies et al. 2019](https://doi.org/10.3389/fpsyg.2019.03054)) Für die Wirksamkeit eines konkreten Nachspur- oder Stiftfeedback-Moduls gibt es noch keine belastbare Evidenz; wir behandeln es als Baustein, nicht als Heilversprechen.

### Barrierefreiheit von Anfang an

- Touchziele mindestens 64 dp, große Abstände, keine Doppeltipp-Gesten.
- Keine Information nur über Farbe; Form, Ton und Text für Erwachsene ergänzen.
- Keine Blitze, keine hektischen Animationen; „Bewegung reduzieren“ wird respektiert.
- Audio jederzeit wiederholbar, Lautstärke separat regelbar, keine lauten Fanfaren.
- Keine Zeitlimits pro Aufgabe; ein optionales Gesamtlimit ist ein Familienrahmen. Aufgaben können unterbrochen und später fortgesetzt werden.
- Für den Elternbereich: TalkBack-Beschriftungen, große Schrift, hoher Kontrast.

---

## 5. Elternbereich

Der Elternbereich ist kein zweiter Kindermodus, sondern ein ruhiger Beobachtungsort. Zugang über eine **Erwachsenen-Geste plus PIN** (z. B. drei Sekunden halten und PIN); optional Biometrie. Zusätzlich empfehle ich, auf dem Tablet die Android-Bildschirmfixierung zu aktivieren. Das ist kein Schutz gegen entschlossene Erwachsene, sondern eine Hürde für neugierige Kinderhände. Eine echte Kiosk-Sperre (Lock Task Mode) ginge nur mit einer Device-Owner-Einrichtung; das ist für den MVP optional und keine Voraussetzung.

### Was du siehst

- **„Was gerade klappt“** – z. B. „Nori zählt Mengen bis 5 sicher; bei 8 noch die Zählhilfe.“
- **„In Übung“** – z. B. „Buchstabenlaute: M, A, L sicher; S ist neu.“
- **„Nächste Schritte“** – eine kleine App-Empfehlung und zwei Alltagsideen: „Zählt beim Frühstück die Teller“; „Sucht Dinge, die mit /m/ beginnen“.
- **Verlauf** – wann was geübt wurde, ohne Rangliste und ohne Altersnorm.
- **Nutzungsdauer** – wie lange Nori in den letzten Tagen in der App war; als Information, nicht als Ziel.
- **Einstellungen** – Name/Avatar (Name optional), Alterband, optionales Zeitlimit (Standard: aus), Lautstärke, Handpräferenz, Bericht exportieren, Profil löschen.

**Sprache:** kurz, konkret, ohne Fachjargon. Keine „Prozent richtig“, keine „Schulreife: 72 %“, kein „Defizit“, kein Vergleich mit anderen Kindern.

**Was der Bereich ausdrücklich nicht kann:** Er erkennt keine Hör-, Sprach-, Seh- oder Entwicklungsstörung und ersetzt keine Beratung. Die KMK betont, dass Entwicklungsbeobachtung und -dokumentation qualifizierte Fachkräfte und geeignete Verfahren brauchen. ([KMK/JFMK 2026, S. 4](https://www.kmk.org/fileadmin/Dateien/veroeffentlichungen_beschluesse/2026/2026_03_26-Uebergang-Elementar-Primarbereich.pdf)) Die App sieht nur, was im Spiel passiert.

**Daten:** Alles bleibt auf dem Tablet. Kein Konto, kein Server, keine Cloud, kein Analytics-SDK, keine Werbe-ID. Export als PDF oder JSON über die Android-Teilen-Funktion, wenn du es möchtest. „Alles löschen“ entfernt Profil und Verlauf. Android-Auto-Backup für die App wird ausgeschaltet. Der Name des Kindes ist optional und nur für die Namensspur nötig.

**Kein Druck:** Keine Benachrichtigungen an Nori, keine „Nori hat heute noch nicht geübt“-Meldungen. Hinweise erscheinen nur, wenn du den Elternbereich öffnest.

---

## 6. Technische Umsetzung

### Stack und Architektur

- **Nativ:** Kotlin, Jetpack Compose, Material 3; ein App-Modul mit klaren Paketen (`ui`, `domain`, `data`, `content`, `tracing`). Keine Kreuzplattform, kein Webview.
- **Geräte:** Android-Tablet, 8–11 Zoll; `minSdk` 26 (Android 8), `compileSdk`/`targetSdk` 36 (Android 16). Wenn dein Zielgerät älter ist, prüfen wir das vor Baustein 1. Das Layout richtet sich nach der verfügbaren Fensterbreite (kompakt, mittel, erweitert) und funktioniert in Quer- und Hochformat; ein festes „nur quer“ ist mit targetSdk 36 auf großen Displays ohnehin nicht mehr verlässlich.
- **Lokal:** Room für Lernstände und Sitzungen, DataStore für Einstellungen, JSON-Assets für Inhalte, Media3 für Audio. Kein Backend.
- **Berechtigungen:** keine INTERNET-Berechtigung im Manifest, kein Standort, keine Kamera, kein Mikrofon. Das ist ein Testkriterium, kein Vorsatz.
- **Schrift/Farbe:** Design-Tokens als Compose-Theme; Illustrationen als WebP, Icons und Schreibspuren als Vektor. Keine riesigen Hintergrundbilder.
- **Fingereingabe:** Jetpack Ink API 1.0.0 für Erfassung und Darstellung der Striche (`StrokeInputBatch`, `InProgressStrokes`, `CanvasStrokeRenderer`); für Sonderfälle rohe `MotionEvent`-Punkte inklusive historischer Punkte. Finger ist der Standard; Stift wäre optional und wird nicht vorausgesetzt. Die API liefert Position und Zeit, optional auch Druck und Neigung; für Speichern und Wiedergabe braucht es kein ML-Modell. Ein Recognition-Modul ist nicht Teil der Ink API und wird auch nicht versprochen.
- **Audio:** menschliche, ruhige erwachsene Stimme; im Prototyp darf eine System-TTS als Platzhalter laufen, im fertigen MVP keine Platzhalter. Etwa 100–140 kurze Sätze sind realistisch.
- **Installation:** signiertes Release-APK für dein Tablet; Installation per Kabel (`adb install`) oder Datei. Kein Play-Store-Release. Updates spielst du bewusst ein.
- **Tests:** Unit-Tests für Lernlogik und Spurvergleich; Compose-UI-Tests für Navigation, Eltern-Gate, Sitzungsende; synthetische gute/schlechte Striche als Fixtures; ein Lauf auf dem echten Zielgerät. Kein Crash-Reporting, keine Telemetrie.

### Der Spurvergleich

Die Schriftspur wird als geordnete Liste von Strichen gespeichert: normalisierte Punkte, Startpunkt, Richtung, Reihenfolge. Die Eingabe wird geglättet, auf gleiche Bogenlänge resampelt und mit der Sollspur verglichen (z. B. Dynamic Time Warping plus Abdeckung und Start-/Richtungstoleranz). Es gibt keine Handschrifterkennung und kein ML-Modell. Die Toleranz ist auf Fingereingabe ausgelegt. Rohstriche werden standardmäßig nicht dauerhaft gespeichert; nur zusammengefasste Werte (Abdeckung, Reihenfolge, Hilfestufe) fließen in den Lernstand. Das schützt die Privatsphäre und reicht für den Elternbericht. Wenn wir die Zeichnung selbst als Datei sichern, dann als versionierte Strichquelle (Ink Storage/Proto), nicht als großen Blob in der Lernstandsdatenbank.

### Inhaltliche Struktur

Jede Aktivität ist ein kleines, versioniertes JSON-Objekt mit: ID, Kompetenzen, Aufgabentyp, Audio-Prompt, Bildreferenzen, Antwortlogik, Hilfestufen und Feedback. Ein JSON-Schema und ein Content-Lint prüfen beim Build, ob Audio, Bilder und Kompetenzen vollständig sind. Neue Inhalte lassen sich so ergänzen, ohne die App-Logik anzufassen. Die Inhalte werden vor dem Einbau pädagogisch gelesen; Codex darf Texte vorschlagen, aber nicht allein freigeben.

### MVP-Schnitt

- **Ein Kind** (Mehrkindprofile später).
- **Vier Bereiche**, ca. **24 Kompetenzen** und **45–50 kurze Aktivitäten**.
- **Zahlen:** 0–10 zählen und Mengen erfassen, zerlegen bis 10, Muster, 4 Aufgaben zur 1x1-Brücke.
- **Buchstaben:** alle 26 Grundbuchstaben plus Ä, Ö, Ü und ß als Spurpfad; Aktivitäten für zwölf häufige Buchstaben plus die Buchstaben im Namen deines Kindes.
- **Schreiben:** 8–10 Grundstriche, Zahlen 0–9, Buchstaben, eigener Name, freier Sandkasten.
- **Elternbereich:** Dashboard, Bericht, Export, Zeitlimit, PIN-Gate, Löschen.
- **Nicht im MVP:** „Ich & Wir“, Weltwissen, weitere Sprachfassungen jenseits der in R1 geklärten Sprache(n), Cloud, Mehrkindprofile, Kita-Modus, Sprachaufnahme, KI-Chat.

---

## 7. Design und Assets mit Codex CLI

**Lokal geprüft am 16.12.2026:** Codex CLI 0.169.0 ist installiert und über ChatGPT eingeloggt; das Feature `image_generation` ist aktiv, und der lokale `imagegen`-Skill ist vorhanden. Es wurden **noch keine** finalen Assets erzeugt. Die offizielle Codex-Doku nennt `$imagegen` für die CLI. In der lokalen, nicht-generierenden Prompt-Ausgabe von `codex exec` tauchte das Bildwerkzeug allerdings nicht auf; ob die eingebaute Generierung in diesem Headless-Kontext verfügbar ist, ist deshalb **noch nicht bestätigt**. Das klären wir mit einem kontrollierten Test, bevor wir eine Batch-Pipeline darauf stützen.

Codex CLI übernimmt die Rolle des Design- und Asset-Produzenten – nicht die pädagogische Freigabe und nicht die endgültige Auswahl. Der Ablauf:

1. **Brief und Stilbibel.** Codex erzeugt aus diesem Plan eine kurze Design-Briefing-Datei, eine Stilbibel (Farben, Formen, Linien, Figurenregeln, Licht, Bildaufbau, Do/Don’t) und Design-Tokens. Du gibst die Richtung frei.
2. **Referenzblatt.** Zuerst entsteht ein Charakterblatt von Pikachu mit drei Posen und drei Gesichtsausdrücken, dazu ein Ortsbild und ein Icon-Blatt. Dieses Referenzblatt ist die visuelle Quelle für alle weiteren Bilder.
3. **Prompt-Bibliothek.** Für jedes Asset gibt es einen strukturierten Prompt (Verwendungszweck, Motiv, Bildausschnitt, Stil, Palette, negative Constraints). Die Prompts werden versioniert; es gibt einen Herkunftsnachweis pro Datei.
4. **Bildgenerierung.** Codex CLI nutzt die Bildgenerierung für Illustrationen, Hintergründe und Figuren. Für Transparenz wird sie direkt angefordert; falls das nicht sauber klappt, wird freigestellt und geprüft. Keine echten Kinder, keine Fotos, keine weiteren Markenfiguren außer Pikachu, keine bekannten Filmstile, keine Texte im Bild.
5. **Code-native Assets.** UI, Icons, Schreibspuren, Buchstabenformen und Animationen entstehen als Compose, SVG oder VectorDrawable – nicht als KI-Bild. Buchstaben und Strichfolgen kommen aus einer fachlich geprüften Grundschrift-Vorlage.
6. **QA und Integration.** Jedes Bild wird auf Textartefakte, gruselige Details, Stereotype, Palette, Transparenz, Dateigröße und fehlende Alt-Texte geprüft. Erst dann landet es im Asset-Ordner.

**Werkzeugweg und Fallback:** Der erste Test ist ein einzelnes Pikachu-Referenzblatt. Wenn `codex exec` die eingebaute Bildgenerierung nicht anbietet, nutzen wir den interaktiven Codex-CLI-Lauf (weiterhin Codex CLI) oder – nur nach deiner Zustimmung – den im `imagegen`-Skill vorgesehenen CLI-Fallback über die OpenAI-Bild-API. Dafür fehlt aktuell ein `OPENAI_API_KEY`; ohne Key gibt es keinen stillen Wechsel. Wenn beides nicht sauber klappt, können wir die ersten Stilbilder als code-native SVG/Compose-Illustrationen bauen und die Rastergenerierung später nachziehen. Die Entscheidung fällt nach dem Test, nicht vorher.

**Pikachu und der Bildgenerator:** Wir versuchen zuerst, Pikachu direkt mit Codex CLI zu erzeugen. Wenn der Bildgenerator die geschützte Figur ablehnt oder nicht konsistent hinbekommt, zeigen wir dir zwei Wege: (a) Pikachu als code-native SVG selbst zeichnen oder (b) eine eigene gelbe Funkenmaus als Begleiter entwerfen, die Pikachu nur inspiriert. Wir tauschen die Lieblingsfigur nicht ohne deine Entscheidung aus. Die App bleibt in jedem Fall privat und wird nicht weitergegeben.

**Vorschlag für die Struktur:**

```
design/
  brief.md
  styleguide.md
  tokens.json
  prompts/
  reference/
  qa/
assets/
  illustrations/
  tracing/
  audio/
```

**Wichtig:** Die Bildgenerierung ist gut für Stimmung, Figuren und Illustrationen. Sie ist nicht gut für korrekte Buchstabenformen, Strichfolgen, UI-Text oder exakte Beschriftungen. Deshalb bleiben diese Dinge Code und pädagogische Handarbeit.

**Erster konkreter Test nach Freigabe:** ein Pikachu-Referenzblatt plus ein Ortsbild. Wenn dir der Stil nicht gefällt, ändern wir die Stilbibel, bevor wir 30 weitere Bilder erzeugen. So vermeiden wir einen teuren Batch in die falsche Richtung.

---

## 8. Umsetzungsplan

Die Zeitangaben sind grobe Spannen für eine Person mit KI-Unterstützung, kein Terminversprechen. Deine Freigaben und ein kurzer Test mit dem Kind sind eingeplant.

| Stufe | Inhalt | Ergebnis / Freigabepunkt | Grobe Dauer |
|---|---|---|---|
| **0. Entscheidung & Stil** | Offene Rückfragen klären, Zielgerät prüfen, pädagogische Fachkraft für 60–90 Minuten einbeziehen, Stilbibel und Pikachu-Referenzblatt mit Codex CLI erzeugen | Du gibst Stil und Charakter frei | 2–4 Tage |
| **1. Vertical Slice** | Ein Zahlenpfad, eine Laut-/Buchstabenmission, ein Nachspur-Erlebnis, lokaler Lernstand, PIN-Gate, Sitzungsende, ein kleiner Elternbericht; 2–3 Testbilder | Du probierst es mit dem Kind aus; Technik und Gefühl stimmen | 1–2 Wochen |
| **2. MVP-Inhalt** | Vier Bereiche, ca. 24 Kompetenzen und 45–50 Aktivitäten, alle Spuren, Audio, vollständiger Elternbereich, Export, Barrierefreiheit, Tests | MVP-APK auf deinem Tablet | 2–4 Wochen |
| **3. Feinschliff & Test** | Beobachtung mit dem Kind, Fehlerbehebung, Leistung, Kontrast, Lautstärke, Installationsanleitung; Stil- und Asset-QA | Von dir abgenommene Version 1.0 | 1–2 Wochen |

**Danach (R2):** „Ich & Wir“, Weltwissen, weitere Sprachfassungen (abhängig von R1), Mehrkindprofile, Kita-Modus, Cloud-Backup – jeweils nur, wenn der MVP im Alltag wirklich taugt.

**Fachliche Prüfung:** Vor dem Inhaltsteil brauchen wir eine kurze Runde mit einer Kita-Fachkraft oder Grundschullehrkraft (Buchstabenformen, Strichfolgen, Reihenfolge, Zahlenumfang). Das ist kein bürokratischer Schritt, sondern verhindert, dass wir dem Kind etwas Falsches beibringen. Falls du jemanden kennst: gut. Sonst suchen wir jemanden.

---

## 9. Abnahmekriterien

Die App gilt für mich erst als fertig, wenn:

1. Das Kind nach einer kurzen Erklärung eine Mission ohne Lesen starten kann und jederzeit pausieren darf.
2. Das Nachspuren sich direkt anfühlt, auf dem Zielgerät flüssig läuft und bei plausiblen Abweichungen nicht „falsch“ meldet.
3. Jede Runde hat einen ruhigen Abschluss; kein Autoplay, keine Endlosschleife. Ein optionales Zeitlimit greift nur, wenn du es im Elternbereich aktivierst.
4. Der Elternbereich hinter dem Gate liegt, verständlich ist, keine Ranglisten oder Diagnosen zeigt und die Grenzen der Beobachtung nennt.
5. Die App im Flugmodus vollständig funktioniert und keine Internet-Berechtigung verlangt; „Alles löschen“ entfernt die lokalen Daten.
6. Alle Inhalte Audio haben und pädagogisch gelesen sind; keine Platzhalter-TTS in der finalen Version.
7. Die App auf dem Zielgerät installiert ist, 30 Minuten ohne Absturz läuft und die wichtigsten Abläufe getestet sind.
8. Stilbibel und Charakterblatt sind von dir freigegeben; die Herkunft der Codex-Assets ist dokumentiert.

---

## 10. Risiken und Gegenmaßnahmen

| Risiko | Gegenmaßnahme |
|---|---|
| Die App fühlt sich wie Schule an | Kurze Missionen, Audio, keine Noten, keine Zeitlimits, keine Tests; Inhalte mit Fachkraft prüfen |
| Nachspuren wird zu streng bewertet | Toleranter Vergleich, keine Pixelgenauigkeit, Hilfe statt Strafe, gute/schlechte Striche als Testfälle |
| Belohnungen erzeugen Druck | Keine Streaks, keine Zufallsbelohnungen, kein Verfall, Pause ist immer in Ordnung |
| KI-Bilder wirken unheimlich oder uneinheitlich | Referenzblatt zuerst, Stilbibel, kleine Batches, menschliche QA; keine KI-Buchstaben |
| Zu viel Umfang, zu wenig Tiefe | MVP-Grenze; R2 nur nach Alltagstest; ein Bereich wird erst gut, dann kommt der nächste |
| Eltern lesen zu viel in den Bericht hinein | Konkrete Beobachtungen statt Prozentwerte; Disclaimer; keine Schulreife-Aussage |
| Kind verliert die Lust | Themen und Figuren mit dem Kind abstimmen; kurze Sitzungen; freie Wahl innerhalb der Lernwiese |
| Audioaufwand unterschätzt | Wiederverwendbare Sätze, klare Sprechtexte, TTS nur als Platzhalter, Aufnahme als eigener Arbeitsblock |
| Altes Tablet oder Ruckeln | Zielgerät vor Stufe 1 prüfen; fingerfreundliche, große Flächen; Leistungstest mit echten Eingaben |

---

## 11. Entscheidungsstand und offene Rückfragen

### Deine Antworten aus Runde 1 (16.12.2026)

| Frage | Entscheidung | Folge im Plan |
|---|---|---|
| **Q1 – 1x1** | nach Empfehlung: Verständnis statt Tabellen | Gleiche Gruppen, Verteilen, Verdoppeln/Halbieren, Muster; keine Einmaleins-Abfrage. |
| **Q2 – Persönlich** | für Nori; Pokémon, Lieblingsfigur Pikachu | Private Nori-Pokéwelt mit Pikachu; keine Mehrkind- oder Kita-Architektur, keine Weitergabe. |
| **Q3 – Daten** | nach Empfehlung: lokal-only | Kein Konto, keine Cloud; Export als PDF/JSON möglich. |
| **Q4 – KI** | nach Empfehlung: keine Laufzeit-KI | Codex CLI nur beim Bauen; im Kindermodus kein Chat, kein Mikrofon. |
| **Q5 – Ende** | **nein** | Kein automatisches Zeitende. Eine Runde endet natürlich; ein Zeitlimit ist optional und standardmäßig aus. |
| **Q6 – Sprachen** | **nein** | Noch zu klären: Deutsch-only oder Mehrsprachigkeit von Anfang an? |
| **Q7 – Erfolg** | nach Empfehlung: Kompetenz statt Nutzungsdauer | Fortschritt wird an beobachtbarem Können und Selbstständigkeit gemessen. |
| **Q8 – Eingabe** | kein Stift, Fingerbedienung | Finger ist der Standard; Stift wird nicht vorausgesetzt. Nori ist als Name gesetzt. |

### Offene Rückfragen – Runde 2

❓ **R1 – Q6 präzisieren:** Meinst du mit „nein“ (a) Deutsch reicht, keine weiteren Sprachen – oder (b) Mehrsprachigkeit soll von Anfang an dabei sein? Wenn (b): Welche Sprachen hört Nori zu Hause?  
➡️ **Mein Vorschlag:** Deutsch plus die Familiensprache(n), die Nori tatsächlich hört – keine Maschinenübersetzung, sondern menschliche Aufnahmen.

❓ **R2 – Q5 präzisieren:** Kein automatisches Ende – soll ich trotzdem ein **optionales** Zeitlimit im Elternbereich einbauen (standardmäßig aus), oder möchtest du gar kein Zeitlimit?  
➡️ **Empfohlen:** optionales Limit, standardmäßig aus; keine Countdown-Anzeige für Nori.

❓ **R3 – Pikachu und der Bildgenerator:** Pikachu ist als Figur gesetzt. Falls Codex CLI ihn nicht zuverlässig erzeugen kann: Soll ich Pikachu als eigenes SVG zeichnen oder eine eigene gelbe Funkenmaus als Ausweichfigur entwerfen?  
➡️ **Empfohlen:** zuerst Pikachu per Codex testen; wenn nötig, Pikachu als SVG selbst zeichnen. Eine Ausweichfigur nur, wenn du sie ausdrücklich willst.

❓ **R4 – Nori und Tablet:** Wie alt ist Nori, welches Tablet (Modell/Android-Version) nutzt ihr – und welche Pokémon mag Nori außer Pikachu noch?  
➡️ Damit stelle ich Schwierigkeit, Schriftgrößen, Gerätetest und die Figurenauswahl passend ein.

---

## 12. Annahmen

Wo noch keine Antwort vorliegt, gehe ich von Folgendem aus:

- Nori ist 4–6 Jahre alt und besucht die Vorschule bzw. das letzte Kita-Jahr (noch zu bestätigen).
- Ein Android-Tablet (8–11 Zoll, Android 8 oder neuer) ist vorhanden; Nori bedient die App mit dem Finger, ein Stift ist nicht nötig.
- Die App wird privat genutzt und per APK auf dem Tablet installiert.
- Nori muss nicht lesen können. Die Sprache(n) klären wir in R1; Deutsch ist die Standardsprache der App.
- Du möchtest eine ruhige, spielerische App, die nicht auf möglichst lange Nutzung optimiert ist.
- Nori und Pikachu sind gesetzt; die App bleibt privat und wird nicht weitergegeben.

Wenn eine Annahme nicht stimmt, ist das kein Problem – dann passe ich den Plan an, bevor gebaut wird.

---

## Quellen

- Kultusministerkonferenz/Jugend- und Familienministerkonferenz: *Gemeinsame Empfehlung zum Übergang vom Elementar- in den Primarbereich* (März 2026). [PDF](https://www.kmk.org/fileadmin/Dateien/veroeffentlichungen_beschluesse/2026/2026_03_26-Uebergang-Elementar-Primarbereich.pdf) – zentrale Kompetenzbereiche, Mathematik, Sprache, Beobachtung/Dokumentation.
- KMK: *Grundschule (Primarbereich)*. [Seite](https://www.kmk.org/bildungsministerkonferenz/vertiefende-bildungsinhalte/bildungswege-und-schulabschluesse/grundschule-primarbereich.html) – Übergang und schulisches Lernen.
- Weltgesundheitsorganisation: *Guidelines on physical activity, sedentary behaviour and sleep for children under 5 years of age* (2019). [Meldung](https://www.who.int/news-room/detail/24-04-2019-to-grow-up-healthy-children-need-to-sit-less-and-play-more) – Bildschirmzeit-Orientierung.
- Bundeszentrale für gesundheitliche Aufklärung: *Medienumgang: 3–6 Jahre*. [PDF](https://www.kindergesundheit-info.de/fileadmin/user_upload/kindergesundheit-info.de/Download/Medienumgang/Medienumgang-3-6-Jahre_BZgA_kindergesundheit-info.pdf) – Orientierung max. 30 Minuten Bildschirmmedien/Tag für 3- bis 5-Jährige.
- Kim, J., Gilbert, J., Yu, Q., & Gale, C. (2021): *Measures Matter: A Meta-Analysis of the Effects of Educational Apps on Preschool to Grade 3 Children’s Literacy and Math Skills.* AERA Open. [DOI](https://doi.org/10.1177/23328584211004183)
- Taylor, G., Sala, G., Kolak, J., Gerhardstein, P., & Lingwood, J. (2024): *Does adult-child co-use during digital media use improve children’s learning aged 0–6 years? A systematic review with meta-analysis.* Educational Research Review. [DOI](https://doi.org/10.1016/j.edurev.2024.100614)
- Lies, S. et al. (2019): *Literacy training of kindergarten children with pencil, keyboard or tablet stylus.* Frontiers in Psychology. [DOI](https://doi.org/10.3389/fpsyg.2019.03054) – Papier/Bleistift als Leitmedium, kein Vorteil des Tablet-Stifts.
- Deci, E. L., Koestner, R., & Ryan, R. M. (1999): *A meta-analytic review of experiments examining the effects of extrinsic rewards on intrinsic motivation.* Psychological Bulletin. [PubMed](https://pubmed.ncbi.nlm.nih.gov/10589297/)
- *Adaptive Gamification and Game-Based Learning in Preschool and Early Primary Education: A Systematic Literature Review* (2026). [MDPI](https://www.mdpi.com/2073-431X/15/7/464) – heterogene, vorläufige Evidenz.

**Hinweis zu den Quellen:** Die KMK-Empfehlung ist eine bildungspolitische Empfehlung, kein Lehrplan für eine einzelne App. Die konkrete Auswahl von Buchstaben, Strichfolgen und Zahlenumfang wird vor der Umsetzung mit einer Fachkraft abgestimmt.

**Rechercheanhänge:** [Pädagogik und Evidenz](research/paedagogik.md) · [Android-Technik und Codex-Asset-Pipeline](research/technik-assets.md). Dort stehen die vollständigen Quellenlisten, auch zu den bayerischen, Berliner und NRW-Bildungsplänen.
