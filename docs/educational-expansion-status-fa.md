# دفتر پیگیری توسعهٔ آموزشی زبانینو

**آخرین به‌روزرسانی:** ۲۰۲۶-۱۱-۲۸
**شاخه:** `arena/70789801-app-english` (فعال؛ مبنا طبق یادداشت Arena: `fd36d24feff0d6174d69e266f9f50de93a7c3482`)
**نسخهٔ آماده‌سازی‌شده برای نخستین انتشار کافه‌بازار:** `versionName=1.0.0`، `versionCode=5`، `applicationId=app.zabanino.kids`، `minSdk=21`، `targetSdk=35`. این شاخه هنوز در بازار منتشر نشده است.
**وضعیت شروع این نوبت:** working tree از قبل تغییرات گسترده و commit‌نشده داشت. این کار آن‌ها را حفظ کرده و فقط تغییرات زیر را روی همان شاخه افزوده است.

## خلاصهٔ وضعیت واقعی

در مخزن ۹ بستهٔ سری/سطح با ۹ واحد در هر سطح وجود دارد: Big English 1–6 و **New Big Fun** 1–3؛ Big English 1 همچنین Welcome و ۹ واحد اصلی میراثی دارد. هر ۸ بستهٔ همراه ۲۷ Lesson برای هر سطح تولید می‌کنند. مجموع فعلی: ۲۷۶ رکورد Lesson در ۹ بستهٔ ثبت‌شده و بستهٔ موجود سطح ۱. این شمارش **به معنی پوشش کامل هدف‌های صفحات کتاب نیست**: تمرین‌های سطح‌های همراه عمدتاً با قالب مولد مشترک ساخته شده‌اند؛ هدف‌های واقعی صفحه‌به‌صفحهٔ کتاب‌ها به‌طور کامل استخراج/بازبینی نشده‌اند؛ UI پیش‌دبستانی مستقل هنوز پیاده‌سازی نشده است. ماتریس فعلی عمداً هر ۲۷۶ ردیف را `CANDIDATE_NOT_EDITORIALLY_VERIFIED` علامت می‌زند.

درخواست نام «Big Fun» است؛ منابع واقعی Dropbox که یافته شد عنوان **New Big Fun** دارند. اسناد و شناسه‌ها این نام دقیق منبع را حفظ می‌کنند تا با ویرایش دیگری از Big Fun مخلوط نشود.

## پیگیری کارها

| شناسه | کار | وضعیت | شواهد/آزمون | باقیمانده |
|---|---|---|---|---|
| BASE-01 | ثبت وضعیت مخزن، نسخه، manifest و معماری فعلی بدون پاک‌کردن تغییرهای قبلی | انجام شد؛ baseline build محلی اجرا نشده | `git status`, `app/build.gradle.kts`, AGENTS، مدل‌های داده و مسیرهای Room بررسی شدند | اجرای CI تازه و ثبت وضعیت تست همان شاخه |
| SKILL-01 | خواندن راهنمای Superpowers و مهارت‌های لازم | انجام شد | صفحات کامل مهارت‌های زیر خوانده شد؛ Arena نصب‌کنندهٔ native skills در ابزارهای این محیط ندارد | در تغییرهای بعدی TDD، debugging، طراحی، curriculum mapping و verification پیگیری شود |
| SRC-01 | جست‌وجوی منابع Dropbox | انجام شد، اما inventory کامل محتوا نیست | filename search تأیید کرد: BE AME Student Book و Teacher’s Edition سطوح ۱–۶، New Big Fun SB/WB/TRF/Big Book/Picture Cards سطوح ۱–۳. فایل Audio ZIP سطح ۱ نیز فهرست شد: ۶۶ MP3 و ۵۲ MB archive؛ جزئیات در CSV/source audit ثبت شده | پیمایش کامل تمام فولدرها/ZIPها، شناسایی video/sequence منابع تکمیلی، استخراج محتوای مجاز برای mapping |
| SRC-02 | پردازش منابع موقت در workspace | جزئی/متوقف به‌علت استخراج | ۶ TE زبان انگلیسی Big English: ۴۰۴–۴۱۹ صفحه؛ ۳ TRF نیو بیگ فان: ۴۵/۶۸/۸۰ صفحه؛ SB2/SB3 و WB2/WB3 نیو بیگ فان: ۱۳۴/۱۴۷ و ۹۶/۹۸ صفحه | pypdf برای سه SB/WB نیو بیگ فان متن قابل‌استخراج از ۱۲ صفحهٔ اول نداد؛ OCR/بازبینی تصویری هنوز انجام نشده. فایل‌های PDF داخل `.cache` موقت‌اند و نباید منتشر شوند |
| ARC-01 | بسته‌ها و مسیر بارگذاری چندسطحی | پیاده‌سازی‌شده، اما کیفیت آموزشی کامل تأیید نشده | Catalog، manifest و loader آفلاین موجود؛ ۹ pack load/validate ساختاری دارند | تست Android runtime، profile progress isolation بر مبنای سری/سطح، ورژن‌بندی/توافق schema و نگاشت اهداف |
| EDU-01 | محتوای تألیفی برای ۸ بستهٔ همراه | جزئی/نسخهٔ اولیه | ۷۲ واحد همراه، ۲۱۶ درس‌گام، ۴۴۱ exercise record طبق packهای فعلی؛ خروجی مولدها و mirrorها validate می‌شوند | کیفیت محتوای یکتا، grammar توضیحی، reading/writing، ارزیابی چندمهارتی و پوشش objectives باید human-review/تکمیل شود؛ بسته‌ها کامل اعلام نشوند |
| EDU-02 | Big Fun / New Big Fun تجربهٔ خردسال | ناقص | محتوای New Big Fun جداگانه در کاتالوگ و فولدرهاست | UI فعلی همان مسیر درس/تمرین مشترک را دارد؛ تجربهٔ شنیداری/تصویری/لمسی ۳–۵ ساله و guidance والد هنوز جدا نشده |
| AUD-01 | یافتن audio در بسته‌های تو‌در‌تو | انجام شد با TDD | تست ابتدا شکست خورد چون `generate_offline_audio.py` فقط JSONهای ریشه را می‌خواند؛ traversal اصلاح شد. تست‌های جدید اکنون سبزند. پس از اضافه‌شدن ارجاع‌های صوت به مولد companionها، `--dry-run` تعداد ۲۱۴۶ clip یکتا را گزارش کرد (پیش از این ۵۴۴). | فایل‌های صوتی این ۲۱۴۶ clip در این محیط synthesize/package نشده‌اند؛ بررسی آفلاین artifactهای CI لازم است. این تعداد پیش‌بینی generator است نه فایل‌های حاضر در Git/APK |
| MAP-01 | ماتریس curriculum-to-app | انجام شد به‌صورت inventory اولیه، نه coverage sign-off | `docs/curriculum-coverage-matrix.csv`: ۲۷۶ Lesson/Unit record؛ تست تعداد/شناسه/وضعیت اجرا شد | page-by-page source objectives و objective-level mapping باید تکمیل شود. همهٔ ردیف‌ها فعلاً pending editorial verification هستند |
| TEST-01 | validator محتوای Python و mirrorها | پاس‌شده در این نوبت | `python3 scripts/build_and_validate_content.py` پاس شد؛ ۸ companion packs و catalog بررسی شدند؛ هشدار ISBN/source باقی ماند | به validator تست‌های کیفیت دانه‌بندی‌شده و missing coverage/asset checks اضافه شود |
| TEST-02 | تست Android/Compose/Robolectric/Lint/Build | مسدود در این sandbox | `java`, `android`, `sdkmanager`, `ANDROID_HOME` در دسترس نیست؛ Gradle commands در این نوبت اجرا نشد | اجرای `./gradlew testDebugUnitTest recordRoborazziDebug lintDebug assembleDebug assembleRelease` در CI/محیط SDKدار |
| RIGHTS-01 | حق نشر، صوت و تصاویر | در انتظار بررسی حقوق | هیچ مجوز بازتوزیع از metadata Dropbox تأیید نشد؛ هیچ PDF ناشر در Git/assets قرار نگرفت | دریافت بررسی حقوق مستقل؛ حفظ provenance و مجوز برای تمام assets تألیفی/third-party |
| DOC-01 | مستندسازی پیشرفت و inventory | انجام شد/زنده | این دفتر، `docs/source-inventory-fa.csv`, `docs/curriculum-coverage-matrix.csv`, `docs/dropbox-source-audit-fa.md` | پس از هر مرحلهٔ extraction و آزمون update شود |

## Skills: خوانده‌شده و نحوهٔ به‌کارگیری

| Skill | متن کامل | کاربرد واقعی / مدرک |
|---|---|---|
| Using Superpowers | بله؛ GitHub | گردش‌کار مهارت‌محور؛ گام‌ها و تست‌ها ثبت شده‌اند. محیط نصب native ارائه نکرد |
| Systematic Debugging | بله؛ GitHub | تشخیص نقص audio: ردیابی `collect_speech_targets()` تا `CONTENT_DIR.glob("*.json")`؛ test reproducer پیش از تغییر |
| Test-Driven Development | بله؛ GitHub | `test_generate_offline_audio_series.py` و `test_companion_audio_references.py` ابتدا fail شدند؛ بعد از تغییر پاس شدند |
| Verification Before Completion | بله؛ GitHub | ادعاها به خروجی‌های همان turn مقید شدند؛ APK/Android pass ادعا نمی‌شود |
| Frontend Design | بله؛ GitHub | برای حفظ هویت Zabanino و انتقاد از template UI اعمال می‌شود؛ این نوبت UI جدیدی نساخت |
| Official Android adaptive apps guidance | بله؛ developer.android.com | guidance مربوط به foldable/tablet/window changes خوانده شد. `android` CLI وجود نداشت؛ دستور `android skills add adaptive` اجرا نشد |
| Curriculum Mapper | بله؛ GitHub | سطح‌ها/درس‌ها با وضعیت coverage صریح ثبت شده؛ هر ردیف candidate است و coverage کامل ادعا نمی‌شود |
| Lesson Plan Builder | بله؛ GitHub | objective-first، model/practice/closure و formative check برای اصلاح درس‌های بعدی |
| Language Learning | بله؛ GitHub | comprehensible input، تولید گفتار زودهنگام و SRS؛ توصیه‌های بزرگسالان به کودکان تعمیم داده نمی‌شوند |
| Quiz Generator | بله؛ GitHub | distractorهای معنادار و answer-key validation معیار بررسی تمرین‌های بعدی‌اند |
| Accessibility Audit | بله؛ GitHub | audit بومی Compose برای target size/semantics/contrast/media لازم است؛ تست دستی کامل در این turn اجرا نشده |
| OpenAI ImageGen | عمداً استفاده‌نشده | اختیاری؛ تغییر این turn به تصویر جدید نیاز نداشت؛ از دارایی‌های کتاب ناشر استفاده نشده |

## تغییرات و آزمون‌های همین نوبت

1. `scripts/generate_offline_audio.py`: collector اکنون `rglob("*.json")` را برای بسته‌های چندسطحی زیر `content/series/` هم پیمایش می‌کند.
2. `scripts/generate_bigenglish2_pack.py`: ارجاع‌های صوتی پایدار برای واژه، مثال، مثال grammar، dialogue، story، phonics، values و پاسخ پس از پاسخ صحیح اضافه شد؛ `generate_remaining_series_packs.py` از همین builder مشترک استفاده می‌کند.
3. تست‌ها:
   - قبل از تغییر: `test_generate_offline_audio_series.py` شکست انتظاری داد: target تو‌در‌تو پیدا نشد.
   - قبل از ارجاع صوتی مولد: `test_companion_audio_references.py` دو assertion را fail کرد.
   - بعد از تغییر: هر دو تست مجموعه و تست ارجاع صوتی پاس شدند.
   - `test_curriculum_coverage_matrix.py` پاس شد.
   - `python3 -m py_compile ...` برای اسکریپت‌های جدید/مولد اجرا شد.
   - مولدهای BE2 و باقی packها اجرا شدند.
   - `python3 scripts/build_and_validate_content.py` پاس شد؛ هشدارهای ISBN/source موجود ثبت شدند.
   - `python3 scripts/generate_offline_audio.py --dry-run` عدد ۲۱۴۶ clip را گزارش کرد. Full audio synthesis عمداً اجرا نشد.
   - `git diff --check` پاس شد.
4. Gradle/Android suite اجرا نشده؛ این یک limitation محیط است، نه تست پاس‌شده.

## Baseline پیش از تغییرات این turn

- working tree از قبل dirty بود: catalog/series/assets و mirrorها، UI، ContentRepository/Validator/model و تست‌ها تغییر داشتند و ۸ فولدر pack به‌صورت untracked موجود بودند. این turn آن‌ها را reset، حذف یا جابه‌جا نکرد.
- `AGENTS.md` می‌گوید minSdk 21، targetSdk 35، Room، Compose، JSON content و audio CI؛ ممنوعیت افزودن مجوز اینترنت/SDK تبلیغاتی و منع کپی Pearson/Cambridge حفظ می‌شود.
- هیچ تغییر تازه‌ای در Room schema یا migration این turn انجام نشد.
- هیچ APK تازه‌ای ساخته نشد؛ artifact برای گزارش وجود ندارد.

## گام‌های اولویت‌دار بعدی

1. منبع‌به‌منبع Dropbox: دریافت inventory کامل نام/نوع/اندازه/edition و شناسایی واقعی ZIP/audio/video/Teacher resources؛ ثبت اینکه آیا منبع در دسترس، کامل، قابل‌خواندن و مجاز است.
2. تعیین source-of-truth هر ویرایش از title/copyright pages؛ دریافت OCR/رندر تصویری مجاز برای New Big Fun SB/WB سطوح ۲ و ۳ (pypdf text صفر از ۱۲ صفحهٔ آغازین بود).
3. استخراج index تمام اهداف آموزشی در هر ۹ کتاب، با هر صفحه/lesson section؛ پرکردن ستون‌های هدف منبع در matrix. تا آن زمان هیچ سطح companion کامل اعلام نشود.
4. بهبود lesson packs از template فعلی به محتوای مستقل واقعی: grammar micro-explanations، listening scripts/questions، speaking, reading, writing و unit review، با سؤال‌های یکتا و answer rationale.
5. پیاده‌سازی UI preschool جداگانه و adult guidance؛ ابتدا tests failure-first و دسترسی‌پذیری، سپس اجرا روی دستگاه/Roborazzi.
6. تست profile isolation و progress persistence بین series/levels؛ بررسی whether existing stable lesson IDs are enough, بدون destructive migration.
7. اجرای full offline audio synthesis در build environment مجاز و تأیید وجود فایل‌ها/اندازه‌ها، یا اثبات fallback آفلاین TTS بدون وابستگی به network.
8. اجرای کامل Gradle CI، screenshot tests، lint، debug/release builds و بررسی نهایی About attribution/Manifest/offline policy.
