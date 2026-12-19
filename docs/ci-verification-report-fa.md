# گزارش راستی‌آزمایی CI — زبانینو (Zabanino v1.0.0)

- **نسخهٔ آماده‌سازی‌شده:** `1.0.0` (`versionCode = 5`)
- **CI برای تغییرات تصویر/تلفظ:** Android CI روی commit `244929b` موفق شد؛ [اجرای CI شمارهٔ 50542684501](https://github.com/has2sanbaba/App-English/actions/runs/50542684501).
- **تست و ساخت:** اعتبارسنجی محتوا، private feedback relay، سنتز صوت آفلاین، unit/Room/Compose UI/navigation/responsive tests، Android Lint، assembleDebug و assembleRelease موفق شدند. تعداد/جزئیات دقیق تست‌ها را گزارش همان اجرای Actions نشان می‌دهد.
- **اسکرین‌شات:** Roborazzi واقعیِ CI، **۳۶ تصویر** ثبت کرد و workflow آن‌ها را در `docs/screenshots/` جایگزین و در commit `e56bce9` ذخیره کرد. تصاویر قبلی/قدیمی دیگر به‌عنوان وضعیت جاری نگه‌داری نمی‌شوند.
- **ممیزی مستقل تصاویر:** `python3 scripts/audit_illustration_coverage.py` پوشش هر ۴۲۴ کلید محتوایی را تأیید می‌کند: ۱۸۳ legacy، ۲۴۷ companion و ۵۶ route اختصاصی (با هم‌پوشانی‌های مورد انتظار).
- **محدودیت بازبینی:** تصاویر شبیه‌سازی واقعی Roborazzi هستند؛ آزمایش روی گوشی فیزیکی و بازبینی انسانی تک‌تک تصویرها از نظر معنا/کیفیت ادعا نمی‌شود.
- **کافه‌بازار:** این مخزن فقط آماده‌سازی نسخه را انجام می‌دهد؛ APK به بازار بارگذاری نشده است.
