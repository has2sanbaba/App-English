# فهرست باگ‌ها و آزمون‌های UI باقی‌مانده

**محدوده:** بازبینی ایستای Kotlin/Compose و test source موجود در `HEAD=3de18f5`. مواردی که به دستگاه/اندازه وابسته‌اند «نیازمند بازتولید runtime» هستند؛ در محیط فعلی Java/JDK، Android SDK و `adb` موجود نیست.

| شناسه | اولویت | وضعیت | شاهد در checkout | آزمون/اقدام لازم |
|---|---|---|---|---|
| UI-MEM-01 | بالا | ریسک overflow در ارتفاع کم؛ هنوز runtime بازتولید نشده | `MemoryMatchGame` ارتفاع کارت را با `minOf(cardWidth / 1.2f, heightLimit).coerceAtLeast(64.dp)` می‌سازد. اگر فضای عمودی board بعد از header و کنترل‌ها کمتر از ۲ ردیف ۶۴dp + فاصله باشد، حداقل ثابت می‌تواند از `maxHeight` تخصیص‌یافته بیرون بزند. تست فعلی تنها ۳۶۰×۶۴۰dp portrait است. | آزمون bounds و tap/flip روی ۳۲۰/۳۶۰/۳۹۳/۴۳۰dp با ارتفاع ۵۶۸/۶۴۰/۷۲۰، ۶۴۰×۳۶۰ landscape و tablet؛ fontScale 1.0/1.3/2.0. ثابت‌ماندن ۶ کارت/کنترل‌های لازم در viewport باید assertion شود؛ سپس تصمیم حداقل اندازه یا scroll/کاهش جفت‌ها. |
| UI-BINGO-01 | متوسط | رفتار محدودکننده از کد تأیید؛ پیام fallback نیازمند شفاف‌سازی | `VocabBingoGame` برای ۵ تا ۸ واژه فقط ۴ واژهٔ تصادفی را روی board ۲×۲ می‌گذارد؛ هیچ نشانگر «۴ واژه از N» دیده نمی‌شود. برای کمتر از ۴ کارت، همهٔ خانه‌ها برای برد لازم می‌شوند. | Compose test با vocabularyهای 0,1,3,4,5,8,9,10: تعداد خانه، یکتایی `id`/واژه، call order بدون جایگزینی، board bounds ثابت و متن توضیح fallback را بررسی کند. تصمیم محصول روشن کند ۵–۸ باید ۴، ۶ یا همهٔ واژه‌ها را پوشش دهد. |
| UI-EX-01 | بالا | ریسک قطع متن پاسخ از کد تأیید؛ شدت بصری runtime pending | `OptionButtonList` در `ExerciseRunnerScreen.kt` متن را `maxLines=2` و `TextOverflow.Ellipsis` می‌کند. گزینه‌های طبیعی بلند در font بزرگ یا عرض کم ممکن است به ellipsis ختم شوند و برای انتخاب مبهم باشند. محتوای تمرین در `Column.verticalScroll` است؛ بنابراین scroll موجود متن حذف‌شده را برنمی‌گرداند. | گزینهٔ ۴۰–۸۰ حرفی و چندخطی روی ۳۲۰/۳۶۰dp و fontScale 1.0/1.3/2.0 بساز؛ متن کامل semantics و قابل‌مشاهده بماند و کنترل Check Answer قابل دسترس باشد. متن باید wrap کند؛ ارتفاع/صفحه در صورت نیاز scroll شود، نه اینکه پاسخ قطع شود. |
| UI-EX-02 | متوسط | آزمون پوشش ناکافی | test sourceهای دیده‌شده برای matching و گزینه‌ها به یک qualifier معمولی تکیه دارند؛ تست جامع bounds برای ابعاد درخواست‌شده و فونت بزرگ در `GameLayoutTest.kt` یافت نشد. | تست پارامتری/Compose برای widths 320/360/393/430dp، چند ارتفاع، portrait/landscape، tablet و fontScale؛ بررسی همهٔ گزینه‌ها، prompt، دکمهٔ بررسی، accessibility bounds و تعامل. Baseline screenshot فقط پس از بازبینی diff به‌روزرسانی شود. |
| UI-HOME-01 | کم | معیار ساختاری در source/test تأیید؛ runtime pending | selector کتاب/مجموعه ردیف مستقل `home_active_series_selector` دارد؛ Progress & Badges کاشی مستقل است. `GameLayoutTest` callback ردیف را بررسی می‌کند. | آزمون runtime روی عرض باریک و متن بلند نام بسته؛ اطمینان از عدم تداخل با header/settings و قابل‌دسترس‌بودن مستقل Progress/Badges. |
| UI-IMG-01 | متوسط | نقص دادهٔ قابل‌شمارش؛ runtime render تأیید نشده | کلیدهای تصویر بخشی از واژگان بسته‌های جدید را پوشش نمی‌دهند؛ در `WordIllustration` کلید ناشناخته به «—» می‌رسد. ممیزی تصویری در `vocabulary-image-audit-fa.md`. | آزمون داده‌محور برای تمام `imageKey`های ۹ بسته و registry؛ تصویر فقط برای مفهوم دقیق نشان داده شود. کلید فاقد تصویر باید متن‌محور بماند، نه با alias نامرتبط جبران شود. |

## مواردی که فعلاً با شاهد منبعی درست به‌نظر می‌رسند

- Memory در عرض فشرده سه جفت (شش کارت) می‌چیند و mismatch را بعد از مکث برمی‌گرداند، به‌جای reorder شدن کل کارت‌ها.
- Bingo متن prompt/هدف و feedback جدا دارد و تلاش غلط را موفق/امتیاز مثبت ثبت نمی‌کند؛ تست منبعی bounds پس از feedback را می‌سنجد.
- در Exercise گزینه‌های چندگزینه‌ای عادی دیگر illustration تزئینی ندارند؛ این با معیار متن‌محور هم‌سو است.
- Home selector کتاب در گروه کاشی‌های معمولی دفن نشده و Progress/Badges جایگزین آن نیست.

## اجرای آزمون

`GameLayoutTest.kt` و دیگر تست‌های Compose در این checkout **اجرا نشده‌اند**؛ `java`/`JAVA_HOME`, Android SDK و `adb` در محیط حاضر نیستند. وجود test source به معنای PASS یا مشاهدهٔ screenshot/runtime نیست. جزئیات محیط و گام‌های لازم را در `runtime-verification.md` ببینید.
