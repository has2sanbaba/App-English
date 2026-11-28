#!/usr/bin/env python3
"""
Generates compact, clear, child-friendly American English offline pronunciation clips (.ogg)
and pleasant sound effects into app/src/main/assets/audio/.

- Uses edge-tts (en-US-JennyNeural at -10% child-friendly rate) when network is available in CI.
- Falls back to espeak-ng (en-us) if offline.
- Encodes to Ogg Vorbis (libvorbis, 22050 Hz mono, ~24 kbps) which Android MediaPlayer supports
  natively from API 21 (Android 5.0) through Android 15+.
- Also synthesizes lightweight musical SFX chimes (correct, gentle hint, celebration) locally.
"""

import asyncio
import json
import math
import shutil
import struct
import subprocess
import sys
import wave
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CONTENT_DIR = ROOT / "app" / "src" / "main" / "assets" / "content"
AUDIO_DIR = ROOT / "app" / "src" / "main" / "assets" / "audio"


def synth_wav(path: Path, notes, sample_rate=22050):
    """Synthesizes clean gentle bell-like chimes using additive harmonics + exponential decay."""
    frames = bytearray()
    for freq, dur in notes:
        n_samples = int(sample_rate * dur)
        for i in range(n_samples):
            t = i / sample_rate
            env = math.exp(-5.0 * t / max(dur, 0.05)) * min(1.0, t / 0.01)
            val = (
                0.60 * math.sin(2 * math.pi * freq * t)
                + 0.25 * math.sin(2 * math.pi * freq * 2 * t)
                + 0.15 * math.sin(2 * math.pi * freq * 3 * t)
            ) * env * 0.45
            sample = max(-32767, min(32767, int(val * 32767)))
            frames += struct.pack("<h", sample)
    path.parent.mkdir(parents=True, exist_ok=True)
    with wave.open(str(path), "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(sample_rate)
        wf.writeframes(bytes(frames))


def generate_sfx():
    # Cheerful ascending chime for correct answers
    synth_wav(AUDIO_DIR / "sfx_correct.wav", [(523.25, 0.11), (659.25, 0.11), (783.99, 0.22)])
    # Gentle warm double-boop for "let's try again" (never harsh!)
    synth_wav(AUDIO_DIR / "sfx_try_again.wav", [(392.00, 0.14), (349.23, 0.18)])
    # Celebratory star fanfare for completing a lesson/game
    synth_wav(AUDIO_DIR / "sfx_celebrate.wav", [(523.25, 0.10), (659.25, 0.10), (783.99, 0.10), (1046.50, 0.30)])
    # Soft tap pop
    synth_wav(AUDIO_DIR / "sfx_tap.wav", [(680.0, 0.045)])


def collect_clips():
    clips = []
    manifest = json.loads((CONTENT_DIR / "manifest.json").read_text(encoding="utf-8"))
    for uf in manifest["unitFiles"]:
        unit = json.loads((CONTENT_DIR / uf).read_text(encoding="utf-8"))
        for v in unit["vocabulary"]:
            clips.append((v["audioAsset"].replace("audio/", ""), v["wordEn"]))
        for d in unit["dialogues"]:
            for line in d["lines"]:
                clips.append((line["audioAsset"].replace("audio/", ""), line["textEn"]))
    return clips


async def synthesize_with_edge_tts(clips):
    import edge_tts

    has_ffmpeg = shutil.which("ffmpeg") is not None
    sem = asyncio.Semaphore(6)

    async def one(filename: str, text: str):
        out_ogg = AUDIO_DIR / filename
        if out_ogg.exists() and out_ogg.stat().st_size > 200:
            return
        tmp_mp3 = AUDIO_DIR / (filename + ".tmp.mp3")
        async with sem:
            try:
                comm = edge_tts.Communicate(text=text, voice="en-US-JennyNeural", rate="-10%")
                await comm.save(str(tmp_mp3))
                if has_ffmpeg:
                    subprocess.run(
                        [
                            "ffmpeg", "-y", "-loglevel", "error",
                            "-i", str(tmp_mp3),
                            "-ac", "1", "-ar", "22050",
                            "-c:a", "libvorbis", "-q:a", "1",
                            str(out_ogg),
                        ],
                        check=True,
                    )
                    tmp_mp3.unlink(missing_ok=True)
                else:
                    tmp_mp3.rename(out_ogg)
            except Exception as exc:
                tmp_mp3.unlink(missing_ok=True)
                raise exc

    await asyncio.gather(*(one(fn, txt) for fn, txt in clips))


def synthesize_with_espeak(clips):
    has_ffmpeg = shutil.which("ffmpeg") is not None
    for filename, text in clips:
        out_ogg = AUDIO_DIR / filename
        if out_ogg.exists() and out_ogg.stat().st_size > 200:
            continue
        tmp_wav = AUDIO_DIR / (filename + ".tmp.wav")
        subprocess.run(["espeak-ng", "-v", "en-us", "-s", "135", "-w", str(tmp_wav), text], check=True)
        if has_ffmpeg:
            subprocess.run(
                [
                    "ffmpeg", "-y", "-loglevel", "error",
                    "-i", str(tmp_wav),
                    "-ac", "1", "-ar", "22050",
                    "-c:a", "libvorbis", "-q:a", "1",
                    str(out_ogg),
                ],
                check=True,
            )
            tmp_wav.unlink(missing_ok=True)
        else:
            tmp_wav.rename(out_ogg)


def main():
    AUDIO_DIR.mkdir(parents=True, exist_ok=True)
    generate_sfx()
    if "--sfx-only" in sys.argv:
        print("Generated offline SFX chimes.")
        return

    clips = collect_clips()
    print(f"Preparing {len(clips)} American English offline pronunciation clips...")
    try:
        asyncio.run(synthesize_with_edge_tts(clips))
        print(f"Generated {len(clips)} neural American English OGG clips via edge-tts!")
    except Exception as exc:
        print(f"edge-tts unavailable ({exc}); checking espeak-ng fallback...")
        if shutil.which("espeak-ng"):
            synthesize_with_espeak(clips)
            print(f"Generated {len(clips)} American English OGG clips via espeak-ng!")
        else:
            print("No TTS binary installed locally; SFX ready, CI will bundle speech clips.")


if __name__ == "__main__":
    main()
