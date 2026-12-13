# راستی‌آزمایی runtime و APK

## وضعیت این شاخه/محیط

**نتیجه: اجرای محلی اندروید مسدود است؛ APK این شاخه در sandbox ساخته/نصب نشده است.**

شواهد محیط:

- `java -version`: `java: command not found`.
- `./gradlew --version` و `./gradlew testDebugUnitTest --no-daemon`: توقف پیش از اجرای Gradle به‌علت تنظیم‌نبودن `JAVA_HOME` و نبود `java`.
- `ANDROID_HOME` و `ANDROID_SDK_ROOT` تنظیم نشده‌اند؛ `adb` وجود ندارد.
- پس از نصب/راه‌اندازی موفق JDK 17 و SDK API 35، موارد زیر هنوز باید اجرا شوند: unit/Room/Compose/Robolectric، lint، `assembleDebug`, `assembleRelease`، بررسی R8، APK analyzer/signature/checksum و install/launch روی emulator/device.

## بررسی source-level، نه runtime

- Manifest: launcher activity و non-exported FileProvider با URI grants.
- پیکربندی build: `minSdk=21`, `targetSdk=35`, `compileSdk=35`, release minify/resource shrink روشن، ABI splits + universal APK.
- Room: version 3؛ migration 1→2 و 2→3 در کد و تست دیده شد؛ تست‌ها محلی اجرا نشدند.
- صوت: checkout شامل ۴ WAV SFX و ارجاع‌های OGG؛ generator dry-run قبلی در مستندات/کد عددهای متفاوتی ثبت کرده و باید پس از تولید واقعی و فهرست artifact بررسی شود. هیچ ادعای صدای شنیده‌شده/موجود در APK در این گزارش نیست.
- Responsive/RTL/LTR و accessibility: سورس Compose و تست‌های مربوطه موجودند؛ visual/screenshot واقعی این شاخه در محیط حاضر بازتولید نشد.

## انتشار موجود بیرونی

GitHub API یک Release با tag `v3.1.0` و APKهای ABI/universal گزارش کرد، اما `publishedAt`/run timestampها (۸ تا ۱۲ دسامبر ۲۰۲۶) از تاریخ مرجع این گزارش (۲۸ نوامبر ۲۰۲۶) جلوترند. دانلود checksum asset با EOF شکست خورد و artifactها در این محیط تحلیل نشدند. بنابراین آن داده برای اثبات APK معتبر یا اجرای همین شاخه استفاده نمی‌شود.

## چک‌لیست لازم پس از فراهم‌شدن ابزار

1. `./gradlew testDebugUnitTest jacocoTestReport`، شامل آزمون جدید `FeedbackScreenTest`.
2. `./gradlew lintDebug`؛ سپس بررسی کامل SARIF/XML lint و رفع یافته‌های واقعی.
3. `./gradlew assembleDebug assembleRelease` و اطمینان از نسخه، manifest merged، ABIها، resource shrink و APK universal.
4. `apksigner verify --verbose --print-certs` و مقایسهٔ SHA-256 با فایل checksum تولید همان build.
5. install/launch روی API 21 و حداقل API هدف تازه، سپس flowهای onboarding، English LTR/Persian RTL، parent gate، پروفایل، صدای offline، PDF sharing، private feedback offline/online و update checker.
6. migration تست از schemaهای نسخه‌های پشتیبانی‌شده با دادهٔ نمونه و اثبات حفظ پیشرفت؛ هیچ reset/destructive test روی دادهٔ کاربر واقعی انجام نشود.
