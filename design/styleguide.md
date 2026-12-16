# Noris Lernwiese · Styleguide

Die Lernwiese wirkt wie ein sonniges Bilderbuch. Pikachu begleitet das Kind auf Augenhöhe. Pro Schritt gibt es eine kurze Aufgabe und eine klar erkennbare Hauptaktion. Das Kind bestimmt das Tempo.

Farben, Schriftstile und Maße folgen [Theme.kt](../app/src/main/java/de/nori/lernwiese/ui/Theme.kt) und [Components.kt](../app/src/main/java/de/nori/lernwiese/ui/Components.kt). Die [Tokens](tokens.json) trennen diese Werte von Empfehlungen unter `guidance`.

## Farben

| Einsatz | Grundfarbe | Helle Variante |
|---|---|---|
| Hintergrund und Ränder | Cream `#FFF8EA` | CreamDark `#F1E4CE` (dunkler) |
| Karten und runde Tasten | Paper `#FFFDF7` | – |
| Text und Hinweise | Ink `#24343D` | InkSoft `#56656C` |
| Konturen und deaktivierter Text | InkFaint `#879397` | – |
| Hauptaktion · Zahlen · Rechner | Yellow `#F6C945` | YellowSoft `#FFE9A6` |
| Buchstaben · Buch | Moss `#4F7D44` | MossSoft `#E2F0D8` |
| Schreiben · Stift | Coral `#B95845` | CoralSoft `#FCE3D9` |
| Denken · Glühbirne | Lavender `#7468AD` | LavenderSoft `#ECE7F9` |
| Himmel und Wasser | Sky `#78B8C9` | SkySoft `#E0F1F4` |
| Erfolg | Success `#397647` | SuccessSoft `#E6F2DF` |

Shadow `#2224343D` nutzt Androids Format #AARRGGBB. Bereichssymbole stehen in Ink auf Yellow und in Paper auf Moss, Coral und Lavender. Die Bereichsfarben sind so abgedunkelt, dass Paper-Text auch in kleinen Größen mindestens 4,5:1 erreicht.

## Schrift

Größe und Zeilenhöhe in sp. Fredoka trägt die Überschriften, Nunito die Aufgaben, Hinweise und Tasten. Standardfarbe ist Ink.

| Compose-Stil | Familie und Gewicht | Größe / Zeile |
|---|---|---|
| displayLarge · displayMedium | Fredoka 700 | 52/56 · 40/46 |
| headlineLarge · headlineMedium | Fredoka 600 | 32/38 · 26/32 |
| titleLarge | Fredoka 600 | 22/28 |
| titleMedium | Nunito 700 | 18/24 |
| bodyLarge | Nunito 600 | 18/26 |
| bodyMedium | Nunito 400, InkSoft | 16/23 |
| labelLarge · labelMedium | Nunito 700, klein in InkSoft | 17/22 · 14/18 |

In der Kopfzeile stehen Titel und Untertitel in headlineMedium und bodyMedium mit je höchstens zwei Zeilen. Für Aufgaben bodyLarge wählen. Versalien nur für kurze Abschnittsmarken mit 1,2 sp Zeichenabstand.

## Formen, Abstände und Tippflächen

Alle Maße in dp. Die fünf Theme-Radien von extraSmall bis extraLarge sind **12, 18, 26, 34 und 44**. Bei fertigen Komponenten gelten deren eigene Maße.

| Komponente | Anwendung |
|---|---|
| PrimaryButton | Volle Breite, mindestens 68 hoch, Radius 26, labelLarge in Ink auf Yellow |
| RoundIconButton | Kreis mit Ø 64, abgerundetes Symbol mit 48 % des Durchmessers. In der Kopfzeile 12 Abstand zwischen Elementen |
| SoftCard | Radius 30, innen 20, Rand 1,5 in CreamDark, Schattenhöhe 2 |
| Für Erwachsene | Radius 24, innen 16 horizontal und 10 vertikal, 8 zwischen Schloss und Text |
| Lernstand | Kapselform mit 50 % Rundung, innen 12 horizontal und 6 vertikal |

## Illustration

- [Lernwelt](reference/world_background_v001.png) mit warmer Papierkörnung, weichen Hügeln und blassen Fernfarben gestalten. Bach links und Weg rechts rahmen die freie Wiesenmitte. Dort liegt die Aufgabe. Text bekommt eine ruhige Paper-Fläche.
- [Pikachu](qa/pikachu_preview.png) behält die klare dunkelblaue Kontur, gelbe Flächen, rote Wangen und wenige Glanzlichter. Proportional einpassen (`Fit`), Ohren und Schwanz vollständig zeigen. Die Figur darf keine Antwort verdecken.

## Empfehlungen für Interaktion und Barrierefreiheit

- **Bewegung** hebt nur die aktuelle Antwort hervor. Eine sanfte Überblendung von 180 ms genügt. Bei reduzierter Bewegung den Endzustand sofort zeigen. Die nächste Aufgabe wartet auf das Kind.
- **Stimme** spricht ruhig auf Deutsch und nennt eine Handlung pro Satz. Die gelbe Lautsprechertaste wiederholt die Anweisung. Laufende Sprache vor der Wiederholung stoppen. Aufgabe und Rückmeldung müssen auch stumm verständlich bleiben.
- **Bedienung** braucht mindestens 48 × 48 dp aktive Fläche, für Kinder möglichst 64 × 64 dp oder mehr. Mit großer Systemschrift auf abgeschnittene Aufgaben prüfen. TalkBack soll jede Taste einmal mit ihrer Funktion ansagen, etwa „Anweisung noch einmal anhören“. Dekoration überspringen.
- **Kontrast** für normalen Text mit mindestens 4,5:1 planen. Die Bereichsfarben Moss, Coral und Lavender sowie Success auf SuccessSoft erreichen dieses Ziel. Lernstand zusätzlich ausschreiben und Status nie nur über Farbe zeigen.

| So geht’s | Vermeiden |
|---|---|
| „Tippe auf die drei Äpfel.“ | Mehrere Aufträge in einem Satz |
| „Zähl noch einmal mit mir.“ Dazu die Äpfel einzeln markieren. | Rotes Blinken, Fehlerton oder Zeitdruck |
| Buchsymbol und „Buchstaben“ gemeinsam zeigen | Den Bereich allein durch Grün kennzeichnen |
