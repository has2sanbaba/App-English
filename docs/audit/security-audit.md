# ممیزی امنیت و حریم خصوصی

**دامنه:** بررسی ایستا از Manifest، Gradle، مسیرهای PIN/بازیابی، DataStore، Room/feedback outbox، release metadata، relay Worker، docs و جست‌وجوی credential markers در فایل‌های tracked. تست شبکهٔ live، APK decompilation روی commit جاری، dependency scan کامل و Android lint محلی انجام نشدند.

## کنترل‌های مشاهده‌شده

- Manifest اصلی فقط `INTERNET` را درخواست می‌کند؛ cleartext با `usesCleartextTraffic=false` مسدود است.
- `allowBackup=false` تنظیم شده و backup/device-transfer rules دامنه‌های root/file/database/sharedpref را exclude می‌کنند.
- `MainActivity` exported است فقط برای launcher؛ `FileProvider` exported نیست و فقط URI grants می‌دهد. PDFها از مسیر cache محدود `cache/printables` کپی می‌شوند و نام فایل با regex محدود می‌شود.
- release checker فقط HTTPS با host `api.github.com` را درخواست می‌کند، redirect را خاموش می‌کند، پاسخ را به ۱ MiB محدود می‌کند و فقط URL رسمی release همان repo را باز می‌کند؛ APK را دریافت/نصب نمی‌کند.
- Private feedback در صورت پیکربندی HTTPS POST می‌کند؛ relay سمت Worker در کد دارای محدودیت body برابر ۱۶ KiB، فیلدهای truncate شده، پاسخ `no-store` و مقایسهٔ ثابت‌زمان کلید در اجرای Worker است. GitHub PAT از متغیر سرور `GITHUB_TOKEN` خوانده می‌شود، نه از payload Android.
- هیچ مجوز تبلیغات، analytics، میکروفون، موقعیت مکانی، تماس، نصب بسته یا external storage در manifest مشاهده نشد. هیچ SDK تبلیغ/analytics در dependencyهای بررسی‌شدهٔ app module شناسایی نشد؛ ممیزی کامل transitives به Gradle نیاز دارد.
- نمونه‌فایل `.dev.vars.example` در مخزن برای placeholder است؛ هیچ مقدار credential واقعی در آن بررسی‌شده مشاهده نشد. تاریخچه shallow است؛ اسکن کامل تاریخی ادعا نمی‌شود.

## یافته‌های باز و محدودیت اطمینان

### S-01 — کلید intake موجود در APK راز نیست

در `app/build.gradle.kts` مقدار `ZABANINO_FEEDBACK_APP_KEY` به `BuildConfig.FEEDBACK_APP_KEY` تبدیل می‌شود و `PrivateFeedbackClient` آن را در header می‌فرستد. هر مقدار ثابت کلاینت Android بالقوه از APK قابل استخراج است. این کلید با GitHub PAT تفاوت دارد و استخراج آن به‌تنهایی PAT یا دسترسی عمومی به issueها را افشا نمی‌کند؛ اما نمی‌توان آن را ضدسوءاستفادهٔ قوی یا secret واقعی شمرد. `worker.js` در مسیر POST، rate limit پایدار/abuse throttle نمی‌کند. احتمال spam به inbox خصوصی و هزینه/بار عملیاتی نیازمند threat model و آزمون relay است. **وضعیت: باز؛ آزمون exploit/live اجرا نشده.**

### S-02 — دروازهٔ چهاررقمی PIN بدون محدودیت تلاش مشاهده شد

`ParentGateCrypto` از salt ۱۶بایتی تصادفی و SHA-256 استفاده و در compare از `MessageDigest.isEqual` بهره می‌برد؛ normalize کردن ارقام فارسی/عربی و constant-time compare نقاط مثبت‌اند. ولی فضای ۴رقمی فقط ۱۰٬۰۰۰ حالت دارد؛ SHA-256 سریع است؛ هیچ backoff/lockout پایدار در UI/Repository دیده نشد. پاسخ بازیابی با salt مجزا hash می‌شود، اما سؤال ثابت «خودروی مورد علاقه» و پاسخ‌های قابل حدس می‌توانند entropy کمی داشته باشند. برای gate سادهٔ والد/کودک، این لزوماً exploit تأییدشده نیست؛ ولی با ادعای «امن» باید threat model محدودسازی تلاش روشن شود. **وضعیت: مشاهدهٔ ایستا؛ runtime brute-force اجرا نشده؛ تغییر UX عمداً بدون تصمیم قفل موقت انجام نشد.**

### S-03 — دادهٔ گزارش آزاد ممکن است حاوی PII باشد

کد به‌طور خودکار نام پروفایل کودک را وارد payload نمی‌کند، اما والد عنوان/شرح آزاد را تایپ می‌کند و همان محتوا به inbox خصوصی می‌رود. بنابراین «صفر PII» مطلق تضمین‌پذیر نبود. رفع انجام‌شده: هشدار دوزبانه در خود فرم و اصلاح ادعای privacy docs/README؛ نگهدارنده همچنان باید از ارسال عمومی خودداری کند و متن را پیش از اقدام دستی بازبینی کند.

### S-04 — ذخیره‌سازی محلی و حذف پشتیبان

backup خاموش است، اما Room/DataStore رمزگذاری application-level صریحی ندارند. آن‌ها در sandbox خصوصی Android ذخیره می‌شوند؛ تحلیل دستگاه rootشده/بدافزار/forensic انجام نشده است. گزارش‌های آزاد می‌توانند متن حساس داشته باشند و در Room محلی ذخیره می‌شوند. هیچ wipe policy/retention period برای outbox در این بررسی تأیید نشده؛ تصمیم محصول/حریم‌خصوصی لازم است.

## اقدامات پیشنهادی (نیازمند طراحی و آزمون)

1. برای Worker محدودسازی نرخ/حداکثر گزارش پایدار و کنترل حجم/تکرار تعریف کنید؛ کلید داخل APK را به‌عنوان secret معرفی نکنید. درخواست‌ها باید قابل‌مصرف از client غیررسمی فرض شوند.
2. threat model والدین را مکتوب کنید؛ در صورت نیاز، lockout با backoff و recovery امن را با DataStore persistence، accessibility و recovery-flow tests طراحی کنید.
3. متن هشدار PII و ادعای حریم خصوصی را در Compose و release notes نگه دارید؛ برای محتوای آزاد TTL/پاک‌سازی محلی روشن تعیین کنید.
4. پس از فراهم‌شدن JDK/SDK، Android Lint و dependency/security checks را روی commit ممیزی اجرا کنید؛ لاگ کامل release/CI و artifact verification در محیط مجاز دریافت شود.
5. schema Room خروجی را در Git نگه دارید تا migrationها قابل بازبینی باشند؛ پیش از تغییر version، upgrade tests از همهٔ نسخه‌های پشتیبانی‌شده اجرا شوند.

## چیزهایی که این گزارش اثبات نمی‌کند

- عدم وجود تمام secretها در history یا binaryهای release؛ فقط فایل‌های tracked فعلی و build configuration ایستا بررسی شدند.
- سلامت server زنده، Cloudflare configuration، private GitHub inbox، TLS pinning (در کد پیاده نشده/بررسی نشده)، rate limits محیط استقرار یا عدم وجود شبکهٔ پس‌زمینه از روی packet capture.
- امنیت قوی در برابر کودک کنجکاو/مهاجم دستگاه؛ PIN gate و static intake key محدودیت‌های مشخص‌شده دارند.
