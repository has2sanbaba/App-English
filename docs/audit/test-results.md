# نتایج آزمون و اعتبارسنجی

## اجراهای محلی این دور

| بررسی | نتیجه | شاهد/محدودیت |
|---|---|---|
| `python3 scripts/build_and_validate_content.py` | PASS | ۱۰ بخش، ۱۴۳ واژه، ۲۵۲ تمرین، ۴۷۸ ID؛ ۱۵ JSON/mirror؛ ۸ companion packs؛ ۹ سطح/بسته؛ صفر نشت فارسی در فیلدهای هدف؛ چند هشدار ISBN/source حل‌نشده. |
| `python3 -m unittest discover -s scripts -p 'test*.py' -v` پیش از تست‌های تازه | PASS، ۹ تست | تست‌های release helper/tag و audio references/series و curriculum matrix. |
| تست fail-first `test_pack_availability_documentation` | ابتدا FAIL، پس از اصلاح PASS | پیش از اصلاح، README انگلیسی ادعای “only ... Level 1 ... open” داشت؛ پس از اصلاح، تست پاس شد. |
| تست fail-first `test_feedback_privacy_warning` | ابتدا FAIL، پس از افزودن متن هشدار PASS | تست منبع تضمین می‌کند copy دو زبانه پیش از ارسال قرار دارد؛ آزمون Compose متن نمایشی نیز به `FeedbackScreenTest` افزوده شد. |
| تمام unittestهای Python پس از تغییرات | PASS؛ ۱۵ تست در دو گروه discovery | `python3 -m unittest discover -s scripts/tests -p 'test*.py' -v` اجرا کرد ۶ تست و PASS شد؛ `python3 -m unittest discover -s scripts -p 'test*.py' -v` اجرا کرد ۹ تست و PASS شد. گروه اول شامل ۳ تست زیرپوشهٔ موجود و ۲ تست تازه است. |
| parsing تمام JSONهای tracked | PASS | ۱۹۵/۱۹۵ با `json.loads` parse شدند. |
| parsing تمام XMLهای tracked | PASS | ۱۶۹/۱۶۹ با `xml.etree.ElementTree` parse شدند. |
| امضای ابتدایی PDF/PNG/JPEG/TTF و parse WAV | PASS محدود | ۱۴ PDF با `%PDF-`، ۴ WAV با `wave`, ۸ TTF با sfnt header و PNG signatureها بررسی شدند؛ محتوای صفحهٔ PDF/font/image در این مرحله کامل بازبینی نشد. |
| ImageMagick `identify` برای تصاویر tracked | PASS | exit code صفر؛ ۴۶ تصویر PNG/JPEG در command موجود بودند. |
| Compose/Robolectric/JUnit/Room/Lint/Gradle build | BLOCKED | `java` و `JAVA_HOME` موجود نیست؛ تلاش `./gradlew testDebugUnitTest --no-daemon` با `JAVA_HOME is not set and no 'java' command could be found` متوقف شد. Android SDK/`adb` نیز موجود نیست. |
| ابزار `file` برای تمامی باینری‌ها | NOT RUN | در sandbox نصب نبود؛ جایگزین‌هایی مانند ImageMagick و Python standard library برای برخی امضاها اجرا شدند. |
| APK install/device test | BLOCKED | SDK/adb/device وجود ندارد؛ APK این شاخه در این محیط ساخته یا نصب نشد. |

## وضعیت CI بیرونی

GitHub API پاسخ‌هایی با زمان `2026-12-12` داد، در حالی که تاریخ مرجع این ممیزی `2026-11-28` است. به‌دلیل این ناهم‌خوانی زمانی، آن metadata برای verdict commit جاری پذیرفته نشده است. تلاش `gh run view --log` نیز با EOF شکست خورد. گزارش کامل تست/lint قابل‌دسترسی و هم‌زمان با تاریخ مرجع فراهم نیست.

## اجرای نهایی Python بعد از تغییرات

- `python3 -m unittest discover -s scripts/tests -p 'test*.py' -v`: **۶ تست، PASS**.
- `python3 -m unittest discover -s scripts -p 'test*.py' -v`: **۹ تست، PASS**.
- جمع: **۱۵ unittest Python، PASS**؛ ۲ تست جدید با fail-first اضافه شدند.

هیچ نتیجهٔ PASS برای build/test Android در این فایل ادعا نمی‌شود.
