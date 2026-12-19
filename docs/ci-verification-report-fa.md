# گزارش راستی‌آزمایی CI — زبانینو (Zabanino v1.0.0)

- **نسخهٔ آماده‌سازی‌شده:** `1.0.0` (`versionCode = 5`)
- **CI برای تغییرات تصویر/تلفظ:** Android CI روی commit `5b0d506` موفق شد؛ [اجرای CI شمارهٔ 50543616852](https://github.com/has2sanbaba/App-English/actions/runs/50543616852).
- **تست و ساخت:** اعتبارسنجی محتوا، private feedback relay، سنتز صوت آفلاین، unit/Room/Compose UI/navigation/responsive tests، Android Lint، assembleDebug و assembleRelease موفق شدند. تعداد/جزئیات دقیق تست‌ها را گزارش همان اجرای Actions نشان می‌دهد.
- **اسکرین‌شات:** Roborazzi واقعیِ CI، **۳۶ تصویر** ثبت کرد و workflow آن‌ها را در `docs/screenshots/` جایگزین و در آخرین commit تصویری `9e01aa6` ذخیره کرد. تصاویر قبلی/قدیمی دیگر به‌عنوان وضعیت جاری نگه‌داری نمی‌شوند.
- **تست‌های Python محلی:** `python3 -m unittest discover -s scripts/tests -v` با ۱۲ تست موفق شد؛ validator محتوای JSON و ممیزی routeها نیز موفق‌اند.
- **ممیزی مستقل تصاویر:** `python3 scripts/audit_illustration_coverage.py` پوشش هر ۴۲۴ کلید محتوایی را تأیید می‌کند: ۱۸۳ legacy، ۲۴۷ companion و ۵۶ route اختصاصی (با هم‌پوشانی‌های مورد انتظار).
- **محدودیت بازبینی:** تصاویر شبیه‌سازی واقعی Roborazzi هستند؛ آزمایش روی گوشی فیزیکی و بازبینی انسانی تک‌تک تصویرها از نظر معنا/کیفیت ادعا نمی‌شود.
- **کافه‌بازار:** این مخزن فقط آماده‌سازی نسخه را انجام می‌دهد؛ APK به بازار بارگذاری نشده است.
