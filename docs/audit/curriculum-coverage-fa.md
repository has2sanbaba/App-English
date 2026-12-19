# ماتریس پوشش برنامهٔ درسی — Big English AME 1–6 و New Big Fun 1–3

**تاریخ مرجع:** ۲۸ نوامبر ۲۰۲۶ UTC  
**Checkout:** `arena/b95db8ec-app-english`, `HEAD=3de18f569b1f490f222c8772f02d836bb8191644`  
**تعریف status:** تأیید صفحهٔ آغاز Unit از فهرست کتاب با تأیید کامل محتوای آموزشی/پوشش کتاب یکی نیست.

## خلاصهٔ سطح‌ها و محتوای حاضر در اپ

| سری/سطح | وضعیت بسته در اپ | Unitهای Student Book طبق فهرست بررسی‌شده | محتوای اپ | ارزیابی پوشش |
|---|---|---|---:|---|
| Big English 1, Second Edition | بستهٔ اصلی موجود | Good Morning, Class!؛ My Family؛ My Body؛ My Favorite Clothes؛ Busy at Home؛ On the Farm؛ Party Time؛ Fun and Games؛ Play Time | Welcome + ۹ Unit؛ ۱۴۳ واژه، ۲۵۲ تمرین | محتوا در اپ حاضر است؛ تطابق همهٔ واژه‌ها/هدف‌های چاپی line-by-line تأیید نشده |
| Big English 2, Second Edition | companion موجود، `EXTRA_PRACTICE` | In My Classroom؛ My Games؛ In My House؛ In My Town؛ My Dream Job؛ My Day؛ My Favorite Food؛ Wild Animals؛ Fun All Year | ۹ Unit؛ ۴۵ واژه (۵/Unit) | عنوان و صفحهٔ آغاز Unit از PDF فهرست تأیید؛ پوشش واژگان کامل کتاب ادعا نمی‌شود |
| Big English 3, Second Edition | companion موجود، `EXTRA_PRACTICE` | Wake Up!؛ A Lot of Jobs!؛ Working Hard!؛ Amazing Animals؛ Wonderful Weather!؛ Smells Good!؛ Fabulous Food!؛ Healthy Living؛ School Trips! | ۹ Unit؛ ۳۶ واژه (۴/Unit) | عنوان/صفحهٔ آغاز تأیید؛ coverage کامل/درس‌به‌درس نه |
| Big English 4, Second Edition | companion موجود، `EXTRA_PRACTICE` | Kids in My Class؛ Our Schedule؛ Food Around the World؛ How Do You Feel?؛ Weird and Wild Animals؛ Life Long Ago؛ Special Days؛ Hobbies؛ Learning New Things | ۹ Unit؛ ۳۶ واژه | عنوان/صفحهٔ آغاز تأیید؛ coverage کامل نه |
| Big English 5, Second Edition | companion موجود، `EXTRA_PRACTICE` | My Interests؛ Family Ties؛ Helping Others؛ Shopping Around؛ Vacation Time؛ The Future!؛ What’s That?؛ Where Do They Come From?؛ How Adventurous Are You? | ۹ Unit؛ ۳۶ واژه | عنوان/صفحهٔ آغاز تأیید؛ coverage کامل نه |
| Big English 6, Second Edition | companion موجود، `EXTRA_PRACTICE` | All About School؛ Amazing Young People؛ Dilemmas؛ Dreams for the Future؛ If I Could Fly...؛ The Coolest School Subjects؛ Mysteries!؛ Why Is It Famous?؛ That’s Entertainment! | ۹ Unit؛ ۳۶ واژه | عنوان/صفحهٔ آغاز تأیید؛ coverage کامل نه |
| New Big Fun 1 | companion موجود، `EXTRA_PRACTICE` | My Class؛ My Body؛ My Family؛ My Toys؛ My Lunch؛ My Clothes؛ Animals؛ My World؛ Show Time! | ۹ Unit؛ ۳۶ واژه | Student Book و Workbook فهرست/نمونه‌برداری قبلی؛ کل دوره/Workbook صفحه‌به‌صفحه نه |
| New Big Fun 2 | companion موجود، `EXTRA_PRACTICE` | My School؛ My Senses؛ My Family؛ My Toys؛ Food؛ My Clothes؛ Animals؛ My World؛ Show Time! | ۹ Unit؛ ۳۶ واژه | عنوان و صفحهٔ چاپی آغاز هر Unit از فهرست تصویری تأیید؛ Workbook/درس‌ها نه |
| New Big Fun 3 | companion موجود، `EXTRA_PRACTICE` | At School؛ Feelings؛ Home؛ Recycle؛ Eating Out؛ Our Things؛ Animals؛ Places؛ Show Time! | ۹ Unit؛ ۳۶ واژه | عنوان و صفحهٔ چاپی آغاز هر Unit از فهرست تصویری تأیید؛ Workbook/درس‌ها نه |

### صفحه‌های چاپی ثبت‌شده

- **Big English AME 1–6:** صفحه‌های Unit در فهرست‌های Student Book با توالی `4–15, 16–27, 28–39, 44–55, 56–67, 68–79, 84–95, 96–107, 108–119` دیده می‌شوند؛ checkpointها در صفحات 40–43، 80–83 و 120–123 هستند. فهرست آغازین PDFهای سطح 1–6 متن‌برداری شد؛ شمارهٔ PDF page و شمارهٔ چاپی از هم متمایز نگه داشته شده‌اند.
- **New Big Fun 1:** Student Book صفحات چاپی Unitها `1–14, 15–28, …, 113–126` و Workbook صفحات Unitها `1–10, 11–20, …, 81–90` طبق فهرست بررسی‌شده در audit پیشین.
- **New Big Fun 2 و 3:** فهرست چاپی به‌صورت تصویری به‌ترتیب در PDF p.6 و p.4 خوانده شد. صفحهٔ آغاز چاپی هر ۹ Unit `1, 15, 29, 43, 57, 71, 85, 99, 113` است. چون همین اعداد از فهرست دیده شده‌اند، `bookPagesRef` companionها اکنون به `p. N` محدود و `studentBookPageStatus=VERIFIED` است. این تغییر فقط صفحهٔ آغاز را ثبت می‌کند؛ workbook و status کلی منبع/حقوق همچنان pending هستند.

## دامنهٔ واقعی «پوشش»

- کتاب Big English 1 در اپ ۱۴۳ واژه و ۱۰ بخش شامل Welcome دارد. بسته‌های companion دیگر هرکدام ۹ Unit دارند؛ Big English 2 دارای ۴۵ واژه و Big English 3–6 و New Big Fun 1–3 هرکدام ۳۶ واژه هستند. مجموع companionها ۲۹۷ واژه و کل snapshot با بستهٔ اصلی ۴۴۰ واژه است.
- companionها بستهٔ تألیفی مرتبط با موضوع کتاب‌اند، نه بازسازی/ترجمهٔ کتاب و نه جایگزین کامل Student Book. ثبت نام Unit و صفحه از فهرست، هم‌پوشانی کامل واژگان، دستور، CLIL، phonics، writing، پروژه یا مهارت‌های سنجش را ثابت نمی‌کند.
- `docs/curriculum-coverage-matrix.csv` **۲۷۶ ردیف** درس/Unit اپ دارد. همهٔ ردیف‌ها `CANDIDATE_NOT_EDITORIALLY_VERIFIED` باقی مانده‌اند؛ `SOURCE_OBJECTIVES_NOT_EXTRACTED` و یادداشت نیازمند بازبینی انسانی حذف نشده‌اند. برای NBF2/3 صفحه‌های آغاز ثبت شده‌اند، اما coverage status ارتقا نیافته است.
- PDFهای Student Book Big English 1–6 در `.cache/dropbox-sources/` محلی و خارج از Git قرار دارند؛ صفحات فهرست استخراج متنی شدند، ولی تمام Unitها/Workbookها بررسی نشده‌اند. New Big Fun 2/3 اسکن تصویری است؛ فقط فهرست آغازین دیده شد.
- مجوز دسترسی شخصی Dropbox، مجوز بازتوزیع صفحه/متن/تصویر/صوت/آزمون ناشر نیست. New Big Fun 2 صفحهٔ حقوق PDF p.5 را نشان می‌دهد: چاپ نخست ۲۰۱۸ و ISBN درج‌شده `978-1-292-26578-0` با عبارت «All rights reserved». صفحهٔ حقوق New Big Fun 3 و ISBN/مجوز قابل‌انتشار همهٔ نسخه‌های Big English مستقل تأیید نشده است. فایل/صفحه/صوت ناشر وارد Git یا APK نشده است.

## اصلاح انجام‌شده در این دور

با مشاهدهٔ مستقیم رندر PDF، فهرست NBF2 در PDF p.6 و فهرست NBF3 در PDF p.4 را خواندم؛ هر دو ۹ عنوان Unit و صفحات `1, 15, 29, 43, 57, 71, 85, 99, 113` را نشان می‌دهند. صفحهٔ حقوق NBF2 در PDF p.5 نیز چاپ نخست ۲۰۱۸، ISBN `978-1-292-26578-0` و عبارت all-rights-reserved را نشان می‌دهد. تست Python fail-first برای هر ۹ صفحهٔ آغاز و فایل JSON بسته نوشته شد؛ پیش از اصلاح ۳۶ assertion صفحه‌نقشه شکست خورد. سپس `scripts/book_alignment.py` و JSONهای mirror/assets دو سطح، `bookPagesRef` و وضعیت صفحه را به دادهٔ فهرست محدود کرد و `docs/curriculum-coverage-matrix.csv` از اسکریپت تولید شد. اجرای مجدد همهٔ ۸ تست `scripts/tests` و ۹ تست ابزارهای `scripts` موفق بود؛ generator ماتریس ۲۷۶ ردیف تولید کرد که هیچ‌کدام full coverage نیستند. **این اصلاح اثبات پوشش آموزشی یا workbook نیست.**

## کارهای لازم برای sign-off کامل

1. استخراج اهداف رسمی هر Unit از منابع مجاز برای همهٔ ۹ سطح و مقایسهٔ محتوای اپ با vocab/grammar/phonics/CLIL/writing/speaking؛ هر ردیف باید منبع، صفحهٔ چاپی و status داشته باشد.
2. Workbookهای باقیمانده، ویرایش/ISBN/حقوق و هرکدام از صفحه‌هایی که mapping ندارند را جداگانه بررسی کنید؛ عنوان فایل به‌تنهایی کافی نیست.
3. برای هر واژه جملهٔ اصیل و ترجمهٔ فارسی واقعی لازم است؛ ایراد موجود در `vocabulary-example-sentence-audit-fa.md` هنوز حل نشده است.
4. برچسب `EXTRA_PRACTICE` و هشدار مستقل‌بودن محتوا در UI/کتابخانه حفظ شود. هیچ صفحه، تصویر، صوت یا آزمون ناشر بازنشر نشود.
5. پس از فراهم‌شدن JDK/SDK، تست‌های content/Compose و runtime آفلاین، RTL/LTR، صوت فردی اعداد و image mapping روی Android اجرا شوند. فعلاً Android build/test/runtime مسدود است.

## منابع کاری مرتبط

- `docs/dropbox-source-audit-fa.md` — دامنهٔ مشاهدهٔ واقعی Dropbox و محدودیت حقوقی/صفحه‌ای.
- `docs/source-inventory-fa.csv` — نام، page count، وضعیت استخراج و کامل‌بودن بررسی هر منبع.
- `docs/curriculum-coverage-matrix.csv` — inventory ردیفی ۲۷۶ درس/Unit؛ هیچ ردیفی full coverage اعلام نشده است.
