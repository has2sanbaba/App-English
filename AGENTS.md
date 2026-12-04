# AGENTS.md — Zabanino (زبانینو)

## Project Overview
- **App**: Zabanino (زبانینو, `app.zabanino.kids`), 100% offline Android English learning app (Kotlin, Jetpack Compose, Material 3, Room, DataStore, `minSdk = 21`, `targetSdk = 35`) for Persian-speaking children ages 8–10.
- **Curriculum Data**: Separated JSON bundle in `app/src/main/assets/content/` (mirrored in `content/`), generated & validated via `scripts/build_and_validate_content.py`.
- **Printables**: 7 A4 PDFs in `app/src/main/assets/printables/`, generated via `scripts/generate_printables.py`.
- **Offline Audio**: 4 WAV SFX bundled in `app/src/main/assets/audio/`; `scripts/generate_offline_audio.py --dry-run` currently reports 544 unique American English `.ogg` speech clips generated at CI build time, with offline Android `TextToSpeech(Locale.US)` runtime fallback. No background music is included.

## Engineering Rules
1. Never add `INTERNET` permission, ad SDKs, online analytics, or keystores/secrets to the repository.
2. Keep Persian (`fa`, RTL) as default UI language; render all English educational content LTR using `EnglishText`.
3. Preserve the verbatim About attribution string: `ساخته شده توسط سید مهراد و مرصاد حسینی`.
4. Never copy Pearson or Cambridge copyrighted pages, illustrations, audio, or official exams; tag supplemental drills as `SourceTag.EXTRA_PRACTICE`.
5. Run before merging:
   - `python3 scripts/build_and_validate_content.py`
   - `./gradlew testDebugUnitTest recordRoborazziDebug lintDebug assembleDebug assembleRelease`
