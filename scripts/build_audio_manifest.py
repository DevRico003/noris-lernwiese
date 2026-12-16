#!/usr/bin/env python3
"""Build the narration manifest from the app's Kotlin content catalog."""
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CATALOG = ROOT / "app/src/main/java/de/nori/lernwiese/data/ContentCatalog.kt"
TRACING = ROOT / "app/src/main/java/de/nori/lernwiese/data/TracingPaths.kt"
OUT = ROOT / "design/qa/audio_manifest_v2.json"

text = CATALOG.read_text(encoding="utf-8")
manifest = {}

def add(key, value):
    if key in manifest:
        raise SystemExit(f"Duplicate audio key: {key}")
    manifest[key] = value

# Home and area narration
add("greeting", "Hallo Nori! Schön, dass du da bist. Was möchtest du heute entdecken? Tippe auf einen Ort: Zahlenhügel, Lautewald, Sandkasten oder Denkpfad.")
add("home_again", "Was möchtest du jetzt entdecken? Tippe auf einen Ort.")
area_texts = {
    "numbers": "Willkommen am Zahlenhügel. Hier kannst du zählen, vergleichen und Muster finden. Tippe auf eine Aufgabe.",
    "letters": "Willkommen im Lautewald. Hier hörst du Laute und findest Buchstaben. Tippe auf eine Aufgabe.",
    "writing": "Willkommen im Sandkasten. Hier spurst du Linien, Buchstaben und Zahlen mit dem Finger. Tippe auf eine Aufgabe.",
    "thinking": "Willkommen auf dem Denkpfad. Hier findest du Muster und knobelst. Tippe auf eine Aufgabe.",
}
for key, value in area_texts.items():
    add("area_" + key, value)

# Quiz activities and their rounds
quiz_blocks = re.findall(r"QuizActivity\((.*?)\n    \)", text, re.S)
if len(quiz_blocks) != 14:
    raise SystemExit(f"Expected 14 quiz activities, found {len(quiz_blocks)}")
for block in quiz_blocks:
    aid = re.search(r'id = "([^"]+)"', block).group(1)
    title = re.search(r'title = "([^"]+)"', block).group(1)
    subtitle = re.search(r'subtitle = "([^"]+)"', block).group(1)
    add("card_" + aid, f"{title}. {subtitle}. Tippe, um zu starten.")

round_pairs = re.findall(r'r\("([^"]+)", "([^"]+)"', text)
if len(round_pairs) != 42:
    raise SystemExit(f"Expected 42 rounds, found {len(round_pairs)}")
for rid, prompt in round_pairs:
    add("round_" + rid, prompt)

# Trace packs
pack_blocks = re.findall(r"TracePack\((.*?)\n    \)", TRACING.read_text(encoding="utf-8"), re.S)
if len(pack_blocks) != 4:
    raise SystemExit(f"Expected 4 trace packs, found {len(pack_blocks)}")
for block in pack_blocks:
    pid = re.search(r'id = "([^"]+)"', block).group(1)
    title = re.search(r'title = "([^"]+)"', block).group(1)
    subtitle = re.search(r'subtitle = "([^"]+)"', block).group(1)
    add("card_" + pid, f"{title}. {subtitle}. Tippe, um zu starten.")

# Trace items. These mirror the item ids in TracingPaths.kt.
letters = list("abcdefghijklmnopqrstuvwxyz")
for letter in letters:
    add(f"trace_writing_letters_{letter}", f"Spure den Buchstaben {letter.upper()}. Setze deinen Finger auf den Punkt und fahre langsam die Linie nach.")
for number in "0123456789":
    add(f"trace_writing_numbers_{number}", f"Spure die Zahl {number}. Setze deinen Finger auf den Punkt und fahre langsam die Linie nach.")
stroke_labels = {
    "vertical": "Senkrecht",
    "horizontal": "Waagerecht",
    "bow": "Bogen",
    "circle": "Kreis",
    "wave": "Welle",
    "zigzag": "Zickzack",
}
for item_id, label in stroke_labels.items():
    add(f"trace_writing_strokes_{item_id}", f"Spure den Strich: {label}. Setze deinen Finger auf den Punkt und fahre langsam nach.")
for letter in "Nori":
    add(f"trace_writing_name_name_{letter.lower()}", f"Spure den Buchstaben {letter} von deinem Namen. Setze deinen Finger auf den Punkt und fahre langsam nach.")

# Explanations. Audio adds one short transition sentence for the button.
explain_blocks = re.findall(
    r'"([a-z0-9_]+)" to ActivityExplanation\(\s*title = "([^"]+)",\s*text = "([^"]+)",\s*audioKey = "([^"]+)"',
    text,
    re.S,
)
if len(explain_blocks) != 18:
    raise SystemExit(f"Expected 18 explanations, found {len(explain_blocks)}")
for activity_id, title, body, audio_key in explain_blocks:
    add(audio_key, body + " Wenn du bereit bist, tippe auf Jetzt probieren.")

# Feedback and flow
feedback = {
    "correct_more": "Super! Das stimmt. Tippe auf Weiter.",
    "correct_last": "Super! Das stimmt. Tippe auf Fertig.",
    "solution_more": "Schau mal, hier ist die Lösung. Tippe auf Weiter.",
    "solution_last": "Schau mal, hier ist die Lösung. Tippe auf Fertig.",
    "try_again": "Fast! Schau noch einmal genau hin. Du schaffst das.",
    "trace_next": "Super! Jetzt kommt der nächste Strich.",
    "trace_ok_more": "Super gespurt! Tippe auf Weiter.",
    "trace_ok_last": "Super gespurt! Tippe auf Fertig.",
    "trace_continue": "Spure weiter. Nimm dir Zeit.",
    "activity_done": "Geschafft! Das hast du toll gemacht.",
    "name_done": "Dein Name ist fertig! Das hast du toll gemacht.",
    "pause": "Pause. Der Sandkasten macht eine Pause. Bis später, Nori.",
}
for key, value in feedback.items():
    add(key, value)

if len(manifest) != 142:
    raise SystemExit(f"Expected 142 audio keys, found {len(manifest)}")

OUT.write_text(json.dumps(manifest, ensure_ascii=False, indent=2), encoding="utf-8")
print(f"Wrote {len(manifest)} entries to {OUT}")
print("quiz activities:", len(quiz_blocks), "rounds:", len(round_pairs), "trace packs:", len(pack_blocks), "explanations:", len(explain_blocks))
