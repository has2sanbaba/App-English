# فهرست ردیفی ممیزی فایل‌های tracked

**تعداد مبنا: 570 فایل**؛ این جدول همهٔ فایل‌هایی را که `git ls-files` در commit مبنا برگرداند، یک‌به‌یک نام می‌برد. فایل‌های گزارش ممیزی و دو تست Python تازه که پس از baseline ساخته شدند در این شمار نیستند و در Git untracked محسوب می‌شوند. وضعیت «فهرست‌برداری» به معنی بازبینی محتوایی کامل نیست.

تعریف status: `بازبینی هدفمند` = محتوای فایل در بخش مربوط به ممیزی خوانده/بررسی شد، اما لزوماً همهٔ رفتارهای آن اجرا نشده؛ `نحو/امضای ماشینی` = فقط parse یا signature check؛ `فهرست‌برداری` = نام/مسیر/نوع ثبت شده و محتوای آن هنوز دستی audit نشده.

| # | فایل | وضعیت بررسی همین دور | حدود بررسی |
|---:|---|---|---|
| 1 | `.github/CODEOWNERS` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 2 | `.github/ISSUE_TEMPLATE/bug_report.md` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 3 | `.github/ISSUE_TEMPLATE/feature_request.md` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 4 | `.github/PULL_REQUEST_TEMPLATE.md` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 5 | `.github/dependabot.yml` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 6 | `.github/workflows/android-ci.yml` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 7 | `.github/workflows/android-release.yml` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 8 | `.github/workflows/codeql.yml` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 9 | `.github/workflows/feedback-relay-smoke-test.yml` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 10 | `.github/workflows/visual-capture.yml` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 11 | `.gitignore` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 12 | `AGENTS.md` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 13 | `CHANGELOG.fa.md` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 14 | `CODE_OF_CONDUCT.md` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 15 | `CONTRIBUTING.fa.md` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 16 | `LICENSE` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 17 | `NOTICE` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 18 | `README.fa.md` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 19 | `README.md` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 20 | `SECURITY.md` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 21 | `app/build.gradle.kts` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 22 | `app/proguard-rules.pro` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 23 | `app/src/main/AndroidManifest.xml` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 24 | `app/src/main/assets/audio/sfx_celebrate.wav` | ساختار ماشینی: PASS | با Python wave خوانده شد؛ شنیدن/کیفیت صوتی انجام نشده. |
| 25 | `app/src/main/assets/audio/sfx_correct.wav` | ساختار ماشینی: PASS | با Python wave خوانده شد؛ شنیدن/کیفیت صوتی انجام نشده. |
| 26 | `app/src/main/assets/audio/sfx_tap.wav` | ساختار ماشینی: PASS | با Python wave خوانده شد؛ شنیدن/کیفیت صوتی انجام نشده. |
| 27 | `app/src/main/assets/audio/sfx_try_again.wav` | ساختار ماشینی: PASS | با Python wave خوانده شد؛ شنیدن/کیفیت صوتی انجام نشده. |
| 28 | `app/src/main/assets/content/checkpoint_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 29 | `app/src/main/assets/content/checkpoint_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 30 | `app/src/main/assets/content/checkpoint_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 31 | `app/src/main/assets/content/cutouts.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 32 | `app/src/main/assets/content/manifest.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 33 | `app/src/main/assets/content/series/bigenglish-2/manifest.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 34 | `app/src/main/assets/content/series/bigenglish-2/unit_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 35 | `app/src/main/assets/content/series/bigenglish-2/unit_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 36 | `app/src/main/assets/content/series/bigenglish-2/unit_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 37 | `app/src/main/assets/content/series/bigenglish-2/unit_04.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 38 | `app/src/main/assets/content/series/bigenglish-2/unit_05.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 39 | `app/src/main/assets/content/series/bigenglish-2/unit_06.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 40 | `app/src/main/assets/content/series/bigenglish-2/unit_07.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 41 | `app/src/main/assets/content/series/bigenglish-2/unit_08.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 42 | `app/src/main/assets/content/series/bigenglish-2/unit_09.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 43 | `app/src/main/assets/content/series/bigenglish-3/manifest.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 44 | `app/src/main/assets/content/series/bigenglish-3/unit_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 45 | `app/src/main/assets/content/series/bigenglish-3/unit_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 46 | `app/src/main/assets/content/series/bigenglish-3/unit_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 47 | `app/src/main/assets/content/series/bigenglish-3/unit_04.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 48 | `app/src/main/assets/content/series/bigenglish-3/unit_05.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 49 | `app/src/main/assets/content/series/bigenglish-3/unit_06.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 50 | `app/src/main/assets/content/series/bigenglish-3/unit_07.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 51 | `app/src/main/assets/content/series/bigenglish-3/unit_08.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 52 | `app/src/main/assets/content/series/bigenglish-3/unit_09.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 53 | `app/src/main/assets/content/series/bigenglish-4/manifest.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 54 | `app/src/main/assets/content/series/bigenglish-4/unit_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 55 | `app/src/main/assets/content/series/bigenglish-4/unit_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 56 | `app/src/main/assets/content/series/bigenglish-4/unit_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 57 | `app/src/main/assets/content/series/bigenglish-4/unit_04.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 58 | `app/src/main/assets/content/series/bigenglish-4/unit_05.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 59 | `app/src/main/assets/content/series/bigenglish-4/unit_06.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 60 | `app/src/main/assets/content/series/bigenglish-4/unit_07.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 61 | `app/src/main/assets/content/series/bigenglish-4/unit_08.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 62 | `app/src/main/assets/content/series/bigenglish-4/unit_09.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 63 | `app/src/main/assets/content/series/bigenglish-5/manifest.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 64 | `app/src/main/assets/content/series/bigenglish-5/unit_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 65 | `app/src/main/assets/content/series/bigenglish-5/unit_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 66 | `app/src/main/assets/content/series/bigenglish-5/unit_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 67 | `app/src/main/assets/content/series/bigenglish-5/unit_04.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 68 | `app/src/main/assets/content/series/bigenglish-5/unit_05.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 69 | `app/src/main/assets/content/series/bigenglish-5/unit_06.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 70 | `app/src/main/assets/content/series/bigenglish-5/unit_07.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 71 | `app/src/main/assets/content/series/bigenglish-5/unit_08.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 72 | `app/src/main/assets/content/series/bigenglish-5/unit_09.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 73 | `app/src/main/assets/content/series/bigenglish-6/manifest.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 74 | `app/src/main/assets/content/series/bigenglish-6/unit_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 75 | `app/src/main/assets/content/series/bigenglish-6/unit_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 76 | `app/src/main/assets/content/series/bigenglish-6/unit_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 77 | `app/src/main/assets/content/series/bigenglish-6/unit_04.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 78 | `app/src/main/assets/content/series/bigenglish-6/unit_05.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 79 | `app/src/main/assets/content/series/bigenglish-6/unit_06.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 80 | `app/src/main/assets/content/series/bigenglish-6/unit_07.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 81 | `app/src/main/assets/content/series/bigenglish-6/unit_08.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 82 | `app/src/main/assets/content/series/bigenglish-6/unit_09.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 83 | `app/src/main/assets/content/series/newbigfun-1/manifest.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 84 | `app/src/main/assets/content/series/newbigfun-1/unit_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 85 | `app/src/main/assets/content/series/newbigfun-1/unit_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 86 | `app/src/main/assets/content/series/newbigfun-1/unit_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 87 | `app/src/main/assets/content/series/newbigfun-1/unit_04.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 88 | `app/src/main/assets/content/series/newbigfun-1/unit_05.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 89 | `app/src/main/assets/content/series/newbigfun-1/unit_06.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 90 | `app/src/main/assets/content/series/newbigfun-1/unit_07.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 91 | `app/src/main/assets/content/series/newbigfun-1/unit_08.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 92 | `app/src/main/assets/content/series/newbigfun-1/unit_09.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 93 | `app/src/main/assets/content/series/newbigfun-2/manifest.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 94 | `app/src/main/assets/content/series/newbigfun-2/unit_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 95 | `app/src/main/assets/content/series/newbigfun-2/unit_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 96 | `app/src/main/assets/content/series/newbigfun-2/unit_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 97 | `app/src/main/assets/content/series/newbigfun-2/unit_04.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 98 | `app/src/main/assets/content/series/newbigfun-2/unit_05.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 99 | `app/src/main/assets/content/series/newbigfun-2/unit_06.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 100 | `app/src/main/assets/content/series/newbigfun-2/unit_07.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 101 | `app/src/main/assets/content/series/newbigfun-2/unit_08.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 102 | `app/src/main/assets/content/series/newbigfun-2/unit_09.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 103 | `app/src/main/assets/content/series/newbigfun-3/manifest.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 104 | `app/src/main/assets/content/series/newbigfun-3/unit_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 105 | `app/src/main/assets/content/series/newbigfun-3/unit_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 106 | `app/src/main/assets/content/series/newbigfun-3/unit_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 107 | `app/src/main/assets/content/series/newbigfun-3/unit_04.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 108 | `app/src/main/assets/content/series/newbigfun-3/unit_05.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 109 | `app/src/main/assets/content/series/newbigfun-3/unit_06.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 110 | `app/src/main/assets/content/series/newbigfun-3/unit_07.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 111 | `app/src/main/assets/content/series/newbigfun-3/unit_08.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 112 | `app/src/main/assets/content/series/newbigfun-3/unit_09.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 113 | `app/src/main/assets/content/series_catalog.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 114 | `app/src/main/assets/content/starters.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 115 | `app/src/main/assets/content/unit_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 116 | `app/src/main/assets/content/unit_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 117 | `app/src/main/assets/content/unit_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 118 | `app/src/main/assets/content/unit_04.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 119 | `app/src/main/assets/content/unit_05.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 120 | `app/src/main/assets/content/unit_06.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 121 | `app/src/main/assets/content/unit_07.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 122 | `app/src/main/assets/content/unit_08.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 123 | `app/src/main/assets/content/unit_09.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 124 | `app/src/main/assets/content/welcome.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 125 | `app/src/main/assets/illustrations/OpenMoji-LICENSE.txt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 126 | `app/src/main/assets/printables/cutout_01_classroom_flashcards.pdf` | امضای ماشینی: PASS | سرآیند `%PDF-` تأیید شد؛ صفحات/فونت/حقوق محتوا به‌صورت کامل render و بازبینی نشده. |
| 127 | `app/src/main/assets/printables/cutout_02_family_body_matching.pdf` | امضای ماشینی: PASS | سرآیند `%PDF-` تأیید شد؛ صفحات/فونت/حقوق محتوا به‌صورت کامل render و بازبینی نشده. |
| 128 | `app/src/main/assets/printables/cutout_03_clothes_dressup_cards.pdf` | امضای ماشینی: PASS | سرآیند `%PDF-` تأیید شد؛ صفحات/فونت/حقوق محتوا به‌صورت کامل render و بازبینی نشده. |
| 129 | `app/src/main/assets/printables/cutout_04_home_farm_worksheets.pdf` | امضای ماشینی: PASS | سرآیند `%PDF-` تأیید شد؛ صفحات/فونت/حقوق محتوا به‌صورت کامل render و بازبینی نشده. |
| 130 | `app/src/main/assets/printables/cutout_05_party_toys_wordcards.pdf` | امضای ماشینی: PASS | سرآیند `%PDF-` تأیید شد؛ صفحات/فونت/حقوق محتوا به‌صورت کامل render و بازبینی نشده. |
| 131 | `app/src/main/assets/printables/cutout_06_playtime_boardgame.pdf` | امضای ماشینی: PASS | سرآیند `%PDF-` تأیید شد؛ صفحات/فونت/حقوق محتوا به‌صورت کامل render و بازبینی نشده. |
| 132 | `app/src/main/assets/printables/cutout_07_starters_practice_sheet.pdf` | امضای ماشینی: PASS | سرآیند `%PDF-` تأیید شد؛ صفحات/فونت/حقوق محتوا به‌صورت کامل render و بازبینی نشده. |
| 133 | `app/src/main/java/app/zabanino/kids/MainActivity.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 134 | `app/src/main/java/app/zabanino/kids/ZabaninoApplication.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 135 | `app/src/main/java/app/zabanino/kids/core/SourceAttribution.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 136 | `app/src/main/java/app/zabanino/kids/core/adaptive/AdaptiveLayout.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 137 | `app/src/main/java/app/zabanino/kids/core/audio/OfflineAudioEngine.kt` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 138 | `app/src/main/java/app/zabanino/kids/core/localization/AppStrings.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 139 | `app/src/main/java/app/zabanino/kids/core/network/AppUpdateManager.kt` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 140 | `app/src/main/java/app/zabanino/kids/core/network/PrivateFeedbackClient.kt` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 141 | `app/src/main/java/app/zabanino/kids/core/security/IntentValidator.kt` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 142 | `app/src/main/java/app/zabanino/kids/core/security/ParentGateCrypto.kt` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 143 | `app/src/main/java/app/zabanino/kids/core/theme/Theme.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 144 | `app/src/main/java/app/zabanino/kids/data/content/ContentRepository.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 145 | `app/src/main/java/app/zabanino/kids/data/content/ContentValidator.kt` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 146 | `app/src/main/java/app/zabanino/kids/data/content/LearningSeriesCatalogRepository.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 147 | `app/src/main/java/app/zabanino/kids/data/database/Daos.kt` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 148 | `app/src/main/java/app/zabanino/kids/data/database/Entities.kt` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 149 | `app/src/main/java/app/zabanino/kids/data/database/ZabaninoDatabase.kt` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 150 | `app/src/main/java/app/zabanino/kids/data/model/CurriculumModels.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 151 | `app/src/main/java/app/zabanino/kids/data/model/LearnerAgePolicy.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 152 | `app/src/main/java/app/zabanino/kids/data/model/LearningSeriesModels.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 153 | `app/src/main/java/app/zabanino/kids/data/settings/AppSettingsRepository.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 154 | `app/src/main/java/app/zabanino/kids/domain/exercisegenerator/CustomExerciseGenerator.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 155 | `app/src/main/java/app/zabanino/kids/domain/exercisegenerator/QuizEvaluator.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 156 | `app/src/main/java/app/zabanino/kids/domain/gamification/GamificationEngine.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 157 | `app/src/main/java/app/zabanino/kids/domain/spacedrepetition/SpacedRepetitionEngine.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 158 | `app/src/main/java/app/zabanino/kids/ui/components/ChildAvatars.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 159 | `app/src/main/java/app/zabanino/kids/ui/components/CommonUi.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 160 | `app/src/main/java/app/zabanino/kids/ui/components/OpenMojiIllustrationResources.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 161 | `app/src/main/java/app/zabanino/kids/ui/components/PipMascot.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 162 | `app/src/main/java/app/zabanino/kids/ui/components/WordIllustration.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 163 | `app/src/main/java/app/zabanino/kids/ui/features/assessments/CheckpointAndStartersScreens.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 164 | `app/src/main/java/app/zabanino/kids/ui/features/audio/ListeningSpeakingScreen.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 165 | `app/src/main/java/app/zabanino/kids/ui/features/curriculum/CurriculumAndUnitScreens.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 166 | `app/src/main/java/app/zabanino/kids/ui/features/cutouts/CutoutsPrintablesScreen.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 167 | `app/src/main/java/app/zabanino/kids/ui/features/exercise/ExerciseAudioCue.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 168 | `app/src/main/java/app/zabanino/kids/ui/features/exercise/ExerciseQueuePolicy.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 169 | `app/src/main/java/app/zabanino/kids/ui/features/exercise/ExerciseRunnerScreen.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 170 | `app/src/main/java/app/zabanino/kids/ui/features/games/GameHubAndPlayScreens.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 171 | `app/src/main/java/app/zabanino/kids/ui/features/home/HomeDashboardScreen.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 172 | `app/src/main/java/app/zabanino/kids/ui/features/lesson/LessonAndVocabScreens.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 173 | `app/src/main/java/app/zabanino/kids/ui/features/library/LearningSeriesLibraryScreen.kt` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 174 | `app/src/main/java/app/zabanino/kids/ui/features/onboarding/SplashAndOnboardingScreens.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 175 | `app/src/main/java/app/zabanino/kids/ui/features/progress/ProgressAchievementsReviewScreens.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 176 | `app/src/main/java/app/zabanino/kids/ui/features/settings/FeedbackAndUpdateScreens.kt` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 177 | `app/src/main/java/app/zabanino/kids/ui/features/settings/ProfilesScreen.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 178 | `app/src/main/java/app/zabanino/kids/ui/features/settings/SettingsParentAboutScreens.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 179 | `app/src/main/java/app/zabanino/kids/ui/navigation/ZabaninoNavGraph.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 180 | `app/src/main/java/app/zabanino/kids/ui/state/AppContainer.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 181 | `app/src/main/java/app/zabanino/kids/ui/state/AppViewModel.kt` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 182 | `app/src/main/res/drawable/ic_launcher_background.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 183 | `app/src/main/res/drawable/ic_launcher_foreground.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 184 | `app/src/main/res/drawable/ic_launcher_monochrome.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 185 | `app/src/main/res/drawable/openmoji_0031_fe0f_20e3.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 186 | `app/src/main/res/drawable/openmoji_0032_fe0f_20e3.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 187 | `app/src/main/res/drawable/openmoji_0033_fe0f_20e3.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 188 | `app/src/main/res/drawable/openmoji_0034_fe0f_20e3.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 189 | `app/src/main/res/drawable/openmoji_0035_fe0f_20e3.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 190 | `app/src/main/res/drawable/openmoji_1f195.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 191 | `app/src/main/res/drawable/openmoji_1f32d.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 192 | `app/src/main/res/drawable/openmoji_1f347.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 193 | `app/src/main/res/drawable/openmoji_1f34e.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 194 | `app/src/main/res/drawable/openmoji_1f353.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 195 | `app/src/main/res/drawable/openmoji_1f354.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 196 | `app/src/main/res/drawable/openmoji_1f355.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 197 | `app/src/main/res/drawable/openmoji_1f35f.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 198 | `app/src/main/res/drawable/openmoji_1f368.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 199 | `app/src/main/res/drawable/openmoji_1f36b.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 200 | `app/src/main/res/drawable/openmoji_1f36c.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 201 | `app/src/main/res/drawable/openmoji_1f370.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 202 | `app/src/main/res/drawable/openmoji_1f373.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 203 | `app/src/main/res/drawable/openmoji_1f374.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 204 | `app/src/main/res/drawable/openmoji_1f37d.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 205 | `app/src/main/res/drawable/openmoji_1f381.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 206 | `app/src/main/res/drawable/openmoji_1f38e.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 207 | `app/src/main/res/drawable/openmoji_1f392.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 208 | `app/src/main/res/drawable/openmoji_1f3a4.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 209 | `app/src/main/res/drawable/openmoji_1f3a8.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 210 | `app/src/main/res/drawable/openmoji_1f3ae.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 211 | `app/src/main/res/drawable/openmoji_1f3b2.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 212 | `app/src/main/res/drawable/openmoji_1f3c0.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 213 | `app/src/main/res/drawable/openmoji_1f3c3.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 214 | `app/src/main/res/drawable/openmoji_1f3ca.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 215 | `app/src/main/res/drawable/openmoji_1f3cb.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 216 | `app/src/main/res/drawable/openmoji_1f401.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 217 | `app/src/main/res/drawable/openmoji_1f404.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 218 | `app/src/main/res/drawable/openmoji_1f40d.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 219 | `app/src/main/res/drawable/openmoji_1f40e.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 220 | `app/src/main/res/drawable/openmoji_1f410.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 221 | `app/src/main/res/drawable/openmoji_1f411.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 222 | `app/src/main/res/drawable/openmoji_1f414.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 223 | `app/src/main/res/drawable/openmoji_1f418.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 224 | `app/src/main/res/drawable/openmoji_1f422.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 225 | `app/src/main/res/drawable/openmoji_1f423.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 226 | `app/src/main/res/drawable/openmoji_1f426.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 227 | `app/src/main/res/drawable/openmoji_1f431.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 228 | `app/src/main/res/drawable/openmoji_1f436.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 229 | `app/src/main/res/drawable/openmoji_1f438.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 230 | `app/src/main/res/drawable/openmoji_1f440.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 231 | `app/src/main/res/drawable/openmoji_1f441.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 232 | `app/src/main/res/drawable/openmoji_1f442.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 233 | `app/src/main/res/drawable/openmoji_1f443.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 234 | `app/src/main/res/drawable/openmoji_1f444.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 235 | `app/src/main/res/drawable/openmoji_1f445.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 236 | `app/src/main/res/drawable/openmoji_1f44b.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 237 | `app/src/main/res/drawable/openmoji_1f44f.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 238 | `app/src/main/res/drawable/openmoji_1f452.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 239 | `app/src/main/res/drawable/openmoji_1f455.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 240 | `app/src/main/res/drawable/openmoji_1f456.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 241 | `app/src/main/res/drawable/openmoji_1f457.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 242 | `app/src/main/res/drawable/openmoji_1f45a.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 243 | `app/src/main/res/drawable/openmoji_1f45f.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 244 | `app/src/main/res/drawable/openmoji_1f462.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 245 | `app/src/main/res/drawable/openmoji_1f464.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 246 | `app/src/main/res/drawable/openmoji_1f466.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 247 | `app/src/main/res/drawable/openmoji_1f467.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 248 | `app/src/main/res/drawable/openmoji_1f468.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 249 | `app/src/main/res/drawable/openmoji_1f469.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 250 | `app/src/main/res/drawable/openmoji_1f471.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 251 | `app/src/main/res/drawable/openmoji_1f474.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 252 | `app/src/main/res/drawable/openmoji_1f475.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 253 | `app/src/main/res/drawable/openmoji_1f483.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 254 | `app/src/main/res/drawable/openmoji_1f4aa.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 255 | `app/src/main/res/drawable/openmoji_1f4c5.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 256 | `app/src/main/res/drawable/openmoji_1f4cf.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 257 | `app/src/main/res/drawable/openmoji_1f4d5.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 258 | `app/src/main/res/drawable/openmoji_1f4d6.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 259 | `app/src/main/res/drawable/openmoji_1f4da.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 260 | `app/src/main/res/drawable/openmoji_1f4f1.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 261 | `app/src/main/res/drawable/openmoji_1f51f.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 262 | `app/src/main/res/drawable/openmoji_1f534.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 263 | `app/src/main/res/drawable/openmoji_1f535.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 264 | `app/src/main/res/drawable/openmoji_1f539.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 265 | `app/src/main/res/drawable/openmoji_1f53a.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 266 | `app/src/main/res/drawable/openmoji_1f58a.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 267 | `app/src/main/res/drawable/openmoji_1f58c.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 268 | `app/src/main/res/drawable/openmoji_1f58d.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 269 | `app/src/main/res/drawable/openmoji_1f5a5.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 270 | `app/src/main/res/drawable/openmoji_1f5bc.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 271 | `app/src/main/res/drawable/openmoji_1f5dd.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 272 | `app/src/main/res/drawable/openmoji_1f5e3.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 273 | `app/src/main/res/drawable/openmoji_1f634.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 274 | `app/src/main/res/drawable/openmoji_1f64c.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 275 | `app/src/main/res/drawable/openmoji_1f686.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 276 | `app/src/main/res/drawable/openmoji_1f697.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 277 | `app/src/main/res/drawable/openmoji_1f6aa.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 278 | `app/src/main/res/drawable/openmoji_1f6b2.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 279 | `app/src/main/res/drawable/openmoji_1f6bd.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 280 | `app/src/main/res/drawable/openmoji_1f6c0.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 281 | `app/src/main/res/drawable/openmoji_1f6cb.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 282 | `app/src/main/res/drawable/openmoji_1f6cf.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 283 | `app/src/main/res/drawable/openmoji_1f6fc.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 284 | `app/src/main/res/drawable/openmoji_1f7e0.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 285 | `app/src/main/res/drawable/openmoji_1f7e1.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 286 | `app/src/main/res/drawable/openmoji_1f7e2.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 287 | `app/src/main/res/drawable/openmoji_1f7e3.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 288 | `app/src/main/res/drawable/openmoji_1f7e4.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 289 | `app/src/main/res/drawable/openmoji_1f7e6.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 290 | `app/src/main/res/drawable/openmoji_1f90c.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 291 | `app/src/main/res/drawable/openmoji_1f916.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 292 | `app/src/main/res/drawable/openmoji_1f91d.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 293 | `app/src/main/res/drawable/openmoji_1f94a.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 294 | `app/src/main/res/drawable/openmoji_1f957.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 295 | `app/src/main/res/drawable/openmoji_1f95b.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 296 | `app/src/main/res/drawable/openmoji_1f964.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 297 | `app/src/main/res/drawable/openmoji_1f96a.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 298 | `app/src/main/res/drawable/openmoji_1f975.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 299 | `app/src/main/res/drawable/openmoji_1f976.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 300 | `app/src/main/res/drawable/openmoji_1f986.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 301 | `app/src/main/res/drawable/openmoji_1f9b5.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 302 | `app/src/main/res/drawable/openmoji_1f9b6.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 303 | `app/src/main/res/drawable/openmoji_1f9c2.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 304 | `app/src/main/res/drawable/openmoji_1f9cd.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 305 | `app/src/main/res/drawable/openmoji_1f9d1.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 306 | `app/src/main/res/drawable/openmoji_1f9d1_1f3fd_200d_1f3eb.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 307 | `app/src/main/res/drawable/openmoji_1f9d1_200d_1f393.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 308 | `app/src/main/res/drawable/openmoji_1f9d8.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 309 | `app/src/main/res/drawable/openmoji_1f9e4.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 310 | `app/src/main/res/drawable/openmoji_1f9e5.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 311 | `app/src/main/res/drawable/openmoji_1f9e6.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 312 | `app/src/main/res/drawable/openmoji_1f9f1.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 313 | `app/src/main/res/drawable/openmoji_1f9f8.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 314 | `app/src/main/res/drawable/openmoji_1f9fb.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 315 | `app/src/main/res/drawable/openmoji_1fa73.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 316 | `app/src/main/res/drawable/openmoji_1fa77.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 317 | `app/src/main/res/drawable/openmoji_1fa86.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 318 | `app/src/main/res/drawable/openmoji_1fa91.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 319 | `app/src/main/res/drawable/openmoji_1fa9f.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 320 | `app/src/main/res/drawable/openmoji_1faa5.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 321 | `app/src/main/res/drawable/openmoji_1faa8.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 322 | `app/src/main/res/drawable/openmoji_1faae.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 323 | `app/src/main/res/drawable/openmoji_21a9.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 324 | `app/src/main/res/drawable/openmoji_25ad.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 325 | `app/src/main/res/drawable/openmoji_2600.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 326 | `app/src/main/res/drawable/openmoji_2602.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 327 | `app/src/main/res/drawable/openmoji_261d.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 328 | `app/src/main/res/drawable/openmoji_26aa.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 329 | `app/src/main/res/drawable/openmoji_26ab.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 330 | `app/src/main/res/drawable/openmoji_26bd.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 331 | `app/src/main/res/drawable/openmoji_26f8.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 332 | `app/src/main/res/drawable/openmoji_26f9.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 333 | `app/src/main/res/drawable/openmoji_2702.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 334 | `app/src/main/res/drawable/openmoji_2708.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 335 | `app/src/main/res/drawable/openmoji_270b.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 336 | `app/src/main/res/drawable/openmoji_270f.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 337 | `app/src/main/res/drawable/openmoji_e0c0.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 338 | `app/src/main/res/drawable/openmoji_e157.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 339 | `app/src/main/res/drawable/openmoji_e184.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 340 | `app/src/main/res/drawable/openmoji_e1cf.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 341 | `app/src/main/res/font/nunito_bold.ttf` | امضای ماشینی: PASS | sfnt header بررسی شد؛ glyph coverage/render در Android بررسی نشده. |
| 342 | `app/src/main/res/font/nunito_extrabold.ttf` | امضای ماشینی: PASS | sfnt header بررسی شد؛ glyph coverage/render در Android بررسی نشده. |
| 343 | `app/src/main/res/font/nunito_regular.ttf` | امضای ماشینی: PASS | sfnt header بررسی شد؛ glyph coverage/render در Android بررسی نشده. |
| 344 | `app/src/main/res/font/nunito_semibold.ttf` | امضای ماشینی: PASS | sfnt header بررسی شد؛ glyph coverage/render در Android بررسی نشده. |
| 345 | `app/src/main/res/font/vazirmatn_bold.ttf` | امضای ماشینی: PASS | sfnt header بررسی شد؛ glyph coverage/render در Android بررسی نشده. |
| 346 | `app/src/main/res/font/vazirmatn_extrabold.ttf` | امضای ماشینی: PASS | sfnt header بررسی شد؛ glyph coverage/render در Android بررسی نشده. |
| 347 | `app/src/main/res/font/vazirmatn_medium.ttf` | امضای ماشینی: PASS | sfnt header بررسی شد؛ glyph coverage/render در Android بررسی نشده. |
| 348 | `app/src/main/res/font/vazirmatn_regular.ttf` | امضای ماشینی: PASS | sfnt header بررسی شد؛ glyph coverage/render در Android بررسی نشده. |
| 349 | `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 350 | `app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 351 | `app/src/main/res/mipmap-hdpi/ic_launcher.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 352 | `app/src/main/res/mipmap-hdpi/ic_launcher_round.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 353 | `app/src/main/res/mipmap-mdpi/ic_launcher.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 354 | `app/src/main/res/mipmap-mdpi/ic_launcher_round.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 355 | `app/src/main/res/mipmap-xhdpi/ic_launcher.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 356 | `app/src/main/res/mipmap-xhdpi/ic_launcher_round.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 357 | `app/src/main/res/mipmap-xxhdpi/ic_launcher.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 358 | `app/src/main/res/mipmap-xxhdpi/ic_launcher_round.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 359 | `app/src/main/res/mipmap-xxxhdpi/ic_launcher.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 360 | `app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 361 | `app/src/main/res/values-en/strings.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 362 | `app/src/main/res/values-fa/strings.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 363 | `app/src/main/res/values/strings.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 364 | `app/src/main/res/values/themes.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 365 | `app/src/main/res/xml/backup_rules.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 366 | `app/src/main/res/xml/data_extraction_rules.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 367 | `app/src/main/res/xml/file_paths.xml` | نحو ماشینی: PASS | با Python ElementTree parse شد؛ semantics/resolved resources با Android SDK بررسی نشده. |
| 368 | `app/src/test/java/app/zabanino/kids/ComposeUiAndNavigationTest.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 369 | `app/src/test/java/app/zabanino/kids/ContentAndSecurityTest.kt` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 370 | `app/src/test/java/app/zabanino/kids/DatabaseDaoTest.kt` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 371 | `app/src/test/java/app/zabanino/kids/DomainEnginesTest.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 372 | `app/src/test/java/app/zabanino/kids/ExerciseAudioCueTest.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 373 | `app/src/test/java/app/zabanino/kids/ExerciseQueuePolicyTest.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 374 | `app/src/test/java/app/zabanino/kids/FeedbackRelayLiveIntegrationTest.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 375 | `app/src/test/java/app/zabanino/kids/FeedbackRelayMessagesTest.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 376 | `app/src/test/java/app/zabanino/kids/FeedbackScreenTest.kt` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 377 | `app/src/test/java/app/zabanino/kids/GameLayoutTest.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 378 | `app/src/test/java/app/zabanino/kids/ScreenshotRoborazziTest.kt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 379 | `backend/feedback-relay/.dev.vars.example` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 380 | `backend/feedback-relay/README.md` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 381 | `backend/feedback-relay/package.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 382 | `backend/feedback-relay/test/worker.test.js` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 383 | `backend/feedback-relay/worker.js` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 384 | `backend/feedback-relay/wrangler.toml` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 385 | `build.gradle.kts` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 386 | `content/checkpoint-01/checkpoint_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 387 | `content/checkpoint-02/checkpoint_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 388 | `content/checkpoint-03/checkpoint_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 389 | `content/cutouts/cutouts.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 390 | `content/cutouts/printables/cutout_01_classroom_flashcards.pdf` | امضای ماشینی: PASS | سرآیند `%PDF-` تأیید شد؛ صفحات/فونت/حقوق محتوا به‌صورت کامل render و بازبینی نشده. |
| 391 | `content/cutouts/printables/cutout_02_family_body_matching.pdf` | امضای ماشینی: PASS | سرآیند `%PDF-` تأیید شد؛ صفحات/فونت/حقوق محتوا به‌صورت کامل render و بازبینی نشده. |
| 392 | `content/cutouts/printables/cutout_03_clothes_dressup_cards.pdf` | امضای ماشینی: PASS | سرآیند `%PDF-` تأیید شد؛ صفحات/فونت/حقوق محتوا به‌صورت کامل render و بازبینی نشده. |
| 393 | `content/cutouts/printables/cutout_04_home_farm_worksheets.pdf` | امضای ماشینی: PASS | سرآیند `%PDF-` تأیید شد؛ صفحات/فونت/حقوق محتوا به‌صورت کامل render و بازبینی نشده. |
| 394 | `content/cutouts/printables/cutout_05_party_toys_wordcards.pdf` | امضای ماشینی: PASS | سرآیند `%PDF-` تأیید شد؛ صفحات/فونت/حقوق محتوا به‌صورت کامل render و بازبینی نشده. |
| 395 | `content/cutouts/printables/cutout_06_playtime_boardgame.pdf` | امضای ماشینی: PASS | سرآیند `%PDF-` تأیید شد؛ صفحات/فونت/حقوق محتوا به‌صورت کامل render و بازبینی نشده. |
| 396 | `content/cutouts/printables/cutout_07_starters_practice_sheet.pdf` | امضای ماشینی: PASS | سرآیند `%PDF-` تأیید شد؛ صفحات/فونت/حقوق محتوا به‌صورت کامل render و بازبینی نشده. |
| 397 | `content/manifest.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 398 | `content/series/bigenglish-2/manifest.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 399 | `content/series/bigenglish-2/unit_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 400 | `content/series/bigenglish-2/unit_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 401 | `content/series/bigenglish-2/unit_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 402 | `content/series/bigenglish-2/unit_04.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 403 | `content/series/bigenglish-2/unit_05.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 404 | `content/series/bigenglish-2/unit_06.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 405 | `content/series/bigenglish-2/unit_07.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 406 | `content/series/bigenglish-2/unit_08.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 407 | `content/series/bigenglish-2/unit_09.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 408 | `content/series/bigenglish-3/manifest.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 409 | `content/series/bigenglish-3/unit_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 410 | `content/series/bigenglish-3/unit_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 411 | `content/series/bigenglish-3/unit_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 412 | `content/series/bigenglish-3/unit_04.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 413 | `content/series/bigenglish-3/unit_05.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 414 | `content/series/bigenglish-3/unit_06.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 415 | `content/series/bigenglish-3/unit_07.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 416 | `content/series/bigenglish-3/unit_08.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 417 | `content/series/bigenglish-3/unit_09.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 418 | `content/series/bigenglish-4/manifest.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 419 | `content/series/bigenglish-4/unit_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 420 | `content/series/bigenglish-4/unit_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 421 | `content/series/bigenglish-4/unit_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 422 | `content/series/bigenglish-4/unit_04.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 423 | `content/series/bigenglish-4/unit_05.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 424 | `content/series/bigenglish-4/unit_06.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 425 | `content/series/bigenglish-4/unit_07.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 426 | `content/series/bigenglish-4/unit_08.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 427 | `content/series/bigenglish-4/unit_09.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 428 | `content/series/bigenglish-5/manifest.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 429 | `content/series/bigenglish-5/unit_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 430 | `content/series/bigenglish-5/unit_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 431 | `content/series/bigenglish-5/unit_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 432 | `content/series/bigenglish-5/unit_04.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 433 | `content/series/bigenglish-5/unit_05.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 434 | `content/series/bigenglish-5/unit_06.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 435 | `content/series/bigenglish-5/unit_07.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 436 | `content/series/bigenglish-5/unit_08.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 437 | `content/series/bigenglish-5/unit_09.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 438 | `content/series/bigenglish-6/manifest.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 439 | `content/series/bigenglish-6/unit_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 440 | `content/series/bigenglish-6/unit_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 441 | `content/series/bigenglish-6/unit_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 442 | `content/series/bigenglish-6/unit_04.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 443 | `content/series/bigenglish-6/unit_05.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 444 | `content/series/bigenglish-6/unit_06.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 445 | `content/series/bigenglish-6/unit_07.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 446 | `content/series/bigenglish-6/unit_08.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 447 | `content/series/bigenglish-6/unit_09.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 448 | `content/series/newbigfun-1/manifest.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 449 | `content/series/newbigfun-1/unit_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 450 | `content/series/newbigfun-1/unit_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 451 | `content/series/newbigfun-1/unit_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 452 | `content/series/newbigfun-1/unit_04.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 453 | `content/series/newbigfun-1/unit_05.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 454 | `content/series/newbigfun-1/unit_06.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 455 | `content/series/newbigfun-1/unit_07.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 456 | `content/series/newbigfun-1/unit_08.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 457 | `content/series/newbigfun-1/unit_09.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 458 | `content/series/newbigfun-2/manifest.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 459 | `content/series/newbigfun-2/unit_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 460 | `content/series/newbigfun-2/unit_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 461 | `content/series/newbigfun-2/unit_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 462 | `content/series/newbigfun-2/unit_04.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 463 | `content/series/newbigfun-2/unit_05.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 464 | `content/series/newbigfun-2/unit_06.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 465 | `content/series/newbigfun-2/unit_07.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 466 | `content/series/newbigfun-2/unit_08.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 467 | `content/series/newbigfun-2/unit_09.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 468 | `content/series/newbigfun-3/manifest.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 469 | `content/series/newbigfun-3/unit_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 470 | `content/series/newbigfun-3/unit_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 471 | `content/series/newbigfun-3/unit_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 472 | `content/series/newbigfun-3/unit_04.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 473 | `content/series/newbigfun-3/unit_05.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 474 | `content/series/newbigfun-3/unit_06.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 475 | `content/series/newbigfun-3/unit_07.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 476 | `content/series/newbigfun-3/unit_08.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 477 | `content/series/newbigfun-3/unit_09.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 478 | `content/series_catalog.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 479 | `content/starters/starters.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 480 | `content/unit-01/unit_01.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 481 | `content/unit-02/unit_02.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 482 | `content/unit-03/unit_03.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 483 | `content/unit-04/unit_04.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 484 | `content/unit-05/unit_05.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 485 | `content/unit-06/unit_06.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 486 | `content/unit-07/unit_07.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 487 | `content/unit-08/unit_08.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 488 | `content/unit-09/unit_09.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 489 | `content/welcome/welcome.json` | نحو ماشینی: PASS | با Python `json.loads` parse شد؛ معنا/کیفیت انسانی کامل بازبینی نشده. |
| 490 | `design/brand/zabanino_logo.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 491 | `design/fonts/NUNITO_OFL_LICENSE.txt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 492 | `design/fonts/VAZIRMATN_OFL_LICENSE.txt` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 493 | `design/icons/zabanino_icon.svg` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 494 | `design/icons/zabanino_icon_512.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 495 | `docs/architecture-fa.md` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 496 | `docs/ci-verification-report-fa.md` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 497 | `docs/content-map-fa.md` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 498 | `docs/curriculum-coverage-matrix.csv` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 499 | `docs/development-fa.md` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 500 | `docs/dropbox-source-audit-fa.md` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 501 | `docs/educational-expansion-status-fa.md` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 502 | `docs/features-fa.md` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 503 | `docs/installation-fa.md` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 504 | `docs/openmoji-attribution.md` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 505 | `docs/openmoji-key-map.csv` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 506 | `docs/privacy-fa.md` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 507 | `docs/private-feedback-setup-fa.md` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 508 | `docs/release-fa.md` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 509 | `docs/screenshots/01_splash_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 510 | `docs/screenshots/02_onboarding_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 511 | `docs/screenshots/03_home_compact_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 512 | `docs/screenshots/04_home_dark_mode_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 513 | `docs/screenshots/05_home_english_ltr.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 514 | `docs/screenshots/06_home_font_scale_1_5x.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 515 | `docs/screenshots/07_curriculum_map_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 516 | `docs/screenshots/08_unit1_overview_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 517 | `docs/screenshots/09_lesson_interactive_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 518 | `docs/screenshots/10_vocab_flashcards_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 519 | `docs/screenshots/11_exercise_runner_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 520 | `docs/screenshots/12_games_hub_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 521 | `docs/screenshots/13_game_memory_match_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 522 | `docs/screenshots/14_listening_studio_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 523 | `docs/screenshots/15_checkpoint_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 524 | `docs/screenshots/16_cambridge_starters_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 525 | `docs/screenshots/17_cutouts_printables_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 526 | `docs/screenshots/18_progress_badges_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 527 | `docs/screenshots/19_settings_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 528 | `docs/screenshots/20_about_screen_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 529 | `docs/screenshots/21_tablet_900x1000_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 530 | `docs/screenshots/22_landscape_900x400_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 531 | `docs/screenshots/23_foldable_610x500_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 532 | `docs/screenshots/24_narrow_360dp_onboarding_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 533 | `docs/screenshots/25_narrow_360dp_home_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 534 | `docs/screenshots/26_narrow_360dp_vocab_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 535 | `docs/screenshots/27_narrow_360dp_lesson_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 536 | `docs/screenshots/28_parent_gate_non_math_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 537 | `docs/screenshots/29_exercise_runner_en.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 538 | `docs/screenshots/30_private_feedback_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 539 | `docs/screenshots/31_app_update_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 540 | `docs/screenshots/32_games_hub_en.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 541 | `docs/screenshots/33_profiles_hub_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 542 | `docs/screenshots/34_parent_profiles_tab_fa.png` | امضا/Decode ماشینی: PASS | PNG signature و `identify` بررسی شد؛ تناسب بصری و جزئیات دستی sign-off نشده. |
| 543 | `docs/six-level-rollout-fa.md` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 544 | `docs/source-inventory-fa.csv` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 545 | `docs/testing-fa.md` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 546 | `docs/troubleshooting-fa.md` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 547 | `gradle.properties` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 548 | `gradle/libs.versions.toml` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 549 | `gradle/wrapper/gradle-wrapper.jar` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 550 | `gradle/wrapper/gradle-wrapper.properties` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 551 | `gradlew` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 552 | `gradlew.bat` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 553 | `scripts/book_alignment.py` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 554 | `scripts/build_and_validate_content.py` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 555 | `scripts/enrich_bilingual_v3.py` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 556 | `scripts/generate_bigenglish2_pack.py` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 557 | `scripts/generate_brand_assets.py` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 558 | `scripts/generate_curriculum_coverage_matrix.py` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 559 | `scripts/generate_offline_audio.py` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |
| 560 | `scripts/generate_printables.py` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 561 | `scripts/generate_remaining_series_packs.py` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 562 | `scripts/prepare_github_release.py` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 563 | `scripts/read_app_version.py` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 564 | `scripts/test_prepare_github_release.py` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 565 | `scripts/test_update_github_release_tag.py` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 566 | `scripts/tests/test_companion_audio_references.py` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 567 | `scripts/tests/test_curriculum_coverage_matrix.py` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 568 | `scripts/tests/test_generate_offline_audio_series.py` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 569 | `scripts/update_github_release_tag.sh` | فهرست‌برداری؛ بازبینی محتوا باز | مسیر/پسوند ثبت شد؛ بررسی موردی کامل هنوز انجام نشده. |
| 570 | `settings.gradle.kts` | بازبینی هدفمند | بررسی مستقیم در دامنهٔ مربوط؛ آزمون Android/runtime کامل نیست. |

## خلاصهٔ اجراهای خودکار روی این فهرست

- JSON: ۱۹۵ فایل parse موفق، ۰ خطای syntax.
- XML: ۱۶۹ فایل parse موفق، ۰ خطای syntax.
- PDF: ۱۴ فایل دارای PDF magic header؛ محتوا به‌صورت کامل استخراج/رندر نشده.
- تصویر: ۴۶ PNG در `identify` بدون خطا؛ `design/icons/zabanino_icon.svg` در inventory هست، اما در این دور parse/رندر ماشینی نشده است.
- WAV: ۴ فایل قابل خواندن توسط `wave`; TTF: ۸ فایل با sfnt header معتبر.
- Kotlin/Gradle/Worker/workflowها: بررسی هدفمند فقط در مسیرهایی که صریحاً در ستون وضعیت ذکر شده؛ build/compile و lint مسدود است.
- فهرست کامل حاضر **گواه ممیزی محتوایی کامل ۵۷۰ فایل نیست**. برای تکمیل باید فایل‌های `فهرست‌برداری؛ بازبینی محتوا باز` تک‌به‌تک بررسی شوند و status به شاهد واقعی ارتقا یابد.
