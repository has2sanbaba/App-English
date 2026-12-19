<div dir="rtl">

<p align="center">
  <img src="design/brand/zabanino_logo.png" alt="لوگوی زبانینو — Zabanino" width="420" />
</p>

<h1 align="center">زبانینو (Zabanino) — نسخه ۱.۰.۰ (آماده‌سازی بازار)</h1>

<p align="center">
  <strong>زبان یاد بگیر، دنیای تازه کشف کن! • Learn a Language, Discover a New World!</strong><br/>
  اپلیکیشن اندرویدی یادگیری زبان انگلیسی (آفلاین، چندپروفایله، دوزبانه بدون نشت فارسی، بدون تبلیغات) ویژهٔ زبان‌آموزان کودک — هم‌راستا با سرفصل‌های <em>Big English 1 – Second Edition</em> + تمرین کمبریج <em>Pre A1 Starters</em> + ۲۳۳ تصویر برداری OpenMoji (۱۹۴ نگاشت صریح) + ۵۴۴ فایل گفتاری آفلاین + ۷ بسته چاپی A4
</p>

<p align="center">
  <a href="README.md">English README</a> •
  <a href="docs/installation-fa.md">راهنمای نصب</a> •
  <a href="docs/features-fa.md">امکانات و ۱۰ بازی</a> •
  <a href="docs/content-map-fa.md">نقشه محتوای فعلی</a> •
  <a href="docs/six-level-rollout-fa.md">ممیزی مسیر شش‌سطحی</a> •
  <a href="docs/privacy-fa.md">حریم خصوصی کودکان</a> •
  <a href="docs/private-feedback-setup-fa.md">راه‌اندازی گزارش خصوصی</a> •
  <a href="docs/release-fa.md">راهنمای امضا و انتشار</a>
</p>

---

## معرفی کوتاه

> کتابخانهٔ فعلی **۹ بستهٔ تمرین تألیفی و مستقل** را در دو مجموعهٔ Big English 1–6 و New Big Fun 1–3 بارگذاری می‌کند. این بسته‌ها کتاب کامل یا بازسازی صفحه‌به‌صفحه نیستند؛ راستی‌آزمایی منبع، نگاشت صفحه و بررسی حقوق همچنان `PENDING_VERIFICATION` است. وجود بسته در برنامه به‌معنی تأیید پوشش کتاب نیست؛ جزئیات در [ممیزی مسیر](docs/six-level-rollout-fa.md) آمده است.

**زبانینو (Zabanino)** یک اپلیکیشن بومی اندروید (ساخته‌شده با **Kotlin**، **Jetpack Compose**، **Material 3** و **Room v4** با پشتیبانی از **اندروید ۵.۰ / API 21 تا اندروید ۱۵ / API 35**) است که یادگیری زبان انگلیسی آمریکایی را برای زبان‌آموزان کودک به یک ماجراجویی شاد، شنیداری، تصویری، بازی‌محور و امن تبدیل می‌کند.

> > **سلب مسئولیت استقلال حقوقی**: این پروژه یک **همراه آموزشی مستقل** است و هیچ وابستگی، نمایندگی یا تأییدیه رسمی از انتشارات **Pearson Education** یا **Cambridge University Press & Assessment** ندارد. هیچ صفحه اسکن‌شده، تصویر، صوت ناشر یا آزمون کپی‌شده‌ای در این برنامه وجود ندارد؛ تمامی تمرین‌ها، داستانک‌ها، ۲۳۳ فایل برداری OpenMoji همراه انتساب و مجوز CC BY-SA 4.0، آواتارها، برگه‌های چاپی A4 و ۵۴۴ فایل گفتاری آفلاین به‌صورت مستقل و اصلی ساخته شده‌اند.

---

## آماده‌سازی نسخهٔ نخست کافه‌بازار — v1.0.0 (versionCode 5)

این شاخه فقط نسخه را برای نخستین فهرست بازار آماده می‌کند؛ APK به کافه‌بازار بارگذاری یا منتشر نشده است. کد نسخهٔ Android به‌صورت افزایشی `5` باقی مانده تا ارتقای نصب‌های قبلی ممکن باشد.

- **تمرین منصفانه و مرور تصادفی اشتباه‌ها**: پاسخ غلط جواب درست را نشان نمی‌دهد؛ گزینه‌ها/حروف در تلاش بعدی دوباره به‌هم می‌ریزند، پرسش‌های اشتباه پس از دور نخست به‌ترتیب تصادفی مرور می‌شوند و امتیاز دور اول بر اساس پاسخ‌های درستِ بار اول ثبت می‌شود.
- **خروج امن با دو بار برگشت**: در خانه، splash یا آشنایی اولیه، برای خروج باید دکمهٔ برگشت را دوبار در فاصلهٔ کوتاه فشار داد.
- **راهنمای تصویری**: workflow تصویربرداری برای افزودن نماهای تمرین مجدد و خروج دومرحله‌ای آماده شده است؛ تصاویر تازه پس از اجرای موفق CI ثبت و منتشر می‌شوند.

- **برند جدید «زبانینو (Zabanino)» و کاراکتر زینو (Zino)**: آیکون تطبیقی جدید، پالت فیروزه‌ای-طلایی-مرجانی، لوگوی تازه و ۷ بسته PDF چاپی A4 با برند زبانینو.
- **مدیریت پروفایل‌های مستقل با جداسازی ۱۰۰٪ داده‌ها**:
  - ساخت و ویرایش (نام و آواتار حیوان)، تغییر سریع با یک لمس از هدر صفحه خانه یا تنظیمات و حذف امن پروفایل‌های کاملاً مجزا.
  - جداسازی ۱۰۰٪ ستاره‌ها، واژگان مسلط، صف مرور هوشمند، درس‌ها، امتیاز بازی‌ها، مدال‌ها و حتی قفل روزانه شهر بازی برای هر کودک.
  - **کنترل کامل از پنل والدین**: والدین می‌توانند از تب «پروفایل‌ها» پروفایل جدید بسازند، برچسب «ساخته‌شده توسط کودک» یا «ساخته‌شده توسط والدین» هر پروفایل را ببینند، پیشرفت هر کودک را به‌صورت جداگانه بازنشانی کنند و هر پروفایلی (حتی پروفایل‌های ساخته‌شده توسط کودکان) را به‌طور کامل حذف نمایند.
- **تصاویر واژگان**: چهار کاتالوگ قدیمی Canvas بازیابی‌شده و هفت گروه معنایی برای بسته‌های همراه، با route برای هر ۴۲۴ کلید تصویر محتوایی. اجرای `python3 scripts/audit_illustration_coverage.py` پوشش کلیدها را می‌سنجد؛ ۳۶ screenshot تازهٔ Roborazzi در مخزن ثبت شده‌اند؛ بازبینی انسانیِ معنا و کیفیت هر تصویر هنوز لازم است. دارایی‌ها و انتساب OpenMoji همچنان در مخزن باقی‌اند؛ [گزارش ممیزی](docs/audit/vocabulary-image-audit-fa.md) محدودیت‌ها را توضیح می‌دهد.
- **حالت غوطه‌وری ۱۰۰٪ انگلیسی (Zero Persian Leak)**: رابط فارسی و انگلیسی مستقل، همراه با تست خودکار پوشش محتوای انگلیسی بدون نشت فارسی.
- **پنل تخصصی ۴ تبه کنترل والدین بدون سؤالات ریاضی**: دروازه امن با **ساخت رمز ۴ رقمی و پاسخ پرسش امنیتی با هش SHA-256 نمک‌دار** و ورودهای بعدی فقط با رمز؛ همراه با تحلیل یادگیری، محدودیت زمان روزانه، ساعات استراحت شبانه (Quiet Hours)، قفل بازی‌ها تا اتمام درس روزانه و مدیریت کامل پروفایل‌ها.
- **گزارش خصوصی با پیوست دلخواه والد**: انتخاب حداکثر ۳ تصویر/PDF/متن/JSON/CSV کوچک از فایل‌گزین سیستم؛ صف Room نگه‌داری آفلاین را انجام می‌دهد و رله فایل‌ها را فقط در مخزن خصوصی گزارش ثبت می‌کند. توکن GitHub در APK نیست.
- **بررسی دستی نسخه**: برنامه فقط با درخواست والد فرادادهٔ نسخه را می‌خواند و صفحهٔ رسمی GitHub Releases را در مرورگر باز می‌کند؛ APK را خودکار دانلود/نصب نمی‌کند و مجوز نصب بسته نمی‌خواهد.

---

## استقرار تک‌کلیکی رله خصوصی گزارش‌ها

رله گزارش‌های خصوصی را با یک کلیک در حساب Cloudflare خود مستقر کنید:

[![Deploy to Cloudflare](https://deploy.workers.cloudflare.com/button)](https://deploy.workers.cloudflare.com/?url=https://github.com/has2sanbaba/App-English/tree/main/backend/feedback-relay)

برای تنظیمات، [راهنمای فارسی راه‌اندازی رله](docs/private-feedback-setup-fa.md) را ببینید.

## گالری تصاویر واقعی نسخه ۱.۰.۰ (آماده‌سازی بازار) (ثبت‌شده با Roborazzi Native Graphics در CI)

| صفحه ورود (Splash) | داشبورد خانه (فارسی RTL) | حالت انگلیسی ۱۰۰٪ خالص (LTR) | مدیریت پروفایل‌ها |
| :---: | :---: | :---: | :---: |
| ![Splash](docs/screenshots/01_splash_fa.png) | ![Home](docs/screenshots/03_home_compact_fa.png) | ![English](docs/screenshots/05_home_english_ltr.png) | ![Profiles](docs/screenshots/33_profiles_hub_fa.png) |

| فلش‌کارت + تصویرهای برداری OpenMoji | تمرین و مرور تصادفی اشتباه‌ها (فارسی) | تمرین ۱۰۰٪ انگلیسی بدون نشت | شهر بازی (حالت انگلیسی) |
| :---: | :---: | :---: | :---: |
| ![Flashcards](docs/screenshots/10_vocab_flashcards_fa.png) | ![ExercisesFA](docs/screenshots/11_exercise_runner_fa.png) | ![ExercisesEN](docs/screenshots/29_exercise_runner_en.png) | ![GamesEN](docs/screenshots/32_games_hub_en.png) |

| دروازه غیرریاضی والدین | پنل والدین: مدیریت پروفایل‌ها | گزارش خطا و پیشنهاد خصوصی | بررسی نسخه از صفحه رسمی |
| :---: | :---: | :---: | :---: |
| ![ParentGate](docs/screenshots/28_parent_gate_non_math_fa.png) | ![ParentProfiles](docs/screenshots/34_parent_profiles_tab_fa.png) | ![Feedback](docs/screenshots/30_private_feedback_fa.png) | ![Updater](docs/screenshots/31_app_update_fa.png) |

| تنظیمات زبانینو | درباره زبانینو | پنل والدین | شهر بازی |
| :---: | :---: | :---: | :---: |
| ![Settings](docs/screenshots/19_settings_fa.png) | ![About](docs/screenshots/20_about_screen_fa.png) | ![Parent](docs/screenshots/28_parent_gate_non_math_fa.png) | ![Games](docs/screenshots/12_games_hub_fa.png) |

---

## فهرست کامل مستندات فارسی

- [راهنمای نصب برای والدین و معلمان (`docs/installation-fa.md`)](docs/installation-fa.md)
- [راهنمای امکانات و ۱۰ بازی آموزشی (`docs/features-fa.md`)](docs/features-fa.md)
- [نقشه کامل محتوای آموزشی (`docs/content-map-fa.md`)](docs/content-map-fa.md)
- [حریم خصوصی و ایمنی کودکان (`docs/privacy-fa.md`)](docs/privacy-fa.md)
- [معماری فنی پروژه (`docs/architecture-fa.md`)](docs/architecture-fa.md)
- [راهنمای راه‌اندازی رله خصوصی گزارش خطا (`docs/private-feedback-setup-fa.md`)](docs/private-feedback-setup-fa.md)
- [راهنمای توسعه و ساخت محلی (`docs/development-fa.md`)](docs/development-fa.md)
- [راهنمای تست و تضمین کیفیت (`docs/testing-fa.md`)](docs/testing-fa.md)
- [گزارش راستی‌آزمایی خودکار CI (`docs/ci-verification-report-fa.md`)](docs/ci-verification-report-fa.md)
- [راهنمای امضا و انتشار نسخه رسمی در GitHub Releases (`docs/release-fa.md`)](docs/release-fa.md)
- [عیب‌یابی و سوالات متداول (`docs/troubleshooting-fa.md`)](docs/troubleshooting-fa.md)
- [راهنمای مشارکت (`CONTRIBUTING.fa.md`)](CONTRIBUTING.fa.md) • [تاریخچه تغییرات (`CHANGELOG.fa.md`)](CHANGELOG.fa.md) • [سیاست امنیتی (`SECURITY.md`)](SECURITY.md)

---

## مجوز انتشار
این پروژه تحت مجوز **Apache License 2.0** منتشر شده است ([LICENSE](LICENSE) و [NOTICE](NOTICE)). فونت‌های `Vazirmatn` و `Nunito` دارای مجوز آزاد **SIL OFL 1.1** هستند.

</div>
