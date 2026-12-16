#!/usr/bin/env python3
"""Generate narration MP3s with ElevenLabs. The API key is read from ELEVENLABS_API_KEY."""
import concurrent.futures
import json
import os
import time
import urllib.error
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MANIFEST = ROOT / "design/qa/audio_manifest_v2.json"
OUT_DIR = ROOT / "design/audio_work"
VOICE_ID = "iyscHPBBWOqnjHpyGETU"  # Hannah - Engaging German Storytelling
MODEL_ID = "eleven_v4"
OUTPUT_FORMAT = "mp3_44100_64"
VOICE_SETTINGS = {
    "stability": 0.58,
    "similarity_boost": 0.8,
    "style": 0.1,
    "speed": 0.92,
    "use_speaker_boost": True,
}

def generate_one(key, text, api_key):
    target = OUT_DIR / f"audio_{key}.mp3"
    if target.exists() and target.stat().st_size > 2000:
        return key, "cached", target.stat().st_size
    body = json.dumps({
        "text": text,
        "model_id": MODEL_ID,
        "voice_settings": VOICE_SETTINGS,
    }).encode("utf-8")
    url = f"https://api.elevenlabs.io/v1/text-to-speech/{VOICE_ID}?output_format={OUTPUT_FORMAT}"
    last_error = None
    for attempt in range(1, 5):
        try:
            req = urllib.request.Request(
                url,
                data=body,
                headers={"xi-api-key": api_key, "Content-Type": "application/json"},
                method="POST",
            )
            with urllib.request.urlopen(req, timeout=180) as resp:
                data = resp.read()
            if len(data) < 1000:
                raise RuntimeError(f"too small response ({len(data)} bytes)")
            target.write_bytes(data)
            return key, "ok", len(data)
        except urllib.error.HTTPError as exc:
            last_error = f"HTTP {exc.code}: {exc.read().decode('utf-8', 'ignore')[:300]}"
            if exc.code in (401, 403):
                raise RuntimeError(last_error)
            if exc.code == 429 or 500 <= exc.code < 600:
                time.sleep(min(2 ** attempt, 15))
                continue
            break
        except Exception as exc:  # network errors and transient failures
            last_error = f"{type(exc).__name__}: {str(exc)[:200]}"
            time.sleep(min(2 ** attempt, 15))
    raise RuntimeError(f"{key}: {last_error}")

def main():
    api_key = os.environ.get("ELEVENLABS_API_KEY")
    if not api_key:
        raise SystemExit("ELEVENLABS_API_KEY is not set")
    manifest = json.loads(MANIFEST.read_text(encoding="utf-8"))
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    errors = []
    done = 0
    total = len(manifest)
    with concurrent.futures.ThreadPoolExecutor(max_workers=3) as pool:
        futures = {pool.submit(generate_one, k, v, api_key): k for k, v in manifest.items()}
        for future in concurrent.futures.as_completed(futures):
            key = futures[future]
            try:
                key, status, size = future.result()
                done += 1
                if done % 10 == 0 or done == total:
                    print(f"{done}/{total}  {key}  {status}  {size} bytes", flush=True)
            except Exception as exc:
                errors.append(str(exc))
                print("ERROR", str(exc), flush=True)
    if errors:
        raise SystemExit(f"{len(errors)} errors; first: {errors[0]}")
    print(f"Generated/cached {total} files in {OUT_DIR}")

if __name__ == "__main__":
    main()
