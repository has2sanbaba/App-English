<p align="center">
  <img src="design/brand/joyword_logo.png" alt="JoyWord Kids — شادزبان Logo" width="380" />
</p>

<h1 align="center">JoyWord Kids — شادزبان (v2.0.0)</h1>

<p align="center">
  <strong>100% Offline, Musical, Kid-Safe Native Android English Learning App for Persian-Speaking Children (Ages 8–10)</strong><br/>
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

**JoyWord Kids (شادزبان)** is a complete, offline-first native Android application crafted for Persian-speaking young learners (ages 8–10) studying beginner American English (CEFR Pre-A1, independently aligned with Level 1 themes of *Big English 1 – Second Edition* plus original *Pre A1 Starters* practice and 7 printable A4 Cutouts PDFs).

- **Default UI**: Persian (RTL, `Vazirmatn` OFL font), switchable anytime to English (LTR, `Nunito` OFL font). English educational content is always rendered cleanly LTR.
- **Creators**: `ساخته شده توسط سید مهراد و مرصاد حسینی` (displayed verbatim on the About screen).
- **Independence Disclaimer**: JoyWord Kids is an independent educational Learning Companion and is **not affiliated with, endorsed by, or officially connected to Pearson Education or Cambridge University Press & Assessment**. All exercises, stories, dialogues, vector illustrations, animal avatars, background music, printable A4 PDFs, and bundled offline audio clips are original works.

## What's New in v2.0.0

- **Brand-New Identity & Launcher Icon**: **شادزبان / JoyWord Kids** featuring **Pipo the Joyful Songbird (پیپو)** in 10 emotional states plus custom adaptive & monochrome Android launcher icons.
- **6 Illustrated Animal Child Avatars**: Foxy, Bunny, Panda, Leo, Kitty, and Teddy in a spacious 3×2 responsive grid during Onboarding and in the Parent multi-profile creator.
- **Complete Sentence & Word Offline Audio (482 Native Clips)**: Dedicated `.ogg` American English audio for all 143 words AND every example sentence, grammar sentence, dialogue line, story panel, phonics word, values motto, post-answer clip, and Starters speaking prompt.
- **Seamless Looping Background Music (`bgm_joyful_loop.ogg`)**: Gentle marimba-and-chime melody that automatically ducks during English speech playback and pauses cleanly when backgrounded.
- **Zero-Spoiler Exercises & Games + Persian Numeral Gate**: Eliminated pre-answer audio spoilers across all 252 exercises and 10 games, added post-answer listening buttons, fixed Persian numeral input (`۲۸`) on the Parent Math Gate, and hardened narrow `360dp` phone layouts across every screen.

## Build & Verify Locally

```bash
python3 scripts/build_and_validate_content.py
python3 scripts/generate_offline_audio.py
./gradlew testDebugUnitTest jacocoTestReport recordRoborazziDebug lintDebug assembleDebug assembleRelease
```

## Distribution

Public distribution is via **GitHub Releases** built by `.github/workflows/android-release.yml` (universal + ABI-split signed APKs with `SHA256SUMS.txt` and build provenance attestation). Keeping `applicationId = "app.petalspeak.kids"` ensures seamless v1 → v2 in-place upgrades. See [docs/release-fa.md](docs/release-fa.md) for signing instructions.

## License

Licensed under the **Apache License 2.0** — see [LICENSE](LICENSE) and [NOTICE](NOTICE).
