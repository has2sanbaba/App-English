# ممیزی تصویرهای واژگان و نگاشت معنا

**دامنه:** این سند وضعیت منبع و پوشش کلیدهای تصویر در checkout جاری را ثبت می‌کند. آزمون خودکار فقط وجود route صریح و یکتا را می‌سنجد؛ route داشتن به معنی تأیید کیفیت/معنای تصویر نیست. بررسی دیداری تک‌تک تصاویر روی دستگاه هنوز انجام نشده است.

## وضعیت پوشش کد

- در فایل‌های محتوایی `content/` تعداد **۴۲۴ کلید تصویر یکتا** پیدا شد.
- کاتالوگ‌های دست‌کشیدهٔ قدیمی از commit `1e3f017` بازیابی و به dispatch فعلی وصل شدند: **۱۸۳ کلید** در چهار گروه Catalog A–D.
- برای واژگان تازهٔ بسته‌های همراه، rendererهای Canvas دسته‌بندی‌شده اضافه شدند: **۲۴۷ کلید** در هفت گروه معناییِ بدون هم‌پوشانی.
- **۵۶ کلید** اضافی برای swatch رنگ، اعداد، furniture و اصلاح‌های اختصاصی در رجیستری نیز ثبت شده‌اند. این عدد با کلیدهای کاتالوگ‌ها هم‌پوشانی دارد و با تعداد واژگان محتوایی جمع نمی‌شود.
- اجرای `python3 scripts/audit_illustration_coverage.py` موفق بود: هر ۴۲۴ کلید محتوایی به یک route می‌رسد و بین گروه‌های Catalog A–D و هفت گروه companion هم‌پوشانی کلیدی نیست.
- رسم نهایی از Canvasهای اختصاصی legacy و companion استفاده می‌کند؛ کلید محتواییِ پشتیبانی‌نشده دیگر OpenMoji تصادفی یا خط تیره نشان نمی‌دهد و با علامت سؤال آشکار می‌شود تا route جاافتاده پنهان نماند.

## اصلاح‌های معنایی و ساختار

- `WordIllustration.kt` اکنون rendererهای Catalog A–D بازیابی‌شده و renderer companion را dispatch می‌کند؛ کلیدهای قدیمی از گروه‌های `LegacyWordIllustrationKeys` گرفته می‌شوند.
- واژگان companion صریحاً به گروه‌های حیوان، خوراکی، افراد/شغل، مکان، اشیا، کنش و مفهوم تقسیم شده‌اند. هر گروه route دارد و تست ایستا از ثبت تکراری کلید در گروه‌ها جلوگیری می‌کند.
- کلیدهای `drink_water` و بعضی شکل‌های جمع به aliasهای مشخص و معنادار نرمال می‌شوند. نقاشی‌های اختصاصی موجود برای مواردی مانند classroom، خواهر/برادر، خوراکی‌ها، feed_the_cat، blocks، calf و فعل‌ها حفظ شده‌اند.
- پوشش عددی/رنگ و تصاویر اختصاصی قبلی در کنار کاتالوگ‌های بازیابی‌شده نگه داشته شده است؛ فایل‌های OpenMoji هنوز در مخزن‌اند، اما dispatch واژگان این snapshot برای کلیدهای ثبت‌شده به آن‌ها اتکا ندارد.

## محدودیت‌ها و کارهای باقی‌مانده

- آزمون پوشش، کامل‌بودن route را ثابت می‌کند، نه اینکه هر تصویر از نظر آموزشی/فرهنگی دقیق یا از نظر شکل Canvas زیبا باشد. لازم است همهٔ کلیدها در اندازهٔ کارت، روی دستگاه و همراه واژهٔ مربوط بازبینی شوند.
- تلفظ hintهای companion فهرست بزرگی از تقریب‌های فارسی‌نویسی‌شدهٔ تلفظ آمریکایی است، نه IPA. نمونهٔ basketball اصلاح شد: `بَسکِتبال` به‌جای `بَسکَتبُول`. ممیزی آوایی تخصصی و بازبینی تک‌تک hintها هنوز انجام نشده است.
- `python3 scripts/build_and_validate_content.py` موفق شد: ۱۵ فایل JSON و آینه‌ها، بسته‌های همراه، و کاتالوگ بررسی شدند. validator چند فیلد منبع/ISBN را برای راستی‌آزمایی انسانی علامت زد؛ این هشدارها خارج از تغییر تصویر و تلفظ‌اند.
- Java/JDK در محیط محلی نصب نیست؛ بااین‌حال Android CI روی commit `5b0d506` با موفقیت unit/Compose tests، Roborazzi، Lint و buildهای Debug/Release را اجرا کرد: [run 50543616852](https://github.com/has2sanbaba/App-English/actions/runs/50543616852). آزمون روی دستگاه فیزیکی انجام نشده است.
- پس از اجرای موفق CI، ۳۶ screenshot واقعی Roborazzi جایگزین شدند و در `docs/screenshots/` ثبت‌اند؛ آخرین commit تصویری `9e01aa6`. آن‌ها دیگر snapshotهای قدیمی v3.0.0 نیستند. بازبینی انسانیِ تک‌تک تصاویر از نظر معنا و کیفیت هنوز لازم است.

## منابع

- Renderer و dispatch: `app/src/main/java/app/zabanino/kids/ui/components/WordIllustration.kt`
- کلیدهای legacy: `app/src/main/java/app/zabanino/kids/ui/components/LegacyWordIllustrationKeys.kt`
- کاتالوگ‌های legacy: `app/src/main/java/app/zabanino/kids/ui/components/WordIllustrationCatalogA.kt` تا `WordIllustrationCatalogD.kt`
- گروه‌ها و rendererهای companion: `app/src/main/java/app/zabanino/kids/ui/components/CompanionWordIllustration.kt`
- ممیزی routeها: `scripts/audit_illustration_coverage.py`
- نقشه و attribution تاریخی OpenMoji: `docs/openmoji-key-map.csv`, `docs/openmoji-attribution.md`
