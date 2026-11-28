# معماری فنی — جوانه‌زبان (PetalSpeak Kids)

## نمای کلی معماری
اپلیکیشن **جوانه‌زبان** با معماری **Clean / Layered MVVM + Unidirectional Data Flow (UDF)** و بدون وابستگی به سرور بیرونی (100% Offline-First) ساخته شده است:

```
app/src/main/java/app/petalspeak/kids/
├── core/
│   ├── adaptive/        # سیستم ۵ رده عرض صفحه (Compact..ExtraLarge) + ۳ رده ارتفاع
│   ├── audio/           # موتور صوتی آفلاین (MediaPlayer روی assets/audio + TTS آفلاین)
│   ├── localization/    # سوئیچ دوزبانه FA/EN + کامپوننت‌های EnglishText (LTR) و PersianText (RTL)
│   ├── security/        # IntentValidator + PrintablePdfExporter (FileProvider محدود و PrintManager)
│   └── theme/           # سیستم رنگ WCAG-AA (روشن/تیره) + فونت‌های استاتیک Vazirmatn و Nunito
├── data/
│   ├── content/         # ContentRepository (بازیابی ایمن از JSON خراب) + ContentValidator
│   ├── database/        # Room Database (پروفایل، پیشرفت واژگان SRS، درس‌ها، ارزیابی‌ها، مدال‌ها)
│   ├── model/           # مدل‌های Kotlinx Serialization برای کل برنامه درسی
│   └── settings/        # DataStore Preferences (زبان، تم، صدا، اندازه متن، هدف روزانه)
├── domain/
│   ├── exercisegenerator/ # CustomExerciseGenerator (قاعده‌مند) + QuizEvaluator
│   ├── gamification/      # GamificationEngine (مدال‌های تشویقی، سطح‌سنج، استریک بدون تنبیه)
│   └── spacedrepetition/  # SpacedRepetitionEngine (الهام‌گرفته از SM-2) + AdaptiveDifficultyState
└── ui/
    ├── components/      # شخصیت وکتوری PipMascot (۱۰ احساس)، WordIllustration، کارت‌ها و دکمه‌ها
    ├── features/        # ۱۷ صفحه عملکردی در ماژول‌های مستقل (onboarding, home, curriculum, ...)
    ├── navigation/      # Compose Navigation + پوسته واکنش‌گرا (NavigationBar / NavigationRail)
    └── state/           # AppContainer (تزریق وابستگی دستی سبک) + AppViewModel (StateFlow واحد)
```

## لایه داده جدا از رابط کاربری (Data-Driven Curriculum)
- کل محتوای آموزشی در فایل‌های JSON مستقل داخل `app/src/main/assets/content/` (و آینه آن در پوشه `content/`) نگهداری می‌شود.
- هنگام بارگذاری برنامه، `ContentValidator` یکتا بودن شناسه‌ها، صحت ارجاعات و کامل بودن گزینه‌ها را بررسی می‌کند و در صورت آسیب‌دیدن هر فایل، `ContentRepository` بدون کرش بازیابی امن انجام می‌دهد.

## استراتژی صوتی کاملاً آفلاین
1. ۴ افکت صوتی (درست، تلاش دوباره، جشن، ضربه) به‌صورت WAV سبک در مخزن قرار دارند.
2. در زمان ساخت CI توسط `scripts/generate_offline_audio.py` تمام ۱۸۰ فایل تلفظ انگلیسی آمریکایی به فرمت فشرده **Ogg Vorbis 22kHz Mono** داخل `assets/audio/` بسته‌بندی می‌شوند.
3. در زمان اجرا، `AndroidOfflineAudioEngine` ابتدا فایل OGG داخلی را پخش می‌کند (با پشتیبانی از حالت آهسته `0.75x` در API 23+) و در صورت نبود فایل برای جملات آزاد، از `TextToSpeech(Locale.US)` آفلاین دستگاه استفاده می‌کند.

## واکنش‌گرایی و Edge-to-Edge
- تمامی صفحات با `enableEdgeToEdge()` و رعایت `Scaffold` `innerPadding` و `consumeWindowInsets` طراحی شده‌اند.
- هیچ قفل جهت صفحه (Orientation Lock) در `AndroidManifest.xml` وجود ندارد.
- در عرض‌های زیر `600dp` از `NavigationBar` و در عرض‌های `600dp` به بالا (تبلت، تاشو، افقی) به‌طور خودکار از `NavigationRail` و شبکه چندستونه استفاده می‌شود.
