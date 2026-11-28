# راهنمای توسعه و ساخت محلی — جوانه‌زبان (PetalSpeak Kids)

## پیش‌نیازهای توسعه
- **JDK 17** (پیشنهادی: Eclipse Temurin 17)
- **Android SDK** با `compileSdk = 35` و Build-Tools 35
- **Python 3.10+** (برای اعتبارسنجی محتوا، تولید برگه‌های PDF و ساخت فایل‌های صوتی آفلاین)
- اختیاری برای ساخت فایل‌های صوتی آفلاین روی سیستم محلی: `ffmpeg` و `edge-tts` یا `espeak-ng`

## گام ۱: کلون کردن مخزن
```bash
git clone https://github.com/has2sanbaba/App-English.git
cd App-English
```

## گام ۲: اعتبارسنجی محتوای درسی و ساخت صوت آفلاین
```bash
# بررسی یکپارچگی کل JSONهای آموزشی (۱۰ واحد + ۳ ارزیابی + استارترز + کاردستی‌ها)
python3 scripts/build_and_validate_content.py

# ساخت فایل‌های تلفظ آفلاین انگلیسی آمریکایی داخل app/src/main/assets/audio/
python3 scripts/generate_offline_audio.py
```

## گام ۳: اجرای تست‌ها، Lint و ساخت APK
```bash
chmod +x gradlew

# اجرای تمام تست‌های واحد، Room، Compose UI، ناوبری و ۹ اندازه صفحه + گزارش پوشش JaCoCo
./gradlew testDebugUnitTest jacocoTestReport

# ثبت اسکرین‌شات‌های واقعی با Roborazzi (نیاز به شبیه‌ساز ندارد!)
./gradlew recordRoborazziDebug

# تحلیل استاتیک Android Lint
./gradlew lintDebug

# ساخت فایل‌های نصب Debug (Universal + ABI Splits)
./gradlew assembleDebug

# ساخت نسخه بهینه‌شده با R8 Full Mode
./gradlew assembleRelease
```

## بازتولید برگه‌های چاپی A4 PDF
برای بازتولید ۷ فایل PDF چاپی داخل `app/src/main/assets/printables/`:
```bash
pip install reportlab arabic-reshaper python-bidi
python3 scripts/generate_printables.py
```

## مدیریت وابستگی‌ها (Version Catalog)
تمام نسخه‌های کتابخانه‌ها و پلاگین‌ها به‌صورت متمرکز در `gradle/libs.versions.toml` نگهداری می‌شوند. هنگام ارتقای کتابخانه‌های AndroidX دقت کنید که `minSdk = 21` حفظ شود (برخی نسخه‌های AndroidX بعد از نیمه ۲۰۲۵ نیازمند `minSdk = 23/24` هستند).
