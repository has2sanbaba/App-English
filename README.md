<p align="center">
  <img src="design/brand/zabanino_logo.png" alt="Zabanino — زبانینو Logo" width="420" />
</p>

<h1 align="center">زبانینو — Zabanino (v3.0.0)</h1>

<p align="center">
  <strong>زبان یاد بگیر، دنیای تازه کشف کن! • Learn a Language, Discover a New World!</strong><br/>
  Kotlin • Jetpack Compose • Material 3 • Room v3 • DataStore • API 21–35 • 100% Offline Core Learning • Zero Ads
</p>

<p align="center">
  <strong><a href="README.fa.md">مستندات کامل فارسی (README.fa.md)</a></strong> •
  <a href="docs/installation-fa.md">Installation (FA)</a> •
  <a href="docs/architecture-fa.md">Architecture (FA)</a> •
  <a href="docs/testing-fa.md">Testing (FA)</a> •
  <a href="docs/private-feedback-setup-fa.md">Private Feedback Setup (FA)</a> •
  <a href="docs/release-fa.md">Signed Release Guide (FA)</a>
</p>

---

## Overview

**زبانینو (Zabanino)** is a complete, offline-first, child-safe native Android English learning app crafted for young learners (ages 8–10) mastering beginner American English (CEFR Pre-A1, independently aligned with Level 1 themes of *Big English 1 – Second Edition* plus original *Pre A1 Starters* practice and 7 printable A4 Cutouts PDFs).

- **Bilingual Zero-Leak Modes**: Default UI is Persian (RTL, `Vazirmatn` font), switchable anytime to **100% Full-Immersion English (LTR, `Nunito` font)** with **zero Persian text leakage** across all 252 exercises, 10 games, flashcards, stories, phonics, and Starters exams.
- **Creators**: `ساخته شده توسط سید مهراد و مرصاد حسینی` (displayed verbatim on the About screen & A4 printables).
- **Independence Disclaimer**: Zabanino is an independent educational Learning Companion and is **not affiliated with, endorsed by, or officially connected to Pearson Education or Cambridge University Press & Assessment**.

## What's New in v3.0.0

- **All-New Brand Identity (`زبانینو / Zabanino`) & Persian-Turquoise Theme**: Redesigned app icon (`design/icons/zabanino_icon_512.png`), bilingual brand banner (`design/brand/zabanino_logo.png`), explorer mascot **Zino (زینو)** with Persian-turquoise scarf (`#0891B2`), and 7 refreshed A4 printable PDFs.
- **Complete Multi-Profile Isolation (`Room v3`, `MIGRATION_2_3`)**:
  - Dedicated **Multi-Profile Hub** (`ProfilesScreen`) reachable in 1 tap from the Home header or Settings — create, edit (name, age 8–10, animal avatar), switch, and delete completely isolated learner profiles.
  - Every profile maintains 100% independent stars, streaks, mastered words, SRS review queues, completed lessons, game scores, badges, and daily-lesson game lock state.
  - **Full Parental Profile Control**: Inside the Parental Control Center (`Profiles` tab), parents can create new child profiles, see clear `Child-created` vs `Parent-created` badges, edit or reset any child's progress, and delete ANY profile — including profiles created by children — with safe confirmation dialogs and complete cascade cleanup.
- **179/179 Dedicated Hand-Crafted Canvas Illustrations**: Replaced generic star placeholders with 179 unique, colorful 2D Compose Canvas illustrations covering every single vocabulary word, CLIL pair, exercise, and game card — verified 100% by automated tests.
- **Pedagogical Overhaul & Smart Hints**: Working 2-level Hint & Smart Assist system across all exercises & games, clear `✓` / `✗` visual option feedback, educational wrong-vs-right Vocabulary Spotlight card explaining *why* an answer is right, combo streak & XP celebrations, and a Mistakes Retry Queue.
- **Specialized Parental Control Center (Zero Multiplication Gate!)**: Replaced multiplication questions with a **salted SHA-256 4-digit Parent PIN** with adult birth-year verification during first-time setup and future PIN-only access, unlocking a 4-tab Parent Dashboard (Weak-Word Analytics & Unit Breakdown, Screen-Time Limit + Quiet Hours + Study-First Game Lock + Unit Access Cap, Full Multi-Profile Management, PIN Security).
- **Private In-App Bug Report & Feature Suggestions**: Offline-first Room outbox + HTTPS private serverless relay (`backend/feedback-relay/worker.js`) creating strictly **private** developer issues — zero secrets in the APK, zero public exposure, zero child PII.
- **Security-Hardened In-App Self-Updater**: User/parent-triggered check against GitHub Releases (`has2sanbaba/App-English`) with SemVer comparison, ABI APK selection, live streaming **SHA-256 checksum verification** against `SHA256SUMS.txt`, package ID & versionCode verification, and `FileProvider` install handoff.

## One-Click Private Feedback Relay

Deploy the serverless private feedback relay to your Cloudflare account:

[![Deploy to Cloudflare](https://deploy.workers.cloudflare.com/button)](https://deploy.workers.cloudflare.com/?url=https://github.com/has2sanbaba/App-English/tree/main/backend/feedback-relay)

See the [private feedback setup guide](docs/private-feedback-setup-fa.md) for configuration details.

## Build & Verify Locally

```bash
python3 scripts/build_and_validate_content.py
python3 scripts/generate_offline_audio.py
./gradlew testDebugUnitTest jacocoTestReport recordRoborazziDebug lintDebug assembleDebug assembleRelease
```

## Distribution

Public distribution is via **GitHub Releases** built by `.github/workflows/android-release.yml` (universal + ABI-split signed APKs with `SHA256SUMS.txt` and build provenance attestation). Room `MIGRATION_1_2` + `MIGRATION_2_3` preserve saved learning data across database upgrades. The package ID is `app.zabanino.kids`.

## License

Licensed under the **Apache License 2.0** — see [LICENSE](LICENSE) and [NOTICE](NOTICE).
