# گزارش راستی‌آزمایی خودکار CI — زبانینو (Zabanino v3.0.0)

- **تست‌های خودکار JUnit / Room / Compose / Navigation / 12-Size Matrix**: `53` تست اجرا شد (`0` شکست، `0` خطا، `0` ردشده)
- **پوشش کد (JaCoCo Line Coverage)**: `4.8% (507/10504 lines)`
- **تحلیل استاتیک Android Lint**: `0` خطا (Error/Fatal)، `25` هشدار (Warning)
- **اسکرین‌شات‌های واقعی ثبت‌شده با Roborazzi Native Graphics**: `34` تصویر در `docs/screenshots/`
- **فایل‌های صوتی آفلاین بسته‌بندی‌شده در APK**: `544` کلیپ گفتار انگلیسی (`.ogg`) طبق شمارش فعلی `scripts/generate_offline_audio.py --dry-run` + `4` افکت صوتی (`.wav`؛ موسیقی پس‌زمینه در نسخهٔ فعلی وجود ندارد).

## بسته‌های خروجی APK تولیدشده در CI
| فایل APK | حجم | پیشوند SHA-256 |
| --- | --- | --- |
| `zabanino-v3.0.0-arm64-v8a-debug.apk` | 26.32 MB | `4705cc642ff5cd4b...` |
| `zabanino-v3.0.0-armeabi-v7a-debug.apk` | 26.32 MB | `bcdfc3f0449f02ae...` |
| `zabanino-v3.0.0-universal-debug.apk` | 26.34 MB | `ca2541cfd81683cb...` |
| `zabanino-v3.0.0-x86-debug.apk` | 26.32 MB | `e7f8349ff40bd891...` |
| `zabanino-v3.0.0-x86_64-debug.apk` | 26.32 MB | `1c35f5f1ebb57889...` |
| `zabanino-v3.0.0-arm64-v8a-release-unsigned.apk` | 9.12 MB | `a2d211fafb02c1a6...` |
| `zabanino-v3.0.0-armeabi-v7a-release-unsigned.apk` | 9.12 MB | `cb4f36e4950e3ea3...` |
| `zabanino-v3.0.0-universal-release-unsigned.apk` | 9.14 MB | `0ac289e6faf9a83e...` |
| `zabanino-v3.0.0-x86-release-unsigned.apk` | 9.12 MB | `308debaff0b90fcf...` |
| `zabanino-v3.0.0-x86_64-release-unsigned.apk` | 9.12 MB | `0c0e6926646fb0e9...` |

## فهرست اسکرین‌شات‌های واقعی ثبت‌شده
- `01_splash_fa.png`
- `02_onboarding_fa.png`
- `03_home_compact_fa.png`
- `04_home_dark_mode_fa.png`
- `05_home_english_ltr.png`
- `06_home_font_scale_1_5x.png`
- `07_curriculum_map_fa.png`
- `08_unit1_overview_fa.png`
- `09_lesson_interactive_fa.png`
- `10_vocab_flashcards_fa.png`
- `11_exercise_runner_fa.png`
- `12_games_hub_fa.png`
- `13_game_memory_match_fa.png`
- `14_listening_studio_fa.png`
- `15_checkpoint_fa.png`
- `16_cambridge_starters_fa.png`
- `17_cutouts_printables_fa.png`
- `18_progress_badges_fa.png`
- `19_settings_fa.png`
- `20_about_screen_fa.png`
- `21_tablet_900x1000_fa.png`
- `22_landscape_900x400_fa.png`
- `23_foldable_610x500_fa.png`
- `24_narrow_360dp_onboarding_fa.png`
- `25_narrow_360dp_home_fa.png`
- `26_narrow_360dp_vocab_fa.png`
- `27_narrow_360dp_lesson_fa.png`
- `28_parent_gate_non_math_fa.png`
- `29_exercise_runner_en.png`
- `30_private_feedback_fa.png`
- `31_app_update_fa.png`
- `32_games_hub_en.png`
- `33_profiles_hub_fa.png`
- `34_parent_profiles_tab_fa.png`
