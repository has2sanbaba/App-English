# معماری فنی — زبانینو (Zabanino v1.0.0)

## نمای کلی معماری
اپلیکیشن **زبانینو** با معماری **Clean / Layered MVVM + Unidirectional Data Flow (UDF)** و رویکرد **Offline-First** (یادگیری ۱۰۰٪ آفلاین + ارتباط HTTPS صرفاً دستی برای بررسی نسخه و گزارش خصوصی) ساخته شده است:

```
app/src/main/java/app/zabanino/kids/
├── core/
│   ├── adaptive/        # سیستم ۵ رده عرض صفحه (Compact..ExtraLarge) + ۳ رده ارتفاع
│   ├── audio/           # موتور صوتی آفلاین (۵۴۴ فایل گفتاری OGG + TTS آفلاین)
│   ├── localization/    # سوئیچ دوزبانه FA/EN بدون نشت فارسی + EnglishText (LTR) / PersianText (RTL)
│   ├── network/         # AppUpdateManager (بررسی متادیتای انتشار GitHub؛ بدون دانلود/نصب APK) + PrivateFeedbackClient (رله HTTPS)
│   ├── security/        # ParentGateCrypto (SHA-256 PIN و پاسخ بازیابی + ساعات آرامش) + IntentValidator + PrintablePdfExporter
│   └── theme/           # پالت فیروزه‌ای-طلایی-مرجانی WCAG-AA (روشن/تیره) + فونت‌های Vazirmatn و Nunito
├── data/
│   ├── content/         # ContentRepository + ContentValidator؛ LearningSeriesCatalogRepository فهرست سری را جدا از manifest قدیمی L1 بار می‌کند
│   ├── database/        # Room v4 (MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4): پروفایل‌های کاملاً مجزا، واژگان SRS، درس‌ها، ارزیابی‌ها، مدال‌ها، صف گزارش خصوصی
│   ├── model/           # مدل‌های Kotlinx Serialization نسخه ۳ (دوزبانه کامل)
│   └── settings/        # DataStore Preferences (زبان، تم، صدا، تنظیمات کنترل والدین و PIN هش‌شده)
├── domain/
│   ├── exercisegenerator/ # CustomExerciseGenerator (قاعده‌مند دوزبانه) + QuizEvaluator
│   ├── gamification/      # GamificationEngine (مدال‌های تشویقی، سطح‌سنج، استریک بدون تنبیه)
│   └── spacedrepetition/  # SpacedRepetitionEngine (الهام‌گرفته از SM-2) + AdaptiveDifficultyState
└── ui/
    ├── components/      # شخصیت وکتوری زینو (PipMascot)، registry کلیدهای تصویری OpenMoji، ۲۳۳ VectorDrawable، ۶ آواتار حیوانات
    ├── features/        # صفحه‌های آموزشی/والدین؛ LearningSeriesLibraryScreen فهرست محلی را نشان می‌دهد و بسته‌های آماده‌نشده را قفل نگه می‌دارد
    ├── navigation/      # Compose Navigation + پوسته واکنش‌گرا (NavigationBar / NavigationRail)
    └── state/           # AppContainer (تزریق وابستگی دستی سبک) + AppViewModel (StateFlow آموزش/سری و آمار مجزای هر پروفایل)
```

## معماری چندپروفایله با جداسازی ۱۰۰٪ داده‌ها (Multi-Profile Isolation)
- جدول `learner_profiles` در **Room v4** (`MIGRATION_2_3`) مشخصات کامل هر کودک شامل `nickname`، `age`، `avatarId`، `createdByParent`، `totalStars`، `streakDays`، `lastActiveDayEpoch`، `lastLessonCompletedDayEpoch`، `lastUnitId` و `lastLessonId` را مجزا ذخیره می‌کند.
- تمامی جداول پیشرفت (`word_progress`، `lesson_progress`، `assessment_results` و `achievements`) بر اساس کلید `profileId` تفکیک شده‌اند و `AppViewModel` با `flatMapLatest` فقط داده‌های پروفایل فعال را بارگذاری می‌کند؛ همچنین قفل بازی‌ها تا اتمام درس روزانه نیز کاملاً مجزا برای هر پروفایل بررسی می‌شود.
- کوئری‌های تجمیعی `observeMasteredCountsByProfile`، `observeCompletedCountsByProfile` و `observeBadgeCountsByProfile` آمار مستقل هر پروفایل را به‌صورت زنده در صفحه `ProfilesScreen` و تب «پروفایل‌ها» در پنل والدین نمایش می‌دهند.
- هنگام حذف هر پروفایل (از صفحه پروفایل‌ها یا توسط والدین در پنل والدین — شامل پروفایل‌های ساخته‌شده توسط کودکان)، تمام رکوردهای وابسته در هر ۵ جدول به‌صورت کامل پاک می‌شوند و در صورت حذف پروفایل فعال، برنامه به‌صورت خودکار به پروفایل بعدی سوییچ می‌کند (حذف آخرین پروفایل باقی‌مانده مسدود است).
- `MIGRATION_3_4` ستون `attachmentPaths` را با مقدار پیش‌فرض `[]` به صف `feedback_reports` اضافه می‌کند؛ فقط مسیر فایل‌های کپی‌شده به فضای app-private ذخیره می‌شود، نه بایت‌های فایل در Room.

## استراتژی صوتی و محتوای آموزشی
- کاتالوگ `series_catalog.json` نسخهٔ ۱، ۹ بستهٔ تمرین تألیفی را در دو مجموعهٔ Big English 1–6 و New Big Fun 1–3 بارگذاری می‌کند. این بسته‌ها بازسازی صفحه‌به‌صفحه یا کتاب کامل نیستند؛ وضعیت بررسی منبع، نگاشت صفحه و حقوق برای موارد مربوط همچنان `PENDING_VERIFICATION` است و بارگذاری‌شدن بسته به معنی تأیید هم‌ترازی کتابی نیست. validator هم‌گامی mirror و ساختار محتوا را کنترل می‌کند؛ آزمون‌های محتوای درسی نشت فارسی و کلیدهای رجیستری تصویر را می‌سنجند؛ بازبینی دیداری کامل هنوز در گزارش ممیزی به‌عنوان کار باقی‌مانده ثبت شده است.
- خط تولید CI تعداد ۵۴۴ فایل گفتاری `.ogg` را برای بسته‌بندی تولید می‌کند؛ checkout فعلی فقط ۴ افکت `.wav` را در assets نگه می‌دارد. صداهای OGG تولیدی در Git ذخیره نشده‌اند و باید در build بررسی شوند.

## واکنش‌گرایی و Edge-to-Edge
- تمامی صفحات با `enableEdgeToEdge()` و رعایت `Scaffold` `innerPadding` و `consumeWindowInsets` طراحی شده‌اند.
- هیچ قفل جهت صفحه (Orientation Lock) در `AndroidManifest.xml` وجود ندارد و چیدمان از گوشی باریک `360dp` تا تبلت `900×1000dp` (با `NavigationRail`) تست تصویری شده است.
