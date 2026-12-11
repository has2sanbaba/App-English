#!/usr/bin/env python3
"""
Generates 100% offline audio assets for Zabanino (زبانینو):
1. Four warm, child-friendly sound effects (WAV) for correct, gentle try-again, celebration, and tap.
2. Clear American English speech (.ogg) for EVERY vocabulary word, example sentence, grammar
   example, dialogue line, mini-story panel, phonics blend drill, value phrase, listening
   exercise stimulus, post-answer pronunciation, and Cambridge Starters listening/speaking prompt.

Uses Microsoft neural American English voice via edge-tts (child-friendly en-US-AnaNeural) when
available in CI build environment, with automatic fallback to espeak-ng, and encodes compact
OGG Vorbis via ffmpeg (supported natively since Android API 21).
"""

import argparse
import asyncio
import json
import math
import os
import shutil
import struct
import subprocess
import sys
import tempfile
import wave
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CONTENT_DIR = ROOT / "app" / "src" / "main" / "assets" / "content"
AUDIO_DIR = ROOT / "app" / "src" / "main" / "assets" / "audio"

VOICE_EN_US = "en-US-AnaNeural"  # Warm, crisp, child-friendly American English neural voice


def resolve_ffmpeg() -> str | None:
    found = shutil.which("ffmpeg")
    if found:
        return found
    try:
        import imageio_ffmpeg
        return imageio_ffmpeg.get_ffmpeg_exe()
    except Exception:
        return None


def write_wav_samples(path: Path, samples: list[float], sample_rate: int = 22050):
    path.parent.mkdir(parents=True, exist_ok=True)
    with wave.open(str(path), "w") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(sample_rate)
        frames = bytearray()
        for s in samples:
            val = max(-1.0, min(1.0, s))
            frames.extend(struct.pack("<h", int(val * 32767)))
        wf.writeframes(bytes(frames))


def synth_tone_sequence(notes, sample_rate: int = 22050, volume: float = 0.28) -> list[float]:
    samples: list[float] = []
    for freq, dur in notes:
        n = int(sample_rate * dur)
        for i in range(n):
            t = i / sample_rate
            env = min(1.0, i / (sample_rate * 0.015)) * max(0.0, 1.0 - (i / n) ** 1.8)
            val = (
                0.70 * math.sin(2 * math.pi * freq * t)
                + 0.20 * math.sin(2 * math.pi * (freq * 2) * t)
                + 0.10 * math.sin(2 * math.pi * (freq * 3) * t)
            )
            samples.append(val * env * volume)
    return samples


def generate_sfx():
    AUDIO_DIR.mkdir(parents=True, exist_ok=True)
    # 1. Correct chime (C5 -> E5 -> G5 bright bell)
    write_wav_samples(
        AUDIO_DIR / "sfx_correct.wav",
        synth_tone_sequence([(523.25, 0.11), (659.25, 0.11), (783.99, 0.22)], volume=0.28),
    )
    # 2. Gentle try-again marimba (never harsh!)
    write_wav_samples(
        AUDIO_DIR / "sfx_try_again.wav",
        synth_tone_sequence([(392.00, 0.14), (349.23, 0.20)], volume=0.20),
    )
    # 3. Celebration fanfare (C5 -> E5 -> G5 -> C6)
    write_wav_samples(
        AUDIO_DIR / "sfx_celebrate.wav",
        synth_tone_sequence([(523.25, 0.10), (659.25, 0.10), (783.99, 0.12), (1046.50, 0.34)], volume=0.30),
    )
    # 4. Soft UI tap
    write_wav_samples(
        AUDIO_DIR / "sfx_tap.wav",
        synth_tone_sequence([(640.0, 0.045)], volume=0.14),
    )
    print("Generated 4 kid-friendly SFX chimes in assets/audio/")


def collect_speech_targets() -> dict[str, str]:
    """
    Collects every unique bundled speech audio asset path -> exact American English script
    across all units, checkpoints, and Cambridge Starters JSON files.
    """
    targets: dict[str, str] = {}

    def add(asset_path: str | None, text_en: str | None):
        if not asset_path or not text_en:
            return
        clean = text_en.strip()
        if not clean:
            return
        fname = Path(asset_path).name
        if fname.endswith(".ogg"):
            targets.setdefault(fname, clean)

    # Series bundles live below content/series/<pack>/; recurse so their vocabulary,
    # dialogue, story and activity audio is synthesized into the offline APK as well.
    for json_path in sorted(CONTENT_DIR.rglob("*.json")):
        if json_path.name in ("manifest.json", "cutouts.json"):
            continue
        data = json.loads(json_path.read_text(encoding="utf-8"))

        # 1. Unit vocabulary words & example sentences
        for v in data.get("vocabulary", []):
            add(v.get("audioAsset"), v.get("wordEn"))
            add(v.get("exampleAudioAsset"), v.get("exampleEn"))

        # 2. Grammar pattern example sentences
        for g in data.get("grammarPatterns", []):
            for ex_item in g.get("examples", []):
                add(ex_item.get("audioAsset"), ex_item.get("en"))

        # 3. Dialogues
        for d in data.get("dialogues", []):
            for ln in d.get("lines", []):
                add(ln.get("audioAsset"), ln.get("textEn"))

        # 4. Mini-story full narration + panels
        story = data.get("story")
        if isinstance(story, dict):
            panels = story.get("panels", [])
            if story.get("audioAsset") and panels:
                add(story.get("audioAsset"), " ".join(p.get("en", "").strip() for p in panels if p.get("en")))
            for panel in panels:
                add(panel.get("audioAsset"), panel.get("en"))

        # 5. Phonics blend drills + individual blend words
        phonics = data.get("phonics")
        if isinstance(phonics, dict):
            blend_words = phonics.get("blendWords", [])
            words = [bw["word"] for bw in blend_words if bw.get("word")]
            overview_text = phonics.get("audioTextEn", "").strip() or (". ".join(words) + "." if words else "")
            if phonics.get("audioAsset") and overview_text:
                add(phonics.get("audioAsset"), overview_text)
            for bw in blend_words:
                add(bw.get("audioAsset"), bw.get("word"))

        # 6. Values practice phrase
        values = data.get("values")
        if isinstance(values, dict):
            add(values.get("audioAsset"), values.get("practicePhraseEn"))

        # 7. Unit & checkpoint exercises (non-spoiling stimulus + post-answer audio)
        for e in data.get("exercises", []):
            add(e.get("audioAsset"), e.get("audioTextEn"))
            add(e.get("answerAudioAsset"), e.get("answerAudioTextEn"))

        # 8. Starters papers & speaking prompts (examiner prompt + model answer separately!)
        for paper in data.get("papers", []):
            for e in paper.get("exercises", []):
                add(e.get("audioAsset"), e.get("audioTextEn"))
                add(e.get("answerAudioAsset"), e.get("answerAudioTextEn"))

        for sp in data.get("speakingPrompts", []):
            add(sp.get("audioAsset"), sp.get("examinerPromptEn"))
            add(sp.get("modelAnswerAudioAsset"), sp.get("modelAnswerEn"))

    return targets


async def synthesize_with_edge_tts(targets: dict[str, str], ffmpeg_exe: str) -> int:
    import edge_tts

    sem = asyncio.Semaphore(6)
    completed = 0
    failed = 0

    async def process_one(fname: str, text: str):
        nonlocal completed, failed
        out_ogg = AUDIO_DIR / fname
        if out_ogg.exists() and out_ogg.stat().st_size > 1024:
            completed += 1
            return
        async with sem:
            for attempt in range(3):
                tmp_mp3 = AUDIO_DIR / f".tmp_{fname}.mp3"
                try:
                    # Bundle clips at true normal speed; the in-app slow control applies a
                    # perceptible 0.68x playback rate (or slow TTS on API 21–22).
                    comm = edge_tts.Communicate(text=text, voice=VOICE_EN_US, rate="+0%")
                    await comm.save(str(tmp_mp3))
                    subprocess.run(
                        [
                            ffmpeg_exe, "-y", "-i", str(tmp_mp3),
                            "-c:a", "libvorbis", "-q:a", "1",
                            "-ar", "22050", "-ac", "1",
                            str(out_ogg),
                        ],
                        check=True,
                        stdout=subprocess.DEVNULL,
                        stderr=subprocess.DEVNULL,
                    )
                    tmp_mp3.unlink(missing_ok=True)
                    completed += 1
                    return
                except Exception:
                    tmp_mp3.unlink(missing_ok=True)
                    await asyncio.sleep(0.6 * (attempt + 1))
            failed += 1

    await asyncio.gather(*(process_one(k, v) for k, v in targets.items()))
    print(f"edge-tts summary: {completed} succeeded, {failed} fell back")
    return completed


def synthesize_remaining_with_espeak(targets: dict[str, str], ffmpeg_exe: str):
    espeak = shutil.which("espeak-ng") or shutil.which("espeak")
    if not espeak:
        return 0
    count = 0
    for fname, text in targets.items():
        out_ogg = AUDIO_DIR / fname
        if out_ogg.exists() and out_ogg.stat().st_size > 800:
            continue
        tmp_wav = AUDIO_DIR / f".tmp_{fname}.wav"
        try:
            subprocess.run(
                [espeak, "-v", "en-us", "-s", "145", "-w", str(tmp_wav), text],
                check=True,
                stdout=subprocess.DEVNULL,
                stderr=subprocess.DEVNULL,
            )
            subprocess.run(
                [
                    ffmpeg_exe, "-y", "-i", str(tmp_wav),
                    "-c:a", "libvorbis", "-q:a", "1",
                    "-ar", "22050", "-ac", "1",
                    str(out_ogg),
                ],
                check=True,
                stdout=subprocess.DEVNULL,
                stderr=subprocess.DEVNULL,
            )
            tmp_wav.unlink(missing_ok=True)
            count += 1
        except Exception as e:
            tmp_wav.unlink(missing_ok=True)
            print(f"WARN: espeak failed for {fname}: {e}")
    return count


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--sfx-only", action="store_true", help="Only generate the four sound effects")
    parser.add_argument("--dry-run", action="store_true", help="Only print speech target counts")
    args = parser.parse_args()

    targets = collect_speech_targets()
    print(f"Collected {len(targets)} unique American English speech clips across all units, sentences, stories, phonics, checkpoints & Starters.")
    if args.dry_run:
        return

    generate_sfx()
    if args.sfx_only:
        return

    ffmpeg_exe = resolve_ffmpeg()
    if not ffmpeg_exe:
        print("ffmpeg not installed; keeping SFX only (Android TTS fallback active at runtime).")
        return

    try:
        import edge_tts  # noqa: F401
        print(f"Synthesizing {len(targets)} offline American English speech clips via edge-tts ({VOICE_EN_US})...")
        asyncio.run(synthesize_with_edge_tts(targets, ffmpeg_exe))
    except Exception as e:
        print(f"edge-tts unavailable ({e}); synthesizing with espeak-ng fallback...")

    fallback_n = synthesize_remaining_with_espeak(targets, ffmpeg_exe)
    if fallback_n:
        print(f"Synthesized {fallback_n} fallback clips via espeak-ng.")

    total_ogg = len(list(AUDIO_DIR.glob("*.ogg")))
    total_mb = sum(p.stat().st_size for p in AUDIO_DIR.glob("*")) / (1024 * 1024)
    print(f"Finished! Bundled {total_ogg} OGG clips + 4 WAV SFX ({total_mb:.2f} MB total) in {AUDIO_DIR}")


if __name__ == "__main__":
    main()
