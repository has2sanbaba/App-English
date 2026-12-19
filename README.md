<p align="center">
  <img src="design/brand/zabanino_logo.png" alt="Zabanino — زبانینو Logo" width="420" />
</p>

<h1 align="center">زبانینو — Zabanino (v1.0.0)</h1>

<p align="center">
  <strong>زبان یاد بگیر، دنیای تازه کشف کن! • Learn a Language, Discover a New World!</strong><br/>
  Kotlin • Jetpack Compose • Material 3 • Room v4 • DataStore • API 21–35 • 100% Offline Core Learning • Zero Ads
</p>

<p align="center">
  <strong><a href="README.fa.md">مستندات کامل فارسی (README.fa.md)</a></strong> •
  <a href="docs/installation-fa.md">Installation (FA)</a> •
  <a href="docs/architecture-fa.md">Architecture (FA)</a> •
  <a href="docs/testing-fa.md">Testing (FA)</a> •
  <a href="docs/private-feedback-setup-fa.md">Private Feedback Setup (EN/FA)</a> •
  <a href="docs/release-fa.md">Signed Release Guide (FA)</a>
</p>

---

## Overview

**زبانینو (Zabanino)** is a complete, offline-first, child-safe native Android English learning app crafted for young learners mastering beginner American English (CEFR Pre-A1, independently aligned with Level 1 themes of *Big English 1 – Second Edition* plus original *Pre A1 Starters* practice and 7 printable A4 Cutouts PDFs).

- **Bilingual Zero-Leak Modes**: Default UI is Persian (RTL, `Vazirmatn` font), switchable anytime to **100% Full-Immersion English (LTR, `Nunito` font)** with automated checks for Persian text leakage across learning content and activities.
- **Independence Disclaimer**: Zabanino is an independent educational Learning Companion and is **not affiliated with, endorsed by, or officially connected to Pearson Education or Cambridge University Press & Assessment**.
- **Original practice library (9 bundled packs)**: the catalog currently loads nine original learning packs across Big English 1–6 and New Big Fun 1–3. These are independent practice materials, not complete books or page-by-page reconstructions. Source verification, page mapping, and rights review remain `PENDING_VERIFICATION`; pack availability does not imply verified book coverage. See the [rollout audit](docs/six-level-rollout-fa.md).

## First Bazaar release candidate — v1.0.0 (versionCode 5)

This repository change prepares the first Bazaar listing version only. No APK has been uploaded to Cafe Bazaar and no store publication is claimed.

- **All-New Brand Identity (`زبانینو / Zabanino`) & Persian-Turquoise Theme**: Redesigned app icon (`design/icons/zabanino_icon_512.png`), bilingual brand banner (`design/brand/zabanino_logo.png`), explorer mascot **Zino (زینو)** with Persian-turquoise scarf (`#0891B2`), and 7 refreshed A4 printable PDFs.
- **Complete Multi-Profile Isolation (`Room v4`, `MIGRATION_2_3` + `MIGRATION_3_4`)**:
  - Dedicated **Multi-Profile Hub** (`ProfilesScreen`) reachable in 1 tap from the Home header or Settings — create, edit (name and animal avatar), switch, and delete completely isolated learner profiles.
  - Every profile maintains 100% independent stars, streaks, mastered words, SRS review queues, completed lessons, game scores, badges, and daily-lesson game lock state.
  - **Full Parental Profile Control**: Inside the Parental Control Center (`Profiles` tab), parents can create new child profiles, see clear `Child-created` vs `Parent-created` badges, edit or reset any child's progress, and delete ANY profile — including profiles created by children — with safe confirmation dialogs and complete cascade cleanup.
- **Purpose-drawn vocabulary illustrations**: four restored legacy Canvas catalogs plus seven semantic companion catalogs route all 424 distinct content image keys; run `python3 scripts/audit_illustration_coverage.py` to verify key coverage. The bundled OpenMoji assets and attribution remain in the repository, but the current vocabulary dispatch uses the dedicated Canvas artwork. Fresh Roborazzi screenshots are checked into `docs/screenshots/`; manual semantic/visual review is still needed. See the [image audit](docs/audit/vocabulary-image-audit-fa.md).
- **Fair retries and randomized end review**: Wrong answers no longer reveal the solution. Answer choices and tile order reshuffle on retries, missed questions return in randomized review rounds, and the score reflects first-try answers. Two back presses from root screens are required to exit.
- **Specialized Parental Control Center (Zero Multiplication Gate!)**: Replaced multiplication questions with a **salted SHA-256 4-digit Parent PIN** with a salted security-answer recovery check and future PIN-only access, unlocking a 4-tab Parent Dashboard (Weak-Word Analytics & Unit Breakdown, Screen-Time Limit + Quiet Hours + Study-First Game Lock + Unit Access Cap, Full Multi-Profile Management, PIN Security).
- **Private In-App Bug Report & Feature Suggestions**: Offline-first Room outbox + HTTPS relay to a private developer inbox. Parents can explicitly select up to 3 small image/PDF/text/JSON/CSV attachments; files stay app-private while queued and upload only with the report. The relay stores them in the private inbox repository, so its token requires `Issues` and `Contents` read/write access there. No child profile fields are automatically attached; the form warns against entering identifying details. The client intake key is not a GitHub token and does not expose the Worker token.
- **Parent-triggered release check**: Reads GitHub release metadata on demand, compares semantic versions, and opens only the official GitHub release page in the browser. The app does not download or install APKs and does not request package-install permission.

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

Signed APK artifacts and checksums are prepared by `.github/workflows/android-release.yml`. The first Cafe Bazaar version is configured as `1.0.0` (`versionCode=5`); the APK has not been uploaded or published there. Any marketplace submission remains a manual maintainer action after review. Room migrations preserve saved learning data across database upgrades. The package ID is `app.zabanino.kids`.

## License

Licensed under the **Apache License 2.0** — see [LICENSE](LICENSE) and [NOTICE](NOTICE).
