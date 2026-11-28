<p align="center">
  <img src="design/brand/petalspeak_logo.png" alt="PetalSpeak Kids Logo" width="380" />
</p>

<h1 align="center">PetalSpeak Kids — جوانه‌زبان</h1>

<p align="center">
  <strong>100% Offline, Kid-Safe Native Android English Learning App for Persian-Speaking Children (Ages 8–10)</strong><br/>
  Kotlin • Jetpack Compose • Material 3 • Room • DataStore • API 21–35 • Zero Ads • Zero Internet Permission
</p>

<p align="center">
  <strong><a href="README.fa.md">مستندات کامل فارسی (README.fa.md)</a></strong> •
  <a href="docs/installation-fa.md">Installation (FA)</a> •
  <a href="docs/architecture-fa.md">Architecture (FA)</a> •
  <a href="docs/testing-fa.md">Testing (FA)</a> •
  <a href="docs/release-fa.md">Signed Release Guide (FA)</a>
</p>

---

## Overview

**PetalSpeak Kids (جوانه‌زبان)** is a complete, offline-first native Android application crafted for Persian-speaking young learners (ages 8–10) studying beginner American English (CEFR Pre-A1, independently aligned with Level 1 themes of *Big English 1 – Second Edition* plus original *Pre A1 Starters* practice and printable A4 Cutouts).

- **Default UI**: Persian (RTL, `Vazirmatn` OFL font), switchable anytime to English (LTR, `Nunito` OFL font). English educational content is always rendered cleanly LTR.
- **Creators**: `ساخته شده توسط سید مهراد و مرصاد حسینی` (displayed verbatim on the About screen).
- **Independence Disclaimer**: PetalSpeak Kids is an independent educational Learning Companion and is **not affiliated with, endorsed by, or officially connected to Pearson Education or Cambridge University Press & Assessment**. All exercises, stories, dialogues, vector illustrations, printable A4 PDFs, and bundled offline audio clips are original works.

## Highlights

- **Full Curriculum Bundle (Data-Driven JSON + Runtime Validator)**: Welcome to Class! + Units 1–9 (143 words, 252 interactive exercises, Phonics, CLIL, Culture, Values, Stories) + Checkpoints 1–3 + Pre A1 Starters Practice (1–5 Shields + Speaking Prep) + 7 A4 Printable PDF Cutouts Kits.
- **Mascot**: Custom vector **Pip the Little Owl (پیپ)** with 10 emotional states.
- **10 Playable Educational Games**: Word Quest, Memory Match, Picture Detective, Listen & Catch, Sentence Builder, Spelling Race, Vocabulary Bingo (3×3), Mystery Box, Dialogue Theater, and Unit Challenge.
- **Smart Learning**: SM-2 inspired Spaced Repetition (`SpacedRepetitionEngine`), Adaptive Difficulty, rule-based `Extra Practice` generator, offline bundled American English audio (`.ogg` + `TextToSpeech` fallback with slow mode), local Multi-Profile support behind a Parent Math Gate, and encouraging non-punitive badges.
- **Adaptive & Accessible**: Supports all 5 Window Width Size Classes (`NavigationBar` / `NavigationRail`), Light/Dark themes, 1.5x font scale, reduce-motion toggle, 48dp touch targets, and TalkBack labels.
- **Privacy & Security**: Zero `INTERNET` permission, zero ads/analytics/PII, `allowBackup="false"`, scoped `FileProvider` for A4 PDFs, `IntentValidator`, R8 full mode, SHA-pinned GitHub Actions, and CodeQL.

## Build & Verify Locally

```bash
python3 scripts/build_and_validate_content.py
python3 scripts/generate_offline_audio.py
./gradlew testDebugUnitTest jacocoTestReport recordRoborazziDebug lintDebug assembleDebug assembleRelease
```

## Distribution

Public distribution is exclusively via **GitHub Releases** built by `.github/workflows/android-release.yml` (universal + ABI-split signed APKs with `SHA256SUMS.txt` and build provenance attestation). See [docs/release-fa.md](docs/release-fa.md) to configure the 4 signing secrets before tagging `v1.0.0`.

## License

Licensed under the **Apache License 2.0** — see [LICENSE](LICENSE) and [NOTICE](NOTICE).
