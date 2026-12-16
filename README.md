# Noris Lernwiese

Private Android-Lernapp für Nori, gebaut nach dem Plan in [PLAN.md](docs/PLAN.md). Die App ist offline, lokal, ohne Konto, ohne Werbung und ohne Laufzeit-KI. Pikachu ist Noris Begleiter; die App bleibt eine private Fan-Welt und wird nicht weitergegeben.

## Was drin ist

- **Vier Lernbereiche:** Zahlenhügel, Lautewald, Sandkasten, Denkpfad.
- **18 Kompetenzen**, **14 Quiz-Aktivitäten mit je 3 Runden** (42 Aufgaben) und **4 Nachspur-Pakete** mit 46 Spuren: 6 Grundstriche, alle 26 Großbuchstaben, Zahlen 0–9 und Nori (N–O–R–I).
- **Audio-first:** 142 deutsche Sprachaufnahmen mit der ElevenLabs-Stimme „Hannah – Engaging German Storytelling“; Menü, Bereichsintro, Aktivitätskarten, Aufgaben, Erklärungen und Feedback werden vorgelesen und sind wiederholbar.
- **Erklärung vor dem Üben:** Jede Aktivität beginnt mit einer „So geht's“-Karte: kindgerechte Audio-Erklärung, Beispielbild und ein großer „Jetzt probieren“-Knopf. So werden Silben, Reime, Anlaute, Muster und Mengen zuerst erklärt.
- **Fingerbedienung:** Nachspuren mit großen Formen, Startpunkten und toleranter, deterministischer Auswertung. Jeder Strich wird einzeln hervorgehoben und geprüft; danach geht es zum nächsten Strich. Nach der Auswahl und vor jedem neuen Strich zeigt eine kurze Animation den Weg mit einem mitlaufenden Punkt, die danach verblasst. Mit „Zeig mir“ lässt sie sich wiederholen. Die Zeichenauswahl rechts ist ein bündiges Raster mit gleich breiten Spalten und zeigt alle Buchstaben, Zahlen und Stricharten vollständig an. Kein Stift nötig.
- **Gamification ohne Belohnungsautomat:** Abenteuerkarte, Abzeichen und Pikachu; keine Münzen, Streaks, Bestenlisten, Lootboxen oder Werbung. Einmalig gezählte Abzeichen verfallen nicht.
- **Elternbereich:** 3 Sekunden halten + vierstellige PIN; Lernbeobachtungen, nächste Schritte, Alltagsideen, Nutzungsdauer, optionales Zeitlimit, PDF-/JSON-Export, PIN ändern, alles löschen.
- **Lokal:** Room-Datenbank und SharedPreferences; keine INTERNET-Berechtigung, kein Analytics-SDK, keine Cloud. Android-Auto-Backup ist ausgeschaltet.
- **Optionaler Pausenbildschirm:** Das Zeitlimit ist standardmäßig aus. Wenn du es im Elternbereich aktivierst, erscheint nach Ablauf ein Pausenbildschirm; nur der Elternbereich kann weiter.

## Installation

Das Debug-APK liegt unter `app/build/outputs/apk/debug/app-debug.apk`, das signierte Release-APK unter `app/build/outputs/apk/release/app-release.apk`. Die fertige Kopie für die Übergabe liegt unter `dist/Noris-Lernwiese-1.1.4.apk` (SHA-256 in `dist/SHA256SUMS.txt`).

## Eltern-PIN

**Start-PIN: `2468`**

So kommt man in den Elternbereich: **„Für Erwachsene“ antippen → Kreis 3 Sekunden halten → `2468` eingeben.**

Die PIN kann im Elternbereich unter „Eltern-PIN ändern“ geändert werden. Danach gilt die neue PIN; die `2468` ist nur der Startwert.

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n de.nori.lernwiese/.MainActivity
```

Oder das APK auf das Tablet kopieren und dort öffnen. Die App braucht Android 8 (API 26) oder neuer. Entwickelt und getestet wurde auf einem Android-15-Tablet-Emulator (1280 × 800 dp).

**Elternbereich:** „Für Erwachsene“ antippen → Kreis 3 Sekunden halten → PIN eingeben. **Erste PIN: `2468`.** Die PIN lässt sich im Elternbereich ändern.

**Erster Start im Vollbild:** Android kann einmal den Systemhinweis „Viewing full screen“ anzeigen. Einmal auf „Got it“ tippen; danach läuft die App ohne Statusleiste und Tablet-Taskbar. Zum Verlassen von Vollbild von oben nach unten wischen.

## Bedienung

1. Auf der Wiese einen Ort wählen oder „Heute passt“ antippen.
2. Eine Aktivität starten. Die Aufgabe wird automatisch vorgelesen.
3. Antwort antippen. Bei drei Fehlversuchen wird die Lösung gezeigt; es gibt keine Strafe, keine Prozentzahl für Nori.
4. Nach der letzten Runde: „Geschafft!“ – „Nochmal“ oder „Zurück zur Wiese“.
5. Im Sandkasten einen Buchstaben, eine Zahl oder Nori auswählen und mit dem Finger nachspuren. „Nochmal“ löscht die eigene Spur. Nach Erfolg geht es weiter.

## Build

Voraussetzungen: JDK 21, Android SDK mit Plattform 36 und Build-Tools 36.0.0. Der SDK-Pfad steht in `local.properties`.

```bash
export JAVA_HOME=/Users/devrico003/.local/share/mise/installs/java/temurin-21.0.12+101.0.LTS
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest   # braucht ein laufendes Gerät/Emulator; Release vorher deinstallieren (andere Signatur)
```

Die App verwendet Kotlin 2.2.21, AGP 8.13.0, Compose BOM 2025.12.01, Room 2.8.5 und KSP. `compileSdk`/`targetSdk` sind 36, `minSdk` ist 26.

## Aufbau

```
app/src/main/java/de/nori/lernwiese/
  MainActivity.kt
  model/            Lernmodell, Fortschrittslogik
  data/             ContentCatalog, TracingPaths, TracingEvaluator, Room, Audio, ReportExporter
  ui/               Theme, Home, Area, Quiz, Trace, ParentGate, Parent, NoriApp
app/src/main/res/
  raw/              audio_*.m4a
  drawable-nodpi/   world_background.webp, pikachu.png, app_icon.png
  font/             Fredoka und Nunito (OFL)
design/             Briefings, Prompts, Referenzen, QA, Styleguide, Tokens
```

- **Inhalt:** Die MVP-Inhalte sind als Kotlin-Katalog (`ContentCatalog.kt`, `TracingPaths.kt`) hinterlegt. Die geplante JSON-Datei mit Schema ist noch nicht umgesetzt; der Katalog ist durch Tests abgesichert.
- **Speicherung:** `AttemptEntity` in Room; Einstellungen und PIN in SharedPreferences. Lernen bleibt lokal.
- **Tracing:** Compose-Pointer-Eingabe statt Jetpack Ink API. Der Vergleich ist deterministisch (Resampling, Abdeckung, Toleranz), kein ML und keine Handschrifterkennung. Die Nachspur-Logik führt jetzt Strich für Strich: der aktuelle Strich ist hervorgehoben, Startpunkt und „Strich x von y“ zeigen den nächsten Schritt. Der geplante Ink-API-Umstieg steht noch aus.
- **Audio:** MediaPlayer spielt lokale MP3-Dateien. Die 142 Dateien wurden einmalig mit ElevenLabs (Voice „Hannah – Engaging German Storytelling“, Modell `eleven_v4`) erzeugt und sind offline in der App. Details: `design/qa/voice_choice.md`.
- **Elternbereich:** PDF wird mit Android `PdfDocument`, JSON mit `org.json` erzeugt; Teilen über FileProvider.

## Design und Assets mit Codex CLI

- **Lernwelt:** `design/reference/world_background_v001.png`, erzeugt mit Codex CLI + eingebauter Bildgenerierung (Prompt: `design/prompts/world-background.md`).
- **Pikachu:** Die Bildgenerierung wurde vom Sicherheitssystem abgelehnt. Pikachu wurde deshalb mit Codex CLI als code-natives SVG gezeichnet (`design/reference/pikachu.svg`, Vorschau `design/qa/pikachu_preview.png`).
- **Styleguide und Tokens:** `design/styleguide.md`, `design/tokens.json` (mit Codex CLI aus Theme und Bildreferenzen erstellt).
- **Provenienz:** Prompts, Logs und QA liegen unter `design/`. Es wurden keine echten Kinder, Fotos oder weitere Markenfiguren verwendet. Die App ist privat; Pikachu ist die ausdrücklich gewünschte Fan-Ausnahme.
- **App-Icon:** aus Pikachu-Preview und Cream/Yellow-Kreis mit Pillow gebaut.

## Tests

- **15 Unit-Tests** (grün): Trace-Auswertung (perfekt, leer, Teilstrich, Jitter, Scribble), Fortschrittslogik (Neu/In Übung/Sicher, Tagesabstand, Quote), Inhalt (alle 18 Kompetenzen erreichbar, 26 Buchstaben, 10 Zahlen, 6 Grundstriche, 4 Namensbuchstaben, valide Runden) und Audio-Vollständigkeit (jede Navigation, Karte, Runde, Spur und Erklärung hat eine Sprachdatei).
- **3 instrumentierte Compose-Tests** auf dem Tablet-Emulator (grün): Startbildschirm mit vier Bereichen; Öffnen des Zahlenhügels zeigt die erste Aktivität; jede Aktivität beginnt mit der „So geht's“-Erklärung, bevor die erste Runde erscheint.
- Manuell auf dem Tablet-Emulator geprüft: Home, Bereich, Quiz mit richtig/falsch/Feedback/Abschluss, Buchstaben- und Namensnachspuren per simulierten Finger-Swipes, Eltern-Gate, PIN, Dashboard, PDF-Export, Pause bei aktiviertem Zeitlimit.

## Bekannte Grenzen und nächste Schritte

- **Stimme:** Die Audiofassung ist eine synthetische ElevenLabs-Neuralstimme, keine Aufnahme eines echten Kindes. Sie kann später durch eigene Eltern- oder Sprecheraufnahmen ersetzt werden.
- **Buchstaben-Nachspuren:** 26 Großbuchstaben; Umlaute, ß und Kleinbuchstaben fehlen noch. Die Auswahl ist alphabetisch sortiert. Eine fachliche Prüfung der Strichfolgen (Kita/Grundschule) steht aus.
- **Ink API:** Derzeit Compose-Pointer-Eingabe; die geplante Jetpack-Ink-API ist noch nicht integriert.
- **Content als JSON:** Der Inhalt ist noch Kotlin-Code, nicht die geplante versionierte JSON-Struktur.
- **R2:** „Ich & Wir“, Weltwissen, Deutsch als Zweitsprache und weitere Sprachfassungen sind nicht umgesetzt.
- **Kleinere UX-Punkte:** Der Trace-Fortschritt wird pro Buchstabe gespeichert; eine gemeinsame Namensansicht mit allen vier Buchstaben gibt es noch nicht. Die Auswertung ist bewusst großzügig und ersetzt keine pädagogische Beobachtung.
- **Kein Release im Play Store:** Die App ist privat. Falls sie später geteilt wird, sind Play-Familienregeln, Datenschutzerklärung und eine neue rechtliche Prüfung nötig.

## Signatur

Das Release-APK ist mit einem lokalen Schlüssel signiert (`keystore/nori-release.jks`, Einstellungen in `keystore.properties`). Dieser Schlüssel und die Passwörter bleiben privat; nicht weitergeben. Ein Update ist nur mit demselben Schlüssel möglich.

SHA-256 des Übergabe-APKs: `cfb63b34fad91093fad9657650012a3ffb4380d1277f2cc5fb1d2620ed7a5629`.

## Lizenzen und Hinweise

- Schriften: Fredoka und Nunito, SIL Open Font License (Google Fonts).
- Pikachu/Pokémon: geschützte Figuren; hier ausschließlich private Fan-Nutzung für Nori, keine Veröffentlichung.
- Die App ist kein medizinisches, diagnostisches oder schulpsychologisches Instrument. Der Elternbereich beobachtet nur, was im Spiel passiert.
