# خط مبنای ممیزی زبانینو

> ثبت اولیه پیش از هر تغییر در کد در ممیزی شاخهٔ جاری. هیچ فایل تولیدی/کدی هنوز در این ممیزی تغییر نکرده است.

## شناسهٔ مخزن و وضعیت Git

- شاخه: `arena/b76d0cf7-app-english`
- HEAD: `b63ac3f47d412d8e2ece5403ad3f6a5157085a1a` (`v3.1.0`)
- وضعیت اولیهٔ Git: پاک؛ تغییر محلی یا فایل نادیده‌گرفته‌شده گزارش نشد.
- تاریخچهٔ clone در این محیط shallow/grafted است و فعلاً فقط commit جاری در `git log` دیده می‌شود؛ مقایسهٔ کامل تاریخی در این clone ممکن نیست.
- شمار فایل‌های tracked: **۵۷۰** (`git ls-files`).
- submodule: ندارد. `.gitattributes`: وجود ندارد. Git LFS نصب نیست و `.lfsconfig` ثبت نشده است.
- فایل‌های محلی ignored: در snapshot آغاز ممیزی موردی گزارش نشد. cacheهای احتمالی خارج از Git باید جداگانه در محیط runtime بررسی شوند.

## هویت و نسخهٔ اپ

| ویژگی | مقدار مستند از پیکربندی |
|---|---|
| `applicationId` / package | `app.zabanino.kids` |
| Gradle namespace | `app.zabanino.kids` |
| `versionName` | `3.1.0` |
| `versionCode` | `4` |
| `minSdk` | 21 |
| `targetSdk` | 35 |
| `compileSdk` | 35 |
| Java source/target و Kotlin JVM target | 17 |
| Kotlin | 2.1.21 |
| Android Gradle Plugin | 8.10.1 |
| Gradle wrapper | 8.13 |
| Room | 2.7.1 |
| Compose BOM | 2025.05.01 |
| Navigation Compose | 2.9.0 |
| Robolectric | 4.14.1 |

## محیط واقعی این ممیزی

- Python: `3.11.2`.
- `java`: نصب/قابل‌دسترسی نیست؛ `./gradlew --version` با خطای نبود `JAVA_HOME`/`java` متوقف شد.
- `ANDROID_HOME`, `ANDROID_SDK_ROOT`: تنظیم نشده‌اند؛ `adb` نصب نیست.
- بنابراین اجرای محلی Gradle، APK، lint، screenshot، emulator و ADB در این محیط **مسدود** است. این محدودیت به‌تنهایی نشانهٔ خرابی مخزن نیست.
- ماژول‌های `pytest`, `pypdf`, `PIL`, `mutagen`, `jsonschema`, `requests` در Python محیط حاضر موجود نیستند.

## پایگاه داده و حفظ داده

- Room database: نسخهٔ 3.
- مهاجرت‌های شناسایی‌شده: `MIGRATION_1_2`, `MIGRATION_2_3`.
- `fallbackToDestructiveMigration(dropAllTables = false)` فعال است؛ معنای آن و پوشش migration pathها باید در مرحلهٔ بررسی database با schema/code اثبات شود.
- فایل‌های schema خروجی Room در `app/schemas/` در Git پیدا نشدند؛ `exportSchema`/تنظیم Room باید بررسی شود.
- آزمون‌های migration و ارتقای دیتابیس واقعی هنوز اجرا نشده‌اند.

## مجوزها و شبکه

- Manifest اصلی یک مجوز `android.permission.INTERNET` دارد.
- `android:usesCleartextTraffic="false"` است.
- `allowBackup="false"` است و resourceهای data extraction/backup نیز ارجاع شده‌اند؛ محتوای آن resourceها در مرحلهٔ manifest/security بررسی می‌شود.
- manifest فقط `MainActivity` را به‌عنوان activity صادرشده ثبت می‌کند؛ `FileProvider` غیرصادرشده و محدود به URI grants است.
- کاربرد مستند شبکه: بررسی دستی نسخه/اطلاعات انتشار و ارسال بازخورد والد از مسیر relay خصوصی؛ رفتار واقعی باید با کد و merged manifest تطبیق داده شود.

## محتوای آموزشی

- اعتبارسنج کد: `scripts/build_and_validate_content.py`.
- شاخص اولیهٔ ماتریس کاتالوگ از اجرای validator در این شاخه: ۲ سری، ۹ سطح، ۹ بستهٔ قابل‌بارگذاری، صفر بستهٔ pending. این آمار دربارهٔ صحت تربیتی یا تأیید صفحه‌به‌صفحه چیزی اثبات نمی‌کند.
- `README` می‌گوید هستهٔ یادگیری offline است؛ ادعاهای صوت و تعدادها باید با generator، references و build artifact تطبیق داده شوند.
- وضعیت منبع/صفحه/حقوق در محتوای سری‌ها pending است و نباید به‌عنوان alignment رسمی معرفی شود.

## شمار اولیهٔ فایل‌ها بر اساس نوع

شمارهای زیر از `git ls-files` و پسوندها استخراج شده‌اند؛ در `file-audit.md` فهرست ردیفی و وضعیت هر فایل ثبت می‌شود.

- Kotlin: ۶۰
- XML شامل منابع و یک Android Manifest: ۱۶۹ (همهٔ فایل‌های XML tracked با parser استاندارد Python خوش‌ساخت بودند)
- JSON: ۱۹۵ (همهٔ فایل‌های JSON tracked با parser استاندارد Python خوش‌ساخت بودند)
- Python: ۱۶
- GitHub Actions workflow: ۵
- Markdown: ۲۶
- CSV: ۳
- PDF: ۱۴
- تصاویر/illustration: ۴۷
- audio: ۴
- فونت TTF: ۸
- فایل‌های Gradle/Kotlin DSL: ۳؛ TOML: ۲
- سایر: batch، JS، shell، properties، license/proguard، JAR و فایل‌های دیگر.

## آزمون‌های موجود در سطح مخزن در شروع

- ۸۸ annotation آزمون Kotlin در `app/src/test` و ۱۱ فایل تست Kotlin.
- Python unit tests زیر `scripts/tests/` باید فهرست و اجرا شوند.
- GitHub Actions در خط مبنا: Android CI، Android Release، CodeQL، feedback relay smoke-test دستی و visual-capture دستی.
- این ثبت اولیه هنوز اجرای جدید آزمون/build روی commit ممیزی را شامل نمی‌شود.

## مراجع مقایسه‌شده

پیکربندی با `app/build.gradle.kts`, `gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties`, `settings.gradle.kts`, `gradle.properties`, `app/src/main/AndroidManifest.xml`, `app/src/main/java/app/zabanino/kids/data/database/ZabaninoDatabase.kt`, `AGENTS.md`, READMEها و docs مربوط به انتشار/محتوا تطبیق داده می‌شود. اختلاف‌ها در bug register ثبت خواهند شد.
