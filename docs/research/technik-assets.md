# Technik- und Asset-Pipeline-Recherche: Vorschul-Tablet-App

**Abrufdatum:** 2026-12-16 · **Auftrag:** native Android-Tablet-App für Vorschulkinder (Kotlin/Jetpack Compose, Offline-first, Kindermodus, Elternbereich).  
**Status:** Recherche und Planung; es wurden keine Assets erzeugt.

> **Nachtrag zur konkreten Nori-App:** Die allgemeine Regel „keine Markenfiguren“ gilt für eine Veröffentlichung. Für Noris private Familien-App ist **Pikachu** als Lieblingsfigur ausdrücklich gewünscht und die Ausnahme; die App wird nicht weitergegeben. Ob Codex CLI Pikachu zuverlässig erzeugen kann, ist vor der Batch-Produktion zu testen.

## 1. Kernbefunde und Empfehlung

**MVP-Empfehlung:** Kotlin + Jetpack Compose, `minSdk = 26` (nur nach Prüfung des Gerätebestands; 24 ist die konservativere Untergrenze), `compileSdk = 36`, `targetSdk = 36`; adaptive Layouts nach Fenstergröße, Jetpack Ink API für freies Schreiben, Room + DataStore + Media3, Lock Task Mode über Device Owner statt nur Screen Pinning. Tests zunächst klein halten: Unit-/Compose-UI-Tests, wenige Screenshot-Baselines, ein Emulator und ein echtes Ziel-Tablet.

**Wichtigste Unsicherheiten:** Android 17/API 37 wird auf den offiziellen Seiten im Dezember 2026 noch als Preview/Beta beschrieben, während andere Android-Blogseiten bereits einen neueren Stand suggerieren. Google Play verlangt aktuell API 36, API 37 erst ab August 2027. Vor einem Release muss der tatsächliche SDK-/Play-Stand erneut geprüft werden.

## 2. Android-Technik

### 2.1 SDK-Versionen und Tablet-Unterstützung

- **Google-Play-Pflicht:** Seit 31.08.2026 müssen neue Apps und Updates Android 16 (API 36) oder höher targeten; Bestands-Apps benötigen mindestens API 35, um für neue Nutzer auf neueren Android-Versionen verfügbar zu bleiben. Für API 37 nennt Google Play den August 2027 als nächsten Termin ([Play-Ziel-API-Anforderungen](https://developer.android.com/google/play/requirements/target-sdk)).
- **Android 17:** Die SDK-Setup-Seite nennt `compileSdk = 37` und `targetSdk = 37` für die Preview; die Release-Notes führen im Dezember 2026 noch Beta 4.1/Platform Stability, nicht einen belegten finalen Stable-Release ([Setup](https://developer.android.com/about/versions/17/setup-sdk), [Release-Notes](https://developer.android.com/about/versions/17/release-notes)). Die Seitenlage ist widersprüchlich. **MVP-Entscheidung:** Produktion mit API 36; API 37 nur in einem separaten CI-/Preview-Job testen. Sobald 37 nachweislich stabil ist, darf `compileSdk` auf 37 steigen, `targetSdk` aber erst nach Migrationstest.
- **Compile vs. Target:** `compileSdk` schaltet APIs frei, `targetSdk` steuert Laufzeitverhalten; beide müssen nicht identisch sein. Android empfiehlt grundsätzlich, gegen das neueste SDK zu kompilieren ([Build-Konfiguration](https://developer.android.com/build)). Für ein kontrolliertes MVP ist „neuestes stabiles SDK, das das Team getestet hat“ die praktikablere Regel.
- **minSdk:** Es gibt keine offizielle Einheitsempfehlung. Die Compose-Setup-Doku nennt mindestens API 21; aktuelle AndroidX-Bibliotheken haben standardmäßig `minSdk 24` ([Compose-Setup](https://developer.android.com/develop/ui/compose/setup), [AndroidX-Versionen](https://developer.android.com/jetpack/androidx/versions)). Projektvorschlag: **24**, wenn ältere Kitas/Tablets versorgt werden müssen, sonst **26**. Das ist eine Projektentscheidung, keine offizielle Pflicht.
- **Große Bildschirme:** Nicht Geräteklasse, sondern die verfügbare **App-Fensterbreite** ist maßgeblich. Die offiziellen Breitenklassen sind Compact `<600dp`, Medium `600–839dp`, Expanded `840–1199dp`, Large `1200–1599dp`, Extra-large `≥1600dp` ([Fenstergrößenklassen](https://developer.android.com/develop/adaptive-apps/guides/use-window-size-classes)). Compose Material 3 Adaptive liefert `NavigationSuiteScaffold`, `ListDetailPaneScaffold` und `SupportingPaneScaffold`; Detailansichten sollten auf großen Fenstern neben der Liste erscheinen ([kanonische Layouts](https://developer.android.com/develop/adaptive-apps/guides/canonical-layouts), [List-Detail](https://developer.android.com/develop/adaptive-apps/guides/list-detail)).
- **Android 16/17-Zwang:** Apps mit `targetSdk 36` werden auf Displays mit `sw ≥ 600dp` standardmäßig resizable; Orientierungs- und Größenbeschränkungen werden ignoriert. Android 17 entfernt die Übergangs-Option, sich dem zu widersetzen ([Verhalten auf großen Bildschirmen](https://developer.android.com/develop/adaptive-apps/guides/app-orientation-aspect-ratio-resizability), [Android-17-Änderungen](https://developer.android.com/about/versions/17/release-notes)). Ein festes Hochformat mit „Tablet-Layout“ ist daher keine belastbare MVP-Architektur. Layouts bei 600/840/1200dp, im Split-Screen und nach Rotation testen.

### 2.2 Stylus, Finger, Schreiben und lokale Speicherung

- **Erste Wahl: Jetpack Ink API.** Die offizielle Doku listet die Module **Strokes, Geometry, Brush, Authoring, Rendering, Storage**; die aktuelle Setup-Seite nennt Version `1.0.0` und `androidx.ink:ink-authoring-compose` ([Ink-Module](https://developer.android.com/develop/ui/compose/touch-input/stylus-input/ink-api-modules), [Ink-Setup](https://developer.android.com/develop/ui/compose/touch-input/stylus-input/ink-api-setup)). Für Compose gibt es `InProgressStrokes` zur Erfassung und `CanvasStrokeRenderer` zur Darstellung fertiger und laufender Striche. `StrokeInputBatch` speichert Position, Zeitstempel und optional Druck, Neigung und Orientierung; ein fertiger `Stroke` enthält zusätzlich Brush und Geometrie-Mesh.
- **Speicherung:** Ink Storage serialisiert primär `StrokeInputBatch` als Protocol Buffers mit Delta-Kompression. Empfehlung: **Strichquelle statt nur Bitmap** pro Zeichnung als versionierte Datei ablegen; Room hält nur Metadaten (ID, Kind, Zeit, Dauer, Dateipfad, Schemaversion), keine großen Blobs. Schreiben atomar über Temp-Datei + Rename, alte Schemaversionen migrieren. Export als PNG/WebP nur als Vorschau/Teilen. Die Doku nennt kein fertiges Dateischema; eigene Hülle und Migrationslogik sind nötig.
- **Finger und Rohzugriff:** Ink akzeptiert Pointer-Eingabe; für Sonderfälle liefert Compose `pointerInteropFilter` rohe `MotionEvent`s. Druck liegt typischerweise zwischen 0 und 1 (höhere Werte möglich), Tilt wird in Radiant von 0 bis π/2 angegeben ([erweiterte Stylus-Funktionen](https://developer.android.com/develop/ui/compose/touch-input/stylus-input/advanced-stylus-features)). Für hohe Abtastraten historische Punkte (`getHistoricalX/Y()`, `getHistoricalPressure()`, `getHistoricalAxisValue()`) mitverarbeiten ([Stylus-Eingabe](https://developer.android.com/develop/ui/compose/touch-input/stylus-input/advanced-stylus-features), [Großbildschirm-Eingabe](https://developer.android.com/develop/ui/compose/touch-input/input-compatibility-on-large-screens)).
- **Low Latency ohne Overengineering:** Ink API ist die Standardantwort. Zusätzlich existieren eine Front-Buffer-Grafikbibliothek (`androidx.graphics:graphics-core`, API 29+, in der Doku Alpha) und Motion Prediction (`androidx.input:input-motionprediction`, API 19+, Beta). Beide sind optional und nur nach Profiling auf realem Gerät sinnvoll. Vorher keine Alpha-/Beta-Abhängigkeit in den MVP zwingen.
- **Erkennung:** Für das MVP ist **keine ML-Erkennung** nötig: Zeichnen, Speichern, Laden und einfache deterministische Rückmeldungen genügen. Die offizielle Ink-Modulseite beschreibt kein Recognition-Modul. Handschrift-, Form- oder Buchstabeninterpretation wäre ein separates Modell/Feature und darf nicht als automatische Leistung des Ink Storage versprochen werden. Die Aussage „kein ML nötig“ gilt für Speichern und Wiedergabe, nicht für inhaltliche Bewertung von Kinderzeichnungen.

### 2.3 Offline-Daten, Audio, Kiosk, Barrierefreiheit und Play

- **Daten:** Room 3.0.2 ist die aktuelle empfohlene SQLite-Abstraktion mit Compile-Time-Prüfung und Migrationen; KSP ist nötig ([Room](https://developer.android.com/training/data-storage/room/)). DataStore speichert Einstellungen wie Lautstärke, Sprache, Eltern-PIN-Status und letzte Seite als asynchrone, konsistente Key-Value-/Proto-Daten ([DataStore](https://developer.android.com/topic/libraries/architecture/datastore)). Room für Inhalte/Fortschritt, DataStore für kleine Einstellungen.
- **Offline-first:** Alle Übungsinhalte, Audio und Illustrationen im APK/AAB bündeln; keine Netzpflicht, keine stillen Uploads. Wenn später Synchronisation kommt, Room als lokale Quelle und eine explizite Konflikt-/Outbox-Strategie vorsehen. Für den MVP keine Cloud und keine Analytics-SDKs.
- **Audio:** Media3 ExoPlayer für lokale Audiodateien; Wiedergabe im Vordergrund, Audio-Fokus respektieren, keine Lauteffekte im Hintergrund. Media3 empfiehlt für Logik lokale Robolectric-Tests, für Hardware-Decoding, Audioausgabe und Rendering echte Geräte ([Media3-Tests](https://developer.android.com/media/media3/exoplayer/testing)). Zusätzlich manuell auf dem Ziel-Tablet prüfen.
- **Kindermodus:** **Lock Task Mode** kann Benachrichtigungen und fremde Apps ausblenden; eine Device-Policy-Allowlist steuert, welche Pakete erlaubt sind. Screen Pinning sieht ähnlich aus, ist aber vom Kind beendbar. Für ein verwaltetes Einzelgerät: Device Owner/DPC und Lock Task Allowlist; für Flotten Android Management API/Managed Google Play prüfen ([Lock Task Mode](https://developer.android.com/work/dpc/dedicated-devices/lock-task-mode)). Ein App-interner Eltern-Gate (z. B. langer Druck plus Rechenaufgabe/PIN) ist nur eine UX-Hürde, keine Sicherheitsgrenze gegen Geräte-Reset, Einstellungen oder Neustart. PIN/biometrische Verifikation über Android-Authentifizierung absichern; keine Geheimnisse im Klartext in DataStore.
- **Barrierefreiheit:** Mindestens **48 × 48 dp** Touch-Ziele, für Vorschulkinder eher 64–80 dp und großzügige Abstände; Textkontrast mindestens 4,5:1, Nicht-Text-/Flächenkontrast 3:1 ([Android-Accessibility](https://developer.android.com/design/ui/mobile/guides/foundations/accessibility)). Compose-Semantik für Rollen, Labels, `stateDescription`, Überschriften und Fokusreihenfolge nutzen; keine Information nur über Farbe. Mit TalkBack, Accessibility Scanner, großer Schrift und Kontrastverstärkung testen.
- **Google Play Data safety:** Jede App muss das Formular ausfüllen; Angaben müssen auch Daten aus Bibliotheken/SDKs erfassen und zur Datenschutzerklärung passen ([Data safety](https://support.google.com/googleplay/android-developer/answer/10787469)). Bei wirklich lokalem MVP ohne Netzwerk, Konto, Werbung, Crash-Reporting oder Analytics kann „keine Erhebung/Weitergabe“ richtig sein – erst nach SDK-Inventar festlegen, nicht vorab behaupten.
- **Families:** Wenn Kinder zur Zielgruppe gehören, gelten die Families-Policies (altersgerechte Inhalte, korrekte Angaben zu Zielgruppe, Datenschutz, IARC-Einstufung, ggf. COPPA/GDPR) ([Families Policy](https://support.google.com/googleplay/android-developer/answer/9893335), [Zielgruppe](https://support.google.com/googleplay/android-developer/answer/10144311)). Die Families-Freigabe ist keine reine Technik-Checkbox; sie braucht Produkt-, Rechts- und QA-Freigabe.

### 2.4 Test- und Release-Pipeline

- **Sinnvolle MVP-Stufe:** Unit-Tests (Repository/Reducer), Compose-UI-Tests mit `ui-test-junit4`, Lint, ein Release-Build und ein automatisierter Emulator-Lauf auf API 36 über **Gradle Managed Devices** ([Compose-Testing](https://developer.android.com/develop/ui/compose/testing), [GMD](https://developer.android.com/training/testing/instrumented-tests/stability)). Zusätzlich ein physisches Ziel-Tablet für Stylus, Audio, TalkBack und echte Performance.
- **Screenshot-/Golden-Tests:** Von **Baseline Profiles** unterscheiden: Baseline Profiles optimieren Start/Laufzeit (Macrobenchmark, Release-Build, AGP 8+); Screenshot-Baselines sind freigegebene Referenzbilder ([Baseline Profiles](https://developer.android.com/topic/performance/baselineprofiles/create-baselineprofile)). Die offizielle Compose-Preview-Screenshot-Test-Doku nennt aktuell AGP-Testsuiten (AGP 9.5+); das frühere Standalone-Plugin sei nicht mehr gepflegt. Das ist ein sich schnell änderndes Feld und im Projekt mit der tatsächlichen AGP-Version zu verifizieren. Für den MVP genügen 5–10 stabile Kernansichten; andernfalls ist Roborazzi/Paparazzi eine plausible Drittanbieter-Alternative. **Keine** breite Golden-Suite vor dem ersten Design-Freeze.
- **Gerätefarm:** GMD für CI, Firebase Test Lab (Budget/Verfügbarkeit prüfen) für zusätzliche Geräte, ein echtes Referenz-Tablet. Für den MVP keine vollständige Matrix aller Hersteller; Risiko-Tests: 10-Zoll-Tablet, 600–840dp, Split-Screen, Stift mit/ohne Druck, TalkBack.
- **Release:** Version-Catalog, Gradle Wrapper, reproduzierbare CI-Builds, `assembleRelease`, Play App Signing; Target-36-Nachweis und Families-/Data-safety-Formulare als Release-Gates. Baseline-Profile erst nach stabilem UI/Startpfad erzeugen.

## 3. Codex CLI: lokaler Befund und offizielle Einordnung

### 3.1 Lokal geprüft

- `codex --version` → **`codex-cli 0.169.0`**; Binary unter `/Users/devrico003/.local/share/mise/installs/node/24.15.0/bin/codex`.
- `codex exec --help` bestätigt: nicht-interaktiver Lauf, Prompt per Argument oder `-`/stdin, `-i/--image` für Referenzbilder, `--json`, `-o/--output-last-message`, `--output-schema`, `--sandbox`, `--skip-git-repo-check`, `--ephemeral`. `--full-auto` wird in dieser Version nicht mehr angeboten.
- Vorhanden ist die System-Skill [imagegen/SKILL.md](/Users/devrico003/.codex/skills/.system/imagegen/SKILL.md). Sie beschreibt: **Standard = eingebautes `image_gen`**; **Fallback =** `scripts/image_gen.py` mit `generate`, `edit`, `generate-batch` und `--prompt-file`. Der Fallback braucht `OPENAI_API_KEY`; der lokale Key ist nicht gesetzt, `codex login status` meldet eine ChatGPT-Anmeldung. Der Skill verbietet ein stilles Wechseln zu einem anderen Modell nur wegen Transparenz.
- `codex features list` zeigt `image_generation stable true`. **Aber:** Die lokale, nicht-generierende Ausgabe von `codex debug prompt-input` enthielt in der Werkzeugliste weder bei normalem Prompt noch bei `$imagegen` einen `image_gen`-Eintrag. Damit ist die eingebaute Bildgenerierung für **diesen Headless-CLI-Kontext lokal nicht bestätigt**. Das kann an Surface, Modell oder dynamischer Tool-Aktivierung liegen; vor Pipeline-Abhängigkeit mit einem kontrollierten Test klären.
- Lokaler Fallback laut Skill: Default `gpt-image-2`, `generate`/`edit`/`generate-batch`, JSONL-Batch mit `--out-dir` und `--concurrency`; `gpt-image-2` unterstützt dort **kein** `background=transparent`. Transparenz wäre nur mit explizit bestätigtem Modellwechsel möglich. Die offizielle API-Doku nennt inzwischen neuere Bildmodelle und unterstützt Transparenz mit PNG/WebP – Modellnamen und Parameter vor jedem Lauf gegen die aktuelle Doku prüfen.

### 3.2 Offizielle Codex-/OpenAI-Doku

- Codex unterstützt Bildgenerierung laut offizieller Doku in **Codex-App, CLI und IDE**. In der CLI wird `$imagegen` ausdrücklich genannt; Referenzen können mit `-i/--image` angehängt werden. Eingebaute Generierung nutzt `gpt-image-2` und zählt gegen das Codex-Nutzungslimit; für größere Batches empfiehlt die Doku `OPENAI_API_KEY` und die API ([Codex Image generation](https://learn.chatgpt.com/docs/image-generation), [Codex CLI](https://learn.chatgpt.com/docs/codex/cli), [Image inputs](https://learn.chatgpt.com/docs/image-inputs)).
- Die Image API kann aus Text generieren, mit einer oder mehreren Referenzen arbeiten, maskierte Bereiche bearbeiten und Bilder als Base64 liefern. Masken sind prompt-geführt, nicht pixelgenau garantiert. Transparenz wird mit `background: "transparent"` und PNG/WebP angefordert; die Doku beschreibt aktuelle Modellgenerationen mit erweiterten Qualitätsstufen ([Image API Guide](https://developers.openai.com/api/docs/guides/image-generation)). Text im Bild ist möglich, aber weiterhin fehleranfällig – für diese App gilt deshalb: **keine Texte im Asset**.
- **Code-native vs. Raster:** Codex kann SVGs, Vektorpfade, Icons und Diagramme direkt als Code schreiben und versionieren – deterministisch und ohne Bild-API. Der imagegen-Skill sagt ausdrücklich, dass er für einfache Formen, Diagramme oder ein bestehendes Vektor-/Logo-System nicht die erste Wahl ist. Für organische Illustrationen ist Rastergenerierung sinnvoll; für UI-Icons, Pfeile, Rahmen und einfache Formen SVG/Compose-Code.
- **Referenzen und Bearbeitung:** Mehrere Referenzbilder sind möglich; Rollen explizit benennen („Bild 1 = Figur, Bild 2 = Palette“). Bei Edits nur eine Änderung verlangen und Invarianten wiederholen. Das ist für konsistente Figuren wichtiger als ein nicht dokumentierter „Seed“. Der lokale Fallback exponiert **keinen Seed**; exakte Bit-Reproduzierbarkeit ist nicht zugesichert. Reproduzierbarkeit daher über versionierte Prompts, Referenzen, Modell-/Parameter-Manifest und Hashes.
- **Grenzen:** Codex kann Briefing, Stilbibel, Prompts, SVG, Manifest, Prüfskripte, Kontaktbogen und Integration schreiben. Einen Rastergenerator braucht es für neue organische Bitmap-Assets – entweder das eingebaute Tool (wenn verfügbar) oder API-Key plus Image API. Menschliche Freigabe bleibt nötig für Stil, Kinderschutz, Lizenzen, Marken-/Ähnlichkeitsprüfung, Familien-Compliance und finale Assets.

### 3.3 Reproduzierbare Asset-Pipeline

**Grundsätze:** keine Fotos echter Kinder, keine Markenfiguren, keine erkennbaren realen Personen, keine Texte oder Wasserzeichen im Bild. Figuren sind eigene, abstrakte oder tierische Charaktere. Keine Stilreferenz aus fremden Marken; Referenzen nur mit geklärten Rechten.

| Stufe | Inhalt | Verantwortung / Gate |
|---|---|---|
| 1 Brief | Nutzungszweck, Zielalter, Asset-Liste, Format/Größe, Verbotenes, Abnahmekriterien | Produkt + Pädagogik; schriftliche Freigabe |
| 2 Stilbibel | Palette, Linienstärke, Material, Licht, Figurenregeln, Komposition, Negativliste; Token-Dateien | Art Direction; ein Referenzstand |
| 3 Referenzblatt | 1 Figur in 3–4 Posen plus Farb-/Materialproben; keine Szenen | Mensch prüft Identität, Kinderschutz, Markenfreiheit |
| 4 Einzelassets | Ein Prompt je Asset, feste Referenzen, feste Größe/Format, Rohausgabe nicht überschreiben | Codex erzeugt/editiert; QA gegen Brief |
| 5 Prüfung | Kontaktbogen, Alphakanal, Beschnitt, Farben, OCR-/Sichtprüfung auf Text, keine Ähnlichkeit zu Marken, Dateigröße | Art Direction + Pädagogik; nur `approved` weiter |
| 6 Export/Integration | WebP/PNG in passender Dichte, SVG nur wo sinnvoll, Manifest, Hash, Code-Einbindung | Codex integriert; Mensch gibt Release frei |

**Ordnerstruktur (Vorschlag im Projekt):**

```text
design/
  brief.md
  style-bible.md
  tokens/                  # Farben, Radien, Linien, Typo (Code)
  references/approved/     # unveränderliche Stil-/Figurenreferenzen
  prompts/                 # ein Markdown/Prompt je Asset-ID
  raw/<asset_id>/v001/     # Rohausgaben, nie überschreiben
  approved/<asset_id>/v001/
  exports/android/         # PNG/WebP/SVG für drawable(-nodpi)/...
  qa/                      # Kontaktbögen, Prüfnotizen, Freigaben
  manifest.json
```

**Namensschema:** `pre_<typ>_<slug>_<variante>_v001.<ext>`, nur Kleinbuchstaben/Ziffern/Unterstriche für Android-Ressourcen; z. B. `pre_ill_cloud_hero_v001.png`, `pre_ui_arrow_next_v001.svg`. Jede Revision bekommt eine neue Version; `approved` ist unveränderlich. Im Manifest: Asset-ID, Prompt-Datei, Modell, Parameter (Größe/Qualität/Format/Transparenz), Referenz-Hashes, Erzeugungsdatum, Prüfstatus, Exportpfad, SHA-256. Kein Seed erfinden; falls der Anbieter später einen Seed anbietet, als Feld aufnehmen.

**Batch-Regeln:** Im eingebauten Modus ein Aufruf pro Asset (kein `n` als Ersatz für verschiedene Motive). Im API-Fallback ein JSONL-Job pro Asset, `--out-dir`, begrenzte Parallelität; vorher Trockenlauf/Dry-Run, danach Stichprobe und vollständiger QA-Lauf. Prompts im Repo, nicht nur im Chat.

**QA-Checkliste:**

- [ ] Kein Text, kein Wasserzeichen, kein Logo, keine fremde Figur, kein reales Kind.
- [ ] Kindgerechte, nicht erschreckende Darstellung; keine Waffen, keine riskanten Handlungen.
- [ ] Figur/Palette/Linienstärke passen zur Referenz; Abweichungen dokumentiert und freigegeben.
- [ ] Format, Pixelmaße, Dichte, Alpha-Kante, Beschnitt und Dateigröße stimmen.
- [ ] Keine unbeabsichtigten Details (Hände, Augen, Symbole), keine Ähnlichkeit zu geschützten Marken.
- [ ] Kontrast bei UI-Assets geprüft; kein Asset ersetzt einen verständlichen Textlabel für TalkBack.
- [ ] Prompt, Referenzen, Version, Modell/Parameter und Hash im Manifest; Freigabe vorhanden.
- [ ] Datenschutz: keine personenbezogenen Daten in Prompt, Referenz oder Dateinamen.

## 4. Quellen (Primärdokumentation, Abruf 2026-12-16)

**Android / Play**

- [Google Play: Target API level requirements](https://developer.android.com/google/play/requirements/target-sdk)
- [Android 17 SDK setup](https://developer.android.com/about/versions/17/setup-sdk) · [Android 17 release notes](https://developer.android.com/about/versions/17/release-notes)
- [Configure your build](https://developer.android.com/build) · [Compose setup](https://developer.android.com/develop/ui/compose/setup) · [AndroidX versions](https://developer.android.com/jetpack/androidx/versions)
- [Use window size classes](https://developer.android.com/develop/adaptive-apps/guides/use-window-size-classes) · [Canonical layouts](https://developer.android.com/develop/adaptive-apps/guides/canonical-layouts) · [List-detail](https://developer.android.com/develop/adaptive-apps/guides/list-detail) · [Large-screen behavior changes](https://developer.android.com/develop/adaptive-apps/guides/app-orientation-aspect-ratio-resizability)
- [Jetpack Ink modules](https://developer.android.com/develop/ui/compose/touch-input/stylus-input/ink-api-modules) · [Ink setup](https://developer.android.com/develop/ui/compose/touch-input/stylus-input/ink-api-setup) · [Advanced stylus features](https://developer.android.com/develop/ui/compose/touch-input/stylus-input/advanced-stylus-features) · [Input on large screens](https://developer.android.com/develop/ui/compose/touch-input/input-compatibility-on-large-screens)
- [Room](https://developer.android.com/training/data-storage/room/) · [DataStore](https://developer.android.com/topic/libraries/architecture/datastore) · [Media3 testing](https://developer.android.com/media/media3/exoplayer/testing)
- [Lock Task Mode](https://developer.android.com/work/dpc/dedicated-devices/lock-task-mode) · [Accessibility design](https://developer.android.com/design/ui/mobile/guides/foundations/accessibility)
- [Data safety](https://support.google.com/googleplay/android-developer/answer/10787469) · [Families Policy](https://support.google.com/googleplay/android-developer/answer/9893335) · [Target audience](https://support.google.com/googleplay/android-developer/answer/10144311)
- [Compose testing](https://developer.android.com/develop/ui/compose/testing) · [Gradle Managed Devices](https://developer.android.com/training/testing/instrumented-tests/stability) · [Baseline Profiles](https://developer.android.com/topic/performance/baselineprofiles/create-baselineprofile) · [Compose screenshot testing](https://developer.android.com/studio/preview/compose-screenshot-testing?hl=en)

**OpenAI / Codex**

- [Codex: Image generation](https://learn.chatgpt.com/docs/image-generation) · [Codex CLI](https://learn.chatgpt.com/docs/codex/cli) · [Codex image inputs](https://learn.chatgpt.com/docs/image-inputs)
- [Image API guide](https://developers.openai.com/api/docs/guides/image-generation) · [Image API reference](https://developers.openai.com/api/reference/resources/images/methods/generate)
- Lokale Primärartefakte: [imagegen/SKILL.md](/Users/devrico003/.codex/skills/.system/imagegen/SKILL.md) und die dort referenzierten `references/cli.md`, `references/image-api.md`, `references/prompting.md`, `scripts/image_gen.py`; geprüft mit `codex --version`, `codex exec --help`, `codex features list`, `codex debug prompt-input`.

**Offene Punkte vor Umsetzung:** (1) finalen Android-17-Status und Play-Termine am Release-Tag prüfen; (2) eingebaute Bildgenerierung im tatsächlichen Headless-CLI-Kontext mit einem Testasset verifizieren; (3) Modell-/Transparenzpfad und API-Kosten bestätigen; (4) Device-Owner-/Kiosk-Fähigkeit des Zielgeräts testen; (5) Familien-/Data-safety-Angaben nach SDK-Inventar rechtlich freigeben.
